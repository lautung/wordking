-- =========================================================================
-- V2__add_feature_tables.sql
-- WordKing V2: Learning Plans, Wordbooks, Idioms, Stats, Explore, and more
-- =========================================================================

-- =========================================================================
-- V1 Schema Updates: Add missing columns to existing tables
-- =========================================================================

-- words: add fields from PRD §8.2
ALTER TABLE words ADD COLUMN IF NOT EXISTS traditional VARCHAR(200);
ALTER TABLE words ADD COLUMN IF NOT EXISTS tags TEXT[] DEFAULT '{}';
ALTER TABLE words ADD COLUMN IF NOT EXISTS characters TEXT[] DEFAULT '{}';
ALTER TABLE words ADD COLUMN IF NOT EXISTS difficulty VARCHAR(20) DEFAULT 'MEDIUM';

-- user_progress: add memory_score, is_favorite, is_weak from PRD §7.2/§9.4
ALTER TABLE user_progress ADD COLUMN IF NOT EXISTS memory_score INT DEFAULT 0;
ALTER TABLE user_progress ADD COLUMN IF NOT EXISTS is_favorite BOOLEAN DEFAULT FALSE;
ALTER TABLE user_progress ADD COLUMN IF NOT EXISTS is_weak BOOLEAN DEFAULT FALSE;

CREATE INDEX IF NOT EXISTS idx_user_progress_favorite ON user_progress(user_id) WHERE is_favorite = TRUE;
CREATE INDEX IF NOT EXISTS idx_user_progress_weak ON user_progress(user_id) WHERE is_weak = TRUE;

-- =========================================================================
-- New V2 Tables
-- =========================================================================

