'use client';

import { useEffect, useId, useRef, useState, type KeyboardEvent } from 'react';
import { outsideSelect, selectAction, toggleChoice } from '@/lib/select-state';

export type Option = { value: string; label: string };
type OptionGroup = { label: string; options: Option[] };
type MenuOption = Option & { members?: string[] };
type Props = { label: string; name: string; options: Option[]; inline?: boolean } & (
  { multiple?: false; initial: string; onChange?: (value: string) => void } |
  { multiple: true; initial: string[]; groups?: OptionGroup[]; draftChips?: boolean; onChange?: (value: string[]) => void });

export function Select(props: Props) {
  const { label, name, options, multiple } = props;
  const sections = props.multiple ? props.groups?.map(group => ({ label: group.label, entries: [
    { value: `group:${group.label}`, label: `Chọn cả ${group.label}`, members: group.options.map(option => option.value) }, ...group.options,
  ] })) : undefined;
  const menuOptions: MenuOption[] = sections?.flatMap(section => section.entries) ?? options;
  const id = useId();
  const root = useRef<HTMLDivElement>(null);
  const button = useRef<HTMLButtonElement>(null);
  const list = useRef<HTMLUListElement>(null);
  const typeahead = useRef({ text: '', time: 0 });
  const [selected, setSelected] = useState(() => typeof props.initial === 'string' ? [props.initial] : props.initial);
  const [open, setOpen] = useState(false);
  const [active, setActive] = useState(0);
  const chosen = options.filter(entry => selected.includes(entry.value));
  const showChips = props.multiple && (!props.draftChips || selected.length !== props.initial.length || selected.some(value => !props.initial.includes(value)));
  const current = Math.max(0, menuOptions.findIndex(entry => selected.includes(entry.value)));

  useEffect(() => {
    if (!open) return;
    list.current?.focus({ preventScroll: true });
    const dismiss = (event: PointerEvent) => { if (root.current && outsideSelect(root.current, event.target)) setOpen(false); };
    document.addEventListener('pointerdown', dismiss);
    return () => document.removeEventListener('pointerdown', dismiss);
  }, [open]);
  useEffect(() => {
    const menu = list.current;
    const option = menu?.querySelectorAll<HTMLElement>('[role="option"]')[active];
    if (!open || !menu || !option) return;
    if (option.offsetTop < menu.scrollTop) menu.scrollTop = option.offsetTop;
    if (option.offsetTop + option.offsetHeight > menu.scrollTop + menu.clientHeight) menu.scrollTop = option.offsetTop + option.offsetHeight - menu.clientHeight;
  }, [active, open]);

  function openList(index: number) {
    typeahead.current = { text: '', time: 0 };
    setActive(index);
    setOpen(true);
  }
  function choose(index: number) {
    const option = menuOptions[index];
    if (!option) return;
    if (props.multiple) {
      const members = option.members;
      const next = members ? (members.every(value => selected.includes(value)) ? selected.filter(value => !members.includes(value))
        : [...new Set([...selected, ...members])]) : toggleChoice(selected, option.value);
      setSelected(next);
      props.onChange?.(next);
    } else {
      setSelected([option.value]);
      props.onChange?.(option.value);
      setOpen(false);
      button.current?.focus({ preventScroll: true });
    }
  }
  function handleKeys(event: KeyboardEvent) {
    if (event.altKey || event.ctrlKey || event.metaKey || event.nativeEvent.isComposing) return;
    const now = Date.now();
    const action = selectAction(event.key, active, menuOptions.map(entry => entry.label), now - typeahead.current.time < 650 ? typeahead.current.text : '');
    if (action.close) {
      if (event.key === 'Escape') event.preventDefault();
      button.current?.focus({ preventScroll: true });
      setOpen(false);
      return;
    }
    if (action.choose !== undefined) { event.preventDefault(); choose(action.choose); }
    if (action.typed !== undefined) typeahead.current = { text: action.typed, time: now };
    if (action.active !== undefined) { event.preventDefault(); setActive(action.active); }
  }

  function renderOption(option: MenuOption) {
    const index = menuOptions.indexOf(option);
    const checked = option.members ? option.members.every(value => selected.includes(value)) : selected.includes(option.value);
    const mixed = !checked && option.members?.some(value => selected.includes(value));
    return <li key={option.value} id={`${id}-option-${index}`} role="option" aria-selected={checked}
      aria-label={mixed ? `${option.label} (đã chọn một phần)` : undefined}
      data-active={index === active} onPointerDown={event => event.preventDefault()} onClick={() => { setActive(index); choose(index); }}>
      <span aria-hidden="true" className={multiple ? 'select-checkbox' : 'select-check'}>{checked ? '✓' : mixed ? '−' : ''}</span>{option.label}
    </li>;
  }

  return <div className={`select-field${props.inline ? ' select-inline' : ''}`} ref={root} onBlur={event => {
    if (outsideSelect(event.currentTarget, event.relatedTarget)) setOpen(false);
  }}>
    <span id={`${id}-label`}>{label}</span>
    {selected.map(value => <input key={value} type="hidden" name={name} value={value} />)}
    <button type="button" ref={button} className="select-trigger" aria-haspopup="listbox" aria-expanded={open}
      aria-controls={open ? `${id}-list` : undefined} aria-labelledby={`${id}-label ${id}-value`} disabled={!options.length}
      onClick={() => open ? setOpen(false) : openList(current)} onKeyDown={event => {
        if (['ArrowDown', 'ArrowUp', 'Home', 'End'].includes(event.key)) {
          event.preventDefault();
          openList(event.key === 'Home' ? 0 : event.key === 'End' ? menuOptions.length - 1 : current);
        } else if (event.key.length === 1 && event.key !== ' ' && !event.altKey && !event.ctrlKey && !event.metaKey) {
          const result = selectAction(event.key, current, menuOptions.map(entry => entry.label));
          openList(result.active ?? current);
          typeahead.current = { text: result.typed ?? '', time: Date.now() };
        }
      }}><span id={`${id}-value`}>{multiple ? (chosen.length ? `Đã chọn ${chosen.length}` : 'Tất cả') : chosen[0]?.label ?? 'Chọn'}</span>
      <svg viewBox="0 0 16 16" width="16" height="16" aria-hidden="true"><path d="m4 6 4 4 4-4" fill="none" stroke="currentColor" strokeWidth="1.5" /></svg></button>
    {open && <ul id={`${id}-list`} ref={list} tabIndex={-1} className="select-options" role="listbox" aria-labelledby={`${id}-label`}
      aria-multiselectable={multiple || undefined} aria-activedescendant={`${id}-option-${active}`} onKeyDown={handleKeys}>
      {sections ? sections.map((section, index) => <li role="presentation" className="select-section" key={section.label}>
        <div className="select-heading" id={`${id}-group-${index}`}>{section.label}</div>
        <ul role="group" aria-labelledby={`${id}-group-${index}`}>{section.entries.map(renderOption)}</ul>
      </li>) : menuOptions.map(renderOption)}
    </ul>}
    {showChips && chosen.length > 0 && <div className="line filter-chips">{chosen.map(option => <button type="button" key={option.value}
      aria-label={`Bỏ ${option.label}`} onClick={() => { button.current?.focus(); choose(menuOptions.indexOf(option)); }}>{option.label} ×</button>)}</div>}
  </div>;
}
