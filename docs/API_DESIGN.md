# WordKing REST API Design

## Conventions

- **Base URL**: `/api`
- **Auth**: JWT Bearer token in `Authorization: Bearer <token>` header
- **Pagination**: Query params `page` (0-indexed, default 0), `size` (default 20)
- **Date/time**: ISO 8601 (`2026-05-22T14:30:00Z`), all UTC
- **IDs**: `Long` (BIGSERIAL) in request/response as numbers
- **Language codes**: ISO 639-1 (`en`, `zh`, `ko`, `ja`, etc.)
- **HSK levels**: `HSK1` through `HSK6`

### Standard Error Response

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/words",
  "timestamp": "2026-05-22T14:30:00Z",
  "details": [
    { "field": "chinese", "message": "must not be blank" }
  ]
}
```

### PageResponse Wrapper

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 150,
  "totalPages": 8
}
```

---

## 1. Auth API (`/api/auth`)

Public endpoints. No JWT required.

### POST `/api/auth/register`

Register a new user account.

**Request:**
```json
{
  "email": "user@example.com",
  "password": "SecurePass123!",
  "displayName": "Alice",
  "nativeLanguage": "en",
  "level": "BEGINNER"
}
```

**Response (201):**
```json
{
  "token": "eyJhbGciOi...",
  "refreshToken": "dGhpcyBpcyBhIHJl...",
  "expiresIn": 86400,
  "user": {
    "id": 1,
    "email": "user@example.com",
    "displayName": "Alice",
    "nativeLanguage": "en",
    "level": "BEGINNER",
    "avatarUrl": null
  }
}
```

### POST `/api/auth/login`

Authenticate with email and password.

**Request:**
```json
{
  "email": "user@example.com",
  "password": "SecurePass123!"
}
```

**Response (200):** Same shape as register response.

### POST `/api/auth/refresh`

Refresh an expired access token.

**Request:**
```json
{
  "refreshToken": "dGhpcyBpcyBhIHJl..."
}
```

**Response (200):** New `token`, `refreshToken`, `expiresIn`.

### POST `/api/auth/forgot-password`

Request a password reset email.

**Request:**
```json
{
  "email": "user@example.com"
}
```

**Response (204):** No body (always returns 204 even if email not found, to prevent enumeration).

### POST `/api/auth/reset-password`

Reset password using a token from the email.

**Request:**
```json
{
  "token": "reset-token-from-email",
  "newPassword": "NewSecurePass123!"
}
```

**Response (204):** No body.

---

## 1b. Onboarding API (`/api/onboarding`)

Authenticated. Guides new users through initial setup.

### POST `/api/onboarding/level`

Save user's Chinese level selection.

**Request:**
```json
{
  "level": "BEGINNER",
  "selfAssessment": "I know zero Chinese"
}
```

**Response (200):** Updated user profile.

### GET `/api/onboarding/goals`

List available learning goals.

**Response (200):**
```json
["DAILY_CHINESE", "HSK", "TRAVEL_CHINESE", "CHARACTERS_WRITING", "CULTURE_IDIOMS"]
```

### POST `/api/onboarding/goals`

Save selected goals.

**Request:**
```json
{
  "goals": ["DAILY_CHINESE", "HSK"]
}
```

**Response (200):** Updated user.

### POST `/api/onboarding/wordbook`

Select initial wordbook.

**Request:**
```json
{
  "wordbookId": 1
}
```

**Response (201):** Learning plan created.

### POST `/api/onboarding/daily-goal`

Set daily word goal.

**Request:**
```json
{
  "dailyWordGoal": 20
}
```

**Response (200):** Updated settings.

### POST `/api/onboarding/reminder`

Set initial reminder.

**Request:**
```json
{
  "enabled": true,
  "time": "21:00",
  "daysOfWeek": ["MON", "TUE", "WED", "THU", "FRI"]
}
```

**Response (200):** Updated settings.

### POST `/api/onboarding/complete`

Mark onboarding as finished.

**Response (200):**
```json
{
  "completed": true,
  "redirectTo": "/learn"
}
```

---

## 2. Words API (`/api/words`)

Authenticated. Browse and retrieve word/character data.

### GET `/api/words`

List words with optional filters.

**Query params:**

| Param | Type | Default | Description |
|-------|------|---------|-------------|
| `level` | string | - | Filter by HSK level (`HSK1`-`HSK6`) |
| `category` | string | - | Filter by category |
| `page` | int | 0 | Page number |
| `size` | int | 20 | Page size |
| `sort` | string | `id,asc` | Sort field and direction |

**Response (200):** `PageResponse<WordDto>`

```json
{
  "content": [
    {
      "id": 1,
      "chinese": "你好",
      "traditional": "你好",
      "pinyin": "nǐ hǎo",
      "english": "hello",
      "level": "HSK1",
      "category": "greetings",
      "audioUrl": "/audio/nihao.mp3",
      "exampleCn": "你好，你叫什么名字？",
      "exampleEn": "Hello, what is your name?",
      "tags": ["greeting"],
      "characters": ["你", "好"],
      "difficulty": "EASY"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 500,
  "totalPages": 25
}
```

