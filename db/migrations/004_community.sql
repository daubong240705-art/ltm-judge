CREATE TABLE comments (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    problem_id uuid NOT NULL REFERENCES problems,
    user_id uuid NOT NULL REFERENCES users,
    parent_id uuid,
    body text NOT NULL CHECK (char_length(body) <= 5000),
    has_spoiler boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL DEFAULT now(),
    edited_at timestamptz,
    deleted_at timestamptz,
    UNIQUE (problem_id, id),
    FOREIGN KEY (problem_id, parent_id) REFERENCES comments (problem_id, id)
);

CREATE TABLE forum_threads (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    category text NOT NULL CHECK (category IN ('announcements','exam-prep','questions','sharing')),
    title text NOT NULL CHECK (char_length(title) BETWEEN 5 AND 150),
    body text NOT NULL CHECK (char_length(body) <= 20000),
    user_id uuid NOT NULL REFERENCES users,
    pinned boolean NOT NULL DEFAULT false,
    locked boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL DEFAULT now(),
    last_activity_at timestamptz NOT NULL DEFAULT now(),
    edited_at timestamptz,
    deleted_at timestamptz,
    seed_key text UNIQUE
);
CREATE INDEX forum_threads_active ON forum_threads (pinned DESC, last_activity_at DESC, id DESC) WHERE deleted_at IS NULL;
CREATE INDEX forum_threads_category ON forum_threads (category, pinned DESC, last_activity_at DESC, id DESC) WHERE deleted_at IS NULL;

CREATE TABLE forum_posts (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    thread_id uuid NOT NULL REFERENCES forum_threads,
    user_id uuid NOT NULL REFERENCES users,
    parent_id uuid,
    body text NOT NULL CHECK (char_length(body) <= 5000),
    created_at timestamptz NOT NULL DEFAULT now(),
    edited_at timestamptz,
    deleted_at timestamptz,
    UNIQUE (thread_id, id),
    FOREIGN KEY (thread_id, parent_id) REFERENCES forum_posts (thread_id, id)
);
CREATE INDEX comments_discussion ON comments (problem_id, parent_id, created_at, id);
CREATE INDEX forum_posts_discussion ON forum_posts (thread_id, parent_id, created_at, id);

CREATE TABLE notifications (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES users ON DELETE CASCADE,
    actor_id uuid NOT NULL REFERENCES users,
    kind text NOT NULL CHECK (kind IN ('reply','mention')),
    ref_type text NOT NULL CHECK (ref_type IN ('comment','thread','post')),
    ref uuid NOT NULL,
    read_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    UNIQUE (user_id, ref_type, ref)
);
CREATE INDEX notifications_recent ON notifications (user_id, created_at DESC, id DESC);
CREATE INDEX notifications_unread ON notifications (user_id) WHERE read_at IS NULL;
