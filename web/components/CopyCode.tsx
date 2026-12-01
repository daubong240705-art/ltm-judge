'use client';

import { useEffect, useRef, useState } from 'react';

export function CopyButton({ value, label }: { value: string; label: string }) {
  const [notice, setNotice] = useState('');
  const timeout = useRef<ReturnType<typeof setTimeout> | undefined>(undefined);
  useEffect(() => () => clearTimeout(timeout.current), []);

  return <span className="copy-control" data-notice={Boolean(notice)}>
    <button type="button" className="copy-button" aria-label={`Sao chép ${label}`} title={`Sao chép ${label}`} onClick={async () => {
      let message: string;
      try { await navigator.clipboard.writeText(value); message = 'Đã sao chép'; }
      catch { message = 'Không sao chép được'; }
      clearTimeout(timeout.current);
      setNotice(message);
      timeout.current = setTimeout(() => setNotice(''), 2200);
    }}>{notice === 'Đã sao chép' ? '✓' : '⧉'}</button>
    <span className="copy-notice" role="status">{notice}</span>
  </span>;
}

export function CopyCode({ value, block = false }: { value: string; block?: boolean }) {
  const copy = <CopyButton value={value} label="đoạn mã" />;
  return block ? <div className="code-block"><pre><code>{value}</code></pre>{copy}</div>
    : <code className="inline-code">{value}</code>;
}
