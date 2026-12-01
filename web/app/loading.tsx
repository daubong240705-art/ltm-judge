export default function Loading() {
  return <div role="status" className="page-loading">
    <p>Đang tải nội dung…</p>
    <div className="skeleton-title" aria-hidden="true" />
    <div className="panel skeleton-panel" aria-hidden="true"><span /><span /><span /></div>
  </div>;
}
