<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="not-found">
    <h1>404</h1>
    <p>页面不存在或已被移除</p>
    <el-button type="primary" @click="router.replace('/')">返回首页</el-button>
  </div>
</template>

<style scoped lang="scss">
.not-found {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;

  h1 {
    margin: 0;
    font-size: 64px;
    font-weight: 600;
    color: var(--app-text-muted);
  }

  p {
    margin: 0 0 12px;
    color: var(--app-text-muted);
  }
}
</style>
