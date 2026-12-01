import { randomUUID } from 'node:crypto';
import type { Pool, PoolClient } from 'pg';
import { dbVerdict } from './result.js';
import type { Result } from './result.js';

export type Job = {
  id: string; submission_id: string; generation: number; attempt_count: number;
  previous_token: string | null; token: string; slug: string; version: number; problem_id: string;
  user_id: string; mode: 'run' | 'submit'; student_code_snapshot: string; q_code_snapshot: string;
  main_class: string | null;
};

const MAX_ATTEMPTS = 3;

async function transaction<T>(pool: Pool, operation: (client: PoolClient) => Promise<T>) {
  const client = await pool.connect();
  let broken: Error | undefined;
  try {
    await client.query('BEGIN');
    const result = await operation(client);
    await client.query('COMMIT');
    return result;
  } catch (error) {
    await client.query('ROLLBACK').catch(() => { broken = Error('Không thể hoàn tác giao dịch.'); });
    throw error;
  } finally {
    client.release(broken);
  }
}

export function claim(pool: Pool, leaseMs: number) {
  return transaction(pool, async client => {
    const { rows: [job] } = await client.query<Omit<Job, 'token'>>(`
      SELECT j.id, j.submission_id, j.generation, j.attempt_count, j.claim_token AS previous_token,
             p.slug, v.version, v.problem_id, s.user_id, s.mode, s.student_code_snapshot, s.q_code_snapshot, s.main_class
      FROM jobs j JOIN submissions s ON s.id = j.submission_id AND s.active_generation = j.generation
      JOIN problem_versions v ON v.id = s.problem_version_id JOIN problems p ON p.id = v.problem_id
      WHERE (j.status = 'pending' AND j.available_at <= clock_timestamp())
         OR (j.status = 'running' AND j.lease_until <= clock_timestamp())
      ORDER BY j.available_at, j.created_at, j.id LIMIT 1 FOR UPDATE OF j, s SKIP LOCKED`);
    if (!job) return null;
    const token = randomUUID();
    await client.query(`UPDATE jobs SET status='running', claim_token=$2, attempt_count=attempt_count+1,
      lease_until=clock_timestamp()+$3::integer*interval '1 millisecond', started_at=COALESCE(started_at, now()) WHERE id=$1`,
    [job.id, token, leaseMs]);
    await client.query("UPDATE submissions SET status='running' WHERE id=$1", [job.submission_id]);
    return { ...job, token, attempt_count: job.attempt_count + 1 };
  });
}

export async function ownsLease(pool: Pool, job: Job) {
  const result = await pool.query(`SELECT 1 FROM jobs j JOIN submissions s ON s.id=j.submission_id
    WHERE j.id=$1 AND j.claim_token=$2 AND j.status='running' AND j.lease_until>clock_timestamp()
      AND j.generation=s.active_generation`, [job.id, job.token]);
  return Boolean(result.rowCount);
}

async function refreshProgress(client: PoolClient, job: Job) {
  const key = [job.user_id, job.problem_id];
  await client.query(`INSERT INTO user_problem_state (user_id, problem_id, q_code) VALUES ($1,$2,$3)
    ON CONFLICT (user_id, problem_id) DO NOTHING`, [...key, job.q_code_snapshot]);
  await client.query('SELECT 1 FROM user_problem_state WHERE user_id=$1 AND problem_id=$2 FOR UPDATE', key);
  await client.query(`UPDATE user_problem_state SET (is_accepted, attempt_count, best_score, first_accepted_at, updated_at) = (
    SELECT COALESCE(bool_or(s.verdict='ac'), false), count(*)::integer,
           COALESCE(max(s.passed::numeric / NULLIF(s.total, 0)), 0),
           min(s.created_at) FILTER (WHERE s.verdict='ac'), now()
    FROM submissions s JOIN problem_versions v ON s.problem_version_id=v.id
    WHERE s.user_id=$1 AND v.problem_id=$2 AND s.mode='submit' AND s.completed_generation=s.active_generation
      AND s.status='done' AND s.verdict <> 'judge_error') WHERE user_id=$1 AND problem_id=$2`, key);
}

export function finish(pool: Pool, job: Job, result: Result | null, diagnostic: string | null) {
  return transaction(pool, async client => {
    const guard = await client.query(`SELECT 1 FROM jobs j JOIN submissions s ON s.id=j.submission_id
      WHERE j.id=$1 AND j.claim_token=$2 AND j.status='running' AND j.lease_until>clock_timestamp()
        AND j.generation=s.active_generation FOR UPDATE OF j,s`, [job.id, job.token]);
    if (!guard.rowCount) return false;
    if (!result && job.attempt_count < MAX_ATTEMPTS) {
      await client.query(`UPDATE jobs SET status='pending', claim_token=NULL, lease_until=NULL,
        available_at=now()+$2::integer*interval '1 second', last_error_code=$3 WHERE id=$1`,
      [job.id, job.attempt_count * 2, diagnostic]);
      await client.query("UPDATE submissions SET status='pending' WHERE id=$1", [job.submission_id]);
      return true;
    }
    if (result?.tests.length) {
      await client.query(`INSERT INTO submission_results
        (submission_id,generation,ordinal,visibility,verdict,elapsed_ms,diagnostic_code,public_debug)
        SELECT $1,$2,t.ordinal,t.visibility,t.verdict,t.elapsed,t.diagnostic,t.debug
        FROM jsonb_to_recordset($3::jsonb) AS t(ordinal integer, visibility text, verdict text, elapsed integer, diagnostic text, debug jsonb)`,
      [job.submission_id, job.generation, JSON.stringify(result.tests.map(test => ({ ...test, verdict: dbVerdict(test.verdict) })))]);
    }
    const status = result ? 'done' : 'failed';
    await client.query('UPDATE jobs SET status=$2, claim_token=NULL, lease_until=NULL, finished_at=now(), last_error_code=$3 WHERE id=$1',
      [job.id, status, diagnostic]);
    await client.query(`UPDATE submissions SET status=$2, completed_generation=$3, verdict=$4, passed=$5, total=$6,
      elapsed_ms=$7, compile_summary=$8, finished_at=now() WHERE id=$1`,
    [job.submission_id, status, job.generation, result ? dbVerdict(result.verdict) : 'judge_error',
      result?.passed ?? 0, result?.total ?? 0, result?.elapsed ?? null, result?.compile ?? null]);
    if (job.mode === 'submit') await refreshProgress(client, job);
    return true;
  });
}

export function attemptsExhausted(job: Job) {
  return job.attempt_count > MAX_ATTEMPTS;
}
