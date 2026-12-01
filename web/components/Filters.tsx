'use client';

import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useRef, useState, type ReactNode } from 'react';
import { Select, type Option } from './Select';
import { queryUrl, type Search } from '@/lib/pagination';
import type { ProblemGroup } from '@/lib/problem-groups';

export function SearchField({ initial, label, placeholder, maxLength = 160 }: { initial: string; label: string; placeholder: string; maxLength?: number }) {
  const [query, setQuery] = useState(initial);
  const input = useRef<HTMLInputElement>(null);
  return <label className="search-field"><span>{label}</span><span className="search-input">
    <svg aria-hidden="true" width="16" height="16" viewBox="0 0 20 20" fill="none" stroke="currentColor" strokeWidth="1.5"><circle cx="8" cy="8" r="5" /><path d="m12 12 5 5" /></svg>
    <input ref={input} name="q" value={query} onChange={event => setQuery(event.target.value)} placeholder={placeholder} maxLength={maxLength} />
    {query && <button type="button" aria-label="Xoá chữ tìm kiếm" onClick={() => { setQuery(''); input.current?.focus(); }}>×</button>}
  </span></label>;
}

export function FilterForm({ path, search, children, chips }: { path: string; search: Search; children: ReactNode;
  chips: { label: string; key: string; value?: string }[] }) {
  const router = useRouter();
  const reset = Object.fromEntries(chips.map(chip => [chip.key, undefined]));
  return <>
    <form className="filters" action={path} onSubmit={event => {
      event.preventDefault();
      const values: Search = { size: search.size };
      const data = new FormData(event.currentTarget);
      for (const key of new Set(data.keys())) values[key] = data.getAll(key).map(String);
      router.push(queryUrl(path, values));
    }}>
      {children}<button className="primary">Lọc</button>
      {chips.length ? <Link className="button quiet" href={queryUrl(path, search, { ...reset, page: undefined })}><span aria-hidden="true">↺ </span>Xoá bộ lọc</Link>
        : <button className="quiet" type="button" disabled><span aria-hidden="true">↺ </span>Xoá bộ lọc</button>}
    </form>
    {chips.length > 0 && <div className="line filter-chips applied-chips" aria-label="Bộ lọc đang áp dụng">{chips.map(chip => {
      const current = search[chip.key];
      const next = Array.isArray(current) ? current.filter(value => value !== chip.value) : undefined;
      return <Link key={`${chip.key}:${chip.value ?? ''}`} className="button" aria-label={`Bỏ bộ lọc ${chip.label}`}
        href={queryUrl(path, search, { [chip.key]: next, page: undefined })}>{chip.label} <span aria-hidden="true">×</span></Link>;
    })}</div>}
  </>;
}

export function ProblemFilters({ groups, search, progressOptions, sortOptions }: {
  groups: { label: string; variants: ProblemGroup[] }[];
  search: { q: string; variant: string[]; progress: string; sort: string; size: string }; progressOptions: Option[]; sortOptions: Option[];
}) {
  const optionGroups = groups.map(group => ({ label: group.label, options: group.variants.map(({ key, label }) => ({ value: key, label })) }));
  const variants = optionGroups.flatMap(group => group.options);
  const chips = [
    ...(search.q ? [{ key: 'q', label: `Tìm: ${search.q}` }] : []),
    ...search.variant.map(value => ({ key: 'variant', label: variants.find(option => option.value === value)?.label ?? value, value })),
    ...(search.progress ? [{ key: 'progress', label: progressOptions.find(option => option.value === search.progress)!.label }] : []),
  ];
  return <FilterForm path="/problems" search={search} chips={chips}>
    <SearchField initial={search.q} label="Tìm theo mã hoặc tên" placeholder="Ví dụ: sản phẩm" />
    <Select inline multiple draftChips label="Dạng bài" name="variant" initial={search.variant} options={variants} groups={optionGroups} />
    <Select inline label="Trạng thái" name="progress" initial={search.progress} options={progressOptions} />
    <Select inline label="Sắp xếp" name="sort" initial={search.sort} options={sortOptions} />
  </FilterForm>;
}
