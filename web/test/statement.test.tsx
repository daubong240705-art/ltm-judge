import { renderToStaticMarkup } from 'react-dom/server';
import { expect, it } from 'vitest';
import { Statement } from '../components/Statement';

it('renders supported Markdown, keeps HTML and unsafe URLs inert, and redacts school IPs', () => {
  const html = renderToStaticMarkup(<Statement fallback="unused" markdown={[
    '### Giao thức', '', 'a. Gửi `studentCode;qCode`.', 'b. Đóng kết nối.', '',
    '<img src=x onerror=alert(1)> [bad](javascript:alert(1))', '',
    '```text', '203.162.10.109:2208 <script>alert(1)</script>', '```',
  ].join('\n')} />);
  expect(html).toContain('<ol type="a" start="1">');
  expect(html).toContain('<code class="inline-code">studentCode;qCode</code>.');
  expect(html).toContain('&lt;img');
  expect(html).toContain('&lt;EXAM_PUBLIC_HOST&gt;:2208');
  expect(html).not.toMatch(/<(img|script|a)\b|203\.162\.10\.109|unused/);
  expect(html.match(/<button/g)).toHaveLength(1);
});

it('renders notes after paragraphs and lists without enabling unsafe content', () => {
  const html = renderToStaticMarkup(<Statement fallback="" markdown={[
    'Nội dung', '> Ghi chú: `InputStream` nhận `a`, `b`.', '> <img src=x onerror=alert(1)> [x](javascript:alert)',
    'a. Đọc dữ liệu.', '> Nếu hòa, lấy mục đầu tiên.',
  ].join('\n')} />);
  expect(html).toContain('</p><blockquote><p>Ghi chú: <code class="inline-code">InputStream</code> nhận');
  expect(html).toContain('</ol><blockquote><p>Nếu hòa');
  expect(html).toContain('&lt;img');
  expect(html).not.toMatch(/<(img|script|a|button)\b|&gt; Ghi chú/);
});

it('falls back to literal existing text and preserves data that is not a school IP', () => {
  const html = renderToStaticMarkup(<Statement fallback="**Cổng** 172.188.19.218:2208 → 1.2.3.4" ips={['172.188.19.218']} />);
  expect(html).toContain('**Cổng** &lt;EXAM_PUBLIC_HOST&gt;:2208 → 1.2.3.4');
});

it('only makes HTTP(S) Markdown links clickable and never renders images', () => {
  const html = renderToStaticMarkup(<Statement fallback="" markdown={
    '[Tài liệu](https://example.test/path) [HTTP](http://example.test) [x](//example.test) [y](data:text/html,hi) ' +
    '[z](javascript:alert(1)) ![ảnh](https://example.test/image.png) <svg onload=alert(1)>'} />);
  expect(html.match(/<a /g)).toHaveLength(2);
  expect(html).toContain('href="https://example.test/path" target="_blank" rel="nofollow noopener noreferrer"');
  expect(html).not.toMatch(/<(img|svg)\b|href="(?:javascript|data|\/\/)/i);
});