### GET `/api/words/{id}`

Get a single word by ID.

**Response (200):** `WordDto`

### GET `/api/words/level/{level}`

Get all words for a specific HSK level.

**Query params:** `page`, `size`

**Response (200):** `PageResponse<WordDto>`

### GET `/api/words/categories`

List all distinct categories.

**Response (200):**
```json
["greetings", "food", "travel", "numbers", "time", "family", "nature", "idioms"]
```

### POST `/api/words` (Admin only)

Create a new word entry.

**Request:**
```json
{
  "chinese": "学习",
  "pinyin": "xué xí",
  "english": "to study / to learn",
  "level": "HSK2",
  "category": "education",
  "audioUrl": "/audio/xuexi.mp3",
  "exampleCn": "我喜欢学习中文。",
  "exampleEn": "I like studying Chinese."
}
```

**Response (201):** `WordDto`

---

## 3. Learning Plan API (`/api/plans`)

Authenticated. Manages the user's structured learning plan.

### GET `/api/plans/current`

Get the user's current active learning plan.

**Response (200):**
```json
{
  "id": 1,
  "userId": 1,
  "level": "HSK3",
  "totalWords": 300,
  "learnedWords": 120,
  "dailyWordGoal": 20,
  "startDate": "2026-05-01",
  "targetDate": "2026-05-31",
  "daysRemaining": 9,
  "status": "ACTIVE",
  "progressPercent": 40.0
}
```

### POST `/api/plans`

Create or replace the user's active learning plan. Deactivates any previous active plan.

**Request:**
```json
{
  "level": "HSK3",
  "dailyWordGoal": 20,
  "targetDate": "2026-05-31"
}
```

**Response (201):** `LearningPlanDto`

### PUT `/api/plans/{id}`

Update a learning plan (e.g., change daily goal or target date).

**Request:**
```json
{
  "dailyWordGoal": 30,
  "targetDate": "2026-06-15"
}
```

**Response (200):** `LearningPlanDto`

### POST `/api/plans/{id}/complete`

Mark a plan as completed.

**Response (200):** `LearningPlanDto` with `status: "COMPLETED"`

### GET `/api/plans/words/next`

Get the next batch of new words to learn from the current plan.

**Query params:**

| Param | Type | Default | Description |
|-------|------|---------|-------------|
| `count` | int | 20 | Number of words to return |

**Response (200):**
```json
[
  {
    "word": { "id": 45, "chinese": "天气", "pinyin": "tiān qì", "english": "weather", "level": "HSK2" },
    "isNew": true
  }
]
```

---

## 3b. Word Learning Session API (`/api/learn`)

Authenticated. Drives the Word Learning Session (new word study flow).

### POST `/api/learn/sessions`

Start a new learning session.

**Request:**
```json
{
  "wordbookId": 1,
  "count": 20
}
```

**Response (201):**
```json
{
  "sessionId": "learn-001",
  "words": [],
  "startedAt": "2026-05-22T14:00:00Z"
}
```

### GET `/api/learn/sessions/{sessionId}/words/{wordId}`

Get the 4-step learning card for a word.

**Response (200):**
```json
{
  "word": {},
  "steps": ["SHOW_MEANING", "RECOGNIZE_PINYIN", "RECOGNIZE_CHARS", "QUICK_QUIZ"],
  "currentStep": 0
}
```

### POST `/api/learn/sessions/{sessionId}/words/{wordId}/answer`

Submit answer for a learning step.

**Request:**
```json
{
  "step": 1,
  "correct": true,
  "timeSpentMs": 3000,
  "rating": "KNOW"
}
```

Rating: `KNOW` or `STILL_LEARNING`

**Response (200):** Updated progress.

### POST `/api/learn/sessions/{sessionId}/complete`

Complete a learning session.

**Response (200):**
```json
{
  "wordsLearned": 20,
  "accuracy": 85.0,
  "duration": 600
}
```

---

## 4. User Progress API (`/api/progress`)

Authenticated. Tracks per-word learning status.

### GET `/api/progress/dashboard`

Get the user's overall learning dashboard stats.

**Response (200):**
```json
{
  "seen": 312,
  "learned": 241,
  "mastered": 198,
  "streak": 12,
  "todayLearned": 5,
  "todayReviewed": 15,
  "todayGoal": 20
}
```

### GET `/api/progress/words`

List the user's progress records with word details.

**Query params:**

| Param | Type | Default | Description |
|-------|------|---------|-------------|
| `familiarity` | int | - | Filter by familiarity (0-5) |
| `status` | string | - | `seen` (>=1), `learned` (>=3), `mastered` (==5) |
| `isFavorite` | boolean | - | Filter favorites only |
| `isWeak` | boolean | - | Filter weak words only |
| `page` | int | 0 | Page number |
| `size` | int | 20 | Page size |

**Response (200):** `PageResponse<UserProgressDto>`

