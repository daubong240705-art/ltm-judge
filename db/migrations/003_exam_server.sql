CREATE TABLE attempts (
    id uuid PRIMARY KEY,
    user_id uuid NOT NULL REFERENCES users,
    problem_version_id uuid NOT NULL REFERENCES problem_versions,
    q_code text NOT NULL,
    verdict text NOT NULL CHECK (verdict IN ('AC','WA','Protocol Error','Format Error','TLE','Connection Error','Judge Error')),
    input_text text NOT NULL,
    expected_text text NOT NULL,
    submitted_text text NOT NULL,
    events jsonb NOT NULL CHECK (jsonb_typeof(events) = 'array'),
    client_ip inet NOT NULL,
    started_at timestamptz NOT NULL,
    finished_at timestamptz NOT NULL CHECK (finished_at >= started_at)
);
CREATE INDEX attempts_owner_history ON attempts (user_id, started_at DESC, id DESC);
CREATE INDEX exam_q_code ON user_problem_state (q_code);
ALTER TABLE user_problem_state ADD COLUMN last_attempt_at timestamptz;
DROP TABLE jobs, submission_files, submission_results, drafts, submissions;
