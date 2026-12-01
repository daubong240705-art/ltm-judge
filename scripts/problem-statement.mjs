export function statementFields(meta) {
  return {
    task: meta.statement_normalized ?? meta.statement ?? meta.task,
    statementMarkdown: typeof meta.statementMarkdown === 'string' && meta.statementMarkdown.trim() ? meta.statementMarkdown : undefined,
  };
}