```json
{
  "content": [
    {
      "id": 10,
      "wordId": 45,
      "chinese": "天气",
      "pinyin": "tiān qì",
      "english": "weather",
      "familiarity": 3,
      "memoryScore": 65,
      "isFavorite": false,
      "isWeak": true,
      "lastReviewed": "2026-05-21T10:00:00Z",
      "nextReview": "2026-05-23T10:00:00Z",
      "reviewCount": 5,
      "correctCount": 4
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 312,
  "totalPages": 16
}
```

### PUT `/api/progress/words/{wordId}`

Update a word's progress after a learning or review interaction.

**Request:**
```json
{
  "familiarity": 4,
  "correct": true
}
```

**Response (200):** `UserProgressDto`

- `correct: true` increments both `correctCount` and `reviewCount`
- Updates `lastReviewed`, recalculates `nextReview` via spaced repetition
- If `familiarity` omitted, auto-calculated from correctness trend

### POST `/api/progress/words/{wordId}/bookmark`

Toggle bookmark on a word.

**Response (200):**
```json
{
  "wordId": 45,
  "bookmarked": true
}
```

### GET `/api/progress/streak`

Get streak details.

**Response (200):**
```json
{
  "currentStreak": 12,
  "longestStreak": 28,
  "lastStudyDate": "2026-05-22",
  "streakProtectedUntil": "2026-05-23"
}
```

### POST `/api/progress/streak/extend`

Use a streak protection token to prevent streak break.

**Response (200):**
```json
{
  "currentStreak": 12,
  "streakProtectedUntil": "2026-05-23T23:59:59Z",
  "remainingProtections": 2
}
```

### GET `/api/progress/calendar`

Get study activity for a calendar view.

**Query params:** `year` (int), `month` (int, 1-12)

**Response (200):**
```json
{
  "year": 2026,
  "month": 5,
  "days": [
    { "date": "2026-05-01", "wordsLearned": 15, "wordsReviewed": 30, "studied": true },
    { "date": "2026-05-02", "wordsLearned": 20, "wordsReviewed": 25, "studied": true },
    { "date": "2026-05-03", "wordsLearned": 0, "wordsReviewed": 0, "studied": false }
  ]
}
```

---

## 5. Practice API (`/api/practice`)

Authenticated. Drives the Practice Matrix screen.

### GET `/api/practice/summary`

Get practice tab counts for the Practice Matrix header.

**Response (200):**
```json
{
  "mistakeCount": 82,
  "previewCount": 20,
  "dueCount": 35
}
```

### GET `/api/practice/mistakes`

Get words the user has frequently gotten wrong.

**Query params:** `page`, `size`

**Response (200):** `PageResponse<UserProgressDto>`

### GET `/api/practice/preview`

Get new words to preview (not yet practiced).

**Query params:** `count` (int, default 20)

**Response (200):** Array of `WordDto`

### GET `/api/practice/due`

Get words due for spaced repetition review.

**Query params:** `count` (int, default 35)

**Response (200):**
```json
[
  {
    "id": 10,
    "wordId": 45,
    "chinese": "天气",
    "pinyin": "tiān qì",
    "english": "weather",
    "familiarity": 3,
    "nextReview": "2026-05-22T08:00:00Z",
    "daysOverdue": 0
  }
]
```

### POST `/api/practice/sessions`

Start a new practice session.

**Request:**
```json
{
  "type": "DUE_REVIEW",
  "mode": "LISTEN_CHOOSE",
  "wordIds": [45, 46, 47, 48, 49],
  "count": 20
}
```

- `type`: `DUE_REVIEW`, `MISTAKE_REVIEW`, `PREVIEW`, `CUSTOM`, `DICTATION`
- `mode`: `LISTEN_CHOOSE`, `PINYIN_DICTATION`, `TONE_TRAINER`, `MEANING_TO_CN`, `CHARACTER_SHAPE`, `STROKE_PRACTICE`, `IDIOM_CHALLENGE`, `LISTEN_CHOOSE_MEANING`, `LISTEN_TYPE_PINYIN`, `LISTEN_TYPE_CHARS`, `LISTEN_CHOOSE_CHARS`, `SENTENCE_DICTATION`

**Response (201):**
```json
{
  "sessionId": "abc-123",
  "type": "DUE_REVIEW",
  "mode": "LISTEN_CHOOSE",
  "totalWords": 20,
  "startedAt": "2026-05-22T14:00:00Z"
}
```

### GET `/api/practice/sessions/{sessionId}/questions`

Get the quiz questions for a practice session.

**Response (200):**
```json
[
  {
    "index": 1,
    "questionType": "LISTEN_CHOOSE",
    "prompt": {
      "audioUrl": "/audio/nihao.mp3",
      "chinese": null,
      "english": null
    },
    "options": [
      { "id": "a", "chinese": "你好", "pinyin": "nǐ hǎo", "english": "hello" },
      { "id": "b", "chinese": "再见", "pinyin": "zài jiàn", "english": "goodbye" },
      { "id": "c", "chinese": "谢谢", "pinyin": "xiè xiè", "english": "thank you" },
      { "id": "d", "chinese": "对不起", "pinyin": "duì bu qǐ", "english": "sorry" }
    ],
    "correctOptionId": "a",
    "wordId": 45
  }
]
```

