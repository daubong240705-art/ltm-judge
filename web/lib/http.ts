import { NextRequest, NextResponse } from 'next/server';
import { isIP } from 'node:net';
import { db } from './db';
import { consumeLimit, sign } from './security';

export class HttpError extends Error {
  constructor(public status: number, message: string) { super(message); }
}

export const json = (value: unknown, status = 200) => NextResponse.json(value, { status, headers: { 'Cache-Control': 'no-store' } });
export const missing = () => new HttpError(404, 'Không tìm thấy.');
export const denied = () => new HttpError(401, 'Bạn cần đăng nhập lại.');

export async function respond(work: () => Promise<NextResponse>) {
  try { return await work(); }
  catch (error) {
    if (error instanceof HttpError) return json({ error: error.message }, error.status);
    const code = (error as { code?: string })?.code;
    console.error('Lỗi API', typeof code === 'string' && /^[A-Z0-9_]+$/.test(code) ? code : 'INTERNAL');
    return json({ error: 'Máy chủ gặp lỗi. Vui lòng thử lại.' }, 500);
  }
}

export const origin = (req: NextRequest) => process.env.APP_ORIGIN || req.nextUrl.origin;
export const secureCookie = (req: NextRequest) => new URL(origin(req)).protocol === 'https:';
export const sourceIp = (req: NextRequest) => {
  const candidate = process.env.TRUST_CLOUDFLARE === 'true' && req.headers.get('cf-connecting-ip');
  return candidate && isIP(candidate) ? candidate : undefined;
};

export async function quota(scope: string, identity: string, count: number, seconds: number) {
  if (!(await consumeLimit(db, scope, sign(`limit:${identity}`), count, seconds))) {
    throw new HttpError(429, 'Bạn thao tác quá nhanh. Vui lòng thử lại sau.');
  }
}

export async function body(req: NextRequest, maxBytes = 4096): Promise<unknown> {
  if (!req.headers.get('content-type')?.match(/^application\/json(?:\s*;|$)/i) || !req.body) {
    throw new HttpError(415, 'Yêu cầu phải có dữ liệu JSON.');
  }
  const reader = req.body.getReader();
  const decoder = new TextDecoder('utf-8', { fatal: true });
  let length = 0;
  let text = '';
  try {
    for (;;) {
      const { done, value } = await reader.read();
      if (done) break;
      length += value.byteLength;
      if (length > maxBytes) throw new HttpError(413, 'Dữ liệu vượt giới hạn.');
      text += decoder.decode(value, { stream: true });
    }
    return JSON.parse(text + decoder.decode());
  } catch (error) {
    await reader.cancel().catch(() => {});
    if (error instanceof HttpError) throw error;
    throw new HttpError(400, 'Dữ liệu JSON không hợp lệ.');
  } finally { reader.releaseLock(); }
}
