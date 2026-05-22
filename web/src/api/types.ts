// ── Core response wrapper ──
export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

// ── Auth ──
export interface AuthResponse {
  token: string
  refreshToken: string
  expiresIn: number
  user: UserDto
}

export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  email: string
  password: string
  displayName: string
  nativeLanguage?: string
  level?: string
}

// ── User ──
export interface UserDto {
  id: number
  email: string
  displayName: string
  nativeLanguage: string
  level: string
  avatarUrl: string | null
  createdAt: string
}

export interface UserSettingsDto {
  dailyWordGoal: number
  studyReminderEnabled: boolean
  studyReminderTime: string
  streakProtectionEnabled: boolean
  smartReminderEnabled: boolean
  darkMode: boolean
  nativeLanguage: string
}

// ── Word ──
export interface WordDto {
  id: number
  chinese: string
  traditional: string | null
  pinyin: string
  english: string
  level: string
  category: string | null
  audioUrl: string | null
  exampleCn: string | null
  exampleEn: string | null
  tags: string[] | null
  characters: string[] | null
  difficulty: string | null
  createdAt: string
}

export interface WordParams {
  level?: string
  category?: string
  page?: number
  size?: number
  sort?: string
}

// ── Progress ──
export interface UserProgressDto {
  id: number
  wordId: number
  chinese: string
  pinyin: string
  english: string
  familiarity: number
  memoryScore: number
  isFavorite: boolean
  isWeak: boolean
  lastReviewed: string | null
  nextReview: string | null
  reviewCount: number
  correctCount: number
}

export interface UpdateProgressRequest {
  familiarity?: number
  correct?: boolean
}

export interface DashboardDto {
  seen: number
  learned: number
  mastered: number
  streak: number
  todayLearned: number
  todayReviewed: number
  todayGoal: number
}

export interface StreakDto {
  currentStreak: number
  longestStreak: number
  lastStudyDate: string | null
  streakProtectedUntil: string | null
}

export interface DailyGoalDto {
  dailyWordGoal: number
  todayLearned: number
  todayReviewed: number
  todayNewWords: number
  completed: boolean
  progressPercent: number
}

// ── Learning Plan ──
export interface LearningPlanDto {
  id: number
  userId: number
  level: string
  totalWords: number
  learnedWords: number
  dailyWordGoal: number
  startDate: string
  targetDate: string
  daysRemaining: number
  status: string
  progressPercent: number
}

// ── Practice ──
export interface PracticeSessionDto {
  id: string
  type: string
  mode: string
  wordIds: number[]
  count: number
}

export interface QuestionDto {
  index: number
  questionType: string
  prompt: PromptDto
  options: OptionDto[]
  correctOptionId: string
  wordId: number
}

export interface PromptDto {
  audioUrl: string | null
  chinese: string
  english: string
}

export interface OptionDto {
  id: string
  chinese: string
  pinyin: string
  english: string
}

export interface AnswerResultDto {
  sessionId: string
  totalQuestions: number
  correctCount: number
  accuracy: number
  timeSpentSeconds: number
  details: AnswerDetailDto[]
}

export interface AnswerDetailDto {
  index: number
  correct: boolean
  selectedOptionId: string
  correctOptionId: string
  wordId: number
}

// ── Chat ──
export interface CoachDto {
  id: string
  name: string
  description: string
  iconUrl: string | null
  mode: string
  scenarioId: number | null
}

export interface ScenarioDto {
  id: number
  title: string
  description: string
  difficulty: string
  iconUrl: string | null
}

export interface ChatSessionDto {
  id: number
  userId: number
  mode: string
  scenarioId: number | null
  coachId: string | null
  startedAt: string
  endedAt: string | null
  messages: ChatMessageDto[]
}

export interface ChatMessageDto {
  id: number
  role: string
  content: string
  createdAt: string
}

export interface ChatSessionRequest {
  mode: string
  scenarioId?: number
  coachId?: string
}

export interface ChatMessageRequest {
  content: string
}

export interface ChatResponseDto {
  userMessage: ChatMessageItem
  assistantMessage: AssistantMessageItem
}

export interface ChatMessageItem {
  id: number
  role: string
  content: string
  createdAt: string
}

export interface AssistantMessageItem {
  id: number
  role: string
  content: string
  corrections: CorrectionDto[]
  createdAt: string
}

export interface CorrectionDto {
  original: string
  suggestion: string
  correct: boolean
  pinyin: string
}

// ── Explore ──
export interface ExploreTodayDto {
  id: number
  date: string
  title: string
  content: string
  contentCn: string
  words: WordDto[]
  imageUrl: string | null
}

export interface WordbookSummaryDto {
  id: number
  name: string
  description: string
  wordCount: number
  level: string
  iconUrl: string | null
  popularity: number
}

// ── Search ──
export interface SearchResultDto {
  type: string
  id: number
  chinese: string
  pinyin: string
  english: string
  level: string
  matchField: string
  inUserWordbook: boolean
  familiarity: number
}
