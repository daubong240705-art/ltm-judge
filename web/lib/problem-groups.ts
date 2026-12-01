const groups = [
  ['tcp-byte', 'TCP Byte'], ['tcp-data', 'TCP Data'], ['tcp-char', 'TCP Char'], ['tcp-object', 'TCP Object'],
  ['udp-data', 'UDP Data'], ['udp-string', 'UDP String'], ['udp-object', 'UDP Object'],
  ['rmi-byte', 'RMI Byte'], ['rmi-character', 'RMI Character'], ['rmi-data', 'RMI Data'], ['rmi-object', 'RMI Object'],
  ['ws-data', 'WS Data'], ['ws-character', 'WS Character'], ['ws-object', 'WS Object'],
] as const;

export const protocols = ['tcp', 'udp', 'rmi', 'ws'] as const;

export function problemGroup(variant: string, port: number | null) {
  const protocol = variant.split('-')[0] || 'other';
  const key = variant === 'udp-text' ? (port === 2207 ? 'udp-data' : port === 2208 ? 'udp-string' : '')
    : variant === 'udp-data' || variant === 'udp-string' ? '' : variant;
  const index = groups.findIndex(([groupKey]) => groupKey === key);
  if (index >= 0) return { key, label: groups[index][1] as string, protocol, order: index + 1 };
  const protocolIndex = protocols.findIndex(entry => entry === protocol);
  return { key: `${protocol}-other`, label: protocol === 'other' ? 'Khác' : `${protocol.toUpperCase()} (khác)`, protocol,
    order: groups.length + 1 + (protocolIndex < 0 ? protocols.length : protocolIndex) };
}

export type ProblemGroup = ReturnType<typeof problemGroup>;
