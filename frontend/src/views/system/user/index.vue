<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '@/store/user'
import {
  assignUserRoles,
  createUser,
  deleteUser,
  pageUsers,
  resetUserPassword,
  updateUser,
  updateUserStatus,
} from '@/api/system/user'
import { listRoleOptions } from '@/api/system/role'
import type { RoleOption, UserCreatePayload, UserUpdatePayload, UserVO } from '@/api/types'
import { GENDER_OPTIONS, STATUS_OPTIONS, labelOf } from '@/utils/dict'
import { cleanParams, formatDateTime } from '@/utils/common'

const userStore = useUserStore()

const canCreate = computed(() => userStore.hasPermission('system:user:create'))
const canUpdate = computed(() => userStore.hasPermission('system:user:update'))
const canDelete = computed(() => userStore.hasPermission('system:user:delete'))
const canResetPwd = computed(() => userStore.hasPermission('system:user:reset-password'))
const canAssignRole = computed(() => userStore.hasPermission('system:user:assign-role'))

const loading = ref(false)
const rows = ref<UserVO[]>([])
const total = ref(0)
const query = reactive<{ page: number; size: number; username: string; status?: number | string }>({
  page: 1,
  size: 10,
  username: '',
  status: undefined,
})
const roleOptions = ref<RoleOption[]>([])

async function load() {
  loading.value = true
  try {
    const data = await pageUsers(cleanParams({ ...query }))
    rows.value = data.records
    total.value = data.total
  } catch {
    // 提示由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

async function loadRoleOptions() {
  try {
    roleOptions.value = await listRoleOptions()
  } catch {
    roleOptions.value = []
  }
}

function handleSearch() {
  query.page = 1
  void load()
}

function handleReset() {
  query.username = ''
  query.status = undefined
  query.page = 1
  void load()
}

// ---------------- 新增 ----------------
const createVisible = ref(false)
const createRef = ref<FormInstance>()
const createForm = reactive({
  username: '',
  password: '',
  nickname: '',
  phone: '',
  email: '',
  gender: 0,
  birthday: '',
  signature: '',
  status: 1,
  roleIds: [] as number[],
})
const createRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_-]{3,50}$/, message: '3-50 位字母、数字、下划线或中划线', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入初始密码', trigger: 'blur' },
    { pattern: /^(?=.*[A-Za-z])(?=.*\d).{6,32}$/, message: '6-32 位且同时包含字母和数字', trigger: 'blur' },
  ],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
}

function openCreate() {
  Object.assign(createForm, {
    username: '',
    password: '',
    nickname: '',
    phone: '',
    email: '',
    gender: 0,
    birthday: '',
    signature: '',
    status: 1,
    roleIds: [],
  })
  createVisible.value = true
  createRef.value?.clearValidate()
}

async function submitCreate() {
  const valid = await createRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }
  const payload: UserCreatePayload = {
    username: createForm.username.trim(),
    password: createForm.password,
    nickname: createForm.nickname || undefined,
    phone: createForm.phone || undefined,
    email: createForm.email || undefined,
    gender: createForm.gender,
    birthday: createForm.birthday || undefined,
    signature: createForm.signature || undefined,
    status: createForm.status,
    roleIds: createForm.roleIds,
  }
  try {
    await createUser(payload)
    ElMessage.success('新增用户成功')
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
  nickname: '',
  phone: '',
  email: '',
  gender: 0,
  birthday: '',
  signature: '',
  status: 1,
})
const editRules: FormRules = {
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
}

function openEdit(row: UserVO) {
  editId.value = row.id
  Object.assign(editForm, {
    nickname: row.nickname ?? '',
    phone: row.phone ?? '',
    email: row.email ?? '',
    gender: row.gender ?? 0,
    birthday: row.birthday ?? '',
    signature: row.signature ?? '',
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
  const payload: UserUpdatePayload = {
    nickname: editForm.nickname || undefined,
    phone: editForm.phone || undefined,
    email: editForm.email || undefined,
    gender: editForm.gender,
    birthday: editForm.birthday || undefined,
    signature: editForm.signature || undefined,
    status: editForm.status,
  }
  try {
    await updateUser(editId.value, payload)
    ElMessage.success('保存成功')
    editVisible.value = false
    await load()
  } catch {
    // 已提示
  }
}

// ---------------- 分配角色 ----------------
const rolesVisible = ref(false)
const rolesUserId = ref(0)
const rolesUserName = ref('')
const rolesForm = reactive<{ roleIds: number[] }>({ roleIds: [] })

function openRoles(row: UserVO) {
  rolesUserId.value = row.id
  rolesUserName.value = row.username
  rolesForm.roleIds = [...row.roleIds]
  rolesVisible.value = true
}

async function submitRoles() {
  try {
    await assignUserRoles(rolesUserId.value, rolesForm.roleIds)
    ElMessage.success('角色分配成功')
    rolesVisible.value = false
    await load()
  } catch {
    // 已提示
  }
}

// ---------------- 重置密码 ----------------
const pwdVisible = ref(false)
const pwdUserId = ref(0)
const pwdUserName = ref('')
const pwdRef = ref<FormInstance>()
const pwdForm = reactive({ newPassword: '' })
const pwdRules: FormRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { pattern: /^(?=.*[A-Za-z])(?=.*\d).{6,32}$/, message: '6-32 位且同时包含字母和数字', trigger: 'blur' },
  ],
}

function openResetPwd(row: UserVO) {
  pwdUserId.value = row.id
  pwdUserName.value = row.username
  pwdForm.newPassword = ''
  pwdVisible.value = true
  pwdRef.value?.clearValidate()
}

