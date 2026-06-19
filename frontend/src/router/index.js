import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'Home', component: () => import('../views/Home.vue') },
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/Register.vue') },
  { path: '/novel/:id', name: 'NovelDetail', component: () => import('../views/NovelDetail.vue') },
  { path: '/novel/:novelId/chapter/:chapterId', name: 'ChapterRead', component: () => import('../views/ChapterRead.vue') },
  { path: '/category/:id', name: 'CategoryList', component: () => import('../views/CategoryList.vue') },
  { path: '/search', name: 'Search', component: () => import('../views/Search.vue') },
  { path: '/bookshelf', name: 'Bookshelf', component: () => import('../views/Bookshelf.vue'), meta: { auth: true } },
  { path: '/history', name: 'History', component: () => import('../views/History.vue'), meta: { auth: true } },
  { path: '/profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { auth: true } },
  { path: '/publish', name: 'Publish', component: () => import('../views/Publish.vue'), meta: { auth: true } },
  { path: '/publish/:novelId', name: 'PublishManage', component: () => import('../views/PublishManage.vue'), meta: { auth: true } },

  // Admin routes
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('../views/admin/AdminLogin.vue'),
    meta: { adminGuest: true }
  },
  {
    path: '/admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    meta: { adminAuth: true },
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: { adminAuth: true }
      },
      {
        path: 'novels',
        name: 'NovelManage',
        component: () => import('../views/admin/NovelManage.vue'),
        meta: { adminAuth: true }
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('../views/admin/UserManage.vue'),
        meta: { adminAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to, from, next) => {
  // Admin auth guard
  if (to.meta.adminAuth) {
    const adminToken = localStorage.getItem('adminToken')
    if (!adminToken) {
      next('/admin/login')
    } else {
      next()
    }
    return
  }

  // Admin login page - if already logged in, redirect to dashboard
  if (to.meta.adminGuest) {
    const adminToken = localStorage.getItem('adminToken')
    if (adminToken) {
      next('/admin/dashboard')
    } else {
      next()
    }
    return
  }

  // Regular user auth guard
  if (to.meta.auth && !localStorage.getItem('token')) {
    next('/login')
  } else {
    next()
  }
})

export default router
