# WordKing Database Design V2

## Existing Tables (V1) — Updated

6 core tables in `V1__create_core_tables.sql`:

- `users` — user accounts (email, password_hash, display_name, native_language, level, avatar_url)
- `words` — vocabulary dictionary (chinese, pinyin, english, level, category, audio_url, example_cn, example_en) **+ new columns: traditional, tags, characters, difficulty**
- `user_progress` — per-word learning status (familiarity 0-5, review scheduling, correct/review counts) **+ new columns: memory_score, is_favorite, is_weak**
- `scenarios` — AI chat scenario templates (title, difficulty, system_prompt)
- `chat_sessions` — AI chat session records (user_id, mode, scenario_id)
- `chat_messages` — chat message history (session_id, role, content)

ALTER TABLE IS needed for `words` and `user_progress` to add fields required by PRD features (favorites, weak words, traditional characters, tags, difficulty, memory score).

---

## New Tables (V2) — 18 tables

| # | Table | Purpose |
|---|-------|---------|
| 1 | `learning_plans` | Active HSK learning plan per user |
| 2 | `wordbooks` | Personal & curated wordbook containers |
| 3 | `wordbook_items` | Words/idioms in wordbooks (polymorphic) |
| 4 | `idioms` | 成语 dictionary |
| 5 | `study_settings` | Daily goal, reminder, streak config |
| 6 | `daily_stats` | Daily learning activity counters |
| 6b | `study_sessions` | Individual study session tracking |
| 7 | `explore_collections` | Explore tab content (wordbooks, readings, dialogues) |
| 8 | `explore_items` | Items within explore collections |
| 9 | `badges` | Achievement definitions |
| 10 | `user_badges` | User earned badges |
| 11 | `character_data` | Stroke order, radicals, components |
| 12 | `user_notes` | Personal study notes (polymorphic) |
| 13 | `listen_playlists` | Audio playlist definitions |
| 14 | `listen_progress` | Playback position per playlist |
| 14b | `listen_settings` | Per-user listen mode configuration |
| 15 | `placement_tests` | Placement test results |
| 16 | `weekly_reports` | Weekly learning summary |

---

### 1. learning_plans

Tracks which HSK level plan a user is currently on.

Learn Home screen shows: "HSK 1 Starter", "128 / 150 words", "6 days left".

Users can change plans (set old `is_active = false`, insert new).

```sql
CREATE TABLE learning_plans (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    plan_name       VARCHAR(100) NOT NULL,       -- 'HSK 1 Starter', 'Travel Chinese'
    hsk_level       VARCHAR(20) NOT NULL,         -- 'HSK1' through 'HSK6'
    total_words     INT NOT NULL,                 -- target word count (e.g. 150)
    words_completed INT DEFAULT 0,                -- words finished so far
    daily_goal      INT DEFAULT 20,               -- 10, 20, 30, or 50
    started_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    deadline        TIMESTAMP WITH TIME ZONE,     -- computed from total_words / daily_goal
    is_active       BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_learning_plans_user_id ON learning_plans(user_id);
CREATE INDEX idx_learning_plans_active ON learning_plans(user_id) WHERE is_active = TRUE;
```

---

### 2. wordbooks

User-created or system-curated wordbook containers.

Supports both the "Wordbook" tool (personal) and "Popular Wordbooks" in Explore (curated).

```sql
CREATE TABLE wordbooks (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT REFERENCES users(id) ON DELETE CASCADE,  -- NULL for curated
    name        VARCHAR(200) NOT NULL,
    description TEXT,
    type        VARCHAR(20) NOT NULL DEFAULT 'PERSONAL',  -- PERSONAL / CURATED
    icon_url    VARCHAR(500),
    is_default  BOOLEAN DEFAULT FALSE,     -- user's default "Favorites" wordbook
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_wordbooks_user_id ON wordbooks(user_id);
CREATE INDEX idx_wordbooks_type ON wordbooks(type);
```

---

### 3. wordbook_items

Join table for words/idioms in wordbooks. Polymorphic: supports both WORD and IDIOM items.

