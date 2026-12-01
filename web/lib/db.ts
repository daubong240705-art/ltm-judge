import { Pool, type PoolClient } from 'pg';

const shared = globalThis as typeof globalThis & { judgePool?: Pool };
export const db = shared.judgePool ??= new Pool({ connectionString: process.env.DATABASE_URL, max: 10 });
db.on('error', () => console.error('Mất kết nối PostgreSQL nhàn rỗi.'));

export async function transaction<Result>(work: (client: PoolClient) => Promise<Result>) {
  const client = await db.connect();
  try {
    await client.query('BEGIN');
    const result = await work(client);
    await client.query('COMMIT');
    return result;
  } catch (error) {
    await client.query('ROLLBACK');
    throw error;
  } finally {
    client.release();
  }
}
