import Link from 'next/link';

export default function NotFound() {
  return <section className="panel narrow"><p className="eyebrow">404</p><h1>Không tìm thấy trang</h1><p>Trang có thể đã được di chuyển hoặc không còn tồn tại.</p>
    <Link className="button quiet" href="/problems">‹ Về danh sách bài</Link></section>;
}
