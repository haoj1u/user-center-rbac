<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 12) return '早上好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

onMounted(async () => {
  if (userStore.isLoggedIn && !userStore.loaded) {
    await userStore.ensureProfile().catch(() => undefined)
  }
})
</script>

<template>
  <div class="dashboard">
    <div class="page-card dashboard__welcome">
      <h2>{{ greeting }}，{{ userStore.displayName }}</h2>
      <p>这里是个人中心首页，左侧菜单由角色权限动态生成。</p>
    </div>

    <el-row :gutter="16" class="dashboard__stats">
      <el-col :span="6">
        <div class="page-card">
          <div class="dashboard__label">角色数</div>
          <div class="dashboard__value">{{ userStore.userInfo?.roles.length ?? 0 }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="page-card">
          <div class="dashboard__label">权限点数</div>
          <div class="dashboard__value">{{ userStore.permissions.length }}</div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped lang="scss">
.dashboard {
  &__welcome {
    h2 {
      margin: 0 0 8px;
      font-size: 20px;
      font-weight: 600;
    }

    p {
      margin: 0;
      color: var(--app-text-muted);
      font-size: 13px;
    }
  }

  &__stats {
    margin-top: 16px;
  }

  &__label {
    font-size: 13px;
    color: var(--app-text-muted);
  }

  &__value {
    margin-top: 8px;
    font-size: 24px;
    font-weight: 600;
  }
}
</style>
