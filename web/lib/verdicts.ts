import type { Pose } from '@/components/Mascot';

const outcomes: Record<string, [string, Pose]> = {
  ac: ['Accepted', 'success'], wa: ['Wrong Answer', 'error'],
  format_error: ['Lỗi định dạng', 'error'], tle: ['TLE · Quá thời gian', 'attention'],
  protocol_error: ['Lỗi giao thức', 'attention'],
  connection_error: ['Lỗi kết nối', 'attention'], judge_error: ['Lỗi bộ chấm', 'resting'],
};
export const outcome = (code: string) => outcomes[code.toLowerCase().replaceAll(' ', '_')] ?? ['Chưa có kết quả', 'idle'] as const;
