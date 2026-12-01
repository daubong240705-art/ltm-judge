import { createHmac } from 'node:crypto';
import { mkdir, rm, writeFile } from 'node:fs/promises';
import { resolve } from 'node:path';
import { setTimeout as sleep } from 'node:timers/promises';
import pg from 'pg';
import { attemptsExhausted, claim, finish, ownsLease } from './queue.js';
import type { Job } from './queue.js';
import { readResult } from './result.js';
import type { Result } from './result.js';
import { DEFAULT_IPS, integerEnv, removePreviousSandboxes, runSandbox, sandboxFlags, SandboxError } from './sandbox.js';

const concurrency = integerEnv('WORKER_CONCURRENCY', 2, 1, 32);
const deadline = integerEnv('SANDBOX_TIMEOUT_MS', 90_000, 1000, 300_000);
const memory = integerEnv('SANDBOX_MEMORY_MB', 512, 128, 4096);
const cpus = integerEnv('SANDBOX_CPUS', 1, 1, 8);
const pids = integerEnv('SANDBOX_PIDS', 256, 64, 2048);
const examIps = process.env.EXAM_IPS ?? DEFAULT_IPS;
const image = process.env.SANDBOX_IMAGE ?? 'ltm-judge-sandbox:local';
const volume = process.env.WORKER_SPOOL_VOLUME ?? 'ltm-judge-worker-spool';
const spool = resolve(process.env.WORKER_SPOOL_DIR ?? '/spool');
const rootSeed = process.env.HIDDEN_TEST_SEED;
const database = process.env.DATABASE_URL;
if (!database || !rootSeed?.trim() || !/^[a-zA-Z0-9][a-zA-Z0-9_.-]+$/.test(volume)) {
  throw Error('Thiếu hoặc sai cấu hình PostgreSQL, seed hoặc volume hàng đợi.');
}
const pool = new pg.Pool({ connectionString: database, max: concurrency, connectionTimeoutMillis: 5000, statement_timeout: 5000 });
pool.on('error', () => console.error('Kết nối PostgreSQL nhàn rỗi bị gián đoạn.'));

function sandboxName(id: string, token: string) { return `ltm-judge-${id}-${token}`; }

async function stage(job: Job, directory: string) {
  const { rows } = await pool.query<{ relative_path: string; source: string }>(`SELECT relative_path, source FROM submission_files
    WHERE submission_id=$1 ORDER BY path_key LIMIT 129`, [job.submission_id]);
  const sources: string[] = [];
  const seen = new Set<string>();
  let size = 0;
  if (!rows.length || rows.length > 128) throw new SandboxError('SNAPSHOT');
  await mkdir(directory, { recursive: false, mode: 0o755 });
  for (const { relative_path: path, source } of rows) {
    size += Buffer.byteLength(source);
    if (size > 1048576 || path.length > 240 || !path.endsWith('.java') || seen.has(path.toLowerCase()) ||
        !path.split('/').every(part => /^[\p{L}\p{N}_$-][\p{L}\p{N}_$. -]*$/u.test(part) && !/[. ]$/.test(part))) {
      throw new SandboxError('SNAPSHOT');
    }
    seen.add(path.toLowerCase());
    const segments = path.split('/');
    await mkdir(resolve(directory, ...segments.slice(0, -1)), { recursive: true, mode: 0o755 });
    await writeFile(resolve(directory, ...segments), source, { flag: 'wx', mode: 0o644 });
    sources.push(path);
  }
  for (const [file, value] of Object.entries({
    'manifest.json': { sources, ...(job.main_class === null ? {} : { mainClass: job.main_class }) },
    'context.json': { studentCode: job.student_code_snapshot, qCode: job.q_code_snapshot },
    'fixture-seed.json': { publicSeed: 1433, nonce: job.id },
  })) await writeFile(resolve(directory, file), JSON.stringify(value), { flag: 'wx', mode: 0o644 });
}

async function execute(job: Job) {
  const name = sandboxName(job.id, job.token);
  const directory = resolve(spool, name);
  let result: Result | null = null;
  let diagnostic: string | null = null;
  try {
    if (!await ownsLease(pool, job)) return;
    try { await removePreviousSandboxes(job.id); }
    catch { throw new SandboxError('SANDBOX_CLEANUP'); }
    if (job.previous_token) {
      const previous = sandboxName(job.id, job.previous_token);
      await rm(resolve(spool, previous), { recursive: true, force: true });
    }
    if (attemptsExhausted(job)) throw new SandboxError('LEASE_EXHAUSTED');
    await stage(job, directory);
    const mount = `type=volume,src=${volume},dst=/work/submission,volume-subpath=${name},readonly,volume-nocopy`;
    const seed = job.mode === 'submit' ? createHmac('sha256', rootSeed!).update(job.id).digest('hex') : undefined;
    if (!await ownsLease(pool, job)) return;
    const raw = await runSandbox(name, sandboxFlags(mount, examIps, memory, cpus, pids), image,
      ['--problem-id', job.slug, '--problem-version', String(job.version), '--mode', job.mode], seed, deadline);
    try { result = readResult(raw, job); }
    catch (error) { throw new SandboxError(error instanceof Error && error.message === 'RUNNER_RESULT' ? 'RUNNER_RESULT' : 'BAD_RESULT'); }
  } catch (error) {
    diagnostic = error instanceof SandboxError ? error.diagnostic : 'WORKER_IO';
  } finally {
    try { await rm(directory, { recursive: true, force: true, maxRetries: 2 }); }
    catch { result = null; diagnostic = 'SPOOL_CLEANUP'; }
  }
  if (diagnostic === 'SANDBOX_CLEANUP') {
    console.warn('Chưa xác nhận dọn sandbox; cần kiểm tra Docker:', job.id);
  }
  if (!await finish(pool, job, result, diagnostic)) console.warn('Bỏ kết quả hết lease hoặc sai thế hệ:', job.id);
  if (diagnostic) console.warn('Lỗi hạ tầng chấm:', job.id, diagnostic);
}

let stopping = false;
for (const signal of ['SIGINT', 'SIGTERM'] as const) process.on(signal, () => { stopping = true; });
await mkdir(spool, { recursive: true });
await Promise.all(Array.from({ length: concurrency }, async () => {
  while (!stopping) {
    try {
      const job = await claim(pool, deadline + 120_000);
      if (job) await execute(job);
      else await sleep(750);
    } catch {
      console.error('Không thể đọc hoặc ghi tác vụ chấm; sẽ thử lại.');
      await sleep(2000);
    }
  }
}));
await pool.end();
