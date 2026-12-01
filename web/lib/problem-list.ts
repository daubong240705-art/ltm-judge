export const problemTypes = ['TCP Byte', 'TCP Data', 'TCP Char', 'TCP Object', 'UDP', 'RMI', 'WS'];
const tcpTypes: Record<string, string> = { 'tcp-byte': 'TCP Byte', 'tcp-data': 'TCP Data', 'tcp-char': 'TCP Char', 'tcp-object': 'TCP Object' };
export const problemType = (variant: string) => tcpTypes[variant] ?? variant.split('-')[0].toUpperCase();
const names = new Intl.Collator('vi', { numeric: true, sensitivity: 'base' });
export const groupRank = (type: string) => problemTypes.includes(type) ? problemTypes.indexOf(type) : problemTypes.length;

type Row = { variant: string; port: number | null; title: string; slug: string; is_accepted: boolean | null };

export function compareProblems(left: Row, right: Row, sort = '') {
  const name = names.compare(left.title, right.title);
  const group = groupRank(problemType(left.variant)) - groupRank(problemType(right.variant));
  const port = (left.port ?? Infinity) === (right.port ?? Infinity) ? 0 : (left.port ?? Infinity) - (right.port ?? Infinity);
  const accepted = Number(Boolean(right.is_accepted)) - Number(Boolean(left.is_accepted));
  return (sort === 'name' ? name : sort === 'status' ? accepted : 0) || group || port || name || names.compare(left.slug, right.slug);
}
