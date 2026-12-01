import { db } from './db';
import { sign, type Viewer } from './security';

type SourceFile = { path: string; source: string };
export type Problem = {
  id: string; slug: string; problem_id: string; version: number; title: string; status: string;
  variant: string; port: number | null;
  content: { task: string; statementMarkdown?: string; model?: SourceFile; starter?: { files: SourceFile[] }; ips?: string[]; service?: string };
  q_code: string | null; is_accepted: boolean | null; attempt_count: number | null;
};

export async function listProblems(user: Viewer | null) {
  const { rows } = await db.query<Omit<Problem, 'content'>>(`SELECT p.slug,v.id,v.problem_id,v.version,v.title,v.status,v.variant,v.port,
    st.q_code,st.is_accepted,st.attempt_count FROM problems p
    JOIN LATERAL (SELECT * FROM problem_versions WHERE problem_id=p.id AND title IS NOT NULL
      AND (status='published' OR $2::boolean) ORDER BY version DESC LIMIT 1) v ON true
    LEFT JOIN user_problem_state st ON st.problem_id=p.id AND st.user_id=$1 ORDER BY p.slug`, [user?.id ?? null, user?.role === 'admin']);
  return rows;
}

export async function getProblem(slug: string, user: Viewer | null) {
  const { rows } = await db.query<Problem>(`SELECT p.slug,v.*,st.q_code FROM problems p JOIN problem_versions v ON v.problem_id=p.id
    LEFT JOIN user_problem_state st ON st.problem_id=p.id AND st.user_id=$2
    WHERE p.slug=$1 AND v.title IS NOT NULL AND (v.status='published' OR $3::boolean)
    ORDER BY v.version DESC LIMIT 1`, [slug, user?.id ?? null, user?.role === 'admin']);
  return rows[0];
}

// 8 ký tự chữ/số giống qCode thật lúc thi (vd "nkBwM6AE"); bỏ ký tự dễ nhầm 0/O, 1/l/I.
const qCodeAlphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789';
export const questionCode = (user: Viewer, problem: Problem) => problem.q_code ??
  [...Buffer.from(sign(`qcode:${user.id}:${problem.problem_id}`), 'base64url').subarray(0, 8)]
    .map(byte => qCodeAlphabet[byte % qCodeAlphabet.length]).join('');
const tcpTypes: Record<string, string> = { 'tcp-byte': 'TCP Byte', 'tcp-data': 'TCP Data', 'tcp-char': 'TCP Char', 'tcp-object': 'TCP Object' };
export const problemType = (variant: string) => tcpTypes[variant] ?? variant.split('-')[0].toUpperCase();

export async function storeQuestionCode(user: Viewer, problem: Problem) {
  if (problem.q_code) return problem.q_code;
  const { rows } = await db.query<{ q_code: string }>(`INSERT INTO user_problem_state (user_id,problem_id,q_code) VALUES ($1,$2,$3)
    ON CONFLICT (user_id,problem_id) DO UPDATE SET q_code=user_problem_state.q_code RETURNING q_code`,
  [user.id, problem.problem_id, questionCode(user, problem)]);
  return rows[0].q_code;
}
export const statusLabels: Record<string,string> = { draft: 'Bản nháp', verified: 'Đã kiểm chứng', published: 'Đã công bố' };
