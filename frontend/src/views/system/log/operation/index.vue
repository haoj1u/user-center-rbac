<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { pageOperationLogs } from '@/api/log'
import type { OperationLogVO } from '@/api/types'
import { cleanParams, formatDateTime } from '@/utils/common'
import { SUCCESS_OPTIONS, labelOf } from '@/utils/dict'

const loading = ref(false)
const rows = ref<OperationLogVO[]>([])
const total = ref(0)
const dateRange = ref<[string, string] | null>(null)
const query = reactive<{
  page: number
  size: number
  username: string
  module: string
  success?: number | string
}>({
  page: 1,
  size: 10,
  username: '',
  module: '',
  success: undefined,
})

async function load() {
  loading.value = true
  try {
    const data = await pageOperationLogs(
      cleanParams({
        ...query,
        startDate: dateRange.value?.[0],
        endDate: dateRange.value?.[1],
      }),
    )
    rows.value = data.records
    total.value = data.total
  } catch {
    // 已提示
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  void load()
}

function handleReset() {
  query.username = ''
  query.module = ''
  query.success = undefined
  dateRange.value = null
  query.page = 1
  void load()
}

function prettyParams(params?: string): string {
  if (!params) {
    return '无'
  }
  try {
    return JSON.stringify(JSON.parse(params), null, 2)
  } catch {
    return params
  }
}

onMounted(() => {
  void load()
})
</script>

<template>
  <div class="page-card">
    <el-form :inline="true" :model="query" class="toolbar" @submit.prevent>
      <el-form-item label="用户名">
        <el-input
          v-model="query.username"
          placeholder="模糊搜索"
          clearable
          style="width: 140px"
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item label="模块">
        <el-input
          v-model="query.module"
          placeholder="如 用户管理"
          clearable
          style="width: 140px"
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item label="结果">
        <el-select v-model="query.success" placeholder="全部" clearable style="width: 100px">
          <el-option
            v-for="item in SUCCESS_OPTIONS"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="日期">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          range-separator="至"
          style="width: 240px"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column type="expand">
        <template #default="{ row }">
          <div class="log-detail">
            <div class="log-detail__label">请求参数（敏感字段已脱敏）：</div>
            <pre class="log-detail__pre">{{ prettyParams(row.params) }}</pre>
            <template v-if="row.errorMsg">
              <div class="log-detail__label">错误信息：</div>
              <pre class="log-detail__pre">{{ row.errorMsg }}</pre>
            </template>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="用户名" min-width="100">
        <template #default="{ row }">{{ row.username || '-' }}</template>
      </el-table-column>
      <el-table-column label="模块" min-width="90">
        <template #default="{ row }">{{ row.module || '-' }}</template>
      </el-table-column>
      <el-table-column label="动作" min-width="110">
        <template #default="{ row }">{{ row.action || '-' }}</template>
      </el-table-column>
      <el-table-column label="请求" min-width="220" show-overflow-tooltip>
        <template #default="{ row }">{{ row.method }} {{ row.uri }}</template>
      </el-table-column>
      <el-table-column label="IP" min-width="125">
        <template #default="{ row }">{{ row.ip || '-' }}</template>
      </el-table-column>
      <el-table-column label="耗时" width="85">
        <template #default="{ row }">{{ row.durationMs ?? '-' }} ms</template>
      </el-table-column>
      <el-table-column label="结果" width="80">
        <template #default="{ row }">
          <el-tag :type="row.success === 1 ? 'success' : 'danger'" size="small">
            {{ labelOf(SUCCESS_OPTIONS, row.success) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间" min-width="160">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @current-change="load"
        @size-change="handleSearch"
      />
    </div>
  </div>
</template>

<style scoped lang="scss">
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.log-detail {
  padding: 4px 16px 4px 48px;

  &__label {
    font-size: 12px;
    color: var(--app-text-muted);
    margin: 6px 0 4px;
  }

  &__pre {
    margin: 0;
    padding: 10px 12px;
    background: #f7f8fa;
    border-radius: 4px;
    font-size: 12px;
    line-height: 1.6;
    white-space: pre-wrap;
    word-break: break-all;
    max-height: 220px;
    overflow-y: auto;
  }
}
</style>
