export const commentLimit = 5000;
export const threadLimit = 20000;
export const characterCount = (text: string) => [...text.trim()].length;

const formats = {
  bold: ['**', '**', 'chữ đậm'],
  code: ['`', '`', 'mã'],
  block: ['\n```\n', '\n```\n', 'mã'],
  link: ['[', '](https://example.com)', 'tên liên kết'],
};

export function formatComment(body: string, start: number, end: number, format: keyof typeof formats) {
  const [before, after, placeholder] = formats[format];
  const selection = body.slice(start, end) || placeholder;
  const text = body.slice(0, start) + before + selection + after + body.slice(end);
  const selectionStart = start + before.length;
  return { text, selectionStart, selectionEnd: selectionStart + selection.length };
}
