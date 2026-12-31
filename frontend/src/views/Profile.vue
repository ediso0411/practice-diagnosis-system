<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">个人中心</h2>
        <div class="page-subtitle">查看个人账号信息，修改昵称、邮箱与登录密码</div>
      </div>
    </div>

    <el-row :gutter="16">
      <!-- 账号信息 -->
      <el-col :xs="24" :lg="9">
        <el-card v-loading="loading" class="info-card">
          <div class="user-banner">
            <el-avatar :size="72" class="user-avatar">{{ avatarText }}</el-avatar>
            <div class="user-banner-info">
              <div class="user-nickname">{{ currentUser.nickname || currentUser.username || '-' }}</div>
              <div class="user-username">@{{ currentUser.username || '-' }}</div>
              <div class="user-tags">
                <el-tag :type="currentUser.role === 'ADMIN' ? 'danger' : 'success'" size="small" effect="light">
                  {{ currentUser.role === 'ADMIN' ? '管理员' : '普通用户' }}
                </el-tag>
                <el-tag :type="Number(currentUser.status) === 0 ? 'info' : 'success'" size="small" effect="plain">
                  {{ Number(currentUser.status) === 0 ? '已禁用' : '正常' }}
                </el-tag>
              </div>
            </div>
          </div>

          <el-descriptions :column="1" border class="user-desc">
            <el-descriptions-item label="用户名">{{ currentUser.username || '-' }}</el-descriptions-item>
            <el-descriptions-item label="昵称">{{ currentUser.nickname || '-' }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ currentUser.email || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="角色">
              {{ currentUser.role === 'ADMIN' ? '管理员（ADMIN）' : '普通用户（USER）' }}
            </el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ currentUser.createTime || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 修改资料 / 密码 -->
      <el-col :xs="24" :lg="15">
        <el-card class="form-card">
          <template #header>
            <span class="section-title" style="margin-bottom: 0">修改个人资料</span>
          </template>
          <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="90px" class="profile-form">
            <el-form-item label="用户名">
              <el-input :model-value="currentUser.username || ''" disabled />
              <div class="form-tip">用户名注册后不可修改</div>
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model.trim="profileForm.nickname" placeholder="请输入昵称" maxlength="30" show-word-limit clearable />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model.trim="profileForm.email" placeholder="请输入邮箱" maxlength="100" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingProfile" @click="submitProfile">保存修改</el-button>
              <el-button @click="resetProfileForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="form-card">
          <template #header>
            <span class="section-title" style="margin-bottom: 0">修改密码</span>
          </template>
          <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="90px" class="profile-form">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="6~32 位新密码" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingPassword" @click="submitPassword">修改密码</el-button>
              <el-button @click="resetPasswordForm">重置</el-button>
              <span class="form-tip inline-tip">修改成功后需要重新登录</span>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile, updatePassword } from '@/api/user'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const loading = ref(false)
const savingProfile = ref(false)
const savingPassword = ref(false)
const profile = ref(null)
const profileFormRef = ref(null)
const passwordFormRef = ref(null)

const profileForm = reactive({
  nickname: '',
  email: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const currentUser = computed(() => profile.value || auth.user || {})

const avatarText = computed(() => {
  const name = currentUser.value.nickname || currentUser.value.username || 'U'
  return String(name).slice(0, 1).toUpperCase()
})

const profileRules = {
  nickname: [{ max: 30, message: '昵称最多 30 个字符', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '新密码长度需在 6~32 位之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的新密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

function fillForm(user) {
  profileForm.nickname = (user && user.nickname) || ''
  profileForm.email = (user && user.email) || ''
}

async function loadProfile() {
  loading.value = true
  try {
    const data = await getProfile()
    profile.value = data
    fillForm(data)
    if (data) auth.setUser(data)
  } catch (e) {
    if (auth.user) {
      profile.value = auth.user
      fillForm(auth.user)
    }
  } finally {
    loading.value = false
  }
}

function resetProfileForm() {
  fillForm(currentUser.value)
  if (profileFormRef.value) profileFormRef.value.clearValidate()
}

function resetPasswordForm() {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  if (passwordFormRef.value) passwordFormRef.value.clearValidate()
}

async function submitProfile() {
  if (!profileFormRef.value) return
  try {
    await profileFormRef.value.validate()
  } catch (e) {
    return
  }
  savingProfile.value = true
  try {
    const data = await updateProfile({
      nickname: profileForm.nickname,
      email: profileForm.email
    })
    if (data) {
      profile.value = data
      auth.setUser(data)
      fillForm(data)
    }
    ElMessage.success('个人资料已更新')
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  } finally {
    savingProfile.value = false
  }
}

async function submitPassword() {
  if (!passwordFormRef.value) return
  try {
    await passwordFormRef.value.validate()
  } catch (e) {
    return
  }
  savingPassword.value = true
  try {
    await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请使用新密码重新登录')
    auth.logout()
    router.replace('/login')
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  } finally {
    savingPassword.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.info-card {
  margin-bottom: 16px;
}

.user-banner {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 18px;
  margin-bottom: 18px;
  border-bottom: 1px solid #f0f2f5;
}

.user-avatar {
  background: linear-gradient(135deg, #409eff, #36cfc9);
  color: #ffffff;
  font-size: 28px;
  font-weight: 700;
  flex-shrink: 0;
}

.user-banner-info {
  min-width: 0;
}

.user-nickname {
  font-size: 18px;
  font-weight: 700;
  color: #1f2d3d;
  margin-bottom: 4px;
  word-break: break-word;
}

.user-username {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.user-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.user-desc :deep(.el-descriptions__label) {
  width: 96px;
  color: #909399;
  font-weight: normal;
}

.form-card {
  margin-bottom: 16px;
}

.profile-form {
  max-width: 520px;
}

.form-tip {
  font-size: 12px;
  color: #a8abb2;
  line-height: 1.6;
  margin-top: 2px;
}

.inline-tip {
  display: inline-block;
  margin-left: 12px;
  margin-top: 0;
}
</style>
