<template>
  <div class="layout">
    <!-- 顶部栏 -->
    <header class="layout-header">
      <div class="header-left">
        <div class="logo" @click="goHome">
          <span class="logo-mark"><span class="logo-mark-inner"></span></span>
          <span class="logo-text">Banana在线练习系统</span>
        </div>
        <el-breadcrumb separator="/" class="header-breadcrumb">
          <el-breadcrumb-item :to="{ path: auth.isAdmin ? '/admin' : '/home' }">
            {{ auth.isAdmin ? '管理后台' : '我的学习' }}
          </el-breadcrumb-item>
          <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      <div class="header-right">
        <el-tag :type="auth.isAdmin ? 'warning' : 'success'" effect="light" round size="small">
          {{ auth.roleLabel }}
        </el-tag>
        <el-dropdown trigger="click" @command="handleCommand">
          <div class="user-trigger">
            <el-avatar :size="30" class="user-avatar">{{ avatarText }}</el-avatar>
            <span class="user-name">{{ auth.displayName }}</span>
            <el-icon class="user-caret"><ArrowDown /></el-icon>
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
    </header>

    <div class="layout-body">
      <!-- 左侧边栏 -->
      <aside class="layout-aside" :style="{ width: collapsed ? '64px' : '220px' }">
        <el-scrollbar class="menu-scroll">
          <el-menu
            :default-active="activeMenu"
            :collapse="collapsed"
            :collapse-transition="false"
            router
            class="layout-menu"
          >
            <div v-if="!collapsed" class="menu-group-title">学习</div>
            <div v-else class="menu-group-divider"></div>
            <el-menu-item index="/home">
              <el-icon><HomeFilled /></el-icon>
              <template #title>首页面板</template>
            </el-menu-item>
            <el-menu-item index="/practice">
              <el-icon><EditPen /></el-icon>
              <template #title>在线练习</template>
            </el-menu-item>
            <el-menu-item index="/records">
              <el-icon><Document /></el-icon>
              <template #title>练习记录</template>
            </el-menu-item>

            <div v-if="!collapsed" class="menu-group-title">复盘与积累</div>
            <div v-else class="menu-group-divider"></div>
            <el-menu-item index="/wrong">
              <el-icon><Collection /></el-icon>
              <template #title>错题本</template>
            </el-menu-item>

            <div v-if="!collapsed" class="menu-group-title">数据与诊断</div>
            <div v-else class="menu-group-divider"></div>
            <el-menu-item index="/diagnosis">
              <el-icon><DataAnalysis /></el-icon>
              <template #title>学习诊断</template>
            </el-menu-item>
            <el-menu-item index="/profile">
              <el-icon><User /></el-icon>
              <template #title>个人中心</template>
            </el-menu-item>

            <template v-if="auth.isAdmin">
              <div v-if="!collapsed" class="menu-group-title">管理后台</div>
              <div v-else class="menu-group-divider"></div>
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
        <div class="aside-footer" @click="collapsed = !collapsed">
          <el-icon :size="18">
            <Expand v-if="collapsed" />
            <Fold v-else />
          </el-icon>
          <span v-if="!collapsed" class="aside-footer-text">折叠侧边栏</span>
        </div>
      </aside>

      <!-- 主内容区 -->
      <main class="layout-main">
        <router-view />
      </main>
    </div>
  </div>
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
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--app-bg);
}

/* ---------- 顶部栏 ---------- */
.layout-header {
  height: 58px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 0 22px 0 18px;
  background: #ffffff;
  border-bottom: 1px solid #edf2ee;
  z-index: 20;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 22px;
  min-width: 0;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
}

.logo-mark {
  width: 24px;
  height: 24px;
  margin-left: 4px;
  border-radius: 7px;
  background: linear-gradient(135deg, #1bb96d 0%, #0d9a55 100%);
  transform: rotate(45deg);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 6px rgba(16, 163, 90, 0.3);
}

.logo-mark-inner {
  width: 9px;
  height: 9px;
  border-radius: 2px;
  background: #ffffff;
}

.logo-text {
  font-size: 17px;
  font-weight: 700;
  color: #1f2d3d;
  letter-spacing: 0.5px;
  white-space: nowrap;
}

.header-breadcrumb {
  font-size: 13px;
  white-space: nowrap;
}

.header-breadcrumb :deep(.el-breadcrumb__inner),
.header-breadcrumb :deep(.el-breadcrumb__separator) {
  color: #9aa5a0;
  font-weight: 400;
}

.header-breadcrumb :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #303133;
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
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
  background-color: #f1f6f3;
}

.user-avatar {
  background: linear-gradient(135deg, #1bb96d, #0d9a55);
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

.user-caret {
  color: #909399;
  font-size: 12px;
}

/* ---------- 主体 ---------- */
.layout-body {
  flex: 1;
  min-height: 0;
  min-width: 0;
  display: flex;
  background: var(--app-bg);
}

.layout-aside {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  background: #ffffff;
  border-right: 1px solid #edf2ee;
  transition: width 0.2s ease;
  overflow: hidden;
}

.menu-scroll {
  flex: 1;
}

.layout-menu {
  border-right: none;
  background: #ffffff;
  padding: 8px 0 12px;
  --el-menu-bg-color: #ffffff;
  --el-menu-text-color: #4b5563;
  --el-menu-active-color: #10a35a;
  --el-menu-hover-bg-color: #f1f6f3;
  --el-menu-item-height: 42px;
  --el-menu-item-font-size: 14px;
}

.layout-menu :deep(.el-menu-item) {
  margin: 2px 10px;
  border-radius: 8px;
  height: 42px;
  line-height: 42px;
}

.layout-menu :deep(.el-menu-item .el-icon) {
  color: inherit;
  font-size: 17px;
}

.layout-menu :deep(.el-menu-item:hover) {
  background-color: #f1f6f3;
  color: #1f2d3d;
}

.layout-menu :deep(.el-menu-item.is-active) {
  background-color: var(--app-green-soft);
  color: var(--app-green);
  font-weight: 600;
}

.layout-menu:not(.el-menu--collapse) {
  width: 100%;
}

.menu-group-title {
  padding: 14px 20px 6px;
  font-size: 12px;
  color: #a3ada7;
  letter-spacing: 0.5px;
  white-space: nowrap;
}

.menu-group-divider {
  height: 1px;
  margin: 8px 14px;
  background: #eef2ef;
}

.aside-footer {
  height: 46px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  border-top: 1px solid #eef2ef;
  color: #8a948e;
  font-size: 13px;
  cursor: pointer;
  white-space: nowrap;
  transition: color 0.2s, background-color 0.2s;
}

.aside-footer:hover {
  color: var(--app-green);
  background: #f5faf7;
}

.layout-main {
  flex: 1;
  min-width: 0;
  overflow-y: auto;
  padding: 22px 24px;
  background: var(--app-bg);
}
</style>
