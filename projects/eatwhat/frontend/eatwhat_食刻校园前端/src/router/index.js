import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // === 登录 / 注册 ===
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'register', component: () => import('../views/Register.vue') },

  // === 用户端 ===
  {
    path: '/',
    component: () => import('../layouts/UserLayout.vue'),
    children: [
      // 每次从站点根路径进入时先显示登录页；内部页面仍由登录守卫控制。
      { path: '', redirect: '/login' },
      { path: 'food/wheel', name: 'home', component: () => import('../views/food/FoodWheel.vue') },
      { path: 'food/list', name: 'explore', component: () => import('../views/food/FoodList.vue') },
      { path: 'food/detail/:id', name: 'food-detail', component: () => import('../views/food/FoodDetail.vue') },
      { path: 'shop/detail/:id', name: 'shop-detail', component: () => import('../views/food/ShopDetail.vue') },
      { path: 'user/favorite', name: 'favorite', component: () => import('../views/user/Favorite.vue') },
      { path: 'user/checkin/:foodId', name: 'checkin', component: () => import('../views/user/CheckIn.vue') },
      { path: 'user/points', name: 'points', component: () => import('../views/user/Points.vue') },
      { path: 'ranking', name: 'leaderboard', component: () => import('../views/user/Ranking.vue') },
      { path: 'user/points-record', name: 'points-record', component: () => import('../views/user/PointsRecord.vue') },
      { path: 'gift/list', name: 'mall', component: () => import('../views/gift/GiftList.vue') },
      { path: 'gift/detail/:id', name: 'gift-detail', component: () => import('../views/gift/GiftDetail.vue') },
      { path: 'user/exchange-record', name: 'exchange-record', component: () => import('../views/gift/ExchangeRecord.vue') },
      { path: 'user/center', name: 'personal-center', component: () => import('../views/user/PersonalCenter.vue') },
    ],
  },

  // === 管理员端 ===
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    children: [
      { path: '', name: 'admin', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'shop', name: 'admin-shop', component: () => import('../views/admin/ShopManage.vue') },
      { path: 'food', name: 'admin-food', component: () => import('../views/admin/FoodManage.vue') },
      { path: 'category', name: 'admin-category', component: () => import('../views/admin/CategoryManage.vue') },
      { path: 'user', name: 'admin-user', component: () => import('../views/admin/UserManage.vue') },
      { path: 'gift', name: 'admin-gift', component: () => import('../views/admin/GiftManage.vue') },
      { path: 'exchange', name: 'admin-exchange', component: () => import('../views/admin/ExchangeManage.vue') },
    ],
  },

  { path: '/:pathMatch(.*)*', redirect: '/' },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0 }
  },
})

router.beforeEach((to) => {
  let user = null
  try { user = JSON.parse(localStorage.getItem('campusUser') || 'null') } catch { localStorage.removeItem('campusUser') }

  if (to.path.startsWith('/admin')) {
    if (!user?.id) return { path: '/login', query: { mode: 'admin', redirect: to.fullPath } }
    if (user.role !== 'ADMIN') return { path: '/login', query: { mode: 'admin', redirect: to.fullPath, denied: '1' } }
    return true
  }

  // 用户端功能需要登录，避免启动后直接落到未登录的转盘页面。
  const requiresUserLogin = to.matched.some(record => record.path === '/')
  if (requiresUserLogin && !user?.id) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
