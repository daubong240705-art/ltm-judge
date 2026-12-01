import { randomInt } from 'node:crypto';
import { problemGroup } from './problem-groups';

type Candidate = { problemId: string; variant: string; port: number | null };

export function selectExamProblems<T extends Candidate>(catalog: T[], previous: ReadonlySet<string>, pick = randomInt): T[] | null {
  const groups = new Map<string, T[]>();
  const seen = new Set<string>();
  for (const candidate of catalog) {
    if (seen.has(candidate.problemId)) continue;
    seen.add(candidate.problemId);
    const { protocol } = problemGroup(candidate.variant, candidate.port);
    const key = protocol === 'tcp' ? candidate.variant : protocol;
    const pool = groups.get(key) ?? [];
    pool.push(candidate);
    groups.set(key, pool);
  }
  const preferred = (pool: T[]) => {
    const fresh = pool.filter(candidate => !previous.has(candidate.problemId));
    return fresh.length ? fresh : pool;
  };
  const singles = ['udp', 'rmi', 'ws'].map(protocol => preferred(groups.get(protocol) ?? []));
  const tcp = [...groups].filter(([key]) => key.startsWith('tcp-')).map(([, pool]) => preferred(pool));
  if (tcp.length < 2 || singles.some(pool => !pool.length)) return null;
  let minimum = 3;
  let pairs: T[][][] = [];
  for (const [index, left] of tcp.entries()) {
    for (const right of tcp.slice(index + 1)) {
      const repeats = Number(previous.has(left[0].problemId)) + Number(previous.has(right[0].problemId));
      if (repeats < minimum) { minimum = repeats; pairs = []; }
      if (repeats === minimum) pairs.push([left, right]);
    }
  }
  const pair = pairs[pick(pairs.length)];
  if (pick(2)) pair.reverse();
  return [...pair, ...singles].map(pool => pool[pick(pool.length)]);
}