### POST `/api/practice/sessions/{sessionId}/answers`

Submit answers for a practice session.

**Request:**
```json
{
  "answers": [
    { "index": 1, "selectedOptionId": "a", "timeSpentMs": 3500 },
    { "index": 2, "selectedOptionId": "c", "timeSpentMs": 8000 },
    { "index": 3, "selectedOptionId": "b", "timeSpentMs": 5200 }
  ]
}
```

**Response (200):**
```json
{
  "sessionId": "abc-123",
  "totalQuestions": 20,
  "correctCount": 16,
  "accuracy": 80.0,
  "timeSpentSeconds": 180,
  "details": [
    { "index": 1, "correct": true, "selectedOptionId": "a", "correctOptionId": "a", "wordId": 45 },
    { "index": 2, "correct": false, "selectedOptionId": "c", "correctOptionId": "d", "wordId": 46 }
  ]
}
```

Also updates `user_progress` for each word answered.

### POST `/api/practice/sessions/{sessionId}/complete`

Mark a practice session as finished.

**Response (200):** Session result summary.

---

## 6. AI Chat API (`/api/chat`)

Authenticated. Drives the AI Tutor screen with 8 coach types.

### GET `/api/chat/coaches`

Get the list of available AI coaches.

**Response (200):**
```json
[
  {
    "id": "speaking-coach",
    "name": "Speaking Coach",
    "description": "Practice spoken Chinese with guided exercises",
    "iconUrl": "/icons/speaking-coach.png",
    "mode": "FREE",
    "scenarioId": null
  },
  {
    "id": "travel-dialogue",
    "name": "Travel Dialogue",
    "description": "Practice real travel scenarios",
    "iconUrl": "/icons/travel-dialogue.png",
    "mode": "SCENARIO",
    "scenarioId": 1
  }
]
```

9 coaches: Speaking Coach, Listening Lab, Reading Helper, Sentence Builder, Writing Tutor, Grammar Guide, Character Coach, Idiom Explainer, Travel Dialogue.

### POST `/api/chat/sessions`

Start a new chat session with a coach or scenario.

**Request:**
```json
{
  "mode": "SCENARIO",
  "scenarioId": 1,
  "coachId": "travel-dialogue"
}
```

**Response (201):**
```json
{
  "id": 100,
  "userId": 1,
  "mode": "SCENARIO",
  "scenarioId": 1,
  "coachId": "travel-dialogue",
  "startedAt": "2026-05-22T14:00:00Z",
  "endedAt": null,
  "messages": [
    {
      "id": 1,
      "role": "ASSISTANT",
      "content": "Welcome! Let's practice ordering at a restaurant. 你好，几位？(Hello, how many people?)",
      "createdAt": "2026-05-22T14:00:01Z"
    }
  ]
}
```

### GET `/api/chat/sessions`

List the user's chat sessions, most recent first.

**Query params:** `page`, `size`, `mode` (optional filter)

**Response (200):** `PageResponse<ChatSessionSummaryDto>`

### GET `/api/chat/sessions/{id}`

Get a single chat session with all messages.

**Response (200):** Full `ChatSessionDto`

### POST `/api/chat/sessions/{id}/messages`

Send a message in a chat session. AI responds synchronously.

**Request:**
```json
{
  "content": "两位，谢谢。"
}
```

**Response (201):**
```json
{
  "userMessage": {
    "id": 3,
    "role": "USER",
    "content": "两位，谢谢。",
    "createdAt": "2026-05-22T14:02:00Z"
  },
  "assistantMessage": {
    "id": 4,
    "role": "ASSISTANT",
    "content": "Great! 两位 means 'two people'. The waiter says: 好的，请跟我来。",
    "corrections": [
      { "original": "两位", "suggestion": "两位", "correct": true, "pinyin": "liǎng wèi" }
    ],
    "createdAt": "2026-05-22T14:02:03Z"
  }
}
```

### PUT `/api/chat/sessions/{id}/end`

End a chat session.

**Response (200):**
```json
{
  "id": 100,
  "endedAt": "2026-05-22T14:15:00Z",
  "summary": {
    "messageCount": 12,
    "wordsUsed": ["两位", "谢谢", "咖啡", "菜单"],
    "duration": 900
  }
}
```

### GET `/api/chat/scenarios`

List available scenarios for scenario-based chat.

**Query params:** `difficulty` (optional), `page`, `size`

**Response (200):** `PageResponse<ScenarioDto>`

---

## 7. Explore API (`/api/explore`)

Authenticated. Drives the Explore screen.

### GET `/api/explore/today`

Get "Today's Chinese in real life" contextual learning card.

**Response (200):**
```json
{
  "id": 42,
  "date": "2026-05-22",
  "title": "Ordering at a Chinese restaurant",
  "content": "When you want to order food in China, you can say: 我要一个... (wǒ yào yī gè...)",
  "contentCn": "当你想在中国点餐时，你可以说：我要一个...",
  "words": [
    { "id": 78, "chinese": "要", "pinyin": "yào", "english": "to want" },
    { "id": 79, "chinese": "个", "pinyin": "gè", "english": "general measure word" }
  ],
  "imageUrl": "/images/restaurant.jpg"
}
```

