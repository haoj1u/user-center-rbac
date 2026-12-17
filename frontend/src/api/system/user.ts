import request from '@/utils/request'
import type {
  PageResult,
  UserCreatePayload,
  UserQuery,
  UserUpdatePayload,
  UserVO,
} from '@/api/types'

export function pageUsers(params: Record<string, unknown>) {
  return request.get<unknown, PageResult<UserVO>>('/system/users', { params })
}

export function createUser(data: UserCreatePayload) {
  return request.post<unknown, number>('/system/users', data)
}

export function updateUser(id: number, data: UserUpdatePayload) {
  return request.put<unknown, void>(`/system/users/${id}`, data)
}

export function deleteUser(id: number) {
  return request.delete<unknown, void>(`/system/users/${id}`)
}

export function resetUserPassword(id: number, newPassword: string) {
  return request.put<unknown, void>(`/system/users/${id}/password`, { newPassword })
}

export function assignUserRoles(id: number, roleIds: number[]) {
  return request.put<unknown, void>(`/system/users/${id}/roles`, { roleIds })
}

export function updateUserStatus(id: number, status: number) {
  return request.put<unknown, void>(`/system/users/${id}/status`, { status })
}

export type { UserQuery }
