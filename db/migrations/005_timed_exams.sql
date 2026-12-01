CREATE TABLE exams (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES users,
    started_at timestamptz NOT NULL,
    ends_at timestamptz NOT NULL CHECK (ends_at = started_at + interval '60 minutes'),
    finished_at timestamptz,
    status text NOT NULL DEFAULT 'active' CHECK (status IN ('active','submitted','expired')),
    score integer NOT NULL DEFAULT 0 CHECK (score IN (0,2,4,6,8,10)),
    CHECK ((status = 'active') = (finished_at IS NULL)),
    CHECK (finished_at BETWEEN started_at AND ends_at),
    CHECK (status <> 'expired' OR finished_at = ends_at)
);
CREATE UNIQUE INDEX exams_one_active ON exams (user_id) WHERE status='active';
CREATE INDEX exams_owner_history ON exams (user_id,started_at DESC,id DESC);

CREATE TABLE exam_problems (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    exam_id uuid NOT NULL REFERENCES exams,
    position integer NOT NULL CHECK (position BETWEEN 1 AND 5),
    problem_version_id uuid NOT NULL REFERENCES problem_versions,
    q_code text NOT NULL UNIQUE CHECK (q_code ~ '^[A-Za-z0-9]{8}$'),
    first_ac_at timestamptz,
    UNIQUE (exam_id,position),
    UNIQUE (exam_id,problem_version_id),
    UNIQUE (id,problem_version_id,q_code)
);
ALTER TABLE attempts ADD COLUMN exam_problem_id uuid,
    ADD FOREIGN KEY (exam_problem_id,problem_version_id,q_code) REFERENCES exam_problems (id,problem_version_id,q_code);
CREATE INDEX attempts_exam_history ON attempts (exam_problem_id,started_at DESC,id DESC) WHERE exam_problem_id IS NOT NULL;
