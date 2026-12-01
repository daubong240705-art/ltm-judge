import { problemGroup } from './problem-groups';

const names = new Intl.Collator('vi', { numeric: true, sensitivity: 'base' });

type Row = { variant: string; port: number | null; title: string; slug: string; is_accepted: boolean | null };

export function compareProblems(left: Row, right: Row, sort = '') {
  const name = names.compare(left.title, right.title);
  const leftGroup = problemGroup(left.variant, left.port);
  const rightGroup = problemGroup(right.variant, right.port);
  const group = leftGroup.order - rightGroup.order || names.compare(leftGroup.key, rightGroup.key);
  const port = (left.port ?? Infinity) === (right.port ?? Infinity) ? 0 : (left.port ?? Infinity) - (right.port ?? Infinity);
  const accepted = Number(Boolean(right.is_accepted)) - Number(Boolean(left.is_accepted));
  return (sort === 'name' ? name : sort === 'status' ? accepted : 0) || group || port || name || names.compare(left.slug, right.slug);
}
