const verdicts = ['AC', 'WA', 'CE', 'RE', 'TLE', 'MLE', 'Connection Error', 'Protocol Error', 'Format Error', 'Judge Error'] as const;
type Verdict = typeof verdicts[number];
type JsonObject = Record<string, unknown>;
type Expected = { slug: string; version: number; mode: 'run' | 'submit' };

function check(condition: unknown): asserts condition {
  if (!condition) throw Error('BAD_RESULT');
}

function object(value: unknown): JsonObject {
  check(value && typeof value === 'object' && !Array.isArray(value));
  return value as JsonObject;
}

function count(value: unknown, max: number) {
  check(typeof value === 'number' && Number.isInteger(value) && value >= 0 && value <= max);
  return value;
}

function verdict(value: unknown): Verdict {
  check(verdicts.includes(value as Verdict));
  return value as Verdict;
}

function text(value: unknown, limit: number) {
  return typeof value === 'string' ? value.slice(0, limit).replaceAll('\0', '\ufffd') : '';
}

function logs(value: JsonObject) {
  return {
    stdout: text(value.stdout, 32768), stderr: text(value.stderr, 32768),
    stdoutTruncated: value.stdoutTruncated === true, stderrTruncated: value.stderrTruncated === true,
  };
}

export function readResult(raw: string, job: Expected) {
  const envelope = object(JSON.parse(raw));
  check(envelope.schemaVersion === 1 && envelope.problemId === job.slug && envelope.problemVersion === String(job.version) && envelope.mode === job.mode);
  const overall = verdict(envelope.verdict);
  if (overall === 'Judge Error') throw Error('RUNNER_RESULT');
  const total = count(envelope.total, 10);
  check(total === (job.mode === 'run' ? 4 : 10));
  const passed = count(envelope.passed, total);
  const compile = object(envelope.compile);
  check(compile.verdict === (overall === 'CE' ? 'CE' : 'AC'));
  check(Array.isArray(envelope.tests) && envelope.tests.length === (overall === 'CE' ? 0 : overall === 'AC' ? total : passed + 1));
  check(overall !== 'CE' || passed === 0);
  check(overall !== 'AC' || passed === total);
  const tests = envelope.tests.map((value: unknown, index: number) => {
    const test = object(value);
    const hidden = index >= 4;
    check(test.ordinal === index + 1 && test.visibility === (hidden ? 'hidden' : 'public'));
    check(test.verdict === (index < passed ? 'AC' : overall) && index < total);
    const elapsed = count(test.elapsedMs, 600_000);
    return {
      ordinal: index + 1, visibility: hidden ? 'hidden' : 'public', verdict: verdict(test.verdict),
      elapsed: hidden ? Math.round(elapsed / 100) * 100 : elapsed,
      diagnostic: hidden ? (test.verdict === 'AC' ? 'OK' : 'TEST_FAILED') : text(test.diagnosticCode, 64),
      debug: hidden ? null : {
        ...logs(test), eventsTruncated: test.eventsTruncated === true,
        events: Array.isArray(test.events) ? test.events.slice(0, 128).map((item: unknown) => {
          const event = object(item);
          return Object.fromEntries(['seq', 'elapsedMs', 'step', 'direction', 'type', 'status', 'diagnosticCode',
            'hexPreview', 'valuePreview', 'expectedPreview', 'byteLength', 'iteration', 'truncated'].filter(key => Object.hasOwn(event, key))
            .map(key => [key, typeof event[key] === 'number' || typeof event[key] === 'boolean' ? event[key] : text(event[key], 1024)]));
        }) : [],
      },
    };
  });
  const elapsed = count(envelope.elapsedMs, 600_000);
  return { verdict: overall, total, passed, elapsed: job.mode === 'submit' ? Math.round(elapsed / 100) * 100 : elapsed,
    compile: { verdict: compile.verdict, elapsedMs: count(compile.elapsedMs, 600_000), ...logs(compile) }, tests };
}

export type Result = ReturnType<typeof readResult>;
export const dbVerdict = (value: Verdict) => value.toLowerCase().replaceAll(' ', '_');
