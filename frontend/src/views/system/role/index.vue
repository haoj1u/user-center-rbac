<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '@/store/user'
import {
  assignRolePermissions,
  createRole,
  deleteRole,
  getRoleDetail,
  pageRoles,
  updateRole,
} from '@/api/system/role'
import { getPermissionTree } from '@/api/system/permission'
import type {
  PermissionNode,
  RoleCreatePayload,
  RoleUpdatePayload,
  RoleVO,
} from '@/api/types'
import { DATA_SCOPE_OPTIONS, STATUS_OPTIONS, labelOf } from '@/utils/dict'
import { cleanParams, formatDateTime } from '@/utils/common'

const userStore = useUserStore()

const canCreate = computed(() => userStore.hasPermission('system:role:create'))
const canUpdate = computed(() => userStore.hasPermission('system:role:update'))
const canDelete = computed(() => userStore.hasPermission('system:role:delete'))
const canAssign = computed(() => userStore.hasPermission('system:role:assign-permission'))

const loading = ref(false)
const rows = ref<RoleVO[]>([])
const total = ref(0)
const query = reactive<{ page: number; size: number; keyword: string; status?: number | string }>({
  page: 1,
  size: 10,
  keyword: '',
  status: undefined,
})

async function load() {
  loading.value = true
  try {
    const data = await pageRoles(cleanParams({ ...query }))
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
  query.keyword = ''
  query.status = undefined
  query.page = 1
  void load()
}

// ---------------- 新增 ----------------
const createVisible = ref(false)
const createRef = ref<FormInstance>()
const createForm = reactive({
  code: '',
  name: '',
  dataScope: 3,
  sort: 0,
  remark: '',
  status: 1,
})
const createRules: FormRules = {
  code: [
    { required: true, message: '请输入角色编码', trigger: 'blur' },
    {
      pattern: /^[A-Za-z][A-Za-z0-9_:-]{1,49}$/,
      message: '以字母开头，2-50 位字母、数字、下划线、中划线或冒号',
      trigger: 'blur',
    },
  ],
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  dataScope: [{ required: true, message: '请选择数据范围', trigger: 'change' }],
}

function openCreate() {
  Object.assign(createForm, { code: '', name: '', dataScope: 3, sort: 0, remark: '', status: 1 })
  createVisible.value = true
  createRef.value?.clearValidate()
}

async function submitCreate() {
  const valid = await createRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }
  const payload: RoleCreatePayload = {
    code: createForm.code.trim(),
    name: createForm.name.trim(),
    dataScope: createForm.dataScope,
    sort: createForm.sort,
    remark: createForm.remark || undefined,
    status: createForm.status,
  }
  try {
    await createRole(payload)
    ElMessage.success('新增角色成功')
    createVisible.value = false
    await load()
  } catch {
    // 已提示
  }
}

// ---------------- 编辑 ----------------
const editVisible = ref(false)
const editRef = ref<FormInstance>()
const editId = ref(0)
const editForm = reactive({
  name: '',
  dataScope: 3,
  sort: 0,
  remark: '',
  status: 1,
})
const editRules: FormRules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  dataScope: [{ required: true, message: '请选择数据范围', trigger: 'change' }],
}

function openEdit(row: RoleVO) {
  editId.value = row.id
  Object.assign(editForm, {
    name: row.name,
    dataScope: row.dataScope,
    sort: row.sort ?? 0,
    remark: row.remark ?? '',
    status: row.status,
  })
  editVisible.value = true
  editRef.value?.clearValidate()
}

async function submitEdit() {
  const valid = await editRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }
  const payload: RoleUpdatePayload = {
    name: editForm.name.trim(),
    dataScope: editForm.dataScope,
    sort: editForm.sort,
    remark: editForm.remark || undefined,
    status: editForm.status,
  }
  try {
    await updateRole(editId.value, payload)
    ElMessage.success('保存成功')
    editVisible.value = false
    await load()
  } catch {
    // 已提示
  }
}

// ---------------- 分配权限 ----------------
interface PermTreeExpose {
  setCheckedKeys: (keys: number[]) => void
  getCheckedKeys: () => number[]
  getHalfCheckedKeys: () => number[]
}

const permVisible = ref(false)
const permRoleId = ref(0)
const permRoleName = ref('')
const permLoading = ref(false)
const permTree = ref<PermissionNode[]>([])
const permTreeRef = ref<PermTreeExpose>()
const pendingLeafIds = ref<number[]>([])

async function openPermissions(row: RoleVO) {
  permRoleId.value = row.id
  permRoleName.value = row.name
  permVisible.value = true
  permLoading.value = true
  try {
    if (!permTree.value.length) {
      permTree.value = await getPermissionTree()
    }
    const detail = await getRoleDetail(row.id)
    // 只回填叶子节点：父节点由 el-tree 根据子节点自动推导全选/半选，
    // 否则把半选的父节点 id 直接塞给 setCheckedKeys 会把整棵子树误勾上
    const parentIds = new Set<number>()
    const collectParents = (nodes: PermissionNode[]) => {
      nodes.forEach((node) => {
        if (node.children && node.children.length) {
          parentIds.add(node.id)
          collectParents(node.children)
        }
      })
    }
    collectParents(permTree.value)
    pendingLeafIds.value = (detail.permissionIds ?? []).filter((id) => !parentIds.has(id))
    await nextTick()
    applyCheckedKeys()
  } catch {
    permVisible.value = false
  } finally {
    permLoading.value = false
  }
}

