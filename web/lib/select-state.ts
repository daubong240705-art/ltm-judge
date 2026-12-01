export const fold = (value: string) => value.toLowerCase().normalize('NFD').replace(/\p{M}/gu, '').replace(/đ/g, 'd');

export function selectAction(key: string, active: number, labels: readonly string[], prefix = '') {
  if (key === 'Escape' || key === 'Tab') return { close: true };
  if (key === 'Enter' || key === ' ') return { choose: active };
  const last = labels.length - 1;
  if (key === 'Home') return { active: 0 };
  if (key === 'End') return { active: last };
  if (key === 'ArrowDown') return { active: Math.min(last, active + 1) };
  if (key === 'ArrowUp') return { active: Math.max(0, active - 1) };
  if (key.length !== 1) return {};
  const typed = fold(prefix + key);
  if (!typed) return {};
  const needle = [...typed].every(letter => letter === typed[0]) ? typed[0] : typed;
  const start = needle === typed && prefix ? active : active + 1;
  for (let offset = 0; offset < labels.length; offset++) {
    const index = (start + offset) % labels.length;
    if (fold(labels[index]).startsWith(needle)) return { active: index, typed };
  }
  return { typed };
}

export const outsideSelect = (root: HTMLElement, target: EventTarget | null) => !root.contains(target as Node | null);
export const toggleChoice = (selected: string[], value: string) => selected.includes(value)
  ? selected.filter(choice => choice !== value) : [...selected, value];
