import { describe, expect, it, vi } from 'vitest';
import type { Pool } from 'pg';
import { canViewSubmission, consumeLimit, csrfToken, digest, hashPassword, lookupSession, newToken,
  sessionOptions, validCsrf, verifyPassword, type Viewer } from '../lib/security';

const owner: Viewer = { id: 'owner', username: 'owner', student_code: null, role: 'user' };
const key = 'different-key-for-testing-csrf-only';
const sql = (query: ReturnType<typeof vi.fn>) => ({ query } as unknown as Pick<Pool,'query'>);

describe('Xác thực tài khoản', () => {
  it('băm Argon2id với salt riêng và chỉ xác minh mật khẩu đúng', async () => {
    const pass = 'example-password';
    const hash = await hashPassword(pass);
    expect(hash).toMatch(/^\$argon2id\$/);
    expect(hash).not.toBe(await hashPassword(pass));
    await expect(verifyPassword(hash, pass)).resolves.toBe(true);
    await expect(verifyPassword(hash, 'incorrect')).resolves.toBe(false);
  });

  it('chỉ tra digest và loại phiên sai định dạng, hết hạn, đã thu hồi hoặc tài khoản khóa', async () => {
    const query = vi.fn().mockResolvedValueOnce({ rows: [owner] }).mockResolvedValueOnce({ rows: [] });
    expect(await lookupSession(sql(query), 'bad')).toBeNull();
    expect(query).not.toHaveBeenCalled();
    const token = newToken();
    expect(await lookupSession(sql(query), token)).toEqual(owner);
    expect(query).toHaveBeenCalledWith(expect.stringMatching(/expires_at>now\(\)\s+AND s\.revoked_at IS NULL AND u\.locked_at IS NULL/), [digest(token)]);
    expect(await lookupSession(sql(query), token)).toBeNull();
    expect(sessionOptions(true)).toMatchObject({ httpOnly: true, sameSite: 'lax', secure: true, path: '/' });
    expect(sessionOptions(false).secure).toBe(false);
  });

  it('ràng buộc CSRF với cookie và phiên', () => {
    const token = csrfToken('session:nonce', key);
    expect(validCsrf(token, 'session:nonce', key)).toBe(true);
    expect(validCsrf(token, 'session:new-nonce', key)).toBe(false);
    expect(validCsrf(token, 'new-session:nonce', key)).toBe(false);
    expect(validCsrf(null, 'session:nonce', key)).toBe(false);
  });

  it('dùng kết quả upsert nguyên tử để cho phép hoặc chặn theo ngưỡng', async () => {
    const query = vi.fn().mockResolvedValueOnce({ rows: [{ hits: 2 }] }).mockResolvedValueOnce({ rows: [] });
    expect(await consumeLimit(sql(query), 'login', 'subject-digest', 2, 60)).toBe(true);
    expect(await consumeLimit(sql(query), 'login', 'subject-digest', 2, 60)).toBe(false);
    expect(query).toHaveBeenCalledWith(expect.stringMatching(/ON CONFLICT[\s\S]+WHERE rate_limits\.hits<\$4 RETURNING hits/), ['login', 'subject-digest', 60, 2]);
  });
});

it('chỉ chủ bài nộp hoặc admin được xem chi tiết', () => {
  expect(canViewSubmission(owner, 'owner')).toBe(true);
  expect(canViewSubmission(owner, 'other')).toBe(false);
  expect(canViewSubmission({ ...owner, role: 'admin' }, 'other')).toBe(true);
  expect(canViewSubmission(null, 'owner')).toBe(false);
});
