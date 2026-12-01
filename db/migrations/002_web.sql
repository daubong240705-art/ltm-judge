ALTER TABLE users ADD COLUMN username text, ADD COLUMN username_key text UNIQUE,
    ADD COLUMN password_hash text, ADD COLUMN student_code text,
    ADD COLUMN role text NOT NULL DEFAULT 'user' CHECK (role IN ('user','admin')),
    ADD COLUMN locked_at timestamptz, ADD COLUMN created_at timestamptz NOT NULL DEFAULT now(),
    ADD COLUMN updated_at timestamptz NOT NULL DEFAULT now(),
    ADD CHECK (student_code ~ '^[A-Za-z0-9]{1,64}$'),
    ADD CHECK ((username IS NULL AND username_key IS NULL AND password_hash IS NULL) OR
               (username IS NOT NULL AND username_key IS NOT NULL AND password_hash IS NOT NULL));

CREATE TABLE sessions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(), token_hash text NOT NULL UNIQUE,
    user_id uuid NOT NULL REFERENCES users ON DELETE CASCADE,
    created_at timestamptz NOT NULL DEFAULT now(), expires_at timestamptz NOT NULL, revoked_at timestamptz
);
CREATE INDEX sessions_user ON sessions (user_id, revoked_at);
CREATE INDEX sessions_expiry ON sessions (expires_at);

CREATE TABLE settings (
    key text PRIMARY KEY CHECK (key = 'registrationEnabled'),
    value jsonb NOT NULL CHECK (jsonb_typeof(value) = 'boolean'),
    updated_by uuid REFERENCES users, updated_at timestamptz NOT NULL DEFAULT now()
);

ALTER TABLE problem_versions ADD COLUMN status text NOT NULL DEFAULT 'draft' CHECK (status IN ('draft','verified','published')),
    ADD COLUMN title text, ADD COLUMN variant text, ADD COLUMN port integer CHECK (port BETWEEN 1 AND 65535),
    ADD COLUMN difficulty text CHECK (difficulty IN ('easy','medium','hard')),
    ADD COLUMN content jsonb NOT NULL DEFAULT '{}',
    ADD CHECK (status = 'draft' OR (title IS NOT NULL AND variant IS NOT NULL AND port IS NOT NULL));
CREATE INDEX problem_catalog ON problem_versions (status, variant, difficulty);

CREATE TABLE drafts (
    user_id uuid NOT NULL REFERENCES users ON DELETE CASCADE,
    problem_version_id uuid NOT NULL REFERENCES problem_versions,
    files jsonb NOT NULL CHECK (jsonb_typeof(files) = 'array'), main_class text,
    updated_at timestamptz NOT NULL DEFAULT now(), PRIMARY KEY (user_id, problem_version_id)
);

CREATE TABLE rate_limits (
    scope text NOT NULL, subject text NOT NULL, window_start timestamptz NOT NULL,
    hits integer NOT NULL CHECK (hits > 0), PRIMARY KEY (scope, subject, window_start)
);
CREATE INDEX rate_limits_expiry ON rate_limits (window_start);
CREATE UNIQUE INDEX submission_in_progress ON submissions (user_id) WHERE status IN ('pending','running');
