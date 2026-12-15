<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

interface NavItem {
  path: string
  title: string
  icon: string
}

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 批次5：改为后端 /auth/menus 下发的菜单树渲染
const navItems: NavItem[] = [
  { path: '/dashboard', title: '首页', icon: 'Odometer' },
  { path: '/profile', title: '个人中心', icon: 'UserFilled' },
]

const activeMenu = computed(() => route.path)
const pageTitle = computed(() => (route.meta.title as string | undefined) ?? '')

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
  } catch {
    return
  }
  await userStore.logout()
  await router.replace('/login')
}

function handleCommand(command: string) {
  if (command === 'logout') {
    void handleLogout()
  }
}
</script>

<template>
  <el-container class="layout">
    <el-aside class="layout__aside" width="216px">
      <div class="layout__logo">USER CENTER</div>
      <el-menu :default-active="activeMenu" router class="layout__menu">
        <el-menu-item v-for="item in navItems" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout__header" height="56px">
        <span class="layout__title">{{ pageTitle }}</span>
        <el-dropdown trigger="click" @command="handleCommand">
          <span class="layout__user">
            {{ userStore.displayName }}
            <el-icon class="layout__caret"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile" @click="router.push('/profile')">
                个人中心
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="layout__main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped lang="scss">
.layout {
  height: 100%;

  &__aside {
    background: var(--app-sidebar-bg);
    border-right: 1px solid var(--app-border);
    display: flex;
    flex-direction: column;
  }

  &__logo {
    height: var(--app-header-height);
    display: flex;
    align-items: center;
    padding: 0 20px;
    font-size: 15px;
    font-weight: 600;
    letter-spacing: 1.5px;
    color: var(--app-text);
    border-bottom: 1px solid var(--app-border);
  }

  &__menu {
    border-right: none;
    flex: 1;
  }

  &__header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: #fff;
    border-bottom: 1px solid var(--app-border);
    padding: 0 20px;
  }

  &__title {
    font-size: 15px;
    font-weight: 500;
  }

  &__user {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    cursor: pointer;
    font-size: 14px;
    color: var(--app-text);
    outline: none;
  }

  &__caret {
    font-size: 12px;
    color: var(--app-text-muted);
  }

  &__main {
    padding: 20px;
    overflow-y: auto;
  }
}
</style>
