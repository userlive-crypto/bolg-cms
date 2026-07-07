import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'

const USER_KEY = 'blog_user'

function getStoredRole() {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? String(JSON.parse(raw)?.role || '').toUpperCase() : null
  } catch {
    return null
  }
}

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/components/AppLayout.vue'),
    redirect: '/dashboard',
    meta: { roles: ['ADMIN'] },
    children: [
      { path: 'dashboard', component: () => import('@/views/dashboard/DashboardView.vue'), meta: { title: '仪表盘' } },
      { path: 'articles', component: () => import('@/views/article/ArticleList.vue'), meta: { title: '文章管理' } },
      { path: 'articles/create', component: () => import('@/views/article/ArticleCreate.vue'), meta: { title: '写文章' } },
      { path: 'articles/:id/edit', component: () => import('@/views/article/ArticleCreate.vue'), meta: { title: '编辑文章' } },
      { path: 'categories', component: () => import('@/views/category/CategoryManage.vue'), meta: { title: '分类管理' } },
      { path: 'tags', component: () => import('@/views/tag/TagManage.vue'), meta: { title: '标签管理' } },
      { path: 'comments', component: () => import('@/views/comment/CommentManage.vue'), meta: { title: '评论管理' } },
      { path: 'users', component: () => import('@/views/user/UserManage.vue'), meta: { title: '用户管理', roles: ['ADMIN'] } }
    ]
  },
  { path: '/home', component: () => import('@/views/front/HomeView.vue'), meta: { requiresAuth: false } },
  { path: '/post/:id', component: () => import('@/views/front/PostView.vue'), meta: { requiresAuth: false } },
  { path: '/front/articles', component: () => import('@/views/front/MyArticlesView.vue') },
  { path: '/front/articles/create', component: () => import('@/views/article/ArticleCreate.vue') },
  { path: '/front/articles/:id/edit', component: () => import('@/views/article/ArticleCreate.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = getToken()
  const role = getStoredRole()
  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next(role === 'ADMIN' ? '/' : '/home')
  } else if (to.meta.roles?.length && !to.meta.roles.includes(role)) {
    next('/home')
  } else {
    next()
  }
})

export default router