```sql
CREATE TABLE wordbook_items (
    id          BIGSERIAL PRIMARY KEY,
    wordbook_id BIGINT NOT NULL REFERENCES wordbooks(id) ON DELETE CASCADE,
    item_type   VARCHAR(20) NOT NULL,    -- 'WORD' or 'IDIOM'
    item_id     BIGINT NOT NULL,         -- FK to words.id or idioms.id
    added_at    TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE (wordbook_id, item_type, item_id)
);

CREATE INDEX idx_wordbook_items_wordbook_id ON wordbook_items(wordbook_id);
CREATE INDEX idx_wordbook_items_item ON wordbook_items(item_type, item_id);
```

---

### 4. idioms

Chinese idioms (成语/俗语) dictionary. Separate from `words` because idioms have fundamentally different attributes (four-character compound meanings, origin stories).

"Today's idiom" feature uses `is_today` flag with a partial unique index.

```sql
CREATE TABLE idioms (
    id              BIGSERIAL PRIMARY KEY,
    chinese         VARCHAR(100) NOT NULL,     -- e.g. '马马虎虎'
    pinyin          VARCHAR(200) NOT NULL,
    meaning         TEXT NOT NULL,             -- English meaning
    example_cn      TEXT,                      -- example sentence in Chinese
    example_en      TEXT,                      -- example sentence translation
    origin_story    TEXT,                      -- historical background
    difficulty      VARCHAR(20) NOT NULL,      -- BEGINNER / INTERMEDIATE / ADVANCED
    audio_url       VARCHAR(500),
    is_today        BOOLEAN DEFAULT FALSE,     -- flag for "Today's idiom" (one at a time)
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_idioms_difficulty ON idioms(difficulty);
CREATE UNIQUE INDEX idx_idioms_is_today ON idioms(is_today) WHERE is_today = TRUE;
```

---

### 5. study_settings

Per-user study configuration. One row per user. Combines daily goal, reminders, and streak tracking.

Goal & Reminder screen always reads/writes these fields together.

```sql
CREATE TABLE study_settings (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    daily_word_goal     INT DEFAULT 20,             -- 10, 20, 30, or 50
    reminder_enabled    BOOLEAN DEFAULT TRUE,
    reminder_time       TIME DEFAULT '21:00',        -- e.g. 9:00 PM
    streak_protection   BOOLEAN DEFAULT TRUE,
    smart_reminder      BOOLEAN DEFAULT FALSE,       -- adaptive reminder before bedtime
    current_streak      INT DEFAULT 0,
    longest_streak      INT DEFAULT 0,
    last_streak_date    DATE,                        -- last day user met their goal
    updated_at          TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
```

---

### 6. daily_stats

Daily learning activity counters. One row per user per day.

Profile stats screen: "Seen 312, Learned 241, Mastered 198, Streak 12".

```sql
CREATE TABLE daily_stats (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    stat_date       DATE NOT NULL DEFAULT CURRENT_DATE,
    words_learned   INT DEFAULT 0,      -- new words studied that day
    words_reviewed  INT DEFAULT 0,      -- review sessions completed
    correct_count   INT DEFAULT 0,
    incorrect_count INT DEFAULT 0,
    minutes_studied INT DEFAULT 0,
    chat_sessions   INT DEFAULT 0,      -- AI tutor sessions that day
    dictation_accuracy  DECIMAL(5,2) DEFAULT 0,    -- percentage
    tone_accuracy       DECIMAL(5,2) DEFAULT 0,
    writing_accuracy    DECIMAL(5,2) DEFAULT 0,
    listening_minutes   INT DEFAULT 0,
    UNIQUE (user_id, stat_date)
);

CREATE INDEX idx_daily_stats_user_date ON daily_stats(user_id, stat_date DESC);
```

---

### 6b. study_sessions

Individual study session tracking per user. Each time a user starts a learning activity, a session row is created.

```sql
CREATE TABLE study_sessions (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    session_type    VARCHAR(20) NOT NULL,      -- LEARN / REVIEW / DICTATION / WRITING / LISTEN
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
```

---

### 7. explore_collections

Curated content for the Explore tab: wordbooks, short readings, and real dialogues.

Three types map to three horizontal scroll rows in Explore screen.

```sql
CREATE TABLE explore_collections (
    id          BIGSERIAL PRIMARY KEY,
    type        VARCHAR(20) NOT NULL,      -- WORDBOOK / READING / DIALOGUE
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    icon_url    VARCHAR(500),
    image_url   VARCHAR(500),
    difficulty  VARCHAR(20),               -- BEGINNER / INTERMEDIATE / ADVANCED (nullable for wordbooks)
    sort_order  INT DEFAULT 0,
    is_active   BOOLEAN DEFAULT TRUE,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_explore_collections_type ON explore_collections(type, sort_order) WHERE is_active = TRUE;
```

