import { createElement, Fragment } from 'react';
import { CopyCode } from './CopyCode';

const fence = /^\s*(`{3,}|~{3,})[\w-]*\s*$/;
const heading = /^(#{1,4})[ \t]+(.+)$/;
const quote = /^ {0,3}>[ \t]?(.*)$/;
const listItem = /^\s*([-*+]|\d+[.)]|[a-z][.)])[ \t]+(.+)$/;
const listKind = (marker: string) => /^[a-z]/.test(marker) ? 'alpha' : /^\d/.test(marker) ? 'number' : 'bullet';

function inline(text: string, emphasis = true): React.ReactNode[] {
  const pattern = emphasis ? /(`+)([^\n]+?)\1(?!`)|(!?)\[([^\]\n]+)\]\(([^\s)]+)\)|\*\*([^*\n]+)\*\*|\*([^*\n]+)\*/g : /(`+)([^\n]+?)\1(?!`)/g;
  const nodes: React.ReactNode[] = [];
  let offset = 0;
  for (const match of text.matchAll(pattern)) {
    const index = match.index;
    nodes.push(text.slice(offset, index));
    if (match[2] !== undefined) nodes.push(<code className="inline-code" key={index}>{match[2]}</code>);
    else if (match[4] !== undefined) {
      let url: URL | undefined;
      if (!match[3] && /^https?:\/\//i.test(match[5])) {
        try { url = new URL(match[5]); } catch { url = undefined; }
      }
      nodes.push(url ? <a key={index} href={url.href} target="_blank" rel="nofollow noopener noreferrer">{match[4]}</a> : match[0]);
    } else nodes.push(match[6] ? <strong key={index}>{inline(match[6], false)}</strong> : <em key={index}>{inline(match[7], false)}</em>);
    offset = index + match[0].length;
  }
  nodes.push(text.slice(offset));
  return nodes;
}

function redact(text: string, extra: string[]) {
  const schoolIps = new Set(['172.188.19.218', '203.162.10.109', ...extra]);
  return text.replace(/\b(?:\d{1,3}\.){3}\d{1,3}\b/g, address => schoolIps.has(address) ? '<EXAM_PUBLIC_HOST>' : address);
}

export function Markdown({ markdown, quoteDepth = 0 }: { markdown: string; quoteDepth?: number }) {
  const blocks: React.ReactNode[] = [];
  const lines = markdown.replace(/\r\n?/g, '\n').split('\n');
  for (let index = 0; index < lines.length;) {
    const key = index;
    const line = lines[index++];
    if (!line.trim()) continue;
    const opener = line.match(fence);
    const title = line.match(heading);
    const item = line.match(listItem);
    if (opener) {
      const closing = new RegExp(`^\\s*${opener[1][0]}{${opener[1].length},}\\s*$`);
      const code = [];
      while (index < lines.length && !closing.test(lines[index])) code.push(lines[index++]);
      if (index < lines.length) index++;
      blocks.push(<CopyCode block key={key} value={code.join('\n')} />);
    } else if (quoteDepth < 8 && quote.test(line)) {
      const quoted = [line.match(quote)![1]];
      while (index < lines.length && quote.test(lines[index])) quoted.push(lines[index++].match(quote)![1]);
      blocks.push(<blockquote key={key}><Markdown markdown={quoted.join('\n')} quoteDepth={quoteDepth + 1} /></blockquote>);
    } else if (title) {
      blocks.push(createElement(`h${Math.min(6, title[1].length + 2)}`, { key }, ...inline(title[2])));
    } else if (item) {
      const kind = listKind(item[1]);
      const items = [];
      for (let entry: RegExpMatchArray | null = item; entry;) {
        const entryKey = index;
        const text = [entry[2]];
        while (index < lines.length && lines[index].trim() && !listItem.test(lines[index]) && !fence.test(lines[index]) && !heading.test(lines[index]) && !quote.test(lines[index])) text.push(lines[index++].trim());
        items.push(<li key={entryKey}>{inline(text.join('\n'))}</li>);
        while (index < lines.length && !lines[index].trim()) index++;
        entry = lines[index]?.match(listItem) ?? null;
        if (!entry || listKind(entry[1]) !== kind) break;
        index++;
      }
      blocks.push(kind === 'bullet' ? <ul key={key}>{items}</ul> : <ol key={key} type={kind === 'alpha' ? 'a' : '1'} start={kind === 'alpha' ? item[1].charCodeAt(0) - 96 : parseInt(item[1], 10)}>{items}</ol>);
    } else {
      const paragraph = [line];
      while (index < lines.length && lines[index].trim() && !heading.test(lines[index]) && !fence.test(lines[index]) && !listItem.test(lines[index]) && !quote.test(lines[index])) paragraph.push(lines[index++]);
      blocks.push(<p key={key}>{inline(paragraph.join('\n'))}</p>);
    }
  }
  return <Fragment>{blocks}</Fragment>;
}

export function Statement({ markdown, fallback, ips = [] }: { markdown?: string; fallback: string; ips?: string[] }) {
  return markdown?.trim() ? <Markdown markdown={redact(markdown, ips)} /> : <p className="statement-text">{redact(fallback, ips)}</p>;
}
