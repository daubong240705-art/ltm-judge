import { NextRequest } from 'next/server';
import { viewer } from '@/lib/account';
import { problemHistory } from '@/lib/attempts';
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
    return json(await problemHistory(owner, slug, before));
  });
}
