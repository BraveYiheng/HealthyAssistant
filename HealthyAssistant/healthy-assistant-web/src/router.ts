import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import LoginView    from './views/LoginView.vue'
import RegisterView from './views/RegisterView.vue'
import AppLayout    from './views/AppLayout.vue'
import { useAuth }  from './composables/useAuth'

// ── 普通用户页面（懒加载）──────────────────────────────────────────────────────
const DashboardView = () => import('./views/DashboardView.vue')
const AssessView    = () => import('./views/AssessView.vue')
const DietView      = () => import('./views/DietView.vue')
const ExerciseView  = () => import('./views/ExerciseView.vue')
const SleepView     = () => import('./views/SleepView.vue')
const HabitView     = () => import('./views/HabitView.vue')
const ChatView      = () => import('./views/ChatView.vue')

// ── 管理员页面（懒加载）───────────────────────────────────────────────────────
const AdminLayout      = () => import('./views/admin/AdminLayout.vue')
const AdminUsersView   = () => import('./views/admin/AdminUsersView.vue')
const AdminConfigView  = () => import('./views/admin/AdminConfigView.vue')
const AdminMonitorView = () => import('./views/admin/AdminMonitorView.vue')

const routes: RouteRecordRaw[] = [
  { path: '/',        redirect: '/login' },
  { path: '/login',    component: LoginView },
  { path: '/register', component: RegisterView },

  // ── 普通用户（需登录）──────────────────────────────────────────────────────
  {
    path: '/',
    component: AppLayout,
    meta: { requiresAuth: true },
    children: [
      { path: 'dashboard', component: DashboardView },
      { path: 'assess',    component: AssessView },
      { path: 'diet',      component: DietView },
      { path: 'exercise',  component: ExerciseView },
      { path: 'sleep',     component: SleepView },
      { path: 'habit',     component: HabitView },
      { path: 'chat',      component: ChatView },
    ],
  },

  // ── 管理员后台（需登录 + role=1）─────────────────────────────────────────
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '',        redirect: '/admin/users' },
      { path: 'users',   component: AdminUsersView,   meta: { title: '用户管理' } },
      { path: 'config',  component: AdminConfigView,  meta: { title: '系统配置' } },
      { path: 'monitor', component: AdminMonitorView, meta: { title: '数据监控' } },
    ],
  },

  // 兜底重定向
  { path: '/:pathMatch(.*)*', redirect: '/login' },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, _from, next) => {
  const { token, user } = useAuth()
  const authed  = !!token.value
  const isAdmin = authed && user.value?.role === 1

  // 未登录访问需鉴权页面 → 跳登录
  if (to.meta.requiresAuth && !authed) {
    return next('/login')
  }

  // 已登录但非管理员访问管理后台 → 跳普通首页
  if (to.meta.requiresAdmin && !isAdmin) {
    return next('/dashboard')
  }

  // 已登录访问登录/注册页 → 按角色分流
  if ((to.path === '/login' || to.path === '/register') && authed) {
    return next(isAdmin ? '/admin' : '/dashboard')
  }

  next()
})

export default router