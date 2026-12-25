import { createRouter, createWebHistory } from 'vue-router'
import { routes as autoRoutes } from 'vue-router/auto-routes'
import { getToken } from '@/utils/api'
import { useUserStore } from '@/stores/user'
import DefaultLayout from '@/layouts/DefaultLayout.vue'

// 将非 blank 布局的自动文件路由统一包裹到 DefaultLayout 中，新增 pages/** 无需手改路由表
const blankRoutes = autoRoutes.filter(r => r.meta?.layout === 'blank')
const layoutChildren = autoRoutes
  .filter(r => r.meta?.layout !== 'blank')
  .map(r => ({ ...r, path: r.path.replace(/^\//, '') }))

const router = createRouter({
  history: createWebHistory(),
  routes: [
    ...blankRoutes,
    {
      path: '/',
      component: DefaultLayout,
      children: layoutChildren,
    },
  ],
})

router.beforeEach(async (to) => {
  if (to.meta.public)
    return true

  const token = getToken()
  if (!token)
    return '/login'

  const store = useUserStore()
  if (!store.loaded) {
    try {
      await store.fetchUserInfo()
    }
    catch {
      return '/login'
    }
  }
  return true
})

export default router