### GET `/api/explore/wordbooks`

List popular curated wordbooks.

**Response (200):** `PageResponse<WordbookSummaryDto>`

```json
{
  "content": [
    {
      "id": 1,
      "name": "HSK 1 Starter",
      "description": "Essential words for HSK Level 1",
      "wordCount": 150,
      "level": "HSK1",
      "iconUrl": "/icons/hsk1.png",
      "popularity": 12500
    }
  ]
}
```

### GET `/api/explore/readings`

List short readings.

**Query params:** `type` (optional: `CULTURE_BITE`, `CITY_DIALOGUE`, `EASY_READING`, `IDIOM_STORY`, `TRAVEL_CHINESE`, `HSK_READING`, `FOOD_ORDERING`), `page`, `size`

**Response (200):** `PageResponse<ReadingDto>`

### GET `/api/explore/readings/{id}`

Get a single reading with full content.

**Response (200):** Full `ReadingDto`

### GET `/api/explore/dialogues`

List real-life dialogue scripts.

**Query params:** `page`, `size`

**Response (200):** `PageResponse<DialogueDto>`

### GET `/api/explore/dialogues/{id}`

Get a full dialogue script with lines.

**Response (200):**
```json
{
  "id": 1,
  "title": "Ordering Coffee",
  "lines": [
    {
      "order": 1,
      "role": "Waiter",
      "chinese": "你好，想喝点什么？",
      "pinyin": "nǐ hǎo, xiǎng hē diǎn shén me?",
      "english": "Hello, what would you like to drink?",
      "audioUrl": "/audio/coffee-line1.mp3"
    }
  ]
}
```

---

## 8. User Profile API (`/api/users`)

Authenticated. Manages user profile and settings.

### GET `/api/users/me`

**Response (200):**
```json
{
  "id": 1,
  "email": "user@example.com",
  "displayName": "Alice",
  "nativeLanguage": "en",
  "level": "HSK2",
  "avatarUrl": "/avatars/user1.jpg",
  "createdAt": "2026-04-01T10:00:00Z"
}
```

### PUT `/api/users/me`

**Request:**
```json
{
  "displayName": "Alice W.",
  "nativeLanguage": "ko",
  "level": "HSK3"
}
```

**Response (200):** Updated `UserDto`

### POST `/api/users/me/avatar`

Upload avatar. `multipart/form-data` with `file` field.

**Response (200):**
```json
{ "avatarUrl": "/avatars/user1-v2.jpg" }
```

### GET `/api/users/me/settings`

**Response (200):**
```json
{
  "dailyWordGoal": 20,
  "studyReminderEnabled": true,
  "studyReminderTime": "09:00",
  "streakProtectionEnabled": true,
  "smartReminderEnabled": false,
  "darkMode": false,
  "nativeLanguage": "en"
}
```

### PUT `/api/users/me/settings`

**Request:**
```json
{
  "dailyWordGoal": 30,
  "studyReminderEnabled": true,
  "studyReminderTime": "08:30",
  "darkMode": true
}
```

**Response (200):** Updated `UserSettingsDto`

### GET `/api/users/me/badges`

**Response (200):**
```json
[
  {
    "id": "first-word",
    "name": "First Word",
    "description": "Learned your first Chinese word",
    "iconUrl": "/badges/first-word.png",
    "earnedAt": "2026-04-01T12:00:00Z"
  }
]
```

### GET `/api/users/me/notes`

**Query params:** `wordId` (optional), `page`, `size`

**Response (200):** `PageResponse<NoteDto>`

### POST `/api/users/me/notes`

**Request:**
```json
{
  "wordId": 45,
  "content": "Remember: 天=sky, 气=air/gas."
}
```

**Response (201):** `NoteDto`

### PUT `/api/users/me/notes/{id}`

**Response (200):** `NoteDto`

### DELETE `/api/users/me/notes/{id}`

**Response (204):** No body.

### POST `/api/users/me/placement-test`

**Request:**
```json
{
  "answers": [
    { "questionId": 1, "selectedOptionId": "b" },
    { "questionId": 2, "selectedOptionId": "a" }
  ]
}
```

**Response (200):**
```json
{
  "resultLevel": "HSK2",
  "confidence": 0.85,
  "details": {
    "hsk1Accuracy": 95.0,
    "hsk2Accuracy": 78.0,
    "hsk3Accuracy": 42.0,
    "hsk4Accuracy": 15.0
  },
  "recommendedDailyGoal": 20
}
```

### GET `/api/users/me/stats/detailed`

Get detailed stats breakdown.

**Response (200):**
```json
{
  "seen": 312,
  "learned": 241,
  "mastered": 198,
  "streak": 12,
  "accuracy": 82.5,
  "dictationAccuracy": 75.0,
  "toneAccuracy": 68.0,
  "writingAccuracy": 70.0,
  "listeningMinutes": 120,
  "weakWords": 35,
  "dueTomorrow": 28
}
```

