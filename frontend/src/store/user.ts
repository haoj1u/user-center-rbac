import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { getMe, getMenus, login as loginApi, logout as logoutApi } from '@/api/auth'
import type { LoginPayload, MenuItem, TokenPair, UserInfo } from '@/api/types'

const ACCESS_KEY = 'ucr_access_token'
const REFRESH_KEY = 'ucr_refresh_token'

export const useUserStore = defineStore('user', () => {
  const accessToken = ref(localStorage.getItem(ACCESS_KEY) ?? '')
  const refreshToken = ref(localStorage.getItem(REFRESH_KEY) ?? '')
  const userInfo = ref<UserInfo | null>(null)
  const menus = ref<MenuItem[]>([])
  const loaded = ref(false)

  const isLoggedIn = computed(() => Boolean(accessToken.value))
  const permissions = computed(() => userInfo.value?.permissions ?? [])
  const displayName = computed(
    () => userInfo.value?.nickname || userInfo.value?.username || '未登录',
  )

  function setTokens(pair: TokenPair) {
    accessToken.value = pair.accessToken
    refreshToken.value = pair.refreshToken
    localStorage.setItem(ACCESS_KEY, pair.accessToken)
    localStorage.setItem(REFRESH_KEY, pair.refreshToken)
  }

  function reset() {
    accessToken.value = ''
    refreshToken.value = ''
    userInfo.value = null
    menus.value = []
    loaded.value = false
    localStorage.removeItem(ACCESS_KEY)
    localStorage.removeItem(REFRESH_KEY)
  }

  async function login(payload: LoginPayload) {
    const pair = await loginApi(payload)
    setTokens(pair)
    await loadProfile()
  }

  /** 拉取当前用户信息与菜单，登录后 / 刷新页面时调用 */
  async function loadProfile() {
    const [me, menuTree] = await Promise.all([getMe(), getMenus()])
    userInfo.value = me
    menus.value = menuTree
    loaded.value = true
  }

  async function ensureProfile() {
    if (loaded.value) return
    await loadProfile()
  }

  /** 仅刷新用户信息（个人资料保存后调用，不重拉菜单） */
  async function refreshUserInfo() {
    userInfo.value = await getMe()
  }

  async function logout() {
    try {
      await logoutApi()
    } finally {
      reset()
    }
  }

  function hasPermission(code: string) {
    return permissions.value.includes('*:*:*') || permissions.value.includes(code)
  }

  return {
    accessToken,
    refreshToken,
    userInfo,
    menus,
    loaded,
    isLoggedIn,
    permissions,
    displayName,
    setTokens,
    reset,
    login,
    loadProfile,
    ensureProfile,
    refreshUserInfo,
    logout,
    hasPermission,
  }
})
