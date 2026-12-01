import { execFile } from 'node:child_process';
import { isIPv4 } from 'node:net';

export const RESULT_LIMIT = 2 * 1024 * 1024;
export const DEFAULT_IPS = '203.162.10.109,36.50.135.242,172.188.19.218';

export function integerEnv(name: string, fallback: number, min: number, max: number) {
  const raw = process.env[name] ?? String(fallback);
  const value = Number(raw);
  if (!/^\d+$/.test(raw) || !Number.isSafeInteger(value) || value < min || value > max) throw Error(name);
  return value;
}

export function sandboxFlags(mount: string, examIps: string, memory: number, cpus: number, pids: number) {
  const addresses = examIps.split(',');
  if (!addresses.every(isIPv4) || new Set(addresses).size !== addresses.length) throw Error('EXAM_IPS');
  return [
    '--network', 'none', '--ipc', 'none', '--cap-drop', 'ALL', '--cap-add', 'NET_ADMIN',
    '--cap-add', 'SETUID', '--cap-add', 'SETGID', '--cap-add', 'SETPCAP', '--cap-add', 'KILL',
    '--security-opt', 'no-new-privileges', '--memory', `${memory}m`, '--memory-swap', `${memory}m`,
    '--cpus', String(cpus), '--pids-limit', String(pids), '--read-only', '--log-driver', 'none',
    '--tmpfs', '/tmp:rw,nosuid,nodev,noexec,size=64m,mode=1777',
    '--tmpfs', '/work/out:rw,nosuid,nodev,noexec,size=8m,uid=10001,gid=10001,mode=0700',
    '--mount', mount, '--env', `EXAM_IPS=${examIps}`, '--env', 'HIDDEN_TEST_SEED',
  ];
}

export class SandboxError extends Error {
  readonly diagnostic: string;
  constructor(diagnostic: string) { super(diagnostic); this.diagnostic = diagnostic; }
}

function docker(args: string[], timeout: number, seed?: string): Promise<string> {
  const env = { ...process.env };
  delete env.HIDDEN_TEST_SEED;
  if (seed !== undefined) env.HIDDEN_TEST_SEED = seed;
  return new Promise((resolve, reject) => {
    execFile('docker', args, { env, timeout, maxBuffer: RESULT_LIMIT, windowsHide: true }, (error, stdout) => {
      if (error) reject(new SandboxError(error.killed ? 'CONTAINER_DEADLINE' : 'DOCKER_CLI'));
      else resolve(stdout);
    });
  });
}

export async function removeSandbox(name: string) {
  const names = await docker(['ps', '-a', '--filter', `name=^/?${name}$`, '--format', '{{.Names}}'], 5000);
  if (names.trim() === name) await docker(['rm', '-f', name], 5000);
}

export async function removePreviousSandboxes(jobId: string) {
  const prefix = `ltm-judge-${jobId}-`;
  const names = await docker(['ps', '-a', '--filter', `label=ltm-judge.sandbox=true`, '--filter', `name=^/?${prefix}`,
    '--format', '{{.Names}}'], 5000);
  for (const name of names.trim().split('\n').map(value => value.trim())) {
    if (name.startsWith(prefix) && /^[a-f0-9-]{36}$/.test(name.slice(prefix.length))) await removeSandbox(name);
  }
}

export async function runSandbox(name: string, flags: string[], image: string, args: string[], seed: string | undefined, timeout: number) {
  try {
    await docker(['create', '--name', name, '--label', 'ltm-judge.sandbox=true', ...flags, image, ...args], 10000, seed);
    let result: string;
    try {
      result = await docker(['start', '--attach', name], timeout);
    } catch (error) {
      if (error instanceof SandboxError && error.diagnostic === 'CONTAINER_DEADLINE') {
        await docker(['kill', name], 5000).catch(() => undefined);
        throw error;
      }
      const oom = await docker(['inspect', '--format', '{{.State.OOMKilled}}', name], 5000);
      throw new SandboxError(oom.trim() === 'true' ? 'SHARED_OOM' : 'RUNNER_EXIT');
    }
    const state = await docker(['inspect', '--format', '{{.State.ExitCode}} {{.State.OOMKilled}}', name], 5000);
    if (state.trim() !== '0 false') throw new SandboxError(state.trim().endsWith(' true') ? 'SHARED_OOM' : 'RUNNER_EXIT');
    return result;
  } finally {
    try { await removeSandbox(name); }
    catch { throw new SandboxError('SANDBOX_CLEANUP'); }
  }
}
