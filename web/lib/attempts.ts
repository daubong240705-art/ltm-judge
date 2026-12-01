import { db } from './db';

type Entry = { id: string; verdict: string; started_at: Date; input_text: string; expected_text: string; submitted_text: string };
export type AttemptEntry = Omit<Entry, 'started_at'> & { started_at: string };
export type AttemptHistory = { entries: AttemptEntry[]; next: string | null };
const pageSize = 20;

export async function problemHistory(userId: string, slug: string, before: string | null = null): Promise<AttemptHistory> {
  const { rows } = await db.query<Entry>(`WITH scoped AS NOT MATERIALIZED (
    SELECT a.id,a.verdict,a.started_at,a.input_text,a.expected_text,a.submitted_text
    FROM attempts a JOIN problem_versions v ON v.id=a.problem_version_id JOIN problems p ON p.id=v.problem_id
    WHERE a.user_id=$1 AND p.slug=$2
  ) SELECT * FROM scoped WHERE $3::uuid IS NULL OR (started_at,id) < (SELECT started_at,id FROM scoped WHERE id=$3::uuid)
    ORDER BY started_at DESC,id DESC LIMIT $4`, [userId, slug, before, pageSize + 1]);
  const entries = rows.slice(0, pageSize).map(row => ({ ...row, started_at: row.started_at.toISOString() }));
  return { entries, next: rows.length > pageSize ? entries[pageSize - 1].id : null };
}
