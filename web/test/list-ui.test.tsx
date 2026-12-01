import { renderToStaticMarkup } from 'react-dom/server';
import { expect, it } from 'vitest';
import { Select } from '../components/Select';
import { outsideSelect, selectAction, toggleChoice } from '../lib/select-state';
import { compareProblems } from '../lib/problem-list';
import { pageLinks, pageWindow, queryUrl } from '../lib/pagination';

it('navigates the listbox by arrows, Home/End and Vietnamese typeahead', () => {
  const labels = ['Tất cả', 'Đã AC', 'Chưa AC', 'Chuẩn bị thi'];
  expect(selectAction('ArrowDown', 0, labels)).toEqual({ active: 1 });
  expect(selectAction('ArrowUp', 0, labels)).toEqual({ active: 0 });
  expect(selectAction('Home', 2, labels)).toEqual({ active: 0 });
  expect(selectAction('End', 0, labels)).toEqual({ active: 3 });
  expect(selectAction('d', 0, labels)).toEqual({ active: 1, typed: 'd' });
  expect(selectAction('a', 3, labels, 'chu')).toEqual({ active: 3, typed: 'chua' });
  expect(selectAction('Enter', 1, labels)).toEqual({ choose: 1 });
  expect(selectAction(' ', 2, labels)).toEqual({ choose: 2 });
});

it('dismisses on Escape, Tab or outside pointer targets but not inside', () => {
  const child = {} as EventTarget;
  const root = { contains: (target: EventTarget) => target === child } as unknown as HTMLElement;
  expect(selectAction('Escape', 0, ['TCP'])).toEqual({ close: true });
  expect(selectAction('Tab', 0, ['TCP'])).toEqual({ close: true });
  expect(outsideSelect(root, child)).toBe(false);
  expect(outsideSelect(root, {} as EventTarget)).toBe(true);
});

it('preserves multiple selections independently and submits repeated form values', () => {
  const options = ['TCP', 'UDP', 'RMI'].map(value => ({ value, label: value }));
  const selected = toggleChoice(toggleChoice(['TCP', 'RMI'], 'RMI'), 'UDP');
  expect(selected).toEqual(['TCP', 'UDP']);
  const html = renderToStaticMarkup(<Select multiple label="Dạng bài" name="variant" options={options} initial={selected} />);
  expect(html).toContain('aria-haspopup="listbox"');
  expect(html).toContain('aria-expanded="false"');
  expect(html.match(/name="variant"/g)).toHaveLength(2);
  expect(html).toContain('aria-label="Bỏ UDP"');
  expect(html).not.toContain('<select');
});

it('sorts by protocol group, port, name and slug by default', () => {
  const fixture = [
    ['ws-data', 8080, 'AA'], ['tcp-object', 2209, 'B'], ['udp-byte', 2206, 'C'], ['tcp-byte', 2206, 'B'],
    ['tcp-data', 1605, 'A'], ['tcp-byte', 2206, 'A'], ['tcp-byte', 1604, 'Z'], ['rmi-data', null, 'A'], ['tcp-char', 2208, 'A'],
  ] as const;
  const rows = fixture.map(([variant, port, title], index) => ({ variant, port, title, slug: String(index), is_accepted: index === 2 }));
  expect([...rows].sort((left, right) => compareProblems(left, right)).map(row => Number(row.slug))).toEqual([6, 5, 3, 4, 8, 1, 7, 0, 2]);
  expect([...rows].sort((left, right) => compareProblems(left, right, 'status'))[0].slug).toBe('2');
});

it('clamps page ranges and retains repeated URL filters', () => {
  expect(pageWindow(65, 4, '25')).toMatchObject({ page: 3, offset: 50, end: 65 });
  expect(pageWindow(65, 4, 'all')).toMatchObject({ page: 1, offset: 0, end: 65, limit: null });
  expect(pageLinks(6, 12)).toEqual([1, null, 4, 5, 6, 7, 8, null, 12]);
  expect(queryUrl('/problems', { variant: ['TCP Byte', 'UDP'], page: '3' }, { page: undefined, size: '50' })).toBe('/problems?variant=TCP+Byte&variant=UDP&size=50');
});
