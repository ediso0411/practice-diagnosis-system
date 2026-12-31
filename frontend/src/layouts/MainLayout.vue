<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? '64px' : '220px'" class="layout-aside">
      <div class="logo" @click="goHome">
        <el-icon :size="24" color="#ffffff"><Notebook /></el-icon>
        <span v-if="!collapsed" class="logo-text">练习与诊断系统</span>
      </div>
      <el-scrollbar class="menu-scroll">
        <el-menu
          :default-active="activeMenu"
          :collapse="collapsed"
          :collapse-transition="false"
          router
          class="layout-menu"
        >
          <el-menu-item index="/home">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          <el-menu-item index="/practice">
            <el-icon><EditPen /></el-icon>
            <template #title>在线练习</template>
          </el-menu-item>
          <el-menu-item index="/records">
            <el-icon><Document /></el-icon>
            <template #title>练习记录</template>
          </el-menu-item>
          <el-menu-item index="/wrong">
            <el-icon><Collection /></el-icon>
            <template #title>错题本</template>
          </el-menu-item>
          <el-menu-item index="/diagnosis">
            <el-icon><DataAnalysis /></el-icon>
            <template #title>学情诊断</template>
          </el-menu-item>
          <el-menu-item index="/profile">
            <el-icon><User /></el-icon>
            <template #title>个人中心</template>
          </el-menu-item>

          <template v-if="auth.isAdmin">
            <div v-if="!collapsed" class="menu-group-title">管理后台</div>
            <el-menu-item index="/admin/dashboard">
              <el-icon><Odometer /></el-icon>
              <template #title>控制台</template>
            </el-menu-item>
            <el-menu-item index="/admin/users">
              <el-icon><UserFilled /></el-icon>
              <template #title>用户管理</template>
            </el-menu-item>
            <el-menu-item index="/admin/subjects">
              <el-icon><Reading /></el-icon>
              <template #title>学科管理</template>
            </el-menu-item>
            <el-menu-item index="/admin/kps">
              <el-icon><Share /></el-icon>
              <template #title>知识点管理</template>
            </el-menu-item>
            <el-menu-item index="/admin/questions">
              <el-icon><Tickets /></el-icon>
              <template #title>题库管理</template>
            </el-menu-item>
            <el-menu-item index="/admin/notices">
              <el-icon><Bell /></el-icon>
              <template #title>公告管理</template>
            </el-menu-item>
            <el-menu-item index="/admin/logs">
              <el-icon><List /></el-icon>
              <template #title>操作日志</template>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <el-container class="layout-body">
      <el-header class="layout-header" height="60px">
        <div class="header-left">
          <el-icon class="collapse-btn" :size="20" @click="collapsed = !collapsed">
            <Expand v-if="collapsed" />
            <Fold v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: auth.isAdmin ? '/admin' : '/home' }">
              {{ auth.isAdmin ? '管理后台' : '学习中心' }}
            </el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tag :type="auth.isAdmin ? 'danger' : 'success'" effect="light" round size="small">
            {{ auth.roleLabel }}
          </el-tag>
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-trigger">
              <el-avatar :size="32" class="user-avatar">{{ avatarText }}</el-avatar>
              <span class="user-name">{{ auth.displayName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item v-if="auth.isAdmin" command="admin">
                  <el-icon><Odometer /></el-icon>管理后台
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const collapsed = ref(false)

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/practice/do') || path.startsWith('/practice/result')) {
    return '/practice'
  }
  return path
})

const avatarText = computed(() => {
  const name = auth.displayName || 'U'
  return name.slice(0, 1).toUpperCase()
})

function goHome() {
  router.push(auth.isAdmin ? '/admin' : '/home')
}

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
      .then(() => {
        auth.logout()
        ElMessage.success('已退出登录')
        router.replace('/login')
      })
      .catch(() => {})
  }
}

onMounted(() => {
  if (auth.token && !auth.user) {
    auth.fetchMe().catch(() => {})
  }
})
</script>

<style scoped>
.layout {
  height: 100vh;
  width: 100%;
  overflow: hidden;
}

.layout-aside {
  background: linear-gradient(180deg, #1f2d3d 0%, #17212e 100%);
  display: flex;
  flex-direction: column;
  transition: width 0.2s ease;
  overflow: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  flex-shrink: 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-text {
  color: #ffffff;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.5px;
  white-space: nowrap;
}

.menu-scroll {
  flex: 1;
  background: transparent;
}

.layout-menu {
  border-right: none;
  background: transparent;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: #b7c0cc;
  --el-menu-active-color: #ffffff;
  --el-menu-hover-bg-color: rgba(255, 255, 255, 0.08);
  --el-menu-item-height: 48px;
}

.layout-menu :deep(.el-menu-item) {
  margin: 4px 8px;
  border-radius: 8px;
  height: 44px;
  line-height: 44px;
}

.layout-menu :deep(.el-menu-item:hover) {
  color: #ffffff;
  background-color: rgba(255, 255, 255, 0.08);
}

.layout-menu :deep(.el-menu-item.is-active) {
  color: #ffffff;
  background: linear-gradient(90deg, #409eff 0%, #3a8ee6 100%);
  box-shadow: 0 4px 10px rgba(64, 158, 255, 0.35);
}

.layout-menu:not(.el-menu--collapse) {
  width: 100%;
}

.menu-group-title {
  padding: 16px 20px 8px;
  font-size: 12px;
  color: #6b7785;
  letter-spacing: 1px;
  white-space: nowrap;
}

.layout-body {
  display: flex;
  flex-direction: column;
  min-width: 0;
  background: #f3f5f9;
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #ffffff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.collapse-btn {
  cursor: pointer;
  color: #606266;
}

.collapse-btn:hover {
  color: #409eff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.user-trigger:hover {
  background-color: #f5f7fa;
}

.user-avatar {
  background: linear-gradient(135deg, #409eff, #36cfc9);
  color: #ffffff;
  font-weight: 600;
}

.user-name {
  font-size: 14px;
  color: #303133;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.layout-main {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f3f5f9;
}
</style>
