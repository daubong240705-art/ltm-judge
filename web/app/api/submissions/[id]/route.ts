import { NextRequest } from 'next/server';
import { viewer } from '@/lib/account';
import { uuid } from '@/lib/files';
import { missing, json, respond } from '@/lib/http';
import { getSubmission } from '@/lib/submissions';

export function GET(_req: NextRequest, { params }: { params: Promise<{ id: string }> }) {
  return respond(async () => {
    const { id } = await params;
    const user = await viewer();
    const entry = user && uuid.safeParse(id).success ? await getSubmission(id, user) : null;
    if (!entry) throw missing();
    return json(entry);
  });
}
