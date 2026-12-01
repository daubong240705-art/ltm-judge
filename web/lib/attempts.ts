import { db } from './db';
import { pageWindow, type PageSize, type PageWindow } from './pagination';

type Entry = { id: string; verdict: string; started_at: Date; input_text: string; expected_text: string; submitted_text: string };
export type AttemptEntry = Omit<Entry, 'started_at'> & { started_at: string };
export type AttemptHistory = { entries: AttemptEntry[]; next: string | null };
export type AttemptPage = { entries: AttemptEntry[]; window: PageWindow; latestId?: string; latestVerdict?: string };
const pageSize = 20;
const scope = `FROM attempts a JOIN problem_versions v ON v.id=a.problem_version_id JOIN problems p ON p.id=v.problem_id
    WHERE a.user_id=$1 AND p.slug=$2 AND a.exam_problem_id IS NULL`;

export async function problemHistory(userId: string, slug: string, before: string | null = null): Promise<AttemptHistory> {
  const { rows } = await db.query<Entry>(`WITH scoped AS NOT MATERIALIZED (
    SELECT a.id,a.verdict,a.started_at,a.input_text,a.expected_text,a.submitted_text
    ${scope}
  ) SELECT * FROM scoped WHERE $3::uuid IS NULL OR (started_at,id) < (SELECT started_at,id FROM scoped WHERE id=$3::uuid)
    ORDER BY started_at DESC,id DESC LIMIT $4`, [userId, slug, before, pageSize + 1]);
  const entries = rows.slice(0, pageSize).map(row => ({ ...row, started_at: row.started_at.toISOString() }));
  return { entries, next: rows.length > pageSize ? entries[pageSize - 1].id : null };
}

export async function problemHistoryPage(userId: string, slug: string, requested: number, size: PageSize): Promise<AttemptPage> {
  return historyPage(scope, [userId, slug], requested, size);
}

export async function examHistoryPage(examId: string, position: number, requested: number, size: PageSize) {
  return historyPage(`FROM attempts a WHERE a.exam_problem_id=(SELECT id FROM exam_problems WHERE exam_id=$1 AND position=$2)`,
    [examId, position], requested, size);
}

async function historyPage(scope: string, filter: [string, string | number], requested: number, size: PageSize): Promise<AttemptPage> {
  const [count, latest] = await Promise.all([
    db.query<{ total: number }>(`SELECT count(*)::int AS total ${scope}`, filter),
    db.query<Pick<Entry, 'id' | 'verdict'>>(`SELECT a.id,a.verdict ${scope} ORDER BY a.started_at DESC,a.id DESC LIMIT 1`, filter),
  ]);
  const window = pageWindow(count.rows[0].total, requested, size);
  const { rows } = await db.query<Entry>(`SELECT a.id,a.verdict,a.started_at,a.input_text,a.expected_text,a.submitted_text
    ${scope} ORDER BY a.started_at DESC,a.id DESC LIMIT $3 OFFSET $4`, [...filter, window.limit, window.offset]);
  return { entries: rows.map(entry => ({ ...entry, started_at: entry.started_at.toISOString() })), window,
    latestId: latest.rows[0]?.id, latestVerdict: latest.rows[0]?.verdict };
}