### GET `/api/users/me/weekly-report`

Get latest weekly report.

**Response (200):**
```json
{
  "weekStart": "2026-05-15",
  "weekEnd": "2026-05-21",
  "studyDays": 6,
  "wordsLearned": 45,
  "wordsMastered": 12,
  "weakestSkill": "tone",
  "bestSkill": "reading",
  "hardestWords": [],
  "suggestedGoal": 25
}
```

---

## 9. Study Goal API (`/api/goals`)

Authenticated. Daily goals and reminders.

### GET `/api/goals/daily`

**Response (200):**
```json
{
  "dailyWordGoal": 20,
  "todayLearned": 5,
  "todayReviewed": 15,
  "todayNewWords": 8,
  "completed": false,
  "progressPercent": 62.5
}
```

### PUT `/api/goals/daily`

**Request:**
```json
{ "dailyWordGoal": 30 }
```

Allowed values: 10, 20, 30, 50.

**Response (200):** Updated `DailyGoalDto`

### GET `/api/goals/reminders`

**Response (200):**
```json
{
  "enabled": true,
  "time": "09:00",
  "streakProtectionEnabled": true,
  "smartReminderEnabled": false,
  "streakProtectionTokens": 3
}
```

### PUT `/api/goals/reminders`

**Request:**
```json
{
  "enabled": true,
  "time": "08:30",
  "reminderType": "SMART",
  "streakProtectionEnabled": true,
  "smartReminderEnabled": true,
  "quietStart": "22:00",
  "quietEnd": "07:00",
  "daysOfWeek": ["MON", "TUE", "WED", "THU", "FRI"]
}
```

Reminder `reminderType` values: `FIXED`, `SMART`, `STREAK_PROTECTION`, `REVIEW_DUE`, `WEEKLY_REPORT`, `LISTEN_MODE`

**Response (200):** Updated `ReminderSettingsDto`

---

## 10. Listen API (`/api/listen`)

Authenticated. Audio playlists for Listen Mode.

### GET `/api/listen/playlists`

**Response (200):**
```json
[
  {
    "id": "today",
    "name": "Today's Words",
    "description": "Words from today's learning session",
    "wordCount": 20,
    "estimatedMinutes": 10,
    "iconUrl": "/icons/today-playlist.png"
  },
  {
    "id": "hard",
    "name": "Hard Words",
    "description": "Words you find difficult",
    "wordCount": 35,
    "estimatedMinutes": 18,
    "iconUrl": "/icons/hard-playlist.png"
  },
  {
    "id": "favorites",
    "name": "Favorites",
    "description": "Your bookmarked words",
    "wordCount": 15,
    "estimatedMinutes": 8,
    "iconUrl": "/icons/favorites-playlist.png"
  },
  {
    "id": "review",
    "name": "Review Words",
    "description": "Words due for review",
    "wordCount": 35,
    "estimatedMinutes": 18,
    "iconUrl": "/icons/review-playlist.png"
  },
  {
    "id": "travel",
    "name": "Travel Chinese",
    "description": "Essential travel vocabulary",
    "wordCount": 100,
    "estimatedMinutes": 50,
    "iconUrl": "/icons/travel-playlist.png"
  },
  {
    "id": "hsk",
    "name": "HSK Wordbook",
    "description": "All words from your HSK wordbook",
    "wordCount": 300,
    "estimatedMinutes": 150,
    "iconUrl": "/icons/hsk-playlist.png"
  },
  {
    "id": "idioms",
    "name": "Idioms",
    "description": "Common Chinese idioms",
    "wordCount": 50,
    "estimatedMinutes": 25,
    "iconUrl": "/icons/idioms-playlist.png"
  }
]
```

### GET `/api/listen/playlists/{id}/tracks`

Playback order: English meaning → Chinese audio → pinyin → example sentence.

**Response (200):**
```json
{
  "playlistId": "today",
  "playbackRule": "ENGLISH -> CHINESE_AUDIO -> PINYIN -> EXAMPLE",
  "tracks": [
    {
      "wordId": 45,
      "chinese": "天气",
      "pinyin": "tiān qì",
      "english": "weather",
      "audioUrl": "/audio/tianqi.mp3",
      "exampleCn": "今天天气很好。",
      "exampleEn": "The weather is nice today.",
      "exampleAudioUrl": "/audio/tianqi-example.mp3",
      "sequence": [
        { "order": 1, "type": "ENGLISH", "text": "weather", "audioUrl": null },
        { "order": 2, "type": "CHINESE_AUDIO", "text": "天气", "audioUrl": "/audio/tianqi.mp3" },
        { "order": 3, "type": "PINYIN", "text": "tiān qì", "audioUrl": null },
        { "order": 4, "type": "EXAMPLE", "text": "今天天气很好。", "audioUrl": "/audio/tianqi-example.mp3" }
      ]
    }
  ]
}
```

### POST `/api/listen/sessions`

Log a listen session for progress tracking.

