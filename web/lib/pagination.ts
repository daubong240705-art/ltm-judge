export type PageSize = '25' | '50' | 'all';
export const pageSize = (value?: string | null): PageSize => value === '50' || value === 'all' ? value : '25';

export function pageWindow(total: number, requested: number, size: PageSize) {
  const limit = size === 'all' ? null : Number(size);
  const pages = limit ? Math.max(1, Math.ceil(total / limit)) : 1;
  const page = Math.min(pages, Math.max(1, Math.floor(requested) || 1));
  const offset = (page - 1) * (limit ?? 0);
  const end = Math.min(total, limit === null ? total : offset + limit);
  return { total, size, pages, page, offset, limit, end };
}

export type PageWindow = ReturnType<typeof pageWindow>;

export function pageLinks(page: number, pages: number) {
  const numbers = [...new Set([1, page - 2, page - 1, page, page + 1, page + 2, pages])]
    .filter(value => value >= 1 && value <= pages).sort((left, right) => left - right);
  return numbers.flatMap((value, index) => index && value - numbers[index - 1] > 1 ? [null, value] : [value]);
}

export type Search = Record<string, string | string[] | undefined>;
export const param = (search: Search, key: string) => typeof search[key] === 'string' ? search[key] : undefined;

export function queryUrl(path: string, search: Search, changes: Search = {}, anchor?: string) {
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries({ ...search, ...changes })) {
    for (const item of Array.isArray(value) ? value : [value]) if (item) params.append(key, item);
  }
  return `${path}${params.size ? `?${params}` : ''}${anchor ? `#${anchor}` : ''}`;
}
