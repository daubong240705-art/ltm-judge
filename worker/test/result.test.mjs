import assert from 'node:assert/strict';
import test from 'node:test';
import { readResult } from '../src/result.ts';
import { DEFAULT_IPS, sandboxFlags } from '../src/sandbox.ts';

const job = { slug: 'tcp-2206-tong-cac-so-nguyen-to', version: 1, mode: 'submit' };
function envelope() {
  return { schemaVersion: 1, problemId: job.slug, problemVersion: '1', mode: job.mode, verdict: 'WA',
    total: 10, passed: 4, elapsedMs: 301, compile: { verdict: 'AC', elapsedMs: 150 },
    tests: Array.from({ length: 5 }, (_, index) => ({ ordinal: index + 1, visibility: index < 4 ? 'public' : 'hidden',
      verdict: index < 4 ? 'AC' : 'WA', elapsedMs: 126, diagnosticCode: 'VALUE', stdout: 'marker',
      events: [{ hexPreview: '61', extra: 'marker' }], unknown: 'marker' })),
  };
}

test('Lọc ca ẩn và giữ trường debug công khai theo allowlist', () => {
  const result = readResult(JSON.stringify(envelope()), job);
  assert.deepEqual(result.tests[4], { ordinal: 5, visibility: 'hidden', verdict: 'WA', elapsed: 100, diagnostic: 'TEST_FAILED', debug: null });
  assert.deepEqual(result.tests[0].debug.events, [{ hexPreview: '61' }]);
});

test('Từ chối sai phiên bản, ordinal, verdict hoặc số ca', () => {
  for (const mutate of [value => { value.problemVersion = '99'; }, value => { value.tests[4].ordinal = 6; },
    value => { value.tests[4].verdict = 'AC'; }, value => { value.total = 8; }]) {
    const value = envelope();
    mutate(value);
    assert.throws(() => readResult(JSON.stringify(value), job), /BAD_RESULT/);
  }
});

test('Giữ mạng none, mount chỉ đọc, giới hạn PID và không đưa giá trị seed vào argv', () => {
  const mount = 'type=volume,src=work,dst=/work/submission,readonly';
  const args = sandboxFlags(mount, DEFAULT_IPS, 512, 1, 256);
  for (const entry of ['none', '--read-only', '256', '512m', mount, 'HIDDEN_TEST_SEED']) assert.ok(args.includes(entry));
  assert.throws(() => sandboxFlags(mount, '1.2.3.4,1.2.3.4', 512, 1, 256), /EXAM_IPS/);
});
