<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '@/store/user'
import { changePassword, getProfile, updateProfile } from '@/api/profile'
import type { ProfilePayload, UserInfo } from '@/api/types'
import { GENDER_OPTIONS } from '@/utils/dict'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('basic')

// ---------------- 基本资料 ----------------
const infoRef = ref<FormInstance>()
const savingInfo = ref(false)
const infoForm = reactive({
  nickname: '',
  phone: '',
  email: '',
  gender: 0,
  birthday: '',
  signature: '',
})
const infoRules: FormRules = {
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
}

function fillForm(data: UserInfo) {
  Object.assign(infoForm, {
    nickname: data.nickname ?? '',
    phone: data.phone ?? '',
    email: data.email ?? '',
    gender: data.gender ?? 0,
    birthday: data.birthday ?? '',
    signature: data.signature ?? '',
  })
}

async function loadProfile() {
  try {
    const data = await getProfile()
    fillForm(data)
  } catch {
    // 已提示
  }
}

async function submitInfo() {
  const valid = await infoRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }
  savingInfo.value = true
  try {
    const payload: ProfilePayload = {
      nickname: infoForm.nickname || undefined,
      phone: infoForm.phone || undefined,
      email: infoForm.email || undefined,
      avatar: userStore.userInfo?.avatar,
      gender: infoForm.gender,
      birthday: infoForm.birthday || undefined,
      signature: infoForm.signature || undefined,
    }
    await updateProfile(payload)
    await userStore.refreshUserInfo()
    if (userStore.userInfo) {
      fillForm(userStore.userInfo)
    }
    ElMessage.success('资料已更新')
  } catch {
    // 已提示
  } finally {
    savingInfo.value = false
  }
}

// ---------------- 修改密码 ----------------
const pwdRef = ref<FormInstance>()
const pwdSubmitting = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules: FormRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    {
      pattern: /^(?=.*[A-Za-z])(?=.*\d).{6,32}$/,
      message: '6-32 位且同时包含字母和数字',
      trigger: 'blur',
    },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== pwdForm.newPassword) {
          callback(new Error('两次输入的新密码不一致'))
          return
        }
        callback()
      },
      trigger: 'blur',
    },
  ],
}

async function submitPassword() {
  const valid = await pwdRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }
  pwdSubmitting.value = true
  try {
    await changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword,
    })
    ElMessage.success('密码已修改，请重新登录')
    userStore.reset()
    await router.replace('/login')
  } catch {
    // 已提示
  } finally {
    pwdSubmitting.value = false
  }
}

onMounted(() => {
  void loadProfile()
})
</script>

<template>
  <div class="page-card">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="基本资料" name="basic">
        <el-form
          ref="infoRef"
          :model="infoForm"
          :rules="infoRules"
          label-width="90px"
          class="profile-form"
        >
          <el-form-item label="用户名">
            <el-input :model-value="userStore.userInfo?.username ?? ''" disabled />
          </el-form-item>
          <el-form-item label="角色">
            <el-tag
              v-for="role in userStore.userInfo?.roles ?? []"
              :key="role"
              size="small"
              class="tag"
            >
              {{ role }}
            </el-tag>
            <span v-if="!userStore.userInfo?.roles?.length">-</span>
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="infoForm.nickname" maxlength="50" placeholder="怎么称呼你" />
          </el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="infoForm.gender">
              <el-radio v-for="item in GENDER_OPTIONS" :key="item.value" :value="item.value">
                {{ item.label }}
              </el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="生日">
            <el-date-picker
              v-model="infoForm.birthday"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择日期"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="infoForm.phone" maxlength="11" placeholder="选填" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="infoForm.email" maxlength="100" placeholder="选填" />
          </el-form-item>
          <el-form-item label="个性签名">
            <el-input
              v-model="infoForm.signature"
              type="textarea"
              :rows="3"
              maxlength="200"
              show-word-limit
              placeholder="写点介绍自己的话"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="savingInfo" @click="submitInfo">保存资料</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="安全设置" name="security">
        <el-form
          ref="pwdRef"
          :model="pwdForm"
          :rules="pwdRules"
          label-width="100px"
          class="profile-form"
        >
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="pwdForm.oldPassword" type="password" show-password autocomplete="off" />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="pwdForm.newPassword"
              type="password"
              show-password
              autocomplete="off"
              placeholder="6-32 位，含字母和数字"
            />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input v-model="pwdForm.confirmPassword" type="password" show-password autocomplete="off" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="pwdSubmitting" @click="submitPassword">
              修改密码
            </el-button>
            <span class="hint">修改成功后当前登录会失效，需要重新登录</span>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped lang="scss">
.profile-form {
  max-width: 520px;
  padding-top: 8px;
}

.tag + .tag {
  margin-left: 4px;
}

.hint {
  margin-left: 12px;
  font-size: 12px;
  color: var(--app-text-muted);
}
</style>
