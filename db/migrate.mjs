import { readFile, readdir } from 'node:fs/promises';
import { createRequire } from 'node:module';
import { createHash } from 'node:crypto';

const { Client } = createRequire(new URL('../web/package.json', import.meta.url))('pg');
const directory = new URL('./migrations/', import.meta.url);
if (!process.env.DATABASE_URL) throw Error('Cần đặt DATABASE_URL.');
const client = new Client({ connectionString: process.env.DATABASE_URL });
await client.connect();
try {
  await client.query('SELECT pg_advisory_lock(1433001)');
  await client.query(`CREATE TABLE IF NOT EXISTS schema_migrations (
    name text PRIMARY KEY, checksum text NOT NULL, applied_at timestamptz NOT NULL DEFAULT now()
  )`);
  const names = (await readdir(directory)).filter(name => /^\d{3}_.+\.sql$/.test(name)).sort();
  for (const name of names) {
    const sql = (await readFile(new URL(name, directory), 'utf8')).replace(/\r\n/g, '\n');
    const checksum = createHash('sha256').update(sql).digest('hex');
    const applied = (await client.query('SELECT checksum FROM schema_migrations WHERE name=$1', [name])).rows[0];
    if (applied) {
      if (applied.checksum !== checksum) throw Error(`Migration đã áp dụng bị thay đổi: ${name}`);
      continue;
    }
    await client.query('BEGIN');
    try {
      await client.query(sql);
      await client.query('INSERT INTO schema_migrations (name, checksum) VALUES ($1,$2)', [name, checksum]);
      await client.query('COMMIT');
      console.log(`Đã áp dụng ${name}`);
    } catch (error) {
      await client.query('ROLLBACK');
      throw error;
    }
  }
} finally {
  await client.end();
}
