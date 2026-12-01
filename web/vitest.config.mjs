import { defineConfig } from 'vitest/config';
import { stripTypeScriptTypes } from 'node:module';

export default defineConfig({
  esbuild: false,
  resolve: { preserveSymlinks: true },
  plugins: [{
    name: 'typescript-unit-tests',
    enforce: 'pre',
    transform(source, id) {
      if (id.endsWith('.ts') && !id.includes('node_modules')) return stripTypeScriptTypes(source);
    },
  }],
  test: { pool: 'threads', maxWorkers: 2 },
});