---

### 8. explore_items

Items within an explore collection.

For WORDBOOK: references `words.id`. For READING/DIALOGUE: inline text content.

```sql
CREATE TABLE explore_items (
    id              BIGSERIAL PRIMARY KEY,
    collection_id   BIGINT NOT NULL REFERENCES explore_collections(id) ON DELETE CASCADE,
    word_id         BIGINT REFERENCES words(id) ON DELETE SET NULL,  -- for WORDBOOK type
    title           VARCHAR(200),
    content         TEXT,                   -- reading/dialogue body text
    content_cn      TEXT,                   -- Chinese version
    sort_order      INT DEFAULT 0,
    estimated_time_minutes  INT,                   -- reading time estimate
    word_count              INT,                   -- vocabulary count in this item
    related_wordbook_id     BIGINT REFERENCES wordbooks(id) ON DELETE SET NULL,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_explore_items_collection ON explore_items(collection_id, sort_order);
```

---

### 9. badges

Achievement/badge definitions. Admin-seeded data.

```sql
CREATE TABLE badges (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    icon_url    VARCHAR(500),
    criteria    VARCHAR(200),              -- human-readable unlock condition
    sort_order  INT DEFAULT 0,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
```

---

### 10. user_badges

Which badges a user has earned.

```sql
CREATE TABLE user_badges (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    badge_id    BIGINT NOT NULL REFERENCES badges(id) ON DELETE CASCADE,
    earned_at   TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE (user_id, badge_id)
);

CREATE INDEX idx_user_badges_user_id ON user_badges(user_id);
```

---

### 11. character_data

Chinese character stroke order, radical/component data for writing practice.

Character Writing screen: character, components (女 + 子 = 好), stroke order, pinyin/meaning.

```sql
CREATE TABLE character_data (
    id              BIGSERIAL PRIMARY KEY,
    character       VARCHAR(10) NOT NULL UNIQUE,
    pinyin          VARCHAR(200),
    meaning         TEXT,
    stroke_count    INT,
    stroke_order    JSONB,                          -- array of stroke paths/steps
    components      TEXT[],                         -- e.g. ARRAY['女','子']
    radical         VARCHAR(10),                    -- primary radical
    mnemonic        TEXT,                           -- memory aid or etymology
    audio_url       VARCHAR(500),
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_character_data_pinyin ON character_data(pinyin);
CREATE INDEX idx_character_data_radical ON character_data(radical);
```

---

### 12. user_notes

User personal notes on words, idioms, or other content. Polymorphic `(noteable_type, noteable_id)`.

```sql
CREATE TABLE user_notes (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    noteable_type   VARCHAR(20) NOT NULL,    -- 'WORD', 'IDIOM', 'EXPLORE_ITEM'
    noteable_id     BIGINT NOT NULL,
    content         TEXT NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_user_notes_user_id ON user_notes(user_id);
CREATE INDEX idx_user_notes_noteable ON user_notes(noteable_type, noteable_id);
```

---

### 13. listen_playlists

Audio playlist definitions for Listen Mode. Auto-generated from user data.

```sql
CREATE TABLE listen_playlists (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(200) NOT NULL,       -- 'Today's words', 'Hard words', 'Favorites'
    type        VARCHAR(20) NOT NULL,        -- TODAY / HARD / FAVORITES / CUSTOM
    wordbook_id BIGINT REFERENCES wordbooks(id) ON DELETE SET NULL,  -- for CUSTOM
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_listen_playlists_user_id ON listen_playlists(user_id);
```

---

### 14. listen_progress

Playback position within a playlist. Resume where user left off.

```sql
CREATE TABLE listen_progress (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    playlist_id     BIGINT NOT NULL REFERENCES listen_playlists(id) ON DELETE CASCADE,
    current_index   INT DEFAULT 0,
    total_words     INT DEFAULT 0,
    completion_rate     DECIMAL(5,2) DEFAULT 0,   -- percentage of tracks fully played
    skip_count          INT DEFAULT 0,
    replay_count        INT DEFAULT 0,
    favorite_count      INT DEFAULT 0,             -- words favorited during this session
    last_played_at  TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE (user_id, playlist_id)
);

CREATE INDEX idx_listen_progress_user ON listen_progress(user_id);
```

