'use client';

import { useEffect, useState } from 'react';

export function Theme() {
  const [light, setLight] = useState(false);
  useEffect(() => { setLight(document.documentElement.dataset.theme === 'light'); }, []);
  return <button type="button" className="quiet" aria-pressed={light} onClick={() => {
    const theme = light ? 'dark' : 'light';
    document.documentElement.dataset.theme = theme;
    try { localStorage.setItem('ltm-theme', theme); } catch {}
    setLight(!light);
  }}>{light ? '☾ Tối' : '☼ Sáng'}</button>;
}
