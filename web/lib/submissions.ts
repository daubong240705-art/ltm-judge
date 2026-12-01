import { db } from './db';
import { canViewSubmission, type Viewer } from './security';

export type Event = { seq: number; step: string; direction: string; type: string; elapsedMs: number; status: string;
  diagnosticCode: string; valuePreview?: string; hexPreview?: string; expectedPreview?: string; truncated?: boolean };
type TestResult = { ordinal: number; visibility: 'public' | 'hidden'; verdict: string; elapsed_ms: number;
  diagnostic_code: string; public_debug: { events: Event[]; eventsTruncated?: boolean; stdout?: string; stderr?: string } | null };
type Summary = { id: string; user_id: string; slug: string; title: string | null; mode: 'run' | 'submit'; status: string;
  verdict: string | null; passed: number | null; total: number | null; created_at: Date };
type Record = Summary & { completed_generation: number | null; elapsed_ms: number | null;
  compile_summary: { stderr: string; stdout: string; stderrTruncated: boolean } | null };

export async function getSubmission(id: string, user: Viewer, includeFiles = false) {
  const { rows: [result] } = await db.query<Record>(`SELECT s.id,s.user_id,s.mode,s.status,s.verdict,s.passed,s.total,s.created_at,
    s.completed_generation,s.elapsed_ms,s.compile_summary,v.title,p.slug FROM submissions s
    JOIN problem_versions v ON v.id=s.problem_version_id JOIN problems p ON p.id=v.problem_id
    WHERE s.id=$1 AND (s.user_id=$2 OR $3::boolean)`, [id, user.id, user.role === 'admin']);
  if (!result || !canViewSubmission(user, result.user_id)) return null;
  const tests = result.completed_generation ? (await db.query<TestResult>(`SELECT ordinal,visibility,verdict,elapsed_ms,
    CASE WHEN visibility='public' THEN diagnostic_code WHEN verdict='ac' THEN 'OK' ELSE 'TEST_FAILED' END AS diagnostic_code,
    CASE WHEN visibility='public' THEN public_debug END AS public_debug
    FROM submission_results WHERE submission_id=$1 AND generation=$2 ORDER BY ordinal`, [id, result.completed_generation])).rows : [];
  const files = includeFiles ? (await db.query<{ path: string; source: string }>(`SELECT relative_path AS path,source
    FROM submission_files WHERE submission_id=$1 ORDER BY path_key`, [id])).rows : [];
  return { id: result.id, slug: result.slug, title: result.title, mode: result.mode, status: result.status, verdict: result.verdict,
    passed: result.passed, total: result.total, elapsed: result.elapsed_ms,
    compile: result.verdict === 'ce' ? result.compile_summary : null, tests, files };
}

export async function history(user: Viewer, page: number) {
  const { rows } = await db.query<Summary>(`SELECT s.id,s.mode,s.status,s.verdict,s.passed,s.total,s.created_at,v.title,p.slug
    FROM submissions s JOIN problem_versions v ON v.id=s.problem_version_id JOIN problems p ON p.id=v.problem_id
    WHERE s.user_id=$1 ORDER BY s.created_at DESC,s.id DESC LIMIT 31 OFFSET $2`, [user.id, (page - 1) * 30]);
  return { entries: rows.slice(0, 30), more: rows.length > 30 };
}
