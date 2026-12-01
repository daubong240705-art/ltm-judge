import { readFile, readdir } from 'node:fs/promises';
import { createRequire } from 'node:module';

const directory = new URL('../docs/forum-seed/', import.meta.url);
const files = (await readdir(directory)).filter(name => /^0[1-5]_.+\.md$/.test(name)).sort();
if (files.length !== 5 || new Set(files.map(name => name.slice(0, 2))).size !== 5) throw Error('Cần đúng 5 hướng dẫn từ 01 đến 05.');
const guides = await Promise.all(files.map(async name => {
  const markdown = (await readFile(new URL(name, directory), 'utf8')).replace(/\r\n/g, '\n');
  const newline = markdown.indexOf('\n');
  const heading = markdown.slice(0, newline);
  const title = heading.slice(2).trim();
  const body = markdown.slice(newline + 1).trim();
  if (!heading.startsWith('# ') || [...title].length < 5 || [...title].length > 150 || !body || [...body].length > 20000) throw Error(`Hướng dẫn không hợp lệ: ${name}`);
  return { key: `exam-guide-${name.slice(0, 2)}`, title, body };
}));

if (process.argv.includes('--check')) {
  console.log(`Hợp lệ: ${guides.length} hướng dẫn diễn đàn.`);
} else {
  if (!process.env.DATABASE_URL) throw Error('Cần đặt DATABASE_URL.');
  const { Client } = createRequire(new URL('../web/package.json', import.meta.url))('pg');
  const client = new Client({ connectionString: process.env.DATABASE_URL });
  await client.connect();
  try {
    await client.query('BEGIN');
    const { rows: [author] } = await client.query("SELECT id FROM users WHERE role='admin' AND username IS NOT NULL ORDER BY created_at,id LIMIT 1");
    if (!author) console.log('Chưa có quản trị viên. Hãy chạy lại seed sau khi tạo tài khoản quản trị viên đầu tiên.');
    else {
      let inserted = 0;
      for (const guide of guides) {
        const { rowCount } = await client.query(`INSERT INTO forum_threads (category,title,body,user_id,pinned,seed_key,created_at,last_activity_at)
          VALUES ('exam-prep',$1,$2,$3,true,$4,now(),now() + $5::int * interval '1 millisecond')
          ON CONFLICT (seed_key) DO NOTHING`, [guide.title, guide.body, author.id, guide.key, 5 - Number(guide.key.slice(-2))]);
        inserted += rowCount;
      }
      console.log(`Đã thêm ${inserted}/${guides.length} chủ đề hướng dẫn.`);
    }
    await client.query('COMMIT');
  } catch (error) {
    await client.query('ROLLBACK');
    throw error;
  } finally { await client.end(); }
}