---

### 14b. listen_settings

Per-user listen mode configuration. One row per user.

```sql
CREATE TABLE listen_settings (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    repeat_count    INT DEFAULT 1,
    playback_speed  DECIMAL(3,1) DEFAULT 1.0,
    auto_next       BOOLEAN DEFAULT TRUE,
    show_screen     BOOLEAN DEFAULT TRUE,
    background_play BOOLEAN DEFAULT FALSE,
    playback_order  VARCHAR(30) DEFAULT 'CN_THEN_EN',  -- CN_THEN_EN / EN_THEN_CN
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
```

---

### 15. placement_tests

Placement test attempts and results. Latest test determines user's HSK level.

```sql
CREATE TABLE placement_tests (
    id               BIGSERIAL PRIMARY KEY,
    user_id          BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    determined_level VARCHAR(20) NOT NULL,
    score            INT,
    total_questions  INT DEFAULT 0,
    completed_at     TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_placement_tests_user_id ON placement_tests(user_id);
```

---

### 16. weekly_reports

Weekly learning summary per user. Generated once per week.

```sql
CREATE TABLE weekly_reports (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    week_start      DATE NOT NULL,                 -- Monday of the week
    week_end        DATE NOT NULL,                 -- Sunday of the week
    study_days      INT DEFAULT 0,
    words_learned   INT DEFAULT 0,
    words_mastered  INT DEFAULT 0,
    weakest_skill   VARCHAR(50),                   -- 'tone', 'writing', 'listening', etc.
    best_skill      VARCHAR(50),
    hardest_words   JSONB,                         -- array of word IDs
    suggested_goal  INT,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE (user_id, week_start)
);

CREATE INDEX idx_weekly_reports_user ON weekly_reports(user_id, week_start DESC);
```

---

## Complete V2 Migration SQL

```sql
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
```

---

## Schema Summary

| Feature | Tables | Key Design Choice |
|---|---|---|
| Learning Plans | `learning_plans` | Active plan per user, supports plan switching |
| Wordbooks / Favorites | `wordbooks`, `wordbook_items` | Polymorphic items (WORD or IDIOM), personal + curated |
| Idiom Dictionary | `idioms` | Separate from words; "today's idiom" via partial unique index |
| Study Goals & Reminders | `study_settings` | Single row per user; all settings co-located |
| Daily Statistics | `daily_stats` | One row per user per day; unique on (user_id, stat_date) |
| Study Sessions | `study_sessions` | Per-session tracking with type, duration, accuracy |
| Explore Content | `explore_collections`, `explore_items` | Three types (WORDBOOK, READING, DIALOGUE) in one schema |
| Badges | `badges`, `user_badges` | Many-to-many with earned timestamp |
| Character Writing | `character_data` | JSONB stroke order; TEXT[] components |
| Listen Mode | `listen_playlists`, `listen_progress`, `listen_settings` | Resume position per playlist + per-user config |
| Notes | `user_notes` | Polymorphic (WORD, IDIOM, EXPLORE_ITEM) |
| Placement Test | `placement_tests` | Records attempts; latest determines level |
| Weekly Reports | `weekly_reports` | Generated weekly summary with skill analysis |

**Total: 18 new tables, 2 altered V1 tables, 28 indexes (including 2 partial unique indexes)**

### Field Consolidation Notes
- `daily_goal`: Stored in `study_settings.daily_word_goal` as single source of truth. `learning_plans.daily_goal` is the goal at plan creation time (historical). `users.daily_goal` from V1 is DEPRECATED — use `study_settings` instead.
- `chinese_level`: `users.level` from V1 is the current level. `placement_tests.determined_level` records test history. After placement test, update `users.level` to match.

### Entity Relationship (simplified)

```
users  1──N  learning_plans
users  1──N  wordbooks (personal)
users  1──1  study_settings
users  1──N  daily_stats
users  1──N  study_sessions
users  1──N  user_badges  N──1  badges
users  1──N  user_notes
users  1──N  listen_playlists
users  1──N  listen_progress  N──1  listen_playlists
users  1──1  listen_settings
users  1──N  placement_tests
users  1──N  weekly_reports

wordbooks  1──N  wordbook_items  (polymorphic → words or idioms)

explore_collections  1──N  explore_items  N──1  words (optional)

words  1──N  user_progress  N──1  users
```
