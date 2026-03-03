import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/store/auth'

// roles: which roles can access the route. undefined = all authenticated users.
const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/pages/Login.vue'),
        meta: { public: true }
    },
    {
        path: '/403',
        name: 'Forbidden',
        component: () => import('@/pages/Forbidden.vue'),
        meta: { public: false }
    },
    {
        path: '/',
        component: () => import('@/components/Layout.vue'),
        children: [
            { path: '', redirect: '/dashboard' },
            {
                path: 'dashboard', name: 'Dashboard',
                component: () => import('@/pages/Dashboard.vue'),
                meta: { title: '工作台', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
            },
            {
                path: 'students', name: 'Students',
                component: () => import('@/pages/Students.vue'),
                meta: { title: '学生管理', roles: ['ADMIN'] }
            },
            {
                path: 'teachers', name: 'Teachers',
                component: () => import('@/pages/Teachers.vue'),
                meta: { title: '教师管理', roles: ['ADMIN'] }
            },
            {
                path: 'courses', name: 'Courses',
                component: () => import('@/pages/Courses.vue'),
                meta: { title: '课程管理', roles: ['ADMIN', 'TEACHER'] }
            },
            {
                path: 'attendance', name: 'Attendance',
                component: () => import('@/pages/Attendance.vue'),
                meta: { title: '考勤记录', roles: ['ADMIN', 'TEACHER'] }
            },
            {
                path: 'my-attendance', name: 'MyAttendance',
                component: () => import('@/pages/MyAttendance.vue'),
                meta: { title: '我的考勤', roles: ['STUDENT'] }
            },
            {
                path: 'import', name: 'Import',
                component: () => import('@/pages/Import.vue'),
                meta: { title: '批量导入', roles: ['ADMIN', 'TEACHER'] }
            },
            {
                path: 'statistics', name: 'Statistics',
                component: () => import('@/pages/Statistics.vue'),
                meta: { title: '统计分析', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
            },
            {
                path: 'warnings', name: 'Warnings',
                component: () => import('@/pages/Warnings.vue'),
                meta: { title: '异常预警', roles: ['ADMIN'] }
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const authStore = useAuthStore()
    if (!to.meta.public && !authStore.isLoggedIn) {
        next('/login')
        return
    }
    if (to.path === '/login' && authStore.isLoggedIn) {
        next('/dashboard')
        return
    }
    // Role check
    const allowedRoles = to.meta.roles
    if (allowedRoles && authStore.isLoggedIn && !allowedRoles.includes(authStore.role)) {
        next('/403')
        return
    }
    next()
})

export default router
