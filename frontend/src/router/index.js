import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import DefaultLayout from '@/layouts/DefaultLayout.vue'
import AdminLayout from '@/layouts/AdminLayout.vue'

/**
 * 路由表：requiresAuth 需登录，requiresAdmin 需管理员角色
 */
const routes = [
  {
    path: '/',
    component: DefaultLayout,
    children: [
      { path: '', name: 'home', component: () => import('@/views/Home.vue') },
      { path: 'product/:id', name: 'product-detail', component: () => import('@/views/ProductDetail.vue') },
      { path: 'login', name: 'login', component: () => import('@/views/Login.vue') },
      { path: 'register', name: 'register', component: () => import('@/views/Register.vue') },
      { path: 'cart', name: 'cart', component: () => import('@/views/Cart.vue'), meta: { requiresAuth: true } },
      { path: 'checkout', name: 'checkout', component: () => import('@/views/Checkout.vue'), meta: { requiresAuth: true } },
      { path: 'orders', name: 'orders', component: () => import('@/views/Orders.vue'), meta: { requiresAuth: true } },
      { path: 'orders/:id', name: 'order-detail', component: () => import('@/views/OrderDetail.vue'), meta: { requiresAuth: true } },
      { path: 'orders/:id/pay', name: 'order-pay', component: () => import('@/views/OrderPay.vue'), meta: { requiresAuth: true } },
      { path: 'member', name: 'member', component: () => import('@/views/Member.vue'), meta: { requiresAuth: true } },
    ],
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '', name: 'admin-dashboard', component: () => import('@/views/admin/Dashboard.vue') },
      { path: 'products', name: 'admin-products', component: () => import('@/views/admin/ProductManage.vue') },
      { path: 'categories', name: 'admin-categories', component: () => import('@/views/admin/CategoryManage.vue') },
      { path: 'orders', name: 'admin-orders', component: () => import('@/views/admin/OrderManage.vue') },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/NotFound.vue'),
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

/** 全局路由守卫：登录与角色校验 */
router.beforeEach((to) => {
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && !userStore.isAdmin) {
    return '/'
  }
  if ((to.path === '/login' || to.path === '/register') && userStore.isLoggedIn) {
    return '/'
  }
  return true
})

export default router