**Request:**
```json
{
  "playlistId": "today",
  "wordsPlayed": [45, 46, 47],
  "durationSeconds": 300
}
```

**Response (201):**
```json
{
  "id": 50,
  "playlistId": "today",
  "wordsPlayed": 3,
  "durationSeconds": 300,
  "completedAt": "2026-05-22T14:30:00Z"
}
```

### PUT `/api/listen/settings`

Update listen mode settings.

**Request:**
```json
{
  "repeatCount": 2,
  "playbackSpeed": 1.0,
  "autoNext": true,
  "backgroundPlay": true,
  "orderBefore": "ENGLISH"
}
```

**Response (200):** Updated settings.

### GET `/api/listen/stats`

Get listen mode statistics.

**Response (200):**
```json
{
  "totalWordsListened": 150,
  "totalMinutes": 120,
  "completionRate": 75.5,
  "skipCount": 12,
  "replayCount": 30,
  "favoriteCount": 8
}
```

---

## 11. Idiom API (`/api/idioms`)

Authenticated. Idiom Dictionary.

### GET `/api/idioms/today`

**Response (200):**
```json
{
  "id": 5,
  "date": "2026-05-22",
  "chinese": "画蛇添足",
  "pinyin": "huà shé tiān zú",
  "meaning": "To draw legs on a snake — to ruin something by adding unnecessary detail",
  "meaningCn": "画蛇时给蛇添上脚。比喻做了多余的事，反而把事情弄糟。",
  "exampleCn": "你已经解释得很清楚了，再说就是画蛇添足。",
  "exampleEn": "You've already explained it clearly. Adding more would be drawing legs on a snake.",
  "story": "In ancient times, several people competed to see who could draw a snake fastest...",
  "difficulty": "INTERMEDIATE",
  "category": "fable"
}
```

### GET `/api/idioms`

Browse idioms with filters.

**Query params:**

| Param | Type | Default | Description |
|-------|------|---------|-------------|
| `category` | string | - | Filter by category |
| `difficulty` | string | - | `BEGINNER`, `INTERMEDIATE`, `ADVANCED` |
| `page` | int | 0 | Page number |
| `size` | int | 20 | Page size |

**Response (200):** `PageResponse<IdiomDto>`

### GET `/api/idioms/{id}`

**Response (200):** Full `IdiomDto`

### GET `/api/idioms/categories`

**Response (200):**
```json
["fable", "history", "nature", "wisdom", "humor", "military"]
```

### POST `/api/idioms/{id}/bookmark`

**Response (201):**
```json
{ "idiomId": 5, "bookmarked": true }
```

---

## 12. Wordbook API (`/api/wordbook`)

Authenticated. Personal word collection and curated wordbooks.

### GET `/api/wordbook/my`

**Query params:** `page`, `size`, `sortBy` (`addedAt`, `familiarity`, `chinese`)

**Response (200):** `PageResponse<WordbookEntryDto>`

```json
{
  "content": [
    {
      "id": 1,
      "wordId": 45,
      "chinese": "天气",
      "pinyin": "tiān qì",
      "english": "weather",
      "familiarity": 3,
      "addedAt": "2026-05-10T10:00:00Z",
      "source": "LEARN"
    }
  ]
}
```

### POST `/api/wordbook/my`

**Request:**
```json
{ "wordId": 45 }
```

**Response (201):** `WordbookEntryDto`

### DELETE `/api/wordbook/my/{wordId}`

**Response (204):** No body.

### GET `/api/wordbook/curated`

**Response (200):** `PageResponse<WordbookSummaryDto>`

### GET `/api/wordbook/curated/{id}`

**Response (200):** `PageResponse<WordDto>`

### POST `/api/wordbook/curated/{id}/copy`

Copy a curated wordbook into the user's personal wordbook.

**Response (200):**
```json
{
  "copiedCount": 150,
  "skippedCount": 20,
  "totalInWordbook": 332
}
```

### GET `/api/wordbook/list`

List all user's personal wordbooks.

**Response (200):**
```json
[
  {
    "id": 1,
    "name": "My HSK Words",
    "wordCount": 150,
    "isDefault": true
  }
]
```

### POST `/api/wordbook/create`

Create a new personal wordbook.

**Request:**
```json
{
  "name": "Travel Words",
  "description": "Words for my trip"
}
```

**Response (201):** Created wordbook.

### PUT `/api/wordbook/{id}`

Rename a wordbook.

### DELETE `/api/wordbook/{id}`

Delete a wordbook.

### POST `/api/wordbook/{id}/items`

Add word or idiom to wordbook.

**Request:**
```json
{
  "itemType": "WORD",
  "itemId": 45
}
```

### DELETE `/api/wordbook/{id}/items/{itemId}`

Remove item from wordbook.

### GET `/api/wordbook/my/filter`

Filter user's words across all wordbooks.

**Query params:** `status` (NEW/LEARNING/MASTERED), `isFavorite`, `isWeak`, `level`, `page`, `size`

---

## 13. Search API (`/api/search`)

Authenticated. Cross-entity search for the Learn Home search bar.

