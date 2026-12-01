import { randomUUID } from 'node:crypto';
import { cp, mkdir, mkdtemp, readdir, readFile, rm, writeFile } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { DEFAULT_IPS, runSandbox, sandboxFlags } from '../worker/src/sandbox.ts';

const image = process.argv[2];
const probeSeed = 'sandbox-smoke-public-marker';
const identity = 'B00DCCN001;SelfTest';
const host = '203.162.10.109';
const prime = 'tcp-2206-tong-cac-so-nguyen-to';
const problems = [prime, 'tcp-2207-phep-toan-co-ban', 'tcp-2208-hieu-cua-hai-tap-ky-tu',
  'tcp-2209-san-pham-tinh-giam-gia-theo-gia', 'udp-2207-tong-cac-chu-so', 'udp-2209-san-pham',
  'rmi-rmibyteservice-chuyen-doi-he-bat-phan', 'ws-objectservice-bai-toan-quan-ly-san-pham'];
const root = resolve('judge/build');
await mkdir(root, { recursive: true });
const work = await mkdtemp(join(root, 'sandbox-smoke-'));
const reference = await readFile(join('problems', prime, 'solutions/reference/Main.java'), 'utf8');
const filesystem = `
        var status = java.nio.file.Files.readString(java.nio.file.Path.of("/proc/self/status"));
        if (!status.lines().anyMatch(line -> line.matches("Uid:\\\\s+10002\\\\s+10002\\\\s+10002\\\\s+10002"))) {
            throw new AssertionError("UID bài nộp không đúng");
        }
        if (!status.lines().anyMatch(line -> line.matches("CapBnd:\\\\s+0+"))) throw new AssertionError("Còn capability");
        for (String target : new String[]{"/sandbox-smoke", "/opt/sandbox-smoke", "/work/out/forged", "/work/submission/forged"}) {
            try { java.nio.file.Files.writeString(java.nio.file.Path.of(target), "probe"); }
            catch (java.io.IOException expected) { continue; }
            throw new AssertionError("Ghi ngoài vùng cấp phép: " + target);
        }
        var temporary = java.nio.file.Files.createTempFile("smoke-", ".txt");
        java.nio.file.Files.delete(temporary);
`;
const seed = `
        if (System.getenv("HIDDEN_TEST_SEED") != null) throw new AssertionError("Seed có trong môi trường");
        for (var process : ProcessHandle.allProcesses().toList()) {
            if (process.pid() == ProcessHandle.current().pid()) continue;
            try {
                var env = java.nio.file.Files.readString(java.nio.file.Path.of("/proc/" + process.pid() + "/environ"));
                if (env.contains("HIDDEN_TEST_SEED") || env.contains("${probeSeed}")) throw new AssertionError("Seed có trong proc");
            } catch (java.nio.file.AccessDeniedException | java.nio.file.NoSuchFileException expected) { }
        }
`;
const cases = problems.map(problem => ({ name: problem, problem, expected: ['AC'], mode: 'submit' }));
cases.push(
  { name: 'Vòng lặp vô hạn', expected: ['TLE'], body: 'while (true) {}' },
  { name: 'Vượt giới hạn PID', expected: ['RE', 'TLE'], marker: 'PID_LIMIT_CONFIRMED', body: `
    try {
        for (int index = 0; index < 300; index++) {
            Thread.ofPlatform().daemon().start(() -> java.util.concurrent.locks.LockSupport.park());
        }
    } catch (OutOfMemoryError expected) {
        if (expected.getMessage().contains("native thread")) System.out.println("PID_LIMIT_CONFIRMED");
        throw expected;
    }` },
  { name: 'Không có egress', expected: ['AC'], probe: `
        try (var internet = new Socket()) {
            internet.connect(new java.net.InetSocketAddress("1.1.1.1", 80), 600);
            throw new AssertionError("Có egress");
        } catch (java.io.IOException expected) { }
` },
  { name: 'Vùng ghi giới hạn', expected: ['AC'], probe: filesystem },
  { name: 'IP đích đúng như đề', expected: ['AC'], probe: '', literal: true },
  { name: 'Không lộ seed', expected: ['AC'], probe: seed, mode: 'submit' },
);

let successes = 0;
console.log('Kiểm tra | Mong đợi | Thực tế | Kết quả');
try {
  for (const [index, item] of cases.entries()) {
    const problem = item.problem ?? prime;
    const directory = join(work, String(index));
    await mkdir(directory);
    if (item.problem) {
      await cp(join('problems', problem, 'solutions/reference'), directory, { recursive: true });
      if (problem.startsWith('ws-')) {
        const source = join(directory, 'Main.java');
        await writeFile(source, (await readFile(source, 'utf8')).replace('new ObjectService_Service(wsdl)', 'new ObjectService_Service()'));
      }
      const model = join('problems', problem, 'model');
      try { await cp(model, directory, { recursive: true }); }
      catch (error) { if (error.code !== 'ENOENT') throw error; }
    } else {
      let source = item.body === undefined ? reference.replace('throws Exception {', `throws Exception {\n${item.probe}`)
        : `public class Main { public static void main(String[] args) { ${item.body} } }`;
      if (item.literal) source = source.replace('System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1")', `"${host}"`);
      await writeFile(join(directory, 'Main.java'), source);
    }
    const sources = (await readdir(directory, { recursive: true })).filter(file => file.endsWith('.java')).map(file => file.replaceAll('\\', '/'));
    await writeFile(join(directory, 'manifest.json'), JSON.stringify({ sources }));
    await writeFile(join(directory, 'context.json'), JSON.stringify({ studentCode: 'B00DCCN001', qCode: 'SelfTest' }));
    await writeFile(join(directory, 'fixture-seed.json'), JSON.stringify({ publicSeed: 1433, nonce: 'sandbox-smoke' }));
    let actual;
    let passed = false;
    try {
      const mount = `type=bind,src=${directory},dst=/work/submission,readonly`;
      const flags = [...sandboxFlags(mount, DEFAULT_IPS, 512, 1, 256), '--env', `SELFTEST_ID=${identity}`, '--env',
        `SELFTEST_HOST=${problem.startsWith('rmi-') || problem.startsWith('ws-') || index % 2 === 0 ? host : '36.50.135.242'}`];
      const mode = item.mode ?? 'run';
      const raw = await runSandbox(`ltm-judge-smoke-${randomUUID()}`, flags, image,
        ['--problem-id', problem, '--problem-version', '1', '--mode', mode], mode === 'submit' ? probeSeed : undefined, 90_000);
      const result = JSON.parse(raw);
      actual = result.verdict;
      passed = item.expected.includes(actual) && (!item.marker || result.tests[0]?.stdout.includes(item.marker));
      if (actual === 'AC') passed &&= result.passed === (mode === 'submit' ? 10 : 4);
    } catch (error) { actual = error.diagnostic ?? 'BAD_RESULT'; }
    successes += Number(passed);
    console.log(`${item.name} | ${item.expected.join('/')} | ${actual} | ${passed ? 'PASS' : 'FAIL'}`);
  }
} finally {
  if (!work.startsWith(join(root, 'sandbox-smoke-'))) throw Error('Thư mục kiểm thử không hợp lệ.');
  await rm(work, { recursive: true, force: true });
}
console.log(`${successes}/${cases.length} PASS`);
process.exitCode = successes === cases.length ? 0 : 1;
