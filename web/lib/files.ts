import { z } from 'zod';

export type SourceFile = { path: string; source: string };
export type Workspace = { files: SourceFile[]; mainClass: string };
export const blankWorkspace: Workspace = { files: [{ path: 'Main.java', source: '' }], mainClass: '' };
export const validPath = (path: string) => path.length <= 240 && path.endsWith('.java') && path.split('/').every(
  part => /^[\p{L}\p{N}_$-][\p{L}\p{N}_$. -]*$/u.test(part) && !/[. ]$/.test(part),
);
export const uuid = z.string().uuid();
export const workspace = z.object({
  files: z.array(z.object({ path: z.string().refine(validPath), source: z.string().refine(source => !source.includes('\0')) })).min(1).max(128),
  mainClass: z.string().max(240).regex(/^(?:[\p{L}_$][\p{L}\p{N}_$]*(?:\.[\p{L}_$][\p{L}\p{N}_$]*)*)?$/u),
}).refine(({ files }) => {
  const paths = new Set(files.map(file => file.path.toLowerCase()));
  const encoder = new TextEncoder();
  return paths.size === files.length && [...paths].every(path => {
    const parts = path.split('/');
    return !parts.some((_, index) => index > 0 && paths.has(parts.slice(0, index).join('/')));
  }) && files.reduce((sum, file) => sum + encoder.encode(file.source).length, 0) <= 1048576;
});
