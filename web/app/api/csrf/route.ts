import { NextRequest } from 'next/server';
import { csrfCookie, csrfToken, newToken, sessionName, tokenPattern } from '@/lib/security';
import { json, respond, secureCookie } from '@/lib/http';

export function GET(req: NextRequest) {
  return respond(async () => {
    const session = req.cookies.get(sessionName)?.value;
    const prior = req.cookies.get(csrfCookie)?.value;
    const nonce = prior && tokenPattern.test(prior) ? prior : newToken();
    const res = json({ token: csrfToken(`${session ?? ''}:${nonce}`) });
    if (nonce !== prior) res.cookies.set(csrfCookie, nonce, { httpOnly: true, sameSite: 'lax', secure: secureCookie(req), path: '/' });
    return res;
  });
}
