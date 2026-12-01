'use client';

import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { pageLinks, queryUrl, type PageWindow, type Search } from '@/lib/pagination';
import { Select } from './Select';

const sizes = [{ value: '25', label: '25' }, { value: '50', label: '50' }, { value: 'all', label: 'Tất cả' }];

export function Pager({ window, path, search, noun, pageKey = 'page', sizeKey = 'size', anchor }: {
  window: PageWindow; path: string; search: Search; noun: string; pageKey?: string; sizeKey?: string; anchor?: string;
}) {
  const router = useRouter();
  const { page, pages, offset, end, total, size } = window;
  const href = (next: number) => queryUrl(path, search, { [pageKey]: String(next), [sizeKey]: size }, anchor);
  return <nav className="pager" aria-label={`Phân trang: ${noun}`}>
    <span>{noun} {total ? offset + 1 : 0}–{end} / {total}</span>
    <div className="pager-links">
      {page > 1 ? <Link className="button" href={href(page - 1)}>‹ Trước</Link> : <button disabled>‹ Trước</button>}
      {pageLinks(page, pages).map((number, index) => number === null ? <span aria-hidden="true" key={`gap-${index}`}>…</span>
        : <Link key={number} className="button pager-number" aria-label={`Trang ${number}`} aria-current={number === page ? 'page' : undefined} href={href(number)}>{number}</Link>)}
      {page < pages ? <Link className="button" href={href(page + 1)}>Sau ›</Link> : <button disabled>Sau ›</button>}
    </div>
    <Select inline key={size} name={sizeKey} label="Mỗi trang" initial={size} options={sizes}
      onChange={value => router.push(queryUrl(path, search, { [sizeKey]: value, [pageKey]: undefined }, anchor))} />
  </nav>;
}
