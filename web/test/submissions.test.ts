import { expect, it, vi } from 'vitest';
import { db } from '../lib/db';
import { getSubmission } from '../lib/submissions';

vi.mock('../lib/db', () => ({ db: { query: vi.fn() } }));

it('không tải kết quả ca chấm hoặc mã nguồn khi không có quyền', async () => {
  const query = vi.mocked(db.query).mockResolvedValueOnce({ rows: [] } as never);
  await expect(getSubmission('submission', { id: 'other', username: 'other', role: 'user', student_code: null }, true)).resolves.toBeNull();
  expect(query).toHaveBeenCalledExactlyOnceWith(expect.stringContaining('s.user_id=$2 OR $3::boolean'), ['submission', 'other', false]);
});
