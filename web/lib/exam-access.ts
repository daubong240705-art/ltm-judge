import { timingSafeEqual } from 'node:crypto';

export function examAccess(headers: Headers, token: string, host: string) {
  if (!token || headers.get('host') !== host || headers.has('cookie')) return false;
  for (const name of headers.keys()) {
    if (name.startsWith('cf-') || ['forwarded', 'via', 'x-real-ip', 'x-original-host'].includes(name)) return false;
  }
  const forwardedHost = headers.get('x-forwarded-host');
  const forwardedProto = headers.get('x-forwarded-proto');
  const forwardedIp = headers.get('x-forwarded-for');
  if ((forwardedHost && forwardedHost !== host) || (forwardedProto && forwardedProto !== 'http') ||
      (forwardedIp && !/^(?:::ffff:)?(?:127\.|10\.|172\.(?:1[6-9]|2\d|3[01])\.|192\.168\.)[\d.]+$/.test(forwardedIp) && forwardedIp !== '::1')) return false;
  const expected = Buffer.from(token);
  const actual = Buffer.from(headers.get('x-exam-server-token') ?? '');
  return actual.length === expected.length && timingSafeEqual(actual, expected);
}
