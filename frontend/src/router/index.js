import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '校园集市' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/post/:id',
    name: 'PostDetail',
    component: () => import('@/views/PostDetail.vue'),
    meta: { title: '帖子详情' }
  },
  {
    path: '/publish',
    name: 'PublishPost',
    component: () => import('@/views/PublishPost.vue'),
    meta: { title: '发布帖子', requiresAuth: true }
  },
  {
    path: '/my-posts',
    name: 'MyPosts',
    component: () => import('@/views/MyPosts.vue'),
    meta: { title: '我的帖子', requiresAuth: true }
  },
  {
    path: '/lostfound',
    name: 'LostFound',
    component: () => import('@/views/LostFound.vue'),
    meta: { title: '失物招领' }
  },
  {
    path: '/lostfound/:id',
    name: 'LostFoundDetail',
    component: () => import('@/views/LostFoundDetail.vue'),
    meta: { title: '失物招领详情' }
  },
  {
    path: '/publish-lostfound',
    name: 'PublishLostFound',
    component: () => import('@/views/PublishLostFound.vue'),
    meta: { title: '发布失物招领', requiresAuth: true }
  },
  {
    path: '/my-lostfound',
    name: 'MyLostFound',
    component: () => import('@/views/MyLostFound.vue'),
    meta: { title: '我的失物招领', requiresAuth: true }
  },
  {
    path: '/points-shop',
    name: 'PointsShop',
    component: () => import('@/views/PointsShop.vue'),
    meta: { title: '积分商城', requiresAuth: true }
  },
  {
    path: '/check-in',
    name: 'CheckIn',
    component: () => import('@/views/CheckIn.vue'),
    meta: { title: '每日签到', requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/Admin.vue'),
    meta: { title: '管理后台', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/user/:id',
    name: 'UserProfile',
    component: () => import('@/views/UserProfile.vue'),
    meta: { title: '用户主页' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 校园集市` : '校园集市'
  
  const token = localStorage.getItem('token')
  const userStr = localStorage.getItem('userInfo')
  const user = userStr ? JSON.parse(userStr) : null
  
  if (to.meta.requiresAuth && !token) {
    ElMessage.warning('请先登录')
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
  } else if (to.meta.requiresAdmin && user?.role !== 'ADMIN') {
    ElMessage.error('您没有管理员权限')
    next('/')
  } else {
    next()
  }
})

export default router
