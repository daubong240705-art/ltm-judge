import { defineConfig } from 'vitest/config';
import { fileURLToPath } from 'node:url';
import ts from 'typescript';

export default defineConfig({
  esbuild: false,
  resolve: { preserveSymlinks: true, alias: { '@': fileURLToPath(new URL('.', import.meta.url)) } },
  plugins: [{
    name: 'typescript-unit-tests',
    enforce: 'pre',
    transform(source, id) {
      if (/\.tsx?$/.test(id) && !id.includes('node_modules')) return ts.transpileModule(source, {
        compilerOptions: { jsx: ts.JsxEmit.ReactJSX, module: ts.ModuleKind.ESNext, target: ts.ScriptTarget.ES2022 },
        fileName: id,
      }).outputText;
    },
  }],
  test: { pool: 'threads', maxWorkers: 2 },
});
