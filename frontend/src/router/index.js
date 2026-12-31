import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页面板' }
      },
      {
        path: 'practice',
        name: 'Practice',
        component: () => import('@/views/Practice.vue'),
        meta: { title: '在线练习' }
      },
      {
        path: 'practice/do/:recordId',
        name: 'PracticeDo',
        component: () => import('@/views/PracticeDo.vue'),
        meta: { title: '答题' }
      },
      {
        path: 'practice/result/:recordId',
        name: 'PracticeResult',
        component: () => import('@/views/PracticeResult.vue'),
        meta: { title: '练习结果' }
      },
      {
        path: 'records',
        name: 'Records',
        component: () => import('@/views/Records.vue'),
        meta: { title: '练习记录' }
      },
      {
        path: 'wrong',
        name: 'Wrong',
        component: () => import('@/views/Wrong.vue'),
        meta: { title: '错题本' }
      },
      {
        path: 'diagnosis',
        name: 'Diagnosis',
        component: () => import('@/views/Diagnosis.vue'),
        meta: { title: '学习诊断' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'admin',
        redirect: '/admin/dashboard',
        meta: { title: '管理后台', admin: true }
      },
      {
        path: 'admin/dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/AdminDashboard.vue'),
        meta: { title: '控制台', admin: true }
      },
      {
        path: 'admin/users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/AdminUsers.vue'),
        meta: { title: '用户管理', admin: true }
      },
      {
        path: 'admin/subjects',
        name: 'AdminSubjects',
        component: () => import('@/views/admin/AdminSubjects.vue'),
        meta: { title: '学科管理', admin: true }
      },
      {
        path: 'admin/kps',
        name: 'AdminKps',
        component: () => import('@/views/admin/AdminKps.vue'),
        meta: { title: '知识点管理', admin: true }
      },
      {
        path: 'admin/questions',
        name: 'AdminQuestions',
        component: () => import('@/views/admin/AdminQuestions.vue'),
        meta: { title: '题库管理', admin: true }
      },
      {
        path: 'admin/notices',
        name: 'AdminNotices',
        component: () => import('@/views/admin/AdminNotices.vue'),
        meta: { title: '公告管理', admin: true }
      },
      {
        path: 'admin/logs',
        name: 'AdminLogs',
        component: () => import('@/views/admin/AdminLogs.vue'),
        meta: { title: '操作日志', admin: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  const auth = useAuthStore()
  document.title = to.meta && to.meta.title ? `${to.meta.title} - Banana在线练习系统` : 'Banana在线练习系统'

  // 已登录访问登录页 -> 按角色回首页
  if (to.path === '/login') {
    if (auth.isLoggedIn) {
      return next(auth.isAdmin ? '/admin' : '/home')
    }
    return next()
  }

  // 未登录 -> 跳登录页
  if (!auth.isLoggedIn) {
    const query = {}
    if (to.fullPath && to.fullPath !== '/' && to.fullPath !== '/home') {
      query.redirect = to.fullPath
    }
    return next({ path: '/login', query })
  }

  // 非管理员访问管理后台 -> 跳首页
  if (to.meta && to.meta.admin && !auth.isAdmin) {
    ElMessage.warning('无权限访问管理后台')
    return next('/home')
  }

  return next()
})

export default router
