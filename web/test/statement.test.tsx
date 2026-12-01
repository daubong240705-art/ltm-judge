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
  expect(html).toContain('<code>studentCode;qCode</code>');
  expect(html).toContain('&lt;img');
  expect(html).toContain('&lt;EXAM_PUBLIC_HOST&gt;:2208');
  expect(html).not.toMatch(/<(img|script|a)\b|203\.162\.10\.109|unused/);
  expect(html.match(/<button/g)).toHaveLength(2);
});

it('falls back to literal existing text and preserves data that is not a school IP', () => {
  const html = renderToStaticMarkup(<Statement fallback="**Cổng** 172.188.19.218:2208 → 1.2.3.4" ips={['172.188.19.218']} />);
  expect(html).toContain('**Cổng** &lt;EXAM_PUBLIC_HOST&gt;:2208 → 1.2.3.4');
});
