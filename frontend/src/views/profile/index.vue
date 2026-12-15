<script setup lang="ts">
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
</script>

<template>
  <div class="page-card">
    <el-tabs model-value="basic">
      <el-tab-pane label="基本资料" name="basic">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户名">
            {{ userStore.userInfo?.username }}
          </el-descriptions-item>
          <el-descriptions-item label="昵称">
            {{ userStore.userInfo?.nickname || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="邮箱">
            {{ userStore.userInfo?.email || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="手机号">
            {{ userStore.userInfo?.phone || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag v-for="role in userStore.userInfo?.roles" :key="role" class="tag">
              {{ role }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
        <el-alert
          class="hint"
          type="info"
          :closable="false"
          title="资料编辑与修改密码将在批次4接入（后端 /profile 接口就绪后开启）"
        />
      </el-tab-pane>
      <el-tab-pane label="安全设置" name="security">
        <el-empty description="修改密码、会话管理待接入" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped lang="scss">
.tag + .tag {
  margin-left: 6px;
}

.hint {
  margin-top: 16px;
}
</style>