### GET `/api/search`

**Query params:**

| Param | Type | Required | Description |
|-------|------|----------|-------------|
| `q` | string | Yes | Search query (min 1 char) |
| `type` | string | No | `words`, `idioms`, `characters` (default: `words`) |
| `page` | int | No | Page number (default 0) |
| `size` | int | No | Page size (default 20) |

**Response (200):** `PageResponse<SearchResultDto>`

```json
{
  "content": [
    {
      "type": "WORD",
      "id": 45,
      "chinese": "天气",
      "pinyin": "tiān qì",
      "english": "weather",
      "level": "HSK2",
      "matchField": "english",
      "inUserWordbook": true,
      "familiarity": 3
    },
    {
      "type": "IDIOM",
      "id": 5,
      "chinese": "天长地久",
      "pinyin": "tiān cháng dì jiǔ",
      "meaning": "everlasting and unchanging",
      "matchField": "chinese",
      "inUserWordbook": false
    }
  ]
}
```

---

## 14. Writing API (`/api/writing`)

Authenticated. Character Writing screen.

### GET `/api/writing/characters/{wordId}`

**Response (200):**
```json
{
  "wordId": 45,
  "chinese": "好",
  "pinyin": "hǎo",
  "english": "good",
  "components": [
    { "chinese": "女", "pinyin": "nǚ", "english": "woman" },
    { "chinese": "子", "pinyin": "zǐ", "english": "child" }
  ],
  "strokeCount": 6,
  "strokeOrder": "vertical-bend, vertical, horizontal, horizontal-bend, horizontal, horizontal",
  "radical": "女",
  "exampleCn": "今天天气很好。",
  "exampleEn": "The weather is nice today."
}
```

### POST `/api/writing/sessions`

**Request:**
```json
{
  "wordId": 45,
  "mode": "TRACE",
  "strokesCorrect": 5,
  "strokesTotal": 6,
  "timeSpentMs": 15000,
  "traceCompleted": true,
  "checkPassed": false,
  "similarityScore": 0.85
}
```

Mode: `TRACE`, `MEMORY_WRITE`, `RADICAL_CHOICE`, `COMPONENT_BUILD`, `SIMILAR_COMPARE`

**Response (201):**
```json
{
  "id": 80,
  "wordId": 45,
  "mode": "TRACE",
  "accuracy": 83.3,
  "similarityScore": 0.85,
  "timeSpentMs": 15000,
  "practicedAt": "2026-05-22T14:30:00Z"
}
```

---

## Controller-to-Package Mapping

| API Group | Controller | Service | Repository |
|-----------|-----------|---------|------------|
| Auth | `AuthController` | `AuthService` | `UserRepository` |
| Onboarding | `OnboardingController` | `OnboardingService` | `UserRepository`, `UserSettingsRepository` |
| Words | `WordController` | `WordService` | `WordRepository` |
| Learning Plan | `PlanController` | `PlanService` | `LearningPlanRepository` |
| Word Learning Session | `LearnController` | `LearnService` | `WordRepository`, `UserProgressRepository` |
| Progress | `ProgressController` | `ProgressService` | `UserProgressRepository`, `DailyStudyLogRepository` |
| Practice | `PracticeController` | `PracticeService` | `UserProgressRepository` |
| AI Chat | `ChatController` | `ChatService`, `AiService` | `ChatSessionRepository`, `ChatMessageRepository` |
| Explore | `ExploreController` | `ExploreService` | `ExploreDailyCardRepository`, `ReadingRepository`, `DialogueRepository` |
| User Profile | `UserController` | `UserService` | `UserRepository`, `UserSettingsRepository` |
| Study Goal | `GoalController` | `GoalService` | `UserSettingsRepository`, `UserStreaksRepository` |
| Listen | `ListenController` | `ListenService` | `ListenSessionRepository` |
| Idiom | `IdiomController` | `IdiomService` | `IdiomRepository` |
| Wordbook | `WordbookController` | `WordbookService` | `UserWordbookRepository`, `WordbookRepository` |
| Search | `SearchController` | `SearchService` | `WordRepository` (custom query) |
| Writing | `WritingController` | `WritingService` | `WritingSessionRepository` |

## Spaced Repetition Algorithm

Memory score based (0-100), mapped to status:

| Score | Status |
|-------|--------|
| 0-40 | Weak |
| 41-70 | Learning |
| 71-90 | Familiar |
| 91-100 | Mastered |

Review scheduling rules:

| Rating | Score Change | Next Review |
|--------|-------------|-------------|
| Wrong | -15 | +10 minutes |
| Hard | +3 | +1 day |
| Good | +8 | current_interval x 2 |
| Easy | +12 | current_interval x 3 |

Interval starts at 1 day and grows by the multiplier each time.

## Security

- `/api/auth/**` and `/api/public/**` → `permitAll`
- Admin endpoints (`POST /api/words`, `POST /api/idioms`) → `@PreAuthorize("hasRole('ADMIN')")`
- JWT filter extracts `userId` → SecurityContext
- Controllers use `@AuthenticationPrincipal` to get current user
