import request from '@/utils/request'
import type { LoginPayload, MenuItem, TokenPair, UserInfo } from './types'

export function login(payload: LoginPayload) {
  return request.post<unknown, TokenPair>('/auth/login', payload)
}

export function refreshToken(refreshToken: string) {
  return request.post<unknown, TokenPair>('/auth/refresh', { refreshToken })
}

export function logout() {
  return request.post<unknown, void>('/auth/logout')
}

export function getMe() {
  return request.get<unknown, UserInfo>('/auth/me')
}

export function getMenus() {
  return request.get<unknown, MenuItem[]>('/auth/menus')
}
