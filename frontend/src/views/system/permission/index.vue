<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '@/store/user'
import {
  createPermission,
  deletePermission,
  getPermissionTree,
  updatePermission,
} from '@/api/system/permission'
import type { PermissionNode, PermissionPayload } from '@/api/types'
import {
  HTTP_METHOD_OPTIONS,
  PERMISSION_TYPE_OPTIONS,
  STATUS_OPTIONS,
  labelOf,
  permissionTypeTag,
} from '@/utils/dict'

const userStore = useUserStore()

const canCreate = computed(() => userStore.hasPermission('system:permission:create'))
const canUpdate = computed(() => userStore.hasPermission('system:permission:update'))
const canDelete = computed(() => userStore.hasPermission('system:permission:delete'))

const loading = ref(false)
const tree = ref<PermissionNode[]>([])

async function load() {
  loading.value = true
  try {
    tree.value = await getPermissionTree()
  } catch {
    // 已提示
  } finally {
    loading.value = false
  }
}

// ---------------- 新增 / 编辑 ----------------
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({
  id: 0,
  parentId: 0,
  type: 2,
  name: '',
  code: '',
  path: '',
  component: '',
  icon: '',
  method: 'GET',
  sort: 0,
  visible: 1,
  status: 1,
})

const dialogTitle = computed(() => (form.id ? '编辑权限节点' : '新增权限节点'))
const parentOptions = computed(() => [{ id: 0, name: '根节点', children: tree.value }])
const isDirOrMenu = computed(() => form.type === 1 || form.type === 2)

const rules: FormRules = {
  name: [{ required: true, message: '请输入权限名称', trigger: 'blur' }],
  code: [
    {
      validator: (_rule, value, callback) => {
        if (form.type === 1) {
          callback()
          return
        }
        if (!value) {
          callback(new Error('请输入权限标识'))
          return
        }
        if (!/^[a-z][a-z0-9-]*(:[a-z][a-z0-9-]*)+$/.test(value)) {
          callback(new Error('格式为小写字母/数字/中划线并用冒号分隔，如 system:user:list'))
          return
        }
        callback()
      },
      trigger: 'blur',
    },
  ],
  path: [
    {
      validator: (_rule, value, callback) => {
        if (!isDirOrMenu.value) {
          callback()
          return
        }
        if (!value) {
          callback(new Error('请输入路由路径'))
          return
        }
        if (!value.startsWith('/')) {
          callback(new Error('路由路径需以 / 开头'))
          return
        }
        callback()
      },
      trigger: 'blur',
    },
  ],
  component: [
    {
      validator: (_rule, value, callback) => {
        if (form.type !== 2) {
          callback()
          return
        }
        if (!value) {
          callback(new Error('请输入组件路径'))
          return
        }
        callback()
      },
      trigger: 'blur',
    },
  ],
  method: [
    {
      validator: (_rule, value, callback) => {
        if (form.type !== 4) {
          callback()
          return
        }
        if (!value) {
          callback(new Error('请选择请求方法'))
          return
        }
        callback()
      },
      trigger: 'change',
    },
  ],
}

function openCreate(parent?: PermissionNode) {
  Object.assign(form, {
    id: 0,
    parentId: parent?.id ?? 0,
    type: parent?.type === 2 ? 3 : 2,
    name: '',
    code: '',
    path: '',
    component: '',
    icon: '',
    method: 'GET',
    sort: 0,
    visible: 1,
    status: 1,
  })
  dialogVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(row: PermissionNode) {
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId ?? 0,
    type: row.type,
    name: row.name,
    code: row.code ?? '',
    path: row.path ?? '',
    component: row.component ?? '',
    icon: row.icon ?? '',
    method: row.method ?? 'GET',
    sort: row.sort ?? 0,
    visible: row.visible ?? 1,
    status: row.status ?? 1,
  })
  dialogVisible.value = true
  formRef.value?.clearValidate()
}

