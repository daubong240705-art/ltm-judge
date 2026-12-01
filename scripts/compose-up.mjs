import { spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const cwd = fileURLToPath(new URL('../', import.meta.url));
const git = spawnSync('git', ['rev-parse', '--short', 'HEAD'], { cwd, encoding: 'utf8' });
const version = process.env.NEXT_PUBLIC_APP_VERSION || (git.status === 0 ? git.stdout.trim() : '') || 'dev';
const compose = spawnSync('docker', ['compose', 'up', '--build', '--remove-orphans', ...process.argv.slice(2)], {
  cwd, env: { ...process.env, NEXT_PUBLIC_APP_VERSION: version }, stdio: 'inherit',
});
if (compose.error) console.error(`Không chạy được Docker Compose: ${compose.error.message}`);
process.exitCode = compose.status ?? 1;