-- 1. Learning Plans
CREATE TABLE learning_plans (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    plan_name       VARCHAR(100) NOT NULL,
    hsk_level       VARCHAR(20) NOT NULL,
    total_words     INT NOT NULL,
    words_completed INT DEFAULT 0,
    daily_goal      INT DEFAULT 20,
    started_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    deadline        TIMESTAMP WITH TIME ZONE,
    is_active       BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
CREATE INDEX idx_learning_plans_user_id ON learning_plans(user_id);
CREATE INDEX idx_learning_plans_active ON learning_plans(user_id) WHERE is_active = TRUE;

-- 2. Wordbooks
CREATE TABLE wordbooks (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(200) NOT NULL,
    description TEXT,
    type        VARCHAR(20) NOT NULL DEFAULT 'PERSONAL',
    icon_url    VARCHAR(500),
    is_default  BOOLEAN DEFAULT FALSE,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
CREATE INDEX idx_wordbooks_user_id ON wordbooks(user_id);
CREATE INDEX idx_wordbooks_type ON wordbooks(type);

-- 3. Idioms
CREATE TABLE idioms (
    id              BIGSERIAL PRIMARY KEY,
    chinese         VARCHAR(100) NOT NULL,
    pinyin          VARCHAR(200) NOT NULL,
    meaning         TEXT NOT NULL,
    example_cn      TEXT,
    example_en      TEXT,
    origin_story    TEXT,
    difficulty      VARCHAR(20) NOT NULL,
    audio_url       VARCHAR(500),
    is_today        BOOLEAN DEFAULT FALSE,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
CREATE INDEX idx_idioms_difficulty ON idioms(difficulty);
CREATE UNIQUE INDEX idx_idioms_is_today ON idioms(is_today) WHERE is_today = TRUE;

-- 4. Wordbook Items
CREATE TABLE wordbook_items (
    id          BIGSERIAL PRIMARY KEY,
    wordbook_id BIGINT NOT NULL REFERENCES wordbooks(id) ON DELETE CASCADE,
    item_type   VARCHAR(20) NOT NULL,
    item_id     BIGINT NOT NULL,
    added_at    TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE (wordbook_id, item_type, item_id)
);
CREATE INDEX idx_wordbook_items_wordbook_id ON wordbook_items(wordbook_id);
CREATE INDEX idx_wordbook_items_item ON wordbook_items(item_type, item_id);

-- 5. Study Settings
CREATE TABLE study_settings (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    daily_word_goal     INT DEFAULT 20,
    reminder_enabled    BOOLEAN DEFAULT TRUE,
    reminder_time       TIME DEFAULT '21:00',
    streak_protection   BOOLEAN DEFAULT TRUE,
    smart_reminder      BOOLEAN DEFAULT FALSE,
    current_streak      INT DEFAULT 0,
    longest_streak      INT DEFAULT 0,
    last_streak_date    DATE,
    updated_at          TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 6. Daily Stats
CREATE TABLE daily_stats (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    stat_date       DATE NOT NULL DEFAULT CURRENT_DATE,
    words_learned   INT DEFAULT 0,
    words_reviewed  INT DEFAULT 0,
    correct_count   INT DEFAULT 0,
    incorrect_count INT DEFAULT 0,
    minutes_studied INT DEFAULT 0,
    chat_sessions   INT DEFAULT 0,
    dictation_accuracy  DECIMAL(5,2) DEFAULT 0,
    tone_accuracy       DECIMAL(5,2) DEFAULT 0,
    writing_accuracy    DECIMAL(5,2) DEFAULT 0,
    listening_minutes   INT DEFAULT 0,
    UNIQUE (user_id, stat_date)
);
CREATE INDEX idx_daily_stats_user_date ON daily_stats(user_id, stat_date DESC);

-- 6b. Study Sessions
CREATE TABLE study_sessions (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    session_type    VARCHAR(20) NOT NULL,
    started_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    ended_at        TIMESTAMP WITH TIME ZONE,
    words_count     INT DEFAULT 0,
    correct_count   INT DEFAULT 0,
    wrong_count     INT DEFAULT 0,
    duration_seconds INT DEFAULT 0,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
CREATE INDEX idx_study_sessions_user_id ON study_sessions(user_id, started_at DESC);
CREATE INDEX idx_study_sessions_type ON study_sessions(user_id, session_type);

-- 7. Explore Collections
CREATE TABLE explore_collections (
    id          BIGSERIAL PRIMARY KEY,
    type        VARCHAR(20) NOT NULL,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    icon_url    VARCHAR(500),
    image_url   VARCHAR(500),
    difficulty  VARCHAR(20),
    sort_order  INT DEFAULT 0,
    is_active   BOOLEAN DEFAULT TRUE,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
CREATE INDEX idx_explore_collections_type ON explore_collections(type, sort_order) WHERE is_active = TRUE;

-- 8. Explore Items
CREATE TABLE explore_items (
    id              BIGSERIAL PRIMARY KEY,
    collection_id   BIGINT NOT NULL REFERENCES explore_collections(id) ON DELETE CASCADE,
    word_id         BIGINT REFERENCES words(id) ON DELETE SET NULL,
    title           VARCHAR(200),
    content         TEXT,
    content_cn      TEXT,
    sort_order      INT DEFAULT 0,
    estimated_time_minutes  INT,
    word_count              INT,
    related_wordbook_id     BIGINT REFERENCES wordbooks(id) ON DELETE SET NULL,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
CREATE INDEX idx_explore_items_collection ON explore_items(collection_id, sort_order);

-- 9. Badges
CREATE TABLE badges (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    icon_url    VARCHAR(500),
    criteria    VARCHAR(200),
    sort_order  INT DEFAULT 0,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 10. User Badges
CREATE TABLE user_badges (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    badge_id    BIGINT NOT NULL REFERENCES badges(id) ON DELETE CASCADE,
    earned_at   TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE (user_id, badge_id)
);
CREATE INDEX idx_user_badges_user_id ON user_badges(user_id);

-- 11. Character Data
CREATE TABLE character_data (
    id              BIGSERIAL PRIMARY KEY,
    character       VARCHAR(10) NOT NULL UNIQUE,
    pinyin          VARCHAR(200),
    meaning         TEXT,
    stroke_count    INT,
    stroke_order    JSONB,
    components      TEXT[],
    radical         VARCHAR(10),
    mnemonic        TEXT,
    audio_url       VARCHAR(500),
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
CREATE INDEX idx_character_data_pinyin ON character_data(pinyin);
CREATE INDEX idx_character_data_radical ON character_data(radical);

-- 12. User Notes
CREATE TABLE user_notes (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    noteable_type   VARCHAR(20) NOT NULL,
    noteable_id     BIGINT NOT NULL,
    content         TEXT NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
CREATE INDEX idx_user_notes_user_id ON user_notes(user_id);
CREATE INDEX idx_user_notes_noteable ON user_notes(noteable_type, noteable_id);

-- 13. Listen Playlists
CREATE TABLE listen_playlists (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(200) NOT NULL,
    type        VARCHAR(20) NOT NULL,
    wordbook_id BIGINT REFERENCES wordbooks(id) ON DELETE SET NULL,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
CREATE INDEX idx_listen_playlists_user_id ON listen_playlists(user_id);

-- 14. Listen Progress
CREATE TABLE listen_progress (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    playlist_id     BIGINT NOT NULL REFERENCES listen_playlists(id) ON DELETE CASCADE,
    current_index   INT DEFAULT 0,
    total_words     INT DEFAULT 0,
    completion_rate     DECIMAL(5,2) DEFAULT 0,
    skip_count          INT DEFAULT 0,
    replay_count        INT DEFAULT 0,
    favorite_count      INT DEFAULT 0,
    last_played_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE (user_id, playlist_id)
);
CREATE INDEX idx_listen_progress_user ON listen_progress(user_id);

-- 14b. Listen Settings
CREATE TABLE listen_settings (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    repeat_count    INT DEFAULT 1,
    playback_speed  DECIMAL(3,1) DEFAULT 1.0,
    auto_next       BOOLEAN DEFAULT TRUE,
    show_screen     BOOLEAN DEFAULT TRUE,
    background_play BOOLEAN DEFAULT FALSE,
    playback_order  VARCHAR(30) DEFAULT 'CN_THEN_EN',
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 15. Placement Tests
CREATE TABLE placement_tests (
    id               BIGSERIAL PRIMARY KEY,
    user_id          BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    determined_level VARCHAR(20) NOT NULL,
    score            INT,
    total_questions  INT DEFAULT 0,
    completed_at     TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
CREATE INDEX idx_placement_tests_user_id ON placement_tests(user_id);

-- 16. Weekly Reports
CREATE TABLE weekly_reports (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    week_start      DATE NOT NULL,
    week_end        DATE NOT NULL,
    study_days      INT DEFAULT 0,
    words_learned   INT DEFAULT 0,
    words_mastered  INT DEFAULT 0,
    weakest_skill   VARCHAR(50),
    best_skill      VARCHAR(50),
    hardest_words   JSONB,
    suggested_goal  INT,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE (user_id, week_start)
);
CREATE INDEX idx_weekly_reports_user ON weekly_reports(user_id, week_start DESC);
