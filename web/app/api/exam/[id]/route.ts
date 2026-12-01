import type { NextRequest } from 'next/server';
import { viewer } from '@/lib/account';
import { examHistoryPage } from '@/lib/attempts';
import { examStatus } from '@/lib/exams';
import { denied, json, missing, respond } from '@/lib/http';
import { pageSize } from '@/lib/pagination';

export function GET(req: NextRequest, { params }: { params: Promise<{ id: string }> }) {
  return respond(async () => {
    const user = await viewer();
    if (!user) throw denied();
    const { id } = await params;
    const status = await examStatus(id, user);
    if (!status) throw missing();
    const search = req.nextUrl.searchParams;
    if (!search.has('position')) return json(status);
    const position = Number(search.get('position'));
    if (!Number.isInteger(position) || position < 1 || position > 5) throw missing();
    return json(await examHistoryPage(id, position, Number(search.get('page')), pageSize(search.get('size'))));
  });
}
