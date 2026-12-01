import { timingSafeEqual } from 'node:crypto';
import { NextRequest } from 'next/server';
import { z } from 'zod';
import { createSession, registrationOpen, turnstileSite } from '@/lib/account';
import { db, transaction } from '@/lib/db';
import { uuid, workspace } from '@/lib/files';
import { body, denied, HttpError, json, missing, origin, quota, respond, secureCookie, sourceIp } from '@/lib/http';
import { getProblem, questionCode } from '@/lib/problems';
import { csrfCookie, digest, hashPassword, lookupSession, newToken, sessionName, sessionOptions, tokenPattern, validCsrf, verifyPassword } from '@/lib/security';

const student = z.string().trim().regex(/^(?:[A-Za-z0-9]{1,64})?$/);
const password = z.string().min(8).max(128);
const credentials = z.object({ username: z.string().trim().regex(/^[a-zA-Z0-9_-]{3,32}$/), password: z.string().min(1).max(128),
  captcha: z.string().max(2048).optional() });
const registration = credentials.extend({ password, studentCode: student, adminToken: z.string().max(256).optional() });
const slug = z.string().max(160).regex(/^[a-z0-9]+(?:-[a-z0-9]+)*$/);
const selection = z.object({ slug, versionId: uuid, workspace });
const submission = selection.extend({ mode: z.enum(['run', 'submit']) });
const invalidLogin = () => new HttpError(401, 'Tên đăng nhập hoặc mật khẩu không đúng.');
let dummyHash: Promise<string> | undefined;

function parse<Value>(schema: z.ZodType<Value>, value: unknown, message = 'Dữ liệu không hợp lệ.') {
  const result = schema.safeParse(value);
  if (!result.success) throw new HttpError(400, message);
  return result.data;
}

async function verifyCaptcha(token: string | undefined, ip?: string) {
  const secret = process.env.TURNSTILE_SECRET_KEY;
  if (!secret && !turnstileSite()) return;
  if (!secret || !turnstileSite()) throw new HttpError(503, 'Xác minh Turnstile chưa được cấu hình đầy đủ.');
  if (!token) throw new HttpError(400, 'Vui lòng hoàn tất xác minh Turnstile.');
  const form = new URLSearchParams({ secret, response: token });
  if (ip) form.set('remoteip', ip);
  const result = await fetch('https://challenges.cloudflare.com/turnstile/v0/siteverify', {
    method: 'POST', body: form, signal: AbortSignal.timeout(5000), cache: 'no-store',
  }).then(async res => res.ok ? res.json() : null).catch(() => null);
  if (!result) throw new HttpError(503, 'Không thể kết nối dịch vụ Turnstile.');
  if (!result.success) throw new HttpError(400, 'Xác minh Turnstile thất bại. Vui lòng thử lại.');
}

