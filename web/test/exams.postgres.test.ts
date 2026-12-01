import { randomUUID } from 'node:crypto';
import { readFile, readdir } from 'node:fs/promises';
import { Client, Pool } from 'pg';
import { afterAll, beforeAll, describe, expect, it, vi } from 'vitest';
import type { Viewer } from '@/lib/security';

const databaseUrl = process.env.EXAM_TEST_DATABASE_URL;
const schema = `timed_exam_${randomUUID().replaceAll('-', '')}`;
const database = vi.hoisted(() => ({ pool: undefined as Pool | undefined }));
vi.mock('@/lib/db', () => ({ db: database.pool, transaction: async (work: (client: unknown) => Promise<unknown>) => {
  const client = await database.pool!.connect();
  try { await client.query('BEGIN'); const result = await work(client); await client.query('COMMIT'); return result; }
  catch (error) { await client.query('ROLLBACK'); throw error; }
  finally { client.release(); }
} }));

describe.skipIf(!databaseUrl)('bài kiểm tra trên PostgreSQL', () => {
  let admin: Client;
  let created = false;
  let exams: typeof import('@/lib/exams');
  let attempts: typeof import('@/lib/attempts');
  let owner: Viewer;
  let other: Viewer;
  let reviewer: Viewer;

  async function user(username: string, role: Viewer['role'] = 'user'): Promise<Viewer> {
    return (await database.pool!.query<Viewer>(`INSERT INTO users (username,username_key,password_hash,student_code,role)
      VALUES ($1,$1,'unused',$1,$2) RETURNING id,username,student_code,role`, [username, role])).rows[0];
  }

  beforeAll(async () => {
    admin = new Client({ connectionString: databaseUrl });
    await admin.connect();
    await admin.query(`CREATE SCHEMA ${schema}`);
    created = true;
    database.pool = new Pool({ connectionString: databaseUrl, options: `-c search_path=${schema}` });
    const migrations = new URL('../../db/migrations/', import.meta.url);
    for (const file of (await readdir(migrations)).filter(name => name.endsWith('.sql')).sort()) {
      await database.pool.query(await readFile(new URL(file, migrations), 'utf8'));
    }
    exams = await import('@/lib/exams');
    attempts = await import('@/lib/attempts');
    [owner, other, reviewer] = await Promise.all([user('owner'), user('other'), user('reviewer', 'admin')]);
    for (const [variant, port] of [['tcp-byte', 2206], ['tcp-object', 2209], ['udp-text', 2207], ['rmi-byte', 1606], ['ws-data', 8080]] as const) {
      await database.pool.query(`WITH problem AS (INSERT INTO problems (slug) VALUES ($1) RETURNING id)
        INSERT INTO problem_versions (problem_id,version,status,title,variant,port) SELECT id,1,'published',$1,$1,$2 FROM problem`, [variant, port]);
    }
  });

  afterAll(async () => {
    await database.pool?.end();
    if (created) await admin.query(`DROP SCHEMA ${schema} CASCADE`);
    await admin?.end();
  });

  it('khóa một bài đồng thời, bảo vệ chi tiết, tính điểm AC và tách lịch sử', async () => {
    const ids = await Promise.all(Array.from({ length: 3 }, () => exams.startExam(owner.id)));
    expect(new Set(ids).size).toBe(1);
    const id = ids[0];
    expect(await exams.examDetail(id, other)).toBeUndefined();
    expect(await exams.examStatus(id, other)).toBeUndefined();
    expect(await exams.finishExam(id, reviewer)).toBeUndefined();
    expect((await exams.examDetail(id, reviewer))?.isOwner).toBe(false);
    const { exam, questions } = (await exams.examDetail(id, owner))!;
    expect(exam.ends_at.getTime() - exam.started_at.getTime()).toBe(3600000);
    expect(new Set(questions.map(question => question.q_code)).size).toBe(5);
    const [first, second] = questions;
    const target = (await exams.resolveTimedCode(first.q_code, owner.student_code!))!;
    expect(await exams.resolveTimedCode(first.q_code, other.student_code!)).toBeNull();
    expect(target.userId).toBe(owner.id);
    const only = await import('@/lib/db');
    const save = (data: Parameters<typeof exams.saveTimedAttempt>[1]) => only.transaction(client => exams.saveTimedAttempt(client, data));
    const now = (await database.pool!.query<{ at: Date }>('SELECT clock_timestamp() AS at')).rows[0].at.toISOString();
    const result = { ...target, id: randomUUID(), qCode: first.q_code, verdict: 'AC', startedAt: now, finishedAt: now, clientIp: '127.0.0.1',
      inputText: 'in', expectedText: 'out', submittedText: 'out', events: [] };
    expect(await save(result)).toBe(true);
    expect(await save(result)).toBe(true);
    expect(await save({ ...result, id: randomUUID() })).toBe(true);
    expect(await save({ ...result, id: randomUUID(), ...(await exams.resolveTimedCode(second.q_code, owner.student_code!)), qCode: second.q_code, verdict: 'WA' })).toBe(true);
    expect(await exams.examStatus(id, owner)).toMatchObject({ score: 2, accepted: [first.position] });
    expect((await attempts.problemHistory(owner.id, first.slug)).entries).toEqual([]);
    expect((await attempts.examHistoryPage(id, first.position, 1, '25')).entries).toHaveLength(2);
    expect(await exams.finishExam(id, owner)).toMatchObject({ status: 'submitted', score: 2 });
    expect(await exams.resolveTimedCode(first.q_code, owner.student_code!)).toBeNull();
    expect(await save({ ...result, id: randomUUID() })).toBe(false);
  });

  it('tự kết thúc khi hết giờ, từ chối qCode cũ và cho bắt đầu bài mới', async () => {
    const id = await exams.startExam(other.id);
    const question = (await exams.examDetail(id, other))!.questions[0];
    await database.pool!.query(`WITH tick AS (SELECT clock_timestamp() AS at)
      UPDATE exams SET started_at=at-interval '61 minutes',ends_at=at-interval '1 minute' FROM tick WHERE id=$1`, [id]);
    expect(await exams.resolveTimedCode(question.q_code, other.student_code!)).toBeNull();
    const expired = (await exams.examDetail(id, other))!.exam;
    expect(expired.status).toBe('expired');
    expect(expired.finished_at).toEqual(expired.ends_at);
    expect(await exams.startExam(other.id)).not.toBe(id);
  });

  it('xếp theo điểm tốt nhất rồi thời lượng của bài đạt điểm đó', async () => {
    const [slow, fast, low] = await Promise.all([user('slow'), user('fast'), user('low')]);
    for (const [person, score, minutes] of [[slow, 8, 12], [slow, 6, 1], [fast, 8, 8], [fast, 8, 10], [low, 6, 1]] as const) {
      await database.pool!.query(`WITH tick AS (SELECT clock_timestamp() - interval '1 day' AS at)
        INSERT INTO exams (user_id,score,started_at,ends_at,finished_at,status)
        SELECT $1,$2,at,at+interval '60 minutes',at+make_interval(mins=>$3),'submitted' FROM tick`, [person.id, score, minutes]);
    }
    const { ranking } = await exams.examDashboard(fast.id);
    expect(ranking.slice(0, 3).map(row => [row.username, row.score, row.duration_ms, row.runs])).toEqual([
      ['fast', 8, 480000, 2], ['slow', 8, 720000, 2], ['low', 6, 60000, 1],
    ]);
  });
});
