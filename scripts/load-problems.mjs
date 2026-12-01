import { readdir, readFile } from 'node:fs/promises';
import { createRequire } from 'node:module';
import { basename } from 'node:path';
import { statementFields } from './problem-statement.mjs';

const root = new URL('../problems/', import.meta.url);
const raw = new URL('../sources/raw/', import.meta.url);
const read = url => readFile(url, 'utf8');
async function optional(url) {
  try { return await read(url); }
  catch (error) { if (error.code !== 'ENOENT') throw error; }
}
const parse = text => JSON.parse(text.replace(/^\uFEFF/, ''));
const bankText = await optional(new URL('_bank.json', root));
const bank = bankText ? parse(bankText) : null;
const overrides = bank?.problems ?? bank ?? {};
const slugPattern = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;
const javaPath = /^(?:[A-Za-z_$][\w$]*\/)*[A-Za-z_$][\w$]*\.java$/;
const steps = list => (list ?? []).map(({ op, name, type, timeoutMs, service, method, direction, steps: children }) =>
  ({ op, name, type, timeoutMs, service, method, direction, ...(children && { steps: steps(children) }) }));

async function original(meta) {
  if (typeof meta.statement_original === 'string') return meta.statement_original;
  for (const source of meta.sources ?? []) {
    if (basename(source.file) !== source.file) continue;
    const anchor = Number(source.ref.match(/dòng (\d+)$/u)?.[1]);
    if (!anchor) continue;
    const text = await optional(new URL(encodeURIComponent(source.file.replace(/\.[^.]+$/, '.txt')), raw));
    if (!text) continue;
    const lines = text.split(/\r?\n/).slice(anchor - 1);
    if (!meta.qcodes.some(code => lines[0]?.includes(code))) continue;
    const end = lines.findIndex((line, index) => index > 0 && /^\s*(?:B[ÀA]I\s+\d+\s*[.:]|ĐỀ\s+SỐ|Acc\s+\d+\.|\[Mã câu hỏi|HẾT\s*$)/iu.test(line));
    return lines.slice(0, end < 0 ? lines.length : end).filter(line => !/^\s*(?:--- page \d+ ---|Trang \d+)\s*$/i.test(line)).join('\n').trim();
  }
}

const problems = [];
for (const folder of (await readdir(root, { withFileTypes: true })).sort((left, right) => left.name.localeCompare(right.name))) {
  if (!folder.isDirectory() || !slugPattern.test(folder.name)) continue;
  const directory = new URL(`${folder.name}/`, root);
  const manifest = await optional(new URL('metadata.json', directory));
  if (!manifest) continue;
  const meta = parse(manifest);
  const statement = statementFields(meta);
  const override = Array.isArray(overrides) ? overrides.find(entry => entry.id === meta.id && (!entry.version || String(entry.version) === String(meta.version))) : overrides[meta.id];
  const { status = 'draft', difficulty = null } = { ...meta, ...override };
  const version = Number(meta.version);
  const hasFlow = (await optional(new URL('flow.json', directory))) !== undefined;
  if (status === 'draft' && (!hasFlow || !Array.isArray(meta.qcodes) || !meta.qcodes.length)) {
    if (process.argv.includes('--check')) console.log(`${folder.name}: ${status}; statementMarkdown: ${statement.statementMarkdown ? 'có' : 'chưa có'}`);
    console.warn(`Bỏ qua đề draft chưa đủ dữ liệu: ${folder.name}${meta.draftReason ? ` — ${meta.draftReason}` : ''}`);
    continue;
  }
  if (meta.id !== folder.name || !Number.isSafeInteger(version) || version < 1 || !['draft','verified','published'].includes(status) ||
      (difficulty !== null && !['easy','medium','hard'].includes(difficulty)) || !meta.title || !meta.variant ||
      !Number.isInteger(meta.port) || meta.port < 1 || meta.port > 65535 || !Array.isArray(meta.qcodes) ||
      !meta.qcodes.length || !meta.qcodes.every(code => typeof code === 'string' && /^[A-Za-z0-9]{1,64}$/.test(code))) {
    throw Error(`Metadata không hợp lệ: ${folder.name}`);
  }
  const flow = parse(await read(new URL('flow.json', directory)));
  if (flow.problemId !== meta.id || flow.variant !== meta.variant || flow.port !== meta.port) throw Error(`Flow không khớp: ${meta.id}`);
  const modelPath = meta.model?.class?.replaceAll('.', '/') + '.java';
  const modelSource = meta.model && !meta.variant.startsWith('ws-') && javaPath.test(modelPath)
    ? await read(new URL(`model/${modelPath}`, directory)) : undefined;
  const starterSource = await optional(new URL('starter/Main.java', directory));
  const starterFiles = starterSource === undefined ? [] : [{ path: 'Main.java', source: starterSource }];
  if (meta.variant.startsWith('rmi-')) {
    const interfacePath = `RMI/${meta.service?.replace(/^RMI/, '')}.java`;
    if (!/^RMI\/[A-Za-z]+Service\.java$/.test(interfacePath)) throw Error(`Interface không hợp lệ: ${meta.id}`);
    starterFiles.push({ path: interfacePath, source: await read(new URL(`model/${interfacePath}`, directory)) });
  }
  const content = {
    ...statement,
    original: meta.statement_original ?? meta.originalStatement ?? await original(meta),
    sources: (meta.sources ?? []).map(({ file, ref }) => ({ file, ref })), qcodes: meta.qcodes,
    examples: (meta.examples ?? []).map(({ input, output }) => ({ input, output })),
    issues: [...new Set([...(meta.assumptions ?? []), ...(meta.issues ?? [])])],
    hints: meta.hints ?? [],
    steps: steps(flow.steps), ips: meta.ips, service: meta.service,
    model: modelSource === undefined ? undefined : { path: modelPath, source: modelSource },
    starter: starterFiles.length === 0 ? undefined : { files: starterFiles, mainClass: '' },
  };
  problems.push({ meta, version, status, difficulty, content });
}

if (!problems.length) throw Error('Không tìm thấy đề để nạp.');
if (process.argv.includes('--check')) {
  for (const { meta, status, content } of problems) console.log(`${meta.id}: ${status}; đề gốc: ${content.original ? 'có' : 'không'}; statementMarkdown: ${content.statementMarkdown ? 'có' : 'chưa có'}`);
} else {
  if (!process.env.DATABASE_URL) throw Error('Cần đặt DATABASE_URL.');
  const { Client } = createRequire(new URL('../web/package.json', import.meta.url))('pg');
  const client = new Client({ connectionString: process.env.DATABASE_URL });
  await client.connect();
  try {
    await client.query('BEGIN');
    for (const { meta, version, status, difficulty, content } of problems) {
      const { rows: [{ id }] } = await client.query(`INSERT INTO problems (slug) VALUES ($1)
        ON CONFLICT (slug) DO UPDATE SET slug=excluded.slug RETURNING id`, [meta.id]);
      await client.query(`INSERT INTO problem_versions (problem_id,version,status,title,variant,port,difficulty,content)
        VALUES ($1,$2,$3,$4,$5,$6,$7,$8) ON CONFLICT (problem_id,version) DO UPDATE SET
        status=excluded.status,title=excluded.title,variant=excluded.variant,port=excluded.port,difficulty=excluded.difficulty,content=excluded.content`,
      [id, version, status, meta.title, meta.variant, meta.port, difficulty, JSON.stringify(content)]);
    }
    await client.query('COMMIT');
    console.log(`Đã nạp ${problems.length} đề.`);
  } catch (error) {
    await client.query('ROLLBACK');
    throw error;
  } finally { await client.end(); }
}
