import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

// 布局组件
const Layout = () => import('@/components/Layout/index.vue')

// 页面路由
const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/LoginView.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'students',
        name: 'Students',
        component: () => import('@/views/students/StudentsView.vue'),
        meta: { title: '学生管理', icon: 'User' }
      },
      {
        path: 'dormitories',
        name: 'Dormitories',
        component: () => import('@/views/dormitories/DormitoriesView.vue'),
        meta: { title: '宿舍管理', icon: 'House' }
      },
      {
        path: 'rules',
        name: 'Rules',
        component: () => import('@/views/rules/RulesView.vue'),
        meta: { title: '扣分规则', icon: 'Document' }
      },
      {
        path: 'records',
        name: 'Records',
        component: () => import('@/views/records/RecordsView.vue'),
        meta: { title: '扣分录入', icon: 'Edit' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/StatisticsView.vue'),
        meta: { title: '统计分析', icon: 'DataAnalysis' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  document.title = `${to.meta.title || '和谐宿舍管理系统'} - 管理后台`

  const token = localStorage.getItem('token')

  if (to.path !== '/login' && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

export default router
