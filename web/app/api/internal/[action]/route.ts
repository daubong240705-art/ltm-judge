import { isIP } from 'node:net';
import type { NextRequest } from 'next/server';
import { z } from 'zod';
import { db, transaction } from '@/lib/db';
import { examAccess } from '@/lib/exam-access';
import { publishedCatalog as catalog, resolveTimedCode, saveTimedAttempt } from '@/lib/exams';
import { body, HttpError, json, respond } from '@/lib/http';

const identity = z.object({ studentCode: z.string().regex(/^[A-Za-z0-9]{1,64}$/), qCode: z.string().regex(/^[A-Za-z0-9]{8}$/) });
const text = z.string().max(4096);
const attempt = z.object({ id: z.string().uuid(), userId: z.string().uuid(), versionId: z.string().uuid(), qCode: identity.shape.qCode,
  verdict: z.enum(['AC', 'WA', 'Protocol Error', 'Format Error', 'TLE', 'Connection Error', 'Judge Error']),
  clientIp: z.string().refine(value => isIP(value) !== 0), startedAt: z.string().datetime(), finishedAt: z.string().datetime(),
  inputText: text, expectedText: text, submittedText: text, events: z.array(z.object({ step: z.string().max(128), status: z.string().max(32) })).max(32) });
const absent = () => new HttpError(404, 'Không tìm thấy.');
type Params = { params: Promise<{ action: string }> };

function authorize(req: NextRequest) {
  if (!examAccess(req.headers, process.env.EXAM_SERVER_TOKEN ?? '', new URL(process.env.WEB_INTERNAL_URL ?? 'http://web:3000').host)) throw absent();
}

export function GET(req: NextRequest, { params }: Params) {
  return respond(async () => {
    authorize(req);
    if ((await params).action !== 'problems') throw absent();
    return json((await db.query(catalog)).rows);
  });
}

export function POST(req: NextRequest, { params }: Params) {
  return respond(async () => {
    authorize(req);
    const { action } = await params;
    if (action === 'resolve') {
      const parsed = identity.safeParse(await body(req));
      if (!parsed.success) throw absent();
      const timed = await resolveTimedCode(parsed.data.qCode, parsed.data.studentCode);
      if (timed === null) throw absent();
      if (timed) return json(timed);
      const { rows } = await db.query(`SELECT st.user_id AS "userId", c."versionId" FROM user_problem_state st
        JOIN users u ON u.id=st.user_id JOIN (${catalog}) c ON c."problemId"=st.problem_id
        WHERE st.q_code=$1 AND u.student_code=$2 LIMIT 2`, [parsed.data.qCode, parsed.data.studentCode]);
      if (rows.length !== 1) throw absent();
      return json(rows[0]);
    }
    if (action !== 'attempts') throw absent();
    const parsed = attempt.safeParse(await body(req, 128 * 1024));
    if (!parsed.success) throw new HttpError(400, 'Lượt làm không hợp lệ.');
    const data = parsed.data;
    const accepted = await transaction(async client => {
      const timed = await saveTimedAttempt(client, data);
      if (timed !== undefined) return timed;
      const { rows } = await client.query(`WITH candidate AS (SELECT st.user_id,st.q_code,v.id,v.problem_id FROM problem_versions v
        JOIN user_problem_state st ON st.problem_id=v.problem_id WHERE st.user_id=$2 AND v.id=$3 AND st.q_code=$4), saved AS (
        INSERT INTO attempts (id,user_id,problem_version_id,q_code,verdict,input_text,expected_text,submitted_text,events,client_ip,started_at,finished_at)
        SELECT $1,user_id,id,q_code,$5,$6,$7,$8,$9,$10,$11,$12 FROM candidate ON CONFLICT (id) DO NOTHING RETURNING id)
        SELECT problem_id FROM candidate CROSS JOIN saved`, [data.id, data.userId, data.versionId, data.qCode, data.verdict,
        data.inputText, data.expectedText, data.submittedText, JSON.stringify(data.events), data.clientIp, data.startedAt, data.finishedAt]);
      if (!rows.length) {
        if (!(await client.query('SELECT 1 FROM attempts WHERE id=$1 AND user_id=$2 AND problem_version_id=$3 AND q_code=$4',
          [data.id, data.userId, data.versionId, data.qCode])).rowCount) throw absent();
        return true;
      }
      await client.query(`UPDATE user_problem_state SET attempt_count=attempt_count+1,is_accepted=is_accepted OR $3,
        last_attempt_at=greatest(last_attempt_at,$4::timestamptz),
        first_accepted_at=CASE WHEN $3 THEN least(first_accepted_at,$4::timestamptz) ELSE first_accepted_at END,
        best_score=CASE WHEN $3 THEN greatest(best_score,1) ELSE best_score END,updated_at=now()
        WHERE user_id=$1 AND problem_id=$2`, [data.userId, rows[0].problem_id, data.verdict === 'AC', data.finishedAt]);
      return true;
    });
    if (!accepted) throw absent();
    return json({ ok: true });
  });
}
