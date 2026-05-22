import api from './client'
import type {
  AuthResponse,
  RegisterRequest,
  UserDto,
  UserSettingsDto,
  WordDto,
  WordParams,
  PageResponse,
  UserProgressDto,
  UpdateProgressRequest,
  DashboardDto,
  StreakDto,
  LearningPlanDto,
  CoachDto,
  ScenarioDto,
  ChatSessionDto,
  ChatSessionRequest,
  ChatMessageRequest,
  ChatResponseDto,
  ExploreTodayDto,
  WordbookSummaryDto,
  SearchResultDto,
  QuestionDto,
  AnswerResultDto,
} from './types'

// ── Auth ──
export const authApi = {
  login: (email: string, password: string) =>
    api.post<AuthResponse>('/auth/login', { email, password }).then((r) => r.data),

  register: (data: RegisterRequest) =>
    api.post<AuthResponse>('/auth/register', data).then((r) => r.data),

  forgotPassword: (email: string) =>
    api.post('/auth/forgot-password', { email }),

  resetPassword: (token: string, password: string) =>
    api.post('/auth/reset-password', { token, password }),
}

// ── Users ──
export const usersApi = {
  getProfile: () =>
    api.get<UserDto>('/users/me').then((r) => r.data),

  updateProfile: (data: Partial<UserDto>) =>
    api.put<UserDto>('/users/me', data).then((r) => r.data),

  getSettings: () =>
    api.get<UserSettingsDto>('/users/me/settings').then((r) => r.data),

  updateSettings: (data: Partial<UserSettingsDto>) =>
    api.put<UserSettingsDto>('/users/me/settings', data).then((r) => r.data),
}

// ── Words ──
export const wordsApi = {
  list: (params?: WordParams) =>
    api.get<PageResponse<WordDto>>('/words', { params }).then((r) => r.data),

  getById: (id: number) =>
    api.get<WordDto>(`/words/${id}`).then((r) => r.data),

  getByLevel: (level: string, page = 0, size = 20) =>
    api.get<PageResponse<WordDto>>(`/words/level/${level}`, { params: { page, size } }).then((r) => r.data),

  getCategories: () =>
    api.get<string[]>('/words/categories').then((r) => r.data),
}

// ── Progress ──
export const progressApi = {
  getDashboard: () =>
    api.get<DashboardDto>('/progress/dashboard').then((r) => r.data),

  getWords: (params?: { familiarity?: number; status?: string; isFavorite?: boolean; isWeak?: boolean; page?: number; size?: number }) =>
    api.get<PageResponse<UserProgressDto>>('/progress/words', { params }).then((r) => r.data),

  updateWord: (wordId: number, data: UpdateProgressRequest) =>
    api.put<UserProgressDto>(`/progress/words/${wordId}`, data).then((r) => r.data),

  bookmark: (wordId: number) =>
    api.post(`/progress/words/${wordId}/bookmark`),

  getStreak: () =>
    api.get<StreakDto>('/progress/streak').then((r) => r.data),
}

// ── Practice ──
export const practiceApi = {
  getSummary: () =>
    api.get('/practice/summary').then((r) => r.data),

  startSession: (type: string, mode: string, count?: number, wordIds?: number[]) =>
    api.post('/practice/sessions', { type, mode, count, wordIds }).then((r) => r.data),

  getQuestions: (sessionId: string) =>
    api.get<QuestionDto[]>(`/practice/sessions/${sessionId}/questions`).then((r) => r.data),

  submitAnswers: (sessionId: string, answers: { index: number; selectedOptionId: string }[]) =>
    api.post<AnswerResultDto>(`/practice/sessions/${sessionId}/answers`, { answers }).then((r) => r.data),

  completeSession: (sessionId: string) =>
    api.post(`/practice/sessions/${sessionId}/complete`),
}

// ── Chat ──
export const chatApi = {
  getCoaches: () =>
    api.get<CoachDto[]>('/chat/coaches').then((r) => r.data),

  createSession: (data: ChatSessionRequest) =>
    api.post<ChatSessionDto>('/chat/sessions', data).then((r) => r.data),

  listSessions: (params?: { mode?: string; page?: number; size?: number }) =>
    api.get<PageResponse<ChatSessionDto>>('/chat/sessions', { params }).then((r) => r.data),

  getSession: (id: number) =>
    api.get<ChatSessionDto>(`/chat/sessions/${id}`).then((r) => r.data),

  sendMessage: (sessionId: number, content: string) =>
    api.post<ChatResponseDto>(`/chat/sessions/${sessionId}/messages`, { content } satisfies ChatMessageRequest).then((r) => r.data),

  endSession: (sessionId: number) =>
    api.put(`/chat/sessions/${sessionId}/end`),

  getScenarios: (params?: { difficulty?: string; page?: number; size?: number }) =>
    api.get<PageResponse<ScenarioDto>>('/chat/scenarios', { params }).then((r) => r.data),
}

// ── Explore ──
export const exploreApi = {
  getToday: () =>
    api.get<ExploreTodayDto>('/explore/today').then((r) => r.data),

  getWordbooks: () =>
    api.get<WordbookSummaryDto[]>('/explore/wordbooks').then((r) => r.data),

  getReadings: (type?: string, page = 0, size = 20) =>
    api.get('/explore/readings', { params: { type, page, size } }).then((r) => r.data),

  getDialogues: (page = 0, size = 20) =>
    api.get('/explore/dialogues', { params: { page, size } }).then((r) => r.data),
}

// ── Plans ──
export const plansApi = {
  getCurrent: () =>
    api.get<LearningPlanDto>('/plans/current').then((r) => r.data),

  getNextWords: (count = 20) =>
    api.get<WordDto[]>('/plans/words/next', { params: { count } }).then((r) => r.data),
}

// ── Search ──
export const searchApi = {
  search: (q: string, type = 'words', page = 0, size = 20) =>
    api.get<PageResponse<SearchResultDto>>('/search', { params: { q, type, page, size } }).then((r) => r.data),
}
