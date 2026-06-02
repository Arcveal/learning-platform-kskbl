import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/home',
    children: [
      {
        path: '/home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '学习概览' },
      },
      {
        path: '/questions',
        name: 'QuestionBank',
        component: () => import('@/views/QuestionBank.vue'),
        meta: { title: '题库中心' },
      },
      {
        path: '/exam',
        name: 'ExamCenter',
        component: () => import('@/views/ExamCenter.vue'),
        meta: { title: '智能组卷' },
      },
      {
        path: '/exam/do/:id',
        name: 'DoExam',
        component: () => import('@/views/DoExam.vue'),
        meta: { title: '在线答题' },
      },
      {
        path: '/ai',
        name: 'AiAssistant',
        component: () => import('@/views/AiAssistant.vue'),
        meta: { title: 'AI助手' },
      },
      {
        path: '/trading',
        name: 'Trading',
        component: () => import('@/views/Trading.vue'),
        meta: { title: '二手交易' },
      },
      {
        path: '/trading/:id',
        name: 'ProductDetail',
        component: () => import('@/views/ProductDetail.vue'),
        meta: { title: '商品详情' },
      },
      {
        path: '/resources',
        name: 'ResourceCenter',
        component: () => import('@/views/ResourceCenter.vue'),
        meta: { title: '学习资源中心' },
      },
      {
        path: '/resources/search',
        name: 'ResourceSearch',
        component: () => import('@/views/ResourceSearch.vue'),
        meta: { title: '资源搜索' },
      },
      {
        path: '/resources/detail/:id',
        name: 'ResourceDetail',
        component: () => import('@/views/ResourceDetail.vue'),
        meta: { title: '资源详情' },
      },
      {
        path: '/resources/upload',
        name: 'ResourceUpload',
        component: () => import('@/views/ResourceUpload.vue'),
        meta: { title: '上传资源' },
      },
      {
        path: '/records',
        name: 'LearningRecords',
        component: () => import('@/views/LearningRecords.vue'),
        meta: { title: '学习记录' },
      },
      {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心' },
      },
      {
        path: '/settings',
        name: 'Settings',
        component: () => import('@/views/Settings.vue'),
        meta: { title: '系统设置' },
      },
    ],
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守卫：未登录跳转到登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login' || to.path === '/register') {
    // 已登录用户访问登录页，直接跳转首页
    if (token) {
      next('/home')
    } else {
      next()
    }
  } else {
    // 需要登录的页面
    if (!token) {
      next('/login')
    } else {
      next()
    }
  }
})

export default router
