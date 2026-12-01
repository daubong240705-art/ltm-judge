'use client';

export default function ErrorPage({ reset }: { reset: () => void }) {
  return <section className="panel narrow"><h1>Không tải được trang</h1><p>Vui lòng thử lại sau.</p><button onClick={reset}>Thử lại</button></section>;
}
