import { NextRequest } from 'next/server';
import { beforeEach, expect, it, vi } from 'vitest';
import { GET } from '../app/api/attempts/[slug]/route';
import { viewer } from '../lib/account';
import { db } from '../lib/db';

vi.mock('../lib/account', () => ({ viewer: vi.fn() }));
vi.mock('../lib/db', () => ({ db: { query: vi.fn() } }));

const owner = '00000000-0000-4000-8000-000000000001';
const other = '00000000-0000-4000-8000-000000000002';
const slug = 'tcp-example';
const read = (query = '') => GET(new NextRequest(`https://example.test/api/attempts/${slug}${query}`), { params: Promise.resolve({ slug }) });

beforeEach(() => vi.resetAllMocks());

it('requires a session and refuses another owner before querying attempts', async () => {
  vi.mocked(viewer).mockResolvedValueOnce(null).mockResolvedValueOnce({ id: owner, role: 'user', username: 'owner', student_code: 'B123' });
  expect((await read()).status).toBe(401);
  expect((await read(`?userId=${other}`)).status).toBe(404);
  expect(db.query).not.toHaveBeenCalled();
});

it('scopes the query and cursor to the owner and problem and disables caching', async () => {
  vi.mocked(viewer).mockResolvedValue({ id: owner, role: 'user', username: 'owner', student_code: 'B123' });
  const started_at = '2026-12-01T04:03:40.355Z';
  vi.mocked(db.query).mockImplementationOnce(async () => ({ rows: [{ id: owner, verdict: 'AC', started_at: new Date(started_at), input_text: '1', expected_text: '2', submitted_text: '2' }] }));
  const response = await read(`?before=${other}`);
  expect(db.query).toHaveBeenCalledWith(expect.stringMatching(/WHERE a\.user_id=\$1 AND p\.slug=\$2[\s\S]*FROM scoped WHERE id=\$3/), [owner, slug, other, 21]);
  expect(response.headers.get('cache-control')).toBe('no-store');
  expect(await response.json()).toMatchObject({ entries: [{ started_at, verdict: 'AC' }], next: null });
});

it('lets an admin request history for an explicit owner', async () => {
  vi.mocked(viewer).mockResolvedValue({ id: owner, role: 'admin', username: 'admin', student_code: 'B123' });
  vi.mocked(db.query).mockImplementationOnce(async () => ({ rows: [] }));
  expect((await read(`?userId=${other}`)).status).toBe(200);
  expect(db.query).toHaveBeenCalledWith(expect.any(String), [other, slug, null, 21]);
});

it('scopes numbered pagination, counts and the latest verdict to the requesting owner', async () => {
  vi.mocked(viewer).mockResolvedValue({ id: owner, role: 'user', username: 'owner', student_code: 'B123' });
  vi.mocked(db.query).mockImplementationOnce(async () => ({ rows: [{ total: 65 }] }))
    .mockImplementationOnce(async () => ({ rows: [{ id: owner, verdict: 'AC' }] }))
    .mockImplementationOnce(async () => ({ rows: [] }));
  const response = await read('?page=3&size=25');
  expect(db.query).toHaveBeenCalledTimes(3);
  for (const [sql, params] of vi.mocked(db.query).mock.calls) {
    expect(sql).toContain('WHERE a.user_id=$1 AND p.slug=$2');
    expect((params as string[]).slice(0, 2)).toEqual([owner, slug]);
  }
  expect(db.query).toHaveBeenLastCalledWith(expect.any(String), [owner, slug, 25, 50]);
  expect(response.headers.get('cache-control')).toBe('no-store');
  expect(await response.json()).toMatchObject({ latestVerdict: 'AC', window: { page: 3, offset: 50, end: 65 } });
});
