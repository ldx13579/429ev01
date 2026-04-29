import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'contract',
        name: 'Contract',
        meta: { title: '合同管理', icon: 'Document' },
        children: [
          {
            path: 'list',
            name: 'ContractList',
            component: () => import('@/views/contract/list.vue'),
            meta: { title: '合同列表' }
          },
          {
            path: 'form',
            name: 'ContractForm',
            component: () => import('@/views/contract/form.vue'),
            meta: { title: '合同起草' }
          }
        ]
      },
      {
        path: 'declaration',
        name: 'Declaration',
        meta: { title: '报关管理', icon: 'Tickets' },
        children: [
          {
            path: 'list',
            name: 'DeclarationList',
            component: () => import('@/views/declaration/list.vue'),
            meta: { title: '报关单列表' }
          }
        ]
      },
      {
        path: 'logistics',
        name: 'Logistics',
        meta: { title: '物流跟踪', icon: 'Van' },
        children: [
          {
            path: 'list',
            name: 'LogisticsList',
            component: () => import('@/views/logistics/list.vue'),
            meta: { title: '物流单列表' }
          },
          {
            path: 'alert',
            name: 'LogisticsAlert',
            component: () => import('@/views/logistics/alert.vue'),
            meta: { title: '预警管理' }
          }
        ]
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()
  document.title = to.meta.title ? `${to.meta.title} - 进出口管理系统` : '进出口管理系统'

  if (to.meta.requiresAuth === false) {
    next()
    return
  }

  if (!userStore.isLoggedIn) {
    next('/login')
    return
  }

  if (!userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch {
      userStore.logout()
      next('/login')
      return
    }
  }

  next()
})

export default router
