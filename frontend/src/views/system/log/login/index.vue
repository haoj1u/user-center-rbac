<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { pageLoginLogs } from '@/api/log'
import type { LoginLogVO } from '@/api/types'
import { cleanParams, formatDateTime } from '@/utils/common'
import { SUCCESS_OPTIONS, labelOf } from '@/utils/dict'

const loading = ref(false)
const rows = ref<LoginLogVO[]>([])
const total = ref(0)
const dateRange = ref<[string, string] | null>(null)
const query = reactive<{ page: number; size: number; username: string; success?: number | string }>({
  page: 1,
  size: 10,
  username: '',
  success: undefined,
})

async function load() {
  loading.value = true
  try {
    const data = await pageLoginLogs(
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
  query.success = undefined
  dateRange.value = null
  query.page = 1
  void load()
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
          style="width: 150px"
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
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="用户名" min-width="110">
        <template #default="{ row }">{{ row.username || '-' }}</template>
      </el-table-column>
      <el-table-column label="IP" min-width="130">
        <template #default="{ row }">{{ row.ip || '-' }}</template>
      </el-table-column>
      <el-table-column label="结果" width="80">
        <template #default="{ row }">
          <el-tag :type="row.success === 1 ? 'success' : 'danger'" size="small">
            {{ labelOf(SUCCESS_OPTIONS, row.success) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="说明" min-width="130">
        <template #default="{ row }">{{ row.message || '-' }}</template>
      </el-table-column>
      <el-table-column prop="userAgent" label="User-Agent" min-width="220" show-overflow-tooltip />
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
</style>
