import { expect, it } from 'vitest';
import { workspace } from '../lib/files';

it('chấp nhận package Java và từ chối đường dẫn thoát, trùng tên, NUL và mã quá lớn', () => {
  const file = { path: 'TCP/Product.java', source: 'package TCP;' };
  const check = (files: (typeof file)[]) => workspace.safeParse({ files, mainClass: 'app.Main' }).success;
  expect(check([file])).toBe(true);
  expect(check([{ ...file, path: '../Main.java' }])).toBe(false);
  expect(check([file, { ...file, path: 'tcp/product.java' }])).toBe(false);
  expect(check([file, { ...file, path: 'TCP/Product.java/Main.java' }])).toBe(false);
  expect(check([{ ...file, source: '\0' }])).toBe(false);
  expect(check([{ ...file, source: 'ạ'.repeat(400_000) }])).toBe(false);
});
