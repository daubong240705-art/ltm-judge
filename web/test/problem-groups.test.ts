import { expect, it } from 'vitest';
import { problemGroup } from '../lib/problem-groups';

it.each([
  ['tcp-byte', null, 'tcp-byte', 'TCP Byte', 'tcp', 1],
  ['tcp-data', null, 'tcp-data', 'TCP Data', 'tcp', 2],
  ['tcp-char', null, 'tcp-char', 'TCP Char', 'tcp', 3],
  ['tcp-object', null, 'tcp-object', 'TCP Object', 'tcp', 4],
  ['udp-text', 2207, 'udp-data', 'UDP Data', 'udp', 5],
  ['udp-text', 2208, 'udp-string', 'UDP String', 'udp', 6],
  ['udp-object', 2207, 'udp-object', 'UDP Object', 'udp', 7],
  ['rmi-byte', null, 'rmi-byte', 'RMI Byte', 'rmi', 8],
  ['rmi-character', null, 'rmi-character', 'RMI Character', 'rmi', 9],
  ['rmi-data', null, 'rmi-data', 'RMI Data', 'rmi', 10],
  ['rmi-object', null, 'rmi-object', 'RMI Object', 'rmi', 11],
  ['ws-data', null, 'ws-data', 'WS Data', 'ws', 12],
  ['ws-character', null, 'ws-character', 'WS Character', 'ws', 13],
  ['ws-object', null, 'ws-object', 'WS Object', 'ws', 14],
] as const)('maps %s on port %s', (variant, port, key, label, protocol, order) => {
  expect(problemGroup(variant, port)).toEqual({ key, label, protocol, order });
});

it('falls back by protocol after all documented groups', () => {
  const udp = problemGroup('udp-text', null);
  expect(udp).toMatchObject({ key: 'udp-other', label: 'UDP (khác)', protocol: 'udp' });
  expect(udp.order).toBeGreaterThan(14);
  expect(problemGroup('udp-text', 2209)).toEqual(udp);
  expect(problemGroup('udp-data', 2207)).toEqual(udp);
  expect(problemGroup('rmi-new', 2207)).toMatchObject({ protocol: 'rmi', key: 'rmi-other' });
  expect(problemGroup('sctp-new', null)).toMatchObject({ protocol: 'sctp', key: 'sctp-other' });
  expect(problemGroup('', null)).toMatchObject({ protocol: 'other', key: 'other-other' });
});
