import type { PoolClient } from 'pg';
import { db, transaction } from './db';
import { selectExamProblems } from './exam-selection';
import { HttpError } from './http';
import type { Problem } from './problems';
import { availableQuestionCode, lockQuestionCodes } from './question-codes';
import type { Viewer } from './security';

export const publishedCatalog = `SELECT DISTINCT ON (p.id) p.id AS "problemId", p.slug, v.id AS "versionId", v.version, v.variant, v.port
  FROM problems p JOIN problem_versions v ON v.problem_id=p.id WHERE v.status='published' AND v.title IS NOT NULL
  ORDER BY p.id,v.version DESC`;

type Exam = { id: string; started_at: Date; ends_at: Date; finished_at: Date | null;
  status: 'active' | 'submitted' | 'expired'; score: number; server_now: Date };
export type ExamQuestion = Pick<Problem, 'slug' | 'problem_id' | 'title' | 'variant' | 'port' | 'content'> & {
  id: string; position: number; q_code: string; first_ac_at: Date | null; run_count: number;
};

const validId = /^[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}$/i;

async function closeExam(client: PoolClient, field: 'id' | 'user_id', id: string, submit = false) {
  await client.query(`WITH locked AS MATERIALIZED (
      SELECT id FROM exams WHERE ${field}=$1 AND status='active' AND ($2 OR ends_at<=clock_timestamp()) FOR UPDATE
    ), tick AS MATERIALIZED (SELECT id,clock_timestamp() AS at FROM locked)
    UPDATE exams e SET status=CASE WHEN e.ends_at<=tick.at THEN 'expired' ELSE 'submitted' END,
      finished_at=least(e.ends_at,tick.at) FROM tick WHERE e.id=tick.id`, [id, submit]);
}

export async function startExam(userId: string) {
  return transaction(async client => {
    const { rows: [user] } = await client.query('SELECT student_code FROM users WHERE id=$1 AND locked_at IS NULL FOR UPDATE', [userId]);
    if (!user) throw new HttpError(401, 'Bạn cần đăng nhập lại.');
    await closeExam(client, 'user_id', userId);
    const { rows: [recent] } = await client.query<Pick<Exam, 'id' | 'status'>>(
      'SELECT id,status FROM exams WHERE user_id=$1 ORDER BY started_at DESC,id DESC LIMIT 1', [userId]);
    if (recent?.status === 'active') return recent.id;
    if (!user.student_code) throw new HttpError(400, 'Hãy cập nhật mã sinh viên trong hồ sơ trước khi bắt đầu.');
    const { rows: previous } = await client.query<{ problem_id: string }>(`SELECT v.problem_id FROM exam_problems ep
      JOIN problem_versions v ON v.id=ep.problem_version_id WHERE ep.exam_id=$1`, [recent?.id ?? null]);
    const { rows: catalog } = await client.query<{ problemId: string; versionId: string; variant: string; port: number }>(publishedCatalog);
    const selected = selectExamProblems(catalog, new Set(previous.map(row => row.problem_id)));
    if (!selected) throw new HttpError(409, 'Ngân hàng đề chưa đủ dạng bài để tạo bài kiểm tra.');
    await lockQuestionCodes(client);
    const { rows: [exam] } = await client.query<{ id: string }>(`WITH tick AS (SELECT clock_timestamp() AS at)
      INSERT INTO exams (user_id,started_at,ends_at) SELECT $1,at,at+interval '60 minutes' FROM tick RETURNING id`, [userId]);
    for (const [index, problem] of selected.entries()) {
      const code = await availableQuestionCode(client);
      await client.query('INSERT INTO exam_problems (exam_id,position,problem_version_id,q_code) VALUES ($1,$2,$3,$4)',
        [exam.id, index + 1, problem.versionId, code]);
    }
    return exam.id;
  });
}

async function readExam(client: PoolClient, id: string, user: Viewer, submit = false) {
  const scope = 'FROM exams WHERE id=$1 AND (user_id=$2 OR $3::boolean)';
  const args = [id, user.id, !submit && user.role === 'admin'];
  const { rows: [exam] } = await client.query<Exam>(`SELECT *, clock_timestamp() AS server_now ${scope}`, args);
  if (!exam || exam.status !== 'active') return exam;
  if (!submit && exam.server_now < exam.ends_at) return exam;
  await closeExam(client, 'id', id, submit);
  return (await client.query<Exam>(`SELECT *,clock_timestamp() AS server_now ${scope}`, args)).rows[0];
}

export async function finishExam(id: string, user: Viewer) {
  if (!validId.test(id)) return undefined;
  return transaction(client => readExam(client, id, user, true));
}

export async function examDetail(id: string, user: Viewer) {
  if (!validId.test(id)) return undefined;
  return transaction(async client => {
    const exam = await readExam(client, id, user);
    if (!exam) return undefined;
    const { rows: questions } = await client.query<ExamQuestion>(`SELECT ep.*,p.slug,p.id AS problem_id,v.title,v.variant,v.port,v.content,
      (SELECT count(*)::int FROM attempts WHERE exam_problem_id=ep.id) AS run_count
      FROM exam_problems ep JOIN problem_versions v ON v.id=ep.problem_version_id JOIN problems p ON p.id=v.problem_id
      WHERE ep.exam_id=$1 ORDER BY ep.position`, [id]);
    return { exam, questions, isOwner: (await client.query('SELECT 1 FROM exams WHERE id=$1 AND user_id=$2', [id, user.id])).rowCount === 1 };
  });
}

