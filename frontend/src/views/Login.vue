<template>
  <div class="login-page">
    <div class="login-decor decor-1"></div>
    <div class="login-decor decor-2"></div>

    <div class="login-wrapper">
      <div class="brand">
        <div class="brand-icon">
          <el-icon :size="40" color="#ffffff"><Notebook /></el-icon>
        </div>
        <h1 class="brand-title">Banana在线练习系统</h1>
        <p class="brand-desc">练测结合 · 错题追踪 · 学习诊断 · 精准提升</p>
        <ul class="brand-features">
          <li><el-icon><CircleCheckFilled /></el-icon> 多学科、多知识点随机组卷练习</li>
          <li><el-icon><CircleCheckFilled /></el-icon> 自动判分与错题本智能沉淀</li>
          <li><el-icon><CircleCheckFilled /></el-icon> 知识点掌握度雷达与学习趋势诊断</li>
        </ul>
      </div>

      <el-card class="login-card" shadow="always">
        <el-tabs v-model="activeTab" class="login-tabs" stretch>
          <!-- 登录 -->
          <el-tab-pane label="登录" name="login">
            <el-form
              ref="loginFormRef"
              :model="loginForm"
              :rules="loginRules"
              label-position="top"
              size="large"
              @keyup.enter="handleLogin"
            >
              <el-form-item label="用户名" prop="username">
                <el-input v-model.trim="loginForm.username" placeholder="请输入用户名" clearable :prefix-icon="User" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  show-password
                  :prefix-icon="Lock"
                />
              </el-form-item>
              <el-button type="primary" class="submit-btn" size="large" :loading="loginLoading" @click="handleLogin">
                登 录
              </el-button>
            </el-form>

            <div class="account-tip">
              <div class="account-tip-title">演示账号</div>
              <div class="account-tip-row">
                <el-tag type="danger" effect="plain" size="small">管理员</el-tag>
                <span class="account-text">admin / admin123</span>
                <el-button link type="primary" size="small" @click="fillAccount('admin', 'admin123')">填入</el-button>
              </div>
              <div class="account-tip-row">
                <el-tag type="success" effect="plain" size="small">演示用户</el-tag>
                <span class="account-text">demo / 123456</span>
                <el-button link type="primary" size="small" @click="fillAccount('demo', '123456')">填入</el-button>
              </div>
            </div>
          </el-tab-pane>

          <!-- 注册 -->
          <el-tab-pane label="注册" name="register">
            <el-form
              ref="registerFormRef"
              :model="registerForm"
              :rules="registerRules"
              label-position="top"
              size="large"
              @keyup.enter="handleRegister"
            >
              <el-form-item label="用户名" prop="username">
                <el-input v-model.trim="registerForm.username" placeholder="3~20 位字母、数字或下划线" clearable :prefix-icon="User" />
              </el-form-item>
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model.trim="registerForm.nickname" placeholder="请输入昵称（选填）" clearable />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model.trim="registerForm.email" placeholder="请输入邮箱（选填）" clearable :prefix-icon="Message" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input
                  v-model="registerForm.password"
                  type="password"
                  placeholder="6~32 位密码"
                  show-password
                  :prefix-icon="Lock"
                />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input
                  v-model="registerForm.confirmPassword"
                  type="password"
                  placeholder="请再次输入密码"
                  show-password
                  :prefix-icon="Lock"
                />
              </el-form-item>
              <el-button type="primary" class="submit-btn" size="large" :loading="registerLoading" @click="handleRegister">
                注 册
              </el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Message } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const activeTab = ref('login')
const loginLoading = ref(false)
const registerLoading = ref(false)
const loginFormRef = ref(null)
const registerFormRef = ref(null)

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需在 3~20 位之间', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  nickname: [{ max: 30, message: '昵称最多 30 个字符', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需在 6~32 位之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

function fillAccount(username, password) {
  loginForm.username = username
  loginForm.password = password
}

async function handleLogin() {
  if (!loginFormRef.value) return
  try {
    await loginFormRef.value.validate()
  } catch (e) {
    return
  }
  loginLoading.value = true
  try {
    const user = await auth.login({ username: loginForm.username, password: loginForm.password })
    ElMessage.success('登录成功')
    const redirect = route.query.redirect
    if (redirect && typeof redirect === 'string') {
      router.replace(redirect)
    } else {
      router.replace(user && user.role === 'ADMIN' ? '/admin' : '/home')
    }
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  } finally {
    loginLoading.value = false
  }
}

async function handleRegister() {
  if (!registerFormRef.value) return
  try {
    await registerFormRef.value.validate()
  } catch (e) {
    return
  }
  registerLoading.value = true
  try {
    await auth.register({
      username: registerForm.username,
      password: registerForm.password,
      nickname: registerForm.nickname || undefined,
      email: registerForm.email || undefined
    })
    ElMessage.success('注册成功，请使用新账号登录')
    loginForm.username = registerForm.username
    loginForm.password = ''
    activeTab.value = 'login'
    registerFormRef.value.resetFields()
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  } finally {
    registerLoading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #10241c 0%, #14503a 55%, #0f3d2e 100%);
  overflow: hidden;
  padding: 24px;
}

.login-decor {
  position: absolute;
  border-radius: 50%;
  filter: blur(4px);
  opacity: 0.35;
}

.decor-1 {
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, #10a35a 0%, transparent 70%);
  top: -120px;
  right: -80px;
}

.decor-2 {
  width: 520px;
  height: 520px;
  background: radial-gradient(circle, #36cfc9 0%, transparent 70%);
  bottom: -200px;
  left: -140px;
}

.login-wrapper {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 64px;
  width: 100%;
  max-width: 1080px;
  justify-content: center;
}

.brand {
  flex: 1;
  max-width: 460px;
  color: #ffffff;
}

.brand-icon {
  width: 72px;
  height: 72px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.16);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
  backdrop-filter: blur(6px);
}

.brand-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 12px;
  letter-spacing: 1px;
}

.brand-desc {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.78);
  margin: 0 0 28px;
  letter-spacing: 1px;
}

.brand-features {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.brand-features li {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.86);
}

.brand-features .el-icon {
  color: #67e8c3;
  font-size: 16px;
}

.login-card {
  width: 420px;
  flex-shrink: 0;
  border-radius: 16px;
  padding: 8px 8px 4px;
}

.login-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 600;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
  letter-spacing: 4px;
  font-weight: 600;
}

.account-tip {
  margin-top: 18px;
  padding: 12px 14px;
  border-radius: 8px;
  background: #f5f7fa;
  font-size: 13px;
}

.account-tip-title {
  font-weight: 600;
  color: #606266;
  margin-bottom: 8px;
}

.account-tip-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 6px;
}

.account-text {
  color: #606266;
  font-family: Consolas, Monaco, monospace;
  flex: 1;
}

@media (max-width: 900px) {
  .brand {
    display: none;
  }

  .login-card {
    width: 100%;
    max-width: 420px;
  }
}
</style>
