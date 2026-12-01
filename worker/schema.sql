CREATE TABLE users (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid()
);

CREATE TABLE problems (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    slug text NOT NULL UNIQUE
);

CREATE TABLE problem_versions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    problem_id uuid NOT NULL REFERENCES problems,
    version integer NOT NULL CHECK (version > 0),
    UNIQUE (problem_id, version)
);

CREATE TABLE submissions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES users,
    problem_version_id uuid NOT NULL REFERENCES problem_versions,
    mode text NOT NULL CHECK (mode IN ('run', 'submit')),
    main_class text,
    student_code_snapshot text NOT NULL,
    q_code_snapshot text NOT NULL,
    active_generation integer NOT NULL DEFAULT 1 CHECK (active_generation > 0),
    completed_generation integer CHECK (completed_generation BETWEEN 1 AND active_generation),
    status text NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'running', 'done', 'failed')),
    verdict text,
    passed integer,
    total integer,
    elapsed_ms integer,
    compile_summary jsonb,
    created_at timestamptz NOT NULL DEFAULT now(),
    finished_at timestamptz
);
CREATE INDEX submission_history ON submissions (user_id, created_at, id);
CREATE INDEX submission_version_history ON submissions (problem_version_id, created_at);

CREATE TABLE submission_files (
    submission_id uuid NOT NULL REFERENCES submissions ON DELETE CASCADE,
    relative_path text NOT NULL,
    path_key text NOT NULL,
    source text NOT NULL,
    byte_size integer NOT NULL CHECK (byte_size = octet_length(source) AND byte_size <= 1048576),
    PRIMARY KEY (submission_id, path_key)
);

CREATE TABLE jobs (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    submission_id uuid NOT NULL REFERENCES submissions,
    generation integer NOT NULL CHECK (generation > 0),
    status text NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'running', 'done', 'failed')),
    attempt_count integer NOT NULL DEFAULT 0 CHECK (attempt_count >= 0),
    claim_token uuid,
    lease_until timestamptz,
    available_at timestamptz NOT NULL DEFAULT now(),
    created_at timestamptz NOT NULL DEFAULT now(),
    started_at timestamptz,
    finished_at timestamptz,
    last_error_code text,
    UNIQUE (submission_id, generation),
    CHECK ((status = 'running') = (claim_token IS NOT NULL AND lease_until IS NOT NULL))
);
CREATE INDEX job_pending ON jobs (available_at, created_at, id) WHERE status = 'pending';
CREATE INDEX job_expired ON jobs (lease_until) WHERE status = 'running';

CREATE TABLE submission_results (
    submission_id uuid NOT NULL,
    generation integer NOT NULL,
    ordinal integer NOT NULL CHECK (ordinal > 0),
    visibility text NOT NULL CHECK (visibility IN ('public', 'hidden')),
    verdict text NOT NULL,
    elapsed_ms integer NOT NULL,
    diagnostic_code text NOT NULL,
    public_debug jsonb,
    PRIMARY KEY (submission_id, generation, ordinal),
    FOREIGN KEY (submission_id, generation) REFERENCES jobs (submission_id, generation),
    CHECK (visibility = 'public' OR public_debug IS NULL)
);

CREATE TABLE user_problem_state (
    user_id uuid NOT NULL REFERENCES users,
    problem_id uuid NOT NULL REFERENCES problems,
    q_code text NOT NULL,
    is_accepted boolean NOT NULL DEFAULT false,
    attempt_count integer NOT NULL DEFAULT 0,
    best_score numeric NOT NULL DEFAULT 0,
    is_favorite boolean NOT NULL DEFAULT false,
    needs_review boolean NOT NULL DEFAULT false,
    first_accepted_at timestamptz,
    updated_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, problem_id),
    UNIQUE (user_id, q_code)
);
