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
