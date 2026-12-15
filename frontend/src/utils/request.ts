import axios, {
  type AxiosError,
  type AxiosInstance,
  type AxiosResponse,
  type InternalAxiosRequestConfig,
} from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { useUserStore } from '@/store/user'
import type { ApiResult, TokenPair } from '@/api/types'

type RetryConfig = InternalAxiosRequestConfig & { _retried?: boolean }

const service: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

service.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const userStore = useUserStore()
  if (userStore.accessToken) {
    config.headers.Authorization = `Bearer ${userStore.accessToken}`
  }
  return config
})

/** 并发 401 时只发起一次刷新，其余请求复用同一个 Promise */
let refreshPromise: Promise<string> | null = null

async function doRefresh(): Promise<string> {
  const userStore = useUserStore()
  if (!userStore.refreshToken) {
    throw new Error('缺少刷新令牌')
  }
  // 直接走裸 axios，避免被响应拦截器再次拦截
  const { data } = await axios.post<ApiResult<TokenPair>>('/api/auth/refresh', {
    refreshToken: userStore.refreshToken,
  })
  if (data.code !== 0) {
    throw new Error(data.message)
  }
  userStore.setTokens(data.data)
  return data.data.accessToken
}

function gotoLogin() {
  const userStore = useUserStore()
  userStore.reset()
  const current = router.currentRoute.value
  if (current.path !== '/login') {
    void router.replace({ path: '/login', query: { redirect: current.fullPath } })
  }
}

// 响应拦截器直接把 R.data 解包返回，因此业务层拿到的是 data 本身
// 返回 any 是为了让 axios 的类型校验放行，业务侧由 api 层的泛型约束真实类型
function onFulfilled(response: AxiosResponse): any {
  const body = response.data as ApiResult<unknown>
  if (body && typeof body.code === 'number') {
    if (body.code !== 0) {
      ElMessage.error(body.message || '请求失败')
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body.data
  }
  return body
}

async function onRejected(error: AxiosError<ApiResult<unknown>>) {
  const status = error.response?.status
  const original = error.config as RetryConfig | undefined

  if (status === 401 && original && !original._retried) {
    original._retried = true
    try {
      refreshPromise = refreshPromise ?? doRefresh()
      const token = await refreshPromise
      original.headers.Authorization = `Bearer ${token}`
      return await service.request(original)
    } catch {
      gotoLogin()
      return Promise.reject(error)
    } finally {
      refreshPromise = null
    }
  }

  if (status === 401) {
    gotoLogin()
  }

  const message =
    error.response?.data?.message ||
    (status === 403 ? '没有访问权限' : '') ||
    error.message ||
    '网络异常'
  ElMessage.error(message)
  return Promise.reject(error)
}

service.interceptors.response.use(onFulfilled, onRejected)

export default service