export function POST(req: NextRequest, { params }: { params: Promise<{ action: string }> }) {
  return respond(async () => {
    const { action } = await params;
    const oldToken = req.cookies.get(sessionName)?.value;
    const nonce = req.cookies.get(csrfCookie)?.value;
    if (req.headers.get('origin') !== origin(req) || !nonce || !tokenPattern.test(nonce) ||
        !validCsrf(req.headers.get('x-csrf-token'), `${oldToken ?? ''}:${nonce}`)) {
      throw new HttpError(403, 'Không xác minh được yêu cầu. Vui lòng tải lại trang.');
    }
    const signedIn = (token: string) => {
      const res = json({ ok: true });
      res.cookies.set(sessionName, token, sessionOptions(secureCookie(req)));
      return res;
    };

    const ip = sourceIp(req) ?? 'direct';
    if (action === 'register') {
      const data = parse(registration, await body(req), 'Tên đăng nhập phải có 3–32 ký tự hợp lệ, mật khẩu 8–128 ký tự và MSV chỉ gồm chữ hoặc số.');
      await quota('register', ip, 10, 3600);
      if (!(await registrationOpen())) throw new HttpError(403, 'Đăng ký đang đóng.');
      await verifyCaptcha(data.captcha, sourceIp(req));
      const name = data.username.toLowerCase();
      const adminName = process.env.ADMIN_USERNAME?.trim().toLowerCase();
      if (adminName === name) {
        const key = process.env.ADMIN_BOOTSTRAP_TOKEN;
        if (!key || key.length < 32 || !timingSafeEqual(Buffer.from(digest(data.adminToken ?? '')), Buffer.from(digest(key)))) {
          throw new HttpError(403, 'Tên này được dành riêng cho quản trị viên.');
        }
      }
      const hash = await hashPassword(data.password);
      return signedIn(await transaction(async client => {
        await client.query('SELECT pg_advisory_xact_lock(1433002)');
        if (!(await registrationOpen(client))) throw new HttpError(403, 'Đăng ký đang đóng.');
        const { rows } = await client.query<{ id: string }>(`INSERT INTO users (username,username_key,password_hash,student_code,role)
          SELECT $1,$2,$3,$4,CASE WHEN $5::boolean OR ($6::boolean AND NOT EXISTS (SELECT 1 FROM users WHERE username_key IS NOT NULL))
          THEN 'admin' ELSE 'user' END ON CONFLICT (username_key) DO NOTHING RETURNING id`,
        [data.username, name, hash, data.studentCode || null, name === adminName, !adminName]);
        if (!rows.length) throw new HttpError(409, 'Tên đăng nhập đã được sử dụng.');
        return createSession(client, rows[0].id, oldToken);
      }));
    }

    if (action === 'login') {
      const data = parse(credentials, await body(req));
      const name = data.username.toLowerCase();
      await quota('login-source', ip, 60, 900);
      await quota('login-account', name, 8, 900);
      await verifyCaptcha(data.captcha, sourceIp(req));
      const { rows: [user] } = await db.query<{ id: string; password_hash: string; locked_at: Date | null }>(
        'SELECT id,password_hash,locked_at FROM users WHERE username_key=$1', [name]);
      const hash = user?.password_hash ?? await (dummyHash ??= hashPassword(newToken()));
      if (!(await verifyPassword(hash, data.password)) || !user || user.locked_at) throw invalidLogin();
      return signedIn(await transaction(async client => {
        const { rowCount } = await client.query('SELECT 1 FROM users WHERE id=$1 AND password_hash=$2 AND locked_at IS NULL FOR UPDATE', [user.id, hash]);
        if (!rowCount) throw invalidLogin();
        return createSession(client, user.id, oldToken);
      }));
    }

    if (action === 'logout') {
      if (oldToken) await db.query('UPDATE sessions SET revoked_at=now() WHERE token_hash=$1 AND revoked_at IS NULL', [digest(oldToken)]);
      const res = json({ ok: true });
      res.cookies.set(sessionName, '', { ...sessionOptions(secureCookie(req)), maxAge: 0 });
      return res;
    }

    const user = await lookupSession(db, oldToken);
    if (!user) throw denied();
    if (action === 'profile') {
      const data = parse(z.object({ studentCode: student }), await body(req), 'MSV chỉ gồm chữ hoặc số.');
      await db.query('UPDATE users SET student_code=$2,updated_at=now() WHERE id=$1', [user.id, data.studentCode || null]);
      return json({ ok: true });
    }
    if (action === 'password') {
      const data = parse(z.object({ current: z.string().min(1).max(128), password }), await body(req), 'Mật khẩu mới phải có 8–128 ký tự.');
      await quota('password', user.id, 8, 900);
      const { rows: [record] } = await db.query<{ password_hash: string }>('SELECT password_hash FROM users WHERE id=$1', [user.id]);
      if (!record || !(await verifyPassword(record.password_hash, data.current))) throw new HttpError(400, 'Mật khẩu hiện tại không đúng.');
      const hash = await hashPassword(data.password);
      return signedIn(await transaction(async client => {
        const { rowCount } = await client.query('UPDATE users SET password_hash=$2,updated_at=now() WHERE id=$1 AND password_hash=$3 AND locked_at IS NULL',
          [user.id, hash, record.password_hash]);
        if (!rowCount) throw denied();
        await client.query('UPDATE sessions SET revoked_at=now() WHERE user_id=$1 AND revoked_at IS NULL', [user.id]);
        return createSession(client, user.id);
      }));
    }
    if (action === 'registration-setting') {
      if (user.role !== 'admin') throw missing();
      const data = parse(z.object({ enabled: z.boolean() }), await body(req));
      await transaction(async client => {
        await client.query('SELECT pg_advisory_xact_lock(1433002)');
        await client.query(`INSERT INTO settings (key,value,updated_by) VALUES ('registrationEnabled',$1,$2)
          ON CONFLICT (key) DO UPDATE SET value=excluded.value,updated_by=excluded.updated_by,updated_at=now()`, [data.enabled, user.id]);
      });
      return json({ ok: true });
    }
    if (action === 'draft' || action === 'submit') {
      const raw = await body(req, 7 * 1024 * 1024);
      const message = 'Cần 1–128 file .java có đường dẫn hợp lệ, không trùng tên và tổng kích thước tối đa 1 MiB.';
      const data = action === 'draft' ? { ...parse(selection, raw, message), mode: null } : parse(submission, raw, message);
      const problem = await getProblem(data.slug, user);
      if (!problem) throw missing();
      if (problem.id !== data.versionId) throw new HttpError(409, 'Phiên bản đề đã đổi. Hãy sao lưu mã trước khi tải lại.');
      const { files, mainClass } = data.workspace;
      if (!data.mode) {
        await db.query(`INSERT INTO drafts (user_id,problem_version_id,files,main_class) VALUES ($1,$2,$3,$4)
          ON CONFLICT (user_id,problem_version_id) DO UPDATE SET files=excluded.files,main_class=excluded.main_class,updated_at=now()`,
        [user.id, problem.id, JSON.stringify(files), mainClass || null]);
        return json({ ok: true });
      }
      const studentCode = user.student_code;
      if (!studentCode) throw new HttpError(400, 'Hãy thêm mã sinh viên trong hồ sơ trước khi chạy thử hoặc nộp bài.');
      await quota('submit', user.id, 10, 300);
      const id = await transaction(async client => {
        const { rowCount } = await client.query(`SELECT 1 FROM problem_versions WHERE id=$1 AND (status='published' OR $2::boolean) FOR SHARE`,
          [problem.id, user.role === 'admin']);
        if (!rowCount) throw missing();
        await client.query('INSERT INTO user_problem_state (user_id,problem_id,q_code) VALUES ($1,$2,$3) ON CONFLICT (user_id,problem_id) DO NOTHING',
          [user.id, problem.problem_id, questionCode(user, problem)]);
        const { rows } = await client.query<{ id: string }>(`INSERT INTO submissions
          (user_id,problem_version_id,mode,main_class,student_code_snapshot,q_code_snapshot)
          SELECT $1,$2,$3,$4,$5,q_code FROM user_problem_state WHERE user_id=$1 AND problem_id=$6
          ON CONFLICT (user_id) WHERE status IN ('pending','running') DO NOTHING RETURNING id`,
        [user.id, problem.id, data.mode, mainClass || null, studentCode, problem.problem_id]);
        if (!rows.length) throw new HttpError(409, 'Bạn đang có một lượt chờ hoặc đang chấm.');
        const id = rows[0].id;
        await client.query(`INSERT INTO submission_files (submission_id,relative_path,path_key,source,byte_size)
          SELECT $1,f.path,f.path_key,f.source,octet_length(f.source) FROM jsonb_to_recordset($2::jsonb) AS f(path text,path_key text,source text)`,
        [id, JSON.stringify(files.map(file => ({ ...file, path_key: file.path.toLowerCase() })))]);
        await client.query('INSERT INTO jobs (submission_id,generation) VALUES ($1,1)', [id]);
        return id;
      });
      return json({ id }, 201);
    }
    throw missing();
  });
}
