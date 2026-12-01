import Link from 'next/link';

export default function NotFound() {
  return <section className="panel narrow"><p className="eyebrow">404</p><h1>Không tìm thấy</h1><Link href="/problems">Về danh sách bài →</Link></section>;
}
