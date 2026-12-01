import type { Pose } from '@/components/Mascot';

const outcomes: Record<string, [string, Pose]> = {
  pending: ['Chờ chấm', 'thinking'], running: ['Đang chấm', 'working'], ac: ['AC', 'success'],
  wa: ['WA · Sai kết quả', 'error'], ce: ['CE · Lỗi biên dịch', 'error'], re: ['RE · Lỗi thực thi', 'error'],
  format_error: ['Lỗi định dạng', 'error'], tle: ['TLE · Quá thời gian', 'attention'],
  mle: ['MLE · Quá bộ nhớ', 'attention'], protocol_error: ['Lỗi giao thức', 'attention'],
  connection_error: ['Lỗi kết nối', 'attention'], judge_error: ['Lỗi bộ chấm', 'resting'],
};
export const outcome = (code: string) => outcomes[code] ?? ['Chưa có kết quả', 'idle'] as const;
