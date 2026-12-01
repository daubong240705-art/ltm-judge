import { describe, expect, it } from 'vitest';
import { selectExamProblems } from '@/lib/exam-selection';
import { examDuration } from '@/lib/exam-time';

const candidate = (problemId: string, variant: string) => ({ problemId, variant, port: null });
const catalog = [candidate('byte', 'tcp-byte'), candidate('object', 'tcp-object'), candidate('data', 'tcp-data'),
  candidate('udp', 'udp-text'), candidate('rmi', 'rmi-byte'), candidate('ws', 'ws-data')];
const first = () => 0;

describe('bốc đề kiểm tra', () => {
  it('chọn 5 đề duy nhất với 2 TCP khác dạng, 1 UDP, 1 RMI, 1 WS', () => {
    const picked = selectExamProblems([...catalog, catalog[0]], new Set(), first)!;
    expect(new Set(picked.map(problem => problem.problemId)).size).toBe(5);
    expect(picked.map(problem => problem.variant)).toEqual(['tcp-byte', 'tcp-object', 'udp-text', 'rmi-byte', 'ws-data']);
  });

  it('đổi đề trong cùng dạng và đổi nhóm TCP để giảm số đề lặp', () => {
    const picked = selectExamProblems([...catalog, candidate('byte-new', 'tcp-byte'), candidate('udp-new', 'udp-object')],
      new Set(['byte', 'object', 'udp', 'rmi', 'ws']), first)!;
    expect(picked.map(problem => problem.problemId)).toEqual(['byte-new', 'data', 'udp-new', 'rmi', 'ws']);
  });

  it('báo thiếu đề thay vì lặp câu hoặc đổi cơ cấu', () => {
    expect(selectExamProblems(catalog.filter(problem => problem.variant !== 'ws-data'), new Set(), first)).toBeNull();
    expect(selectExamProblems(catalog.filter(problem => !['tcp-data', 'tcp-object'].includes(problem.variant)), new Set(), first)).toBeNull();
  });

  it('hiển thị thời gian còn lại mà không làm tròn về 00:00 sớm', () => {
    expect(examDuration(3600000)).toBe('60:00');
    expect(examDuration(1, Math.ceil)).toBe('00:01');
    expect(examDuration(-1, Math.ceil)).toBe('00:00');
  });
});
