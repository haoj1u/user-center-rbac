import request from '@/utils/request'
import type {
  PageResult,
  RoleCreatePayload,
  RoleOption,
  RoleUpdatePayload,
  RoleVO,
} from '@/api/types'

export function pageRoles(params: Record<string, unknown>) {
  return request.get<unknown, PageResult<RoleVO>>('/system/roles', { params })
}

export function listRoleOptions() {
  return request.get<unknown, RoleOption[]>('/system/roles/options')
}

export function getRoleDetail(id: number) {
  return request.get<unknown, RoleVO>(`/system/roles/${id}`)
}

export function createRole(data: RoleCreatePayload) {
  return request.post<unknown, number>('/system/roles', data)
}

export function updateRole(id: number, data: RoleUpdatePayload) {
  return request.put<unknown, void>(`/system/roles/${id}`, data)
}

export function deleteRole(id: number) {
  return request.delete<unknown, void>(`/system/roles/${id}`)
}

export function assignRolePermissions(id: number, permissionIds: number[]) {
  return request.put<unknown, void>(`/system/roles/${id}/permissions`, { permissionIds })
}
