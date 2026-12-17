/** 后端统一响应体 */
export interface ApiResult<T> {
  code: number
  message: string
  data: T
  timestamp: number
}

export interface LoginPayload {
  username: string
  password: string
}

export interface TokenPair {
  accessToken: string
  refreshToken: string
  /** access token 有效期（秒） */
  expiresIn: number
}

export interface UserInfo {
  id: number
  username: string
  nickname?: string
  avatar?: string
  phone?: string
  email?: string
  gender?: number
  birthday?: string
  signature?: string
  roles: string[]
  permissions: string[]
}

/** 后端下发的菜单节点，type：1目录 2菜单 3按钮 */
export interface MenuItem {
  id: number
  parentId: number
  type: number
  code?: string
  name: string
  path?: string
  component?: string
  icon?: string
  sort: number
  children?: MenuItem[]
}

/** 后端分页结构 */
export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
}

export interface PageQuery {
  page?: number
  size?: number
}

// ---------------- 用户 ----------------

export interface UserQuery extends PageQuery {
  username?: string
  nickname?: string
  phone?: string
  status?: number | string
}

export interface UserVO {
  id: number
  username: string
  nickname?: string
  phone?: string
  email?: string
  gender?: number
  birthday?: string
  signature?: string
  status: number
  roleIds: number[]
  roles: string[]
  lastLoginAt?: string
  lastLoginIp?: string
  createdAt?: string
}

export interface UserCreatePayload {
  username: string
  password: string
  nickname?: string
  phone?: string
  email?: string
  gender?: number
  birthday?: string
  signature?: string
  status?: number
  roleIds: number[]
}

export interface UserUpdatePayload {
  nickname?: string
  phone?: string
  email?: string
  gender?: number
  birthday?: string
  signature?: string
  status?: number
}

// ---------------- 角色 ----------------

export interface RoleQuery extends PageQuery {
  keyword?: string
  status?: number | string
}

export interface RoleVO {
  id: number
  code: string
  name: string
  dataScope: number
  sort: number
  status: number
  remark?: string
  createdAt?: string
  permissionIds?: number[]
}

export interface RoleOption {
  id: number
  code: string
  name: string
}

export interface RoleCreatePayload {
  code: string
  name: string
  dataScope: number
  sort?: number
  remark?: string
  status?: number
}

export interface RoleUpdatePayload {
  name: string
  dataScope: number
  sort?: number
  remark?: string
  status: number
}

// ---------------- 权限 ----------------

export interface PermissionNode {
  id: number
  parentId: number
  type: number
  code?: string
  name: string
  path?: string
  component?: string
  icon?: string
  method?: string
  sort: number
  visible: number
  status: number
  children?: PermissionNode[]
}

export interface PermissionPayload {
  parentId?: number
  type: number
  name: string
  code?: string
  path?: string
  component?: string
  icon?: string
  method?: string
  sort?: number
  visible?: number
  status?: number
}

// ---------------- 日志 ----------------

export interface LoginLogQuery extends PageQuery {
  username?: string
  ip?: string
  success?: number | string
  startDate?: string
  endDate?: string
}

export interface LoginLogVO {
  id: number
  userId?: number
  username?: string
  ip?: string
  userAgent?: string
  success: number
  message?: string
  createdAt: string
}

export interface OperationLogQuery extends PageQuery {
  username?: string
  module?: string
  success?: number | string
  startDate?: string
  endDate?: string
}

export interface OperationLogVO {
  id: number
  userId?: number
  username?: string
  module?: string
  action?: string
  method?: string
  uri?: string
  params?: string
  ip?: string
  durationMs?: number
  success?: number
  errorMsg?: string
  createdAt: string
}

// ---------------- 个人中心 ----------------

export interface ProfilePayload {
  nickname?: string
  phone?: string
  email?: string
  avatar?: string
  gender?: number
  birthday?: string
  signature?: string
}

export interface ChangePasswordPayload {
  oldPassword: string
  newPassword: string
}
