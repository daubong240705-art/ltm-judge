export async function mutate(action: string, data: unknown = {}, signal?: AbortSignal) {
  const csrf = await fetch('/api/csrf', { cache: 'no-store', signal });
  if (!csrf.ok) throw Error('Không lấy được mã xác minh. Vui lòng thử lại.');
  const { token } = await csrf.json();
  const res = await fetch(`/api/mutate/${action}`, { method: 'POST', signal, headers: {
    'Content-Type': 'application/json', 'X-CSRF-Token': token,
  }, body: JSON.stringify(data) });
  const value = await res.json();
  if (!res.ok) throw Error(value.error || 'Không thể hoàn thành thao tác.');
  return value;
}

export const messageOf = (error: unknown) => error instanceof Error ? error.message : 'Không thể hoàn thành thao tác.';
