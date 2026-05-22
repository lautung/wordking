export interface UserDto {
  id: number
  email: string
  displayName: string
  nativeLanguage: string
  level: string
  avatarUrl: string | null
  createdAt: string
}

export interface WordDto {
  id: number
  chinese: string
  traditional: string | null
  pinyin: string
  english: string
  level: string
  category: string
  audioUrl: string | null
  exampleCn: string | null
  exampleEn: string | null
  tags: string[]
  characters: string[]
  difficulty: string | null
  createdAt: string
}

export interface ScenarioDto {
  id: number
  title: string
  description: string
  difficulty: string
  iconUrl: string | null
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface AuthResponse {
  token: string
  refreshToken: string
  expiresIn: number
  user: UserDto
}

export interface ApiResponse<T> {
  status: number
  data: T
  message: string
}

export interface WordParams {
  page?: number
  size?: number
  level?: string
  category?: string
  sort?: string
}

export interface ScenarioParams {
  page?: number
  size?: number
}
