import api from './client'
import type {
  AuthResponse,
  PageResponse,
  WordDto,
  ScenarioDto,
  UserDto,
  WordParams,
  ScenarioParams,
} from './types'

export async function login(email: string, password: string): Promise<AuthResponse> {
  const { data } = await api.post<AuthResponse>('/auth/login', { email, password })
  return data
}

export async function getWords(params: WordParams = {}): Promise<PageResponse<WordDto>> {
  const { data } = await api.get<PageResponse<WordDto>>('/words', { params })
  return data
}

export async function createWord(word: Partial<WordDto>): Promise<WordDto> {
  const { data } = await api.post<WordDto>('/words', word)
  return data
}

export async function getScenarios(params: ScenarioParams = {}): Promise<PageResponse<ScenarioDto>> {
  const { data } = await api.get<PageResponse<ScenarioDto>>('/chat/scenarios', { params })
  return data
}

export async function getCurrentUser(): Promise<UserDto> {
  const { data } = await api.get<UserDto>('/users/me')
  return data
}
