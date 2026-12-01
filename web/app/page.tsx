import { redirect } from 'next/navigation';
import { viewer } from '@/lib/account';

export default async function Home() {
  redirect(await viewer() ? '/problems' : '/login');
}
