import { describe, expect, it } from 'vitest';
import { examAccess } from '../lib/exam-access';

const host = 'web:3000';
const token = 'test-only-internal-token';
const headers = () => new Headers({ host, 'x-exam-server-token': token });

describe('API nội bộ của máy chủ thi', () => {
  it('chấp nhận yêu cầu trực tiếp của Exam Server và header mặc định của Next.js', () => {
    const direct = headers();
    expect(examAccess(direct, token, host)).toBe(true);
    direct.set('x-forwarded-for', '::ffff:172.20.0.4');
    direct.set('x-forwarded-host', host);
    direct.set('x-forwarded-proto', 'http');
    expect(examAccess(direct, token, host)).toBe(true);
  });

  it('từ chối token sai, host công khai, cookie và header proxy', () => {
    expect(examAccess(headers(), '', host)).toBe(false);
    expect(examAccess(headers(), 'wrong-token', host)).toBe(false);
    for (const [name, value] of [['host', 'public.test'], ['cookie', 'session=x'], ['cf-ray', 'ray'],
      ['forwarded', 'for=203.0.113.1'], ['x-original-host', host], ['x-forwarded-proto', 'https'],
      ['x-forwarded-for', '203.0.113.1'], ['x-forwarded-for', '172.20.0.4, 172.20.0.5']]) {
      const proxied = headers();
      proxied.set(name, value);
      expect(examAccess(proxied, token, host)).toBe(false);
    }
  });
});
