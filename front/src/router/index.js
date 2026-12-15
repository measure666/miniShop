import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import request, { installAuthInterceptor, getToken, clearToken, userInfo } from '@/utils/request'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),

  routes: [
    {
      path: '/',
      redirect: '/todo'
    },
    {
      path: '/login',
      component: () => import('@/views/LoginView.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/register',
      component: () => import('@/views/Register.vue'),
      meta: { title: '注册' }
    },
    {
      path: '/todo',
      component: () => import('@/views/TodoView.vue'),
      meta: { title: '我的待办', requiresAuth: true }
    },
    {
      path: '/profile',
      component: () => import('@/views/ProfileView.vue'),
      meta: { title: '个人中心', requiresAuth: true }
    },
    { path: '/:pathMatch(.*)*', redirect: '/todo' }
  ]
})

installAuthInterceptor(router)

router.afterEach((to, from, failure) => {
  if (!failure) document.title = `${to.meta.title} · MiniShop`
})

router.beforeEach(async (to, from) => {
  if (!to.meta.requiresAuth) return true

  const token = getToken()
  if (!token) return '/login'

  try {
    // 交给后端校验 Token，个人中心直接复用查询结果。
    const { data: result } = await request.get('/user/info', { handleRedirect: true })
    if (token !== getToken()) return false

    if (result.code !== 1 || !result.data) {
      clearToken()
      ElMessage.error(result.msg || '获取个人信息失败')
      return '/login'
    }

    userInfo.value = result.data
    return true
  } catch (error) {
    if (error.response?.status === 401) {
      ElMessage.warning('登录已失效，请重新登录')
      return '/login'
    }

    // 网络或服务故障时保留 Token。首次打开页面时没有可返回的页面。
    ElMessage.error('查询个人信息失败，请稍后重试')
    return from.matched.length ? false : '/login'
  }
})

export default router
