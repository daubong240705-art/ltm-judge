import { randomInt } from 'node:crypto';
import type { PoolClient } from 'pg';

export const qCodeAlphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789';

export async function lockQuestionCodes(client: PoolClient) {
  await client.query('SELECT pg_advisory_xact_lock(1433014)');
}

export async function availableQuestionCode(client: PoolClient, preferred?: string) {
  let code = preferred;
  for (;;) {
    code ??= Array.from({ length: 8 }, () => qCodeAlphabet[randomInt(qCodeAlphabet.length)]).join('');
    const { rowCount } = await client.query(`SELECT 1 FROM user_problem_state WHERE q_code=$1
      UNION ALL SELECT 1 FROM exam_problems WHERE q_code=$1 LIMIT 1`, [code]);
    if (!rowCount) return code;
    code = undefined;
  }
}
