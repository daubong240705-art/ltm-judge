import { NextRequest } from 'next/server';
import { viewer } from '@/lib/account';
import { problemHistory, problemHistoryPage } from '@/lib/attempts';
import { pageSize } from '@/lib/pagination';
import { denied, json, missing, respond } from '@/lib/http';

const uuid = /^[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}$/i;

export async function GET(req: NextRequest, { params }: { params: Promise<{ slug: string }> }) {
  return respond(async () => {
    const user = await viewer();
    if (!user) throw denied();
    const owner = req.nextUrl.searchParams.get('userId') ?? user.id;
    const before = req.nextUrl.searchParams.get('before');
    if (!uuid.test(owner) || (owner !== user.id && user.role !== 'admin') || (before !== null && !uuid.test(before))) throw missing();
    const { slug } = await params;
    if (req.nextUrl.searchParams.has('page')) return json(await problemHistoryPage(owner, slug,
      Number(req.nextUrl.searchParams.get('page')), pageSize(req.nextUrl.searchParams.get('size'))));
    return json(await problemHistory(owner, slug, before));
  });
}