async function submitResetPwd() {
  const valid = await pwdRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }
  try {
    await resetUserPassword(pwdUserId.value, pwdForm.newPassword)
    ElMessage.success('密码已重置')
    pwdVisible.value = false
  } catch {
    // 已提示
  }
}

// ---------------- 删除 / 启停 ----------------
async function handleDelete(row: UserVO) {
  try {
    await ElMessageBox.confirm(`确定删除用户「${row.username}」吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    await load()
  } catch {
    // 已提示
  }
}

async function handleStatusChange(row: UserVO, value: string | number | boolean) {
  const next = Number(value)
  try {
    await updateUserStatus(row.id, next)
    ElMessage.success(next === 1 ? '已启用' : '已禁用')
  } catch {
    // 已提示
  } finally {
    await load()
  }
}

onMounted(() => {
  void load()
  void loadRoleOptions()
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
          style="width: 160px"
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
        <el-button v-if="canCreate" type="primary" @click="openCreate">新增用户</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="用户名" min-width="110" />
      <el-table-column label="昵称" min-width="110">
        <template #default="{ row }">{{ row.nickname || '-' }}</template>
      </el-table-column>
      <el-table-column label="性别" width="70">
        <template #default="{ row }">{{ labelOf(GENDER_OPTIONS, row.gender) }}</template>
      </el-table-column>
      <el-table-column label="角色" min-width="170">
        <template #default="{ row }">
          <template v-if="row.roles && row.roles.length">
            <el-tag v-for="role in row.roles" :key="role" size="small" class="tag">{{ role }}</el-tag>
          </template>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status"
            :active-value="1"
            :inactive-value="0"
            :disabled="row.id === userStore.userInfo?.id || !canUpdate"
            @change="handleStatusChange(row as UserVO, $event)"
          />
        </template>
      </el-table-column>
      <el-table-column label="最后登录" min-width="160">
        <template #default="{ row }">{{ formatDateTime(row.lastLoginAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="230" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canUpdate" link type="primary" size="small" @click="openEdit(row as UserVO)">
            编辑
          </el-button>
          <el-button v-if="canAssignRole" link type="primary" size="small" @click="openRoles(row as UserVO)">
            分配角色
          </el-button>
          <el-button v-if="canResetPwd" link type="primary" size="small" @click="openResetPwd(row as UserVO)">
            重置密码
          </el-button>
          <el-button
            v-if="canDelete"
            link
            type="danger"
            size="small"
            :disabled="row.id === userStore.userInfo?.id || row.username === 'admin'"
            @click="handleDelete(row as UserVO)"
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

    <!-- 新增用户 -->
    <el-dialog v-model="createVisible" title="新增用户" width="560px" destroy-on-close>
      <el-form ref="createRef" :model="createForm" :rules="createRules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="createForm.username" placeholder="3-50 位字母、数字、下划线或中划线" />
        </el-form-item>
        <el-form-item label="初始密码" prop="password">
          <el-input v-model="createForm.password" type="password" show-password placeholder="6-32 位，含字母和数字" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="createForm.nickname" maxlength="50" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="createForm.phone" maxlength="11" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="createForm.email" maxlength="100" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="createForm.gender">
            <el-radio v-for="item in GENDER_OPTIONS" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker
            v-model="createForm.birthday"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="个性签名">
          <el-input v-model="createForm.signature" type="textarea" :rows="2" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="createForm.status">
            <el-radio v-for="item in STATUS_OPTIONS" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="createForm.roleIds" multiple placeholder="可暂不分配" style="width: 100%">
            <el-option
              v-for="role in roleOptions"
              :key="role.id"
              :label="`${role.name} (${role.code})`"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">保存</el-button>
      </template>
    </el-dialog>

    <!-- 编辑用户 -->
    <el-dialog v-model="editVisible" title="编辑用户" width="560px" destroy-on-close>
      <el-form ref="editRef" :model="editForm" :rules="editRules" label-width="90px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" maxlength="50" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" maxlength="11" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" maxlength="100" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="editForm.gender">
            <el-radio v-for="item in GENDER_OPTIONS" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker
            v-model="editForm.birthday"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="个性签名">
          <el-input v-model="editForm.signature" type="textarea" :rows="2" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group
            v-model="editForm.status"
            :disabled="editId === userStore.userInfo?.id"
          >
            <el-radio v-for="item in STATUS_OPTIONS" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 分配角色 -->
    <el-dialog v-model="rolesVisible" :title="`分配角色 - ${rolesUserName}`" width="480px" destroy-on-close>
      <el-select v-model="rolesForm.roleIds" multiple placeholder="请选择角色（可清空）" style="width: 100%">
        <el-option
          v-for="role in roleOptions"
          :key="role.id"
          :label="`${role.name} (${role.code})`"
          :value="role.id"
        />
      </el-select>
      <p class="dialog-hint">保存后该用户会话立即失效，需要重新登录。</p>
      <template #footer>
        <el-button @click="rolesVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoles">保存</el-button>
      </template>
    </el-dialog>

    <!-- 重置密码 -->
    <el-dialog v-model="pwdVisible" :title="`重置密码 - ${pwdUserName}`" width="440px" destroy-on-close>
      <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="80px">
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="6-32 位，含字母和数字" />
        </el-form-item>
      </el-form>
      <p class="dialog-hint">重置后该用户会话立即失效。</p>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" @click="submitResetPwd">确定</el-button>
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

.tag + .tag {
  margin-left: 4px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.dialog-hint {
  margin: 10px 0 0;
  font-size: 12px;
  color: var(--app-text-muted);
}
</style>
