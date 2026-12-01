import { expect, it } from 'vitest';
import { statementFields } from '../../scripts/problem-statement.mjs';

it('preserves statementMarkdown in the JSON content sent to PostgreSQL', () => {
  const meta = { statement: 'Đề cũ', statement_normalized: 'Đề chuẩn hóa', statementMarkdown: 'a. Gửi `MSV;qCode`.\n' };
  expect(JSON.parse(JSON.stringify(statementFields(meta)))).toEqual({ task: meta.statement_normalized, statementMarkdown: meta.statementMarkdown });
});

it('keeps the existing statement when Markdown is missing or blank', () => {
  expect(JSON.parse(JSON.stringify(statementFields({ statement: 'Đề cũ', statementMarkdown: ' ' })))).toEqual({ task: 'Đề cũ' });
});
