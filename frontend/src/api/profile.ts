import request from '@/utils/request'
import type { ChangePasswordPayload, ProfilePayload, UserInfo } from '@/api/types'

export function getProfile() {
  return request.get<unknown, UserInfo>('/profile')
}

export function updateProfile(data: ProfilePayload) {
  return request.put<unknown, void>('/profile', data)
}

export function changePassword(data: ChangePasswordPayload) {
  return request.put<unknown, void>('/profile/password', data)
}
