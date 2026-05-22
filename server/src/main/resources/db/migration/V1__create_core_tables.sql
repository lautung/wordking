-- Users
CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    display_name    VARCHAR(100) NOT NULL,
    native_language VARCHAR(10)  DEFAULT 'en',
    level           VARCHAR(20)  DEFAULT 'BEGINNER',
    avatar_url      VARCHAR(500),
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Words / vocabulary
CREATE TABLE words (
    id          BIGSERIAL PRIMARY KEY,
    chinese     VARCHAR(100) NOT NULL,
    pinyin      VARCHAR(200) NOT NULL,
    english     VARCHAR(500) NOT NULL,
    level       VARCHAR(20)  NOT NULL,   -- HSK1-6
    category    VARCHAR(100),
    audio_url   VARCHAR(500),
    example_cn  TEXT,
    example_en  TEXT,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- User learning progress (spaced repetition)
CREATE TABLE user_progress (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    word_id         BIGINT NOT NULL REFERENCES words(id) ON DELETE CASCADE,
    familiarity     SMALLINT DEFAULT 0,  -- 0-5 scale
    last_reviewed   TIMESTAMP WITH TIME ZONE,
    next_review     TIMESTAMP WITH TIME ZONE,
    review_count    INT DEFAULT 0,
    correct_count   INT DEFAULT 0,
    UNIQUE (user_id, word_id)
);

-- Scenarios for role-play practice
CREATE TABLE scenarios (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    difficulty  VARCHAR(20) NOT NULL,  -- BEGINNER / INTERMEDIATE / ADVANCED
    icon_url    VARCHAR(500),
    system_prompt TEXT,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Chat sessions (free chat or scenario-based)
CREATE TABLE chat_sessions (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    mode         VARCHAR(20) NOT NULL,  -- FREE / SCENARIO
    scenario_id  BIGINT REFERENCES scenarios(id),
    started_at   TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    ended_at     TIMESTAMP WITH TIME ZONE
);

-- Individual chat messages
CREATE TABLE chat_messages (
    id          BIGSERIAL PRIMARY KEY,
    session_id  BIGINT NOT NULL REFERENCES chat_sessions(id) ON DELETE CASCADE,
    role        VARCHAR(20) NOT NULL,   -- USER / ASSISTANT / SYSTEM
    content     TEXT NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_user_progress_user_id ON user_progress(user_id);
CREATE INDEX idx_user_progress_next_review ON user_progress(next_review);
CREATE INDEX idx_chat_sessions_user_id ON chat_sessions(user_id);
CREATE INDEX idx_chat_messages_session_id ON chat_messages(session_id);
CREATE INDEX idx_words_level ON words(level);