async function submit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }
  const payload: PermissionPayload = {
    parentId: form.parentId,
    type: form.type,
    name: form.name.trim(),
    sort: form.sort,
    status: form.status,
    visible: isDirOrMenu.value ? form.visible : undefined,
    code: form.type === 1 ? undefined : form.code.trim(),
    path: isDirOrMenu.value ? form.path.trim() : undefined,
    component: form.type === 2 ? form.component.trim() : undefined,
    icon: isDirOrMenu.value ? form.icon.trim() || undefined : undefined,
    method: form.type === 4 ? form.method : undefined,
  }
  try {
    if (form.id) {
      await updatePermission(form.id, payload)
      ElMessage.success('更新成功')
    } else {
      await createPermission(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await load()
  } catch {
    // 已提示
  }
}

async function handleDelete(row: PermissionNode) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.name}」吗？绑定该权限的角色会同步解除。`, '提示', {
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await deletePermission(row.id)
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
    <div class="toolbar">
      <el-button v-if="canCreate" type="primary" @click="openCreate()">新增根权限</el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="tree"
      row-key="id"
      border
      default-expand-all
      :tree-props="{ children: 'children' }"
    >
      <el-table-column prop="name" label="名称" min-width="170" />
      <el-table-column label="类型" width="80">
        <template #default="{ row }">
          <el-tag :type="permissionTypeTag(row.type)" size="small">
            {{ labelOf(PERMISSION_TYPE_OPTIONS, row.type) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="权限标识" min-width="170">
        <template #default="{ row }">{{ row.code || '-' }}</template>
      </el-table-column>
      <el-table-column label="路由路径" min-width="140">
        <template #default="{ row }">{{ row.path || '-' }}</template>
      </el-table-column>
      <el-table-column label="组件路径" min-width="170">
        <template #default="{ row }">{{ row.component || '-' }}</template>
      </el-table-column>
      <el-table-column label="方法" width="80">
        <template #default="{ row }">{{ row.method || '-' }}</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="70" />
      <el-table-column label="显示" width="70">
        <template #default="{ row }">{{ row.visible === 1 ? '显示' : '隐藏' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ labelOf(STATUS_OPTIONS, row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="210" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="canCreate && row.type !== 3 && row.type !== 4"
            link
            type="primary"
            size="small"
            @click="openCreate(row as PermissionNode)"
          >
            新增子节点
          </el-button>
          <el-button v-if="canUpdate" link type="primary" size="small" @click="openEdit(row as PermissionNode)">
            编辑
          </el-button>
          <el-button v-if="canDelete" link type="danger" size="small" @click="handleDelete(row as PermissionNode)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="540px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="父级节点">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            node-key="id"
            :props="{ label: 'name', children: 'children' }"
            check-strictly
            :render-after-expand="false"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio
              v-for="item in PERMISSION_TYPE_OPTIONS"
              :key="item.value"
              :value="item.value"
            >
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" maxlength="50" />
        </el-form-item>
        <el-form-item v-if="form.type !== 1" label="权限标识" prop="code">
          <el-input v-model="form.code" maxlength="100" placeholder="如 system:user:list" />
        </el-form-item>
        <el-form-item v-if="isDirOrMenu" label="路由路径" prop="path">
          <el-input v-model="form.path" maxlength="200" placeholder="如 /system/user" />
        </el-form-item>
        <el-form-item v-if="form.type === 2" label="组件路径" prop="component">
          <el-input v-model="form.component" maxlength="200" placeholder="如 system/user/index" />
        </el-form-item>
        <el-form-item v-if="isDirOrMenu" label="图标">
          <el-input v-model="form.icon" maxlength="50" placeholder="Element Plus 图标名，如 Setting" />
        </el-form-item>
        <el-form-item v-if="form.type === 4" label="请求方法" prop="method">
          <el-select v-model="form.method" style="width: 100%">
            <el-option v-for="method in HTTP_METHOD_OPTIONS" :key="method" :label="method" :value="method" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item v-if="isDirOrMenu" label="显示">
          <el-radio-group v-model="form.visible">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio v-for="item in STATUS_OPTIONS" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.toolbar {
  margin-bottom: 16px;
}
</style>
