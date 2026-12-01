import { cache } from 'react';
import { cookies } from 'next/headers';
import type { Pool } from 'pg';
import { db } from './db';
import { digest, lookupSession, newToken, sessionName, sessionSeconds } from './security';

export const viewer = cache(async () => lookupSession(db, (await cookies()).get(sessionName)?.value));

export async function registrationOpen(sql: Pick<Pool, 'query'> = db) {
  if (process.env.REGISTRATION_OPEN?.toLowerCase() === 'false') return false;
  const { rows } = await sql.query("SELECT value FROM settings WHERE key='registrationEnabled'");
  return rows[0]?.value !== false;
}

export async function createSession(sql: Pick<Pool, 'query'>, userId: string, oldToken?: string) {
  if (oldToken) await sql.query('UPDATE sessions SET revoked_at=now() WHERE token_hash=$1 AND revoked_at IS NULL', [digest(oldToken)]);
  const token = newToken();
  await sql.query("INSERT INTO sessions (token_hash,user_id,expires_at) VALUES ($1,$2,now()+$3::integer*interval '1 second')",
    [digest(token), userId, sessionSeconds]);
  return token;
}

export const turnstileSite = () => process.env.TURNSTILE_SITE_KEY || '';
