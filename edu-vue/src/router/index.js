import { createRouter, createWebHistory } from 'vue-router'
const routes = [
    { path: '/', redirect: '/login' },
    { path: '/login', component: () => import('../views/Login.vue') },
    {
        path: '/admin',
        component: () => import('../views/Layout.vue'),
        children: [
            { path: 'home', component: () => import('../views/admin/Home.vue') },
            { path: 'user', component: () => import('../views/admin/User.vue') },
            { path: 'major', component: () => import('../views/admin/Major.vue') },
            { path: 'course', component: () => import('../views/admin/Course.vue') }
        ]
    },
    {
        path: '/teacher',
        component: () => import('../views/Layout.vue'),
        children: [
            { path: 'home', component: () => import('../views/teacher/Home.vue') },
            { path: 'score', component: () => import('../views/teacher/Score.vue') }
        ]
    },
    {
        path: '/student',
        component: () => import('../views/Layout.vue'),
        children: [
            { path: 'home', component: () => import('../views/student/Home.vue') },
            { path: 'select', component: () => import('../views/student/SelectCourse.vue') }
        ]
    }
]
const router = createRouter({
    history: createWebHistory(),
    routes
})
// 路由守卫拦截未登录访问
router.beforeEach((to,from,next)=>{
    const token = localStorage.getItem('token')
    if(to.path !== '/login' && !token){
        next('/login')
    }else next()
})
export default router