export async function examStatus(id: string, user: Viewer) {
  if (!validId.test(id)) return undefined;
  return transaction(async client => {
    const exam = await readExam(client, id, user);
    if (!exam) return undefined;
    const { rows } = await client.query<{ position: number }>('SELECT position FROM exam_problems WHERE exam_id=$1 AND first_ac_at IS NOT NULL', [id]);
    const accepted = rows.map(row => row.position);
    return { status: exam.status, endsAt: exam.ends_at.getTime(), serverNow: exam.server_now.getTime(), score: accepted.length * 2, accepted };
  });
}
export type ExamStatus = NonNullable<Awaited<ReturnType<typeof examStatus>>>;

export async function examDashboard(userId: string) {
  const history = await transaction(async client => {
    await closeExam(client, 'user_id', userId);
    return (await client.query<Exam>('SELECT * FROM exams WHERE user_id=$1 ORDER BY started_at DESC,id DESC', [userId])).rows;
  });
  const { rows: ranking } = await db.query<{ username: string; score: number; duration_ms: number; runs: number }>(`WITH completed AS (
    SELECT user_id,id,score,started_at,coalesce(finished_at,ends_at)-started_at AS duration FROM exams
    WHERE status<>'active' OR ends_at<=statement_timestamp()
  ), ranked AS (
    SELECT *,count(*) OVER (PARTITION BY user_id)::int AS runs,
      row_number() OVER (PARTITION BY user_id ORDER BY score DESC,duration,started_at,id) AS best FROM completed
  ) SELECT username,score,(extract(epoch FROM duration)*1000)::double precision AS duration_ms,runs
    FROM ranked JOIN users u ON u.id=ranked.user_id WHERE best=1 ORDER BY score DESC,duration,started_at,ranked.user_id`);
  return { history, ranking };
}

export async function resolveTimedCode(qCode: string, studentCode: string) {
  return transaction(async client => {
    const { rows: [match] } = await client.query<{ exam_id: string; userId: string; versionId: string; owns_code: boolean }>(`
      SELECT e.id AS exam_id,e.user_id AS "userId",ep.problem_version_id AS "versionId",
        coalesce(u.student_code=$2 AND u.locked_at IS NULL,false) AS owns_code
      FROM exam_problems ep JOIN exams e ON e.id=ep.exam_id JOIN users u ON u.id=e.user_id WHERE ep.q_code=$1`, [qCode, studentCode]);
    if (!match) return undefined;
    if (!match.owns_code) return null;
    await closeExam(client, 'id', match.exam_id);
    const { rowCount } = await client.query("SELECT 1 FROM exams WHERE id=$1 AND status='active' AND ends_at>clock_timestamp()", [match.exam_id]);
    return rowCount ? { userId: match.userId, versionId: match.versionId } : null;
  });
}

type Attempt = { id: string; userId: string; versionId: string; qCode: string; verdict: string; clientIp: string;
  startedAt: string; finishedAt: string; inputText: string; expectedText: string; submittedText: string; events: unknown };

export async function saveTimedAttempt(client: PoolClient, data: Attempt) {
  const { rows: [target] } = await client.query<{ id: string; exam_id: string; matches: boolean }>(`SELECT ep.id,ep.exam_id,
    (e.user_id=$2 AND ep.problem_version_id=$3) AS matches FROM exam_problems ep JOIN exams e ON e.id=ep.exam_id
    WHERE ep.q_code=$1 FOR UPDATE OF e`, [data.qCode, data.userId, data.versionId]);
  if (!target) return undefined;
  if (!target.matches) return false;
  const { rowCount: existing } = await client.query('SELECT 1 FROM attempts WHERE id=$1 AND exam_problem_id=$2', [data.id, target.id]);
  if (existing) return true;
  await closeExam(client, 'id', target.exam_id);
  const { rowCount } = await client.query(`INSERT INTO attempts (id,user_id,problem_version_id,q_code,verdict,input_text,expected_text,
    submitted_text,events,client_ip,started_at,finished_at,exam_problem_id)
    SELECT $1,e.user_id,ep.problem_version_id,ep.q_code,$2,$3,$4,$5,$6,$7,$8,$9,ep.id FROM exam_problems ep JOIN exams e ON e.id=ep.exam_id
    WHERE ep.id=$10 AND e.status='active' AND clock_timestamp()<e.ends_at
      AND $8::timestamptz>=e.started_at AND $9::timestamptz >= $8::timestamptz AND $9::timestamptz<e.ends_at
    ON CONFLICT (id) DO NOTHING`, [data.id, data.verdict, data.inputText, data.expectedText, data.submittedText,
    JSON.stringify(data.events), data.clientIp, data.startedAt, data.finishedAt, target.id]);
  if (!rowCount) return false;
  if (data.verdict === 'AC') {
    await client.query('UPDATE exam_problems SET first_ac_at=least(first_ac_at,$2::timestamptz) WHERE id=$1', [target.id, data.finishedAt]);
    await client.query(`UPDATE exams SET score=(SELECT 2*count(*) FROM exam_problems WHERE exam_id=$1 AND first_ac_at IS NOT NULL)
      WHERE id=$1`, [target.exam_id]);
  }
  return true;
}
