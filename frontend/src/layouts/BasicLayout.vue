<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const pageTitle = computed(() => (route.meta.title as string | undefined) ?? '')
const showProfileEntry = computed(() => userStore.hasPermission('profile:view'))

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
  if (command === 'profile') {
    void router.push('/profile')
  } else if (command === 'logout') {
    void handleLogout()
  }
}
</script>

<template>
  <el-container class="layout">
    <el-aside class="layout__aside" width="216px">
      <div class="layout__logo">USER CENTER</div>
      <el-menu :default-active="activeMenu" router class="layout__menu">
        <template v-for="item in userStore.menus" :key="item.id">
          <el-sub-menu
            v-if="item.children && item.children.length"
            :index="item.path || `dir-${item.id}`"
          >
            <template #title>
              <el-icon v-if="item.icon"><component :is="item.icon" /></el-icon>
              <span>{{ item.name }}</span>
            </template>
            <el-menu-item
              v-for="child in item.children"
              :key="child.id"
              :index="child.path || `menu-${child.id}`"
            >
              <el-icon v-if="child.icon"><component :is="child.icon" /></el-icon>
              <span>{{ child.name }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else-if="item.type === 2" :index="item.path || `menu-${item.id}`">
            <el-icon v-if="item.icon"><component :is="item.icon" /></el-icon>
            <span>{{ item.name }}</span>
          </el-menu-item>
        </template>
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
              <el-dropdown-item v-if="showProfileEntry" command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout" :divided="showProfileEntry">退出登录</el-dropdown-item>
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
    overflow-y: auto;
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
