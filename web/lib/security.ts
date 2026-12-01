import { createHash, createHmac, randomBytes, timingSafeEqual } from 'node:crypto';
import { hash, verify } from '@node-rs/argon2';
import type { Pool } from 'pg';

export const sessionName = 'ltm_session';
export const csrfCookie = 'ltm_csrf';
export const sessionSeconds = 7 * 24 * 3600;
export const tokenPattern = /^[A-Za-z0-9_-]{43}$/;
export const newToken = () => randomBytes(32).toString('base64url');
export const digest = (value: string) => createHash('sha256').update(value).digest('hex');
export const hashPassword = (password: string) => hash(password, { memoryCost: 19456, timeCost: 2, parallelism: 1 });
export const verifyPassword = (hashValue: string, password: string) => verify(hashValue, password);

function secret() {
  const value = process.env.SESSION_SECRET;
  if (!value || value.length < 32) throw Error('Cần SESSION_SECRET ít nhất 32 ký tự.');
  return value;
}

export function sign(value: string, key = secret()) {
  return createHmac('sha256', key).update(value).digest('base64url');
}

export function csrfToken(binding: string, key?: string) {
  return sign(`csrf:${binding}`, key);
}

export function validCsrf(header: string | null, binding: string, key?: string) {
  return header !== null && tokenPattern.test(header) && timingSafeEqual(Buffer.from(header), Buffer.from(csrfToken(binding, key)));
}

export const sessionOptions = (https: boolean) => ({ httpOnly: true, sameSite: 'lax' as const, secure: https, path: '/', maxAge: sessionSeconds });
export type Viewer = { id: string; username: string; student_code: string | null; role: 'admin' | 'user' };

export async function lookupSession(sql: Pick<Pool, 'query'>, token?: string) {
  if (!token || !tokenPattern.test(token)) return null;
  const result = await sql.query<Viewer>(`SELECT u.id,u.username,u.student_code,u.role FROM sessions s
    JOIN users u ON u.id=s.user_id WHERE s.token_hash=$1 AND s.expires_at>now()
    AND s.revoked_at IS NULL AND u.locked_at IS NULL`, [digest(token)]);
  return result.rows[0] ?? null;
}

export async function consumeLimit(sql: Pick<Pool, 'query'>, scope: string, subject: string, limit: number, seconds: number) {
  const { rows } = await sql.query<{ hits: number }>(`INSERT INTO rate_limits (scope,subject,window_start,hits)
    VALUES ($1,$2,to_timestamp(floor(extract(epoch FROM statement_timestamp())/$3::integer)*$3::integer),1)
    ON CONFLICT (scope,subject,window_start) DO UPDATE SET hits=rate_limits.hits+1
    WHERE rate_limits.hits<$4 RETURNING hits`, [scope, subject, seconds, limit]);
  return rows.length > 0;
}

export const canViewSubmission = (viewer: Viewer | null, ownerId: string) =>
  viewer !== null && (viewer.role === 'admin' || viewer.id === ownerId);