function applyCheckedKeys() {
  permTreeRef.value?.setCheckedKeys(pendingLeafIds.value)
}

async function submitPermissions() {
  const checked = permTreeRef.value?.getCheckedKeys() ?? []
  const half = permTreeRef.value?.getHalfCheckedKeys() ?? []
  const ids = Array.from(new Set([...checked, ...half].map((value) => Number(value))))
  try {
    await assignRolePermissions(permRoleId.value, ids)
    ElMessage.success('权限分配成功')
    permVisible.value = false
    await load()
  } catch {
    // 已提示
  }
}

// ---------------- 删除 ----------------
async function handleDelete(row: RoleVO) {
  try {
    await ElMessageBox.confirm(`确定删除角色「${row.name}」吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    await load()
  } catch {
    // 已提示
  }
}

onMounted(() => {
  void load()
})
</script>

<template>
  <div class="page-card">
    <el-form :inline="true" :model="query" class="toolbar" @submit.prevent>
      <el-form-item label="关键字">
        <el-input
          v-model="query.keyword"
          placeholder="角色编码 / 名称"
          clearable
          style="width: 180px"
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width: 110px">
          <el-option
            v-for="item in STATUS_OPTIONS"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
      <el-form-item class="toolbar__right">
        <el-button v-if="canCreate" type="primary" @click="openCreate">新增角色</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="code" label="编码" min-width="130" />
      <el-table-column prop="name" label="名称" min-width="120" />
      <el-table-column label="数据范围" width="110">
        <template #default="{ row }">{{ labelOf(DATA_SCOPE_OPTIONS, row.dataScope) }}</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="70" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ labelOf(STATUS_OPTIONS, row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="160">
        <template #default="{ row }">{{ row.remark || '-' }}</template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="210" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canUpdate" link type="primary" size="small" @click="openEdit(row as RoleVO)">
            编辑
          </el-button>
          <el-button
            v-if="canAssign && row.code !== 'SUPER_ADMIN'"
            link
            type="primary"
            size="small"
            @click="openPermissions(row as RoleVO)"
          >
            分配权限
          </el-button>
          <el-button
            v-if="canDelete"
            link
            type="danger"
            size="small"
            :disabled="['SUPER_ADMIN', 'ADMIN', 'USER'].includes(row.code)"
            @click="handleDelete(row as RoleVO)"
          >
            删除
          </el-button>
        </template>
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

    <!-- 新增角色 -->
    <el-dialog v-model="createVisible" title="新增角色" width="500px" destroy-on-close>
      <el-form ref="createRef" :model="createForm" :rules="createRules" label-width="90px">
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="createForm.code" placeholder="如 OPERATOR，创建后不可修改" />
        </el-form-item>
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="createForm.name" maxlength="50" />
        </el-form-item>
        <el-form-item label="数据范围" prop="dataScope">
          <el-select v-model="createForm.dataScope" style="width: 100%">
            <el-option
              v-for="item in DATA_SCOPE_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="createForm.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="createForm.status">
            <el-radio v-for="item in STATUS_OPTIONS" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="2" maxlength="200" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">保存</el-button>
      </template>
    </el-dialog>

    <!-- 编辑角色 -->
    <el-dialog v-model="editVisible" title="编辑角色" width="500px" destroy-on-close>
      <el-form ref="editRef" :model="editForm" :rules="editRules" label-width="90px">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="editForm.name" maxlength="50" />
        </el-form-item>
        <el-form-item label="数据范围" prop="dataScope">
          <el-select v-model="editForm.dataScope" style="width: 100%">
            <el-option
              v-for="item in DATA_SCOPE_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="editForm.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="editForm.status">
            <el-radio v-for="item in STATUS_OPTIONS" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editForm.remark" type="textarea" :rows="2" maxlength="200" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 分配权限 -->
    <el-dialog
      v-model="permVisible"
      :title="`分配权限 - ${permRoleName}`"
      width="520px"
      destroy-on-close
      @opened="applyCheckedKeys"
    >
      <div v-loading="permLoading" class="perm-tree">
        <el-tree
          ref="permTreeRef"
          :data="permTree"
          node-key="id"
          show-checkbox
          default-expand-all
          :props="{ label: 'name', children: 'children' }"
        />
      </div>
      <p class="dialog-hint">保存后持有该角色的用户会话立即失效，需要重新登录。</p>
      <template #footer>
        <el-button @click="permVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPermissions">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.toolbar {
  &__right {
    margin-left: auto;
  }
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.perm-tree {
  max-height: 420px;
  overflow-y: auto;
  border: 1px solid var(--app-border);
  border-radius: 4px;
  padding: 8px 0;
}

.dialog-hint {
  margin: 10px 0 0;
  font-size: 12px;
  color: var(--app-text-muted);
}
</style>
