import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';
import { useUserStore } from '@/stores/user';

const routes: RouteRecordRaw[] = [
{
path: '/login',
name: 'Login',
component: () => import('@/views/LoginView.vue'),
  },
  {
    path: '/user',
    name: 'UserHome',
    component: () => import('@/views/UserHome.vue'),
    // 商品列表允许未登录访问
    meta: { requiresAuth: false },
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('@/views/CartView.vue'),
    meta: { requiresAuth: true, role: 'ROLE_USER' },
  },
  {
    path: '/',
    redirect: '/user', // 启动默认进入用户首页
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: () => import('@/views/ProductDetail.vue'),
    meta: { requiresAuth: false }, // 浏览商品可以不登录
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('@/views/OrderList.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: () => import('@/views/OrderDetail.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/addresses',
    name: 'AddressList',
    component: () => import('@/views/AddressList.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/profile',
    name: 'UserProfile',
    component: () => import('@/views/UserProfile.vue'),
    meta: { requiresAuth: true, role: 'ROLE_USER' },
  },

  // 管理端路由：统一用 AdminLayout
  {
    path: '/admin',
    component: () => import('@/views/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'ROLE_ADMIN' },
    children: [
      {
        path: '',
        name: 'AdminOrderList',
        component: () => import('@/views/AdminOrderList.vue'),
      },
      {
        path: 'orders/:id',
        name: 'AdminOrderDetail',
        component: () => import('@/views/AdminOrderDetail.vue'),
      },
      {
        path: 'users',
        name: 'AdminUserList',
        component: () => import('@/views/AdminUserList.vue'),
      },
      {
        path: 'products',
        name: 'AdminProductList',
        component: () => import('@/views/AdminProductList.vue'),
      },
      {
        path: 'categories',
        name: 'AdminCategoryList',
        component: () => import('@/views/AdminCategoryList.vue'),
      },
      {
        path: 'products/:productId/skus',
        name: 'AdminProductSkuList',
        component: () => import('@/views/AdminProductSkuList.vue'),
      },
      {
        path: 'products/:productId/images',
        name: 'AdminProductImageList',
        component: () => import('@/views/AdminProductImageList.vue'),
      },
      {
        path: 'reviews',
        name: 'AdminReviewList',
        component: () => import('@/views/AdminReviewList.vue'),
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore();

  // 不需要登录的路由直接放行
  if (!to.meta.requiresAuth) {
    return next();
  }

  // 需要登录，但本地没有 token，跳转登录
  if (!userStore.token) {
    return next('/login');
  }

  // 如果没有用户信息，尝试从后端获取
  if (!userStore.userInfo) {
    try {
      const { getCurrentUser } = await import('@/api/auth');
      const resp = await getCurrentUser();
      if (resp.data.code === 0) {
        userStore.userInfo = resp.data.data;
      } else {
        userStore.clear();
        return next('/login');
      }
    } catch {
      userStore.clear();
      return next('/login');
    }
  }

  // 检查角色
  const roleNeeded = to.meta.role as string | undefined;
  if (roleNeeded && userStore.userInfo?.role !== roleNeeded) {
    // 角色不匹配，也回登录（也可以改成跳 403 页面）
    return next('/login');
  }

  next();
});

export default router;