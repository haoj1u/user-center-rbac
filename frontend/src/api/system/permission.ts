import request from '@/utils/request'
import type { PermissionNode, PermissionPayload } from '@/api/types'

export function getPermissionTree() {
  return request.get<unknown, PermissionNode[]>('/system/permissions/tree')
}

export function createPermission(data: PermissionPayload) {
  return request.post<unknown, number>('/system/permissions', data)
}

export function updatePermission(id: number, data: PermissionPayload) {
  return request.put<unknown, void>(`/system/permissions/${id}`, data)
}

export function deletePermission(id: number) {
  return request.delete<unknown, void>(`/system/permissions/${id}`)
}
