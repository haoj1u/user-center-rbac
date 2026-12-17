import request from '@/utils/request'
import type { LoginLogVO, OperationLogVO, PageResult } from '@/api/types'

export function pageLoginLogs(params: Record<string, unknown>) {
  return request.get<unknown, PageResult<LoginLogVO>>('/system/login-logs', { params })
}

export function pageOperationLogs(params: Record<string, unknown>) {
  return request.get<unknown, PageResult<OperationLogVO>>('/system/operation-logs', { params })
}
