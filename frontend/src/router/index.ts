import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/store/user'
import type { MenuItem } from '@/api/types'

const viewModules = import.meta.glob('../views/**/*.vue')

const MENU_TYPE_MENU = 2

/** 由后端菜单动态注册的路由名，登出或重新登录时统一移除 */
let addedRouteNames: string[] = []
let routesReady = false

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { public: true, title: '登录' },
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layouts/BasicLayout.vue'),
    redirect: '/dashboard',
    children: [],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

function resolveView(component?: string) {
  if (!component) {
    return undefined
  }
  const key = `../views/${component.replace(/^\/+/, '')}.vue`
  return viewModules[key]
}

/** 把后端菜单树里的 type=2 菜单注册为 Layout 的子路由（path 为绝对路径） */
function registerMenuRoutes(menus: MenuItem[]) {
  resetMenuRoutes()
  const walk = (items: MenuItem[]) => {
    for (const item of items) {
      if (item.type === MENU_TYPE_MENU && item.path) {
        const view = resolveView(item.component)
        if (!view) {
          console.warn(`未找到菜单组件: ${item.component ?? '(空)'} (${item.name})`)
        } else {
          const name = `Menu_${item.id}`
          router.addRoute('Layout', {
            path: item.path,
            name,
            component: view as any,
            meta: { title: item.name, icon: item.icon, code: item.code },
          })
          addedRouteNames.push(name)
        }
      }
      if (item.children?.length) {
        walk(item.children)
      }
    }
  }
  walk(menus)
  routesReady = true
}

function resetMenuRoutes() {
  for (const name of addedRouteNames) {
    if (router.hasRoute(name)) {
      router.removeRoute(name)
    }
  }
  addedRouteNames = []
  routesReady = false
}

router.beforeEach(async (to) => {
  const userStore = useUserStore()

  // 未登录：清掉可能残留的动态路由；只有登录页放行，其余一律去登录。
  // 注意根路径 '/' 会先 redirect 到 '/dashboard'，动态路由未注册时它会匹配到 NotFound，
  // 这里绝不能按 NotFound 放行，否则未登录访问根路径会直接看到 404 页。
  if (!userStore.isLoggedIn) {
    if (routesReady) {
      resetMenuRoutes()
    }
    if (to.meta.public) {
      return true
    }
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (to.path === '/login') {
    return { path: '/', replace: true }
  }

  if (!userStore.loaded) {
    try {
      await userStore.ensureProfile()
    } catch {
      userStore.reset()
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }

  if (!routesReady) {
    registerMenuRoutes(userStore.menus)
    // 路由刚注册完，当前这次匹配结果可能落在 404（此时 to.name 仍是 NotFound，不能用 ...to 展开，
    // 否则 vue-router 会按 name 优先解析回 404），改为只传 path 重新解析一次
    return { path: to.path, query: to.query, hash: to.hash, replace: true }
  }

  return true
})

router.afterEach((to) => {
  const title = (to.meta.title as string | undefined) ?? ''
  document.title = title ? `${title} · 个人中心` : '个人中心'
})

export default router
