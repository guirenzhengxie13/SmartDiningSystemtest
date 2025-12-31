import { createRouter, createWebHistory } from 'vue-router'
import { isAuthenticated, hasRole } from '@/utils/auth'
import { ElMessage } from 'element-plus'
// 直接导入Chat组件
import Chat from '@/views/user/Chat.vue'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('../views/Login.vue'),
        meta: { requiresAuth: false }
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('../views/Register.vue'),
        meta: { requiresAuth: false }
    },
    {
        path: '/',
        redirect: to => {
            if (isAuthenticated()) {
                const user = JSON.parse(localStorage.getItem('user') || '{}');
                // 修正角色判断逻辑
                if (user.userType === 'ADMIN') {
                    return '/admin';
                } else {
                    return '/user/center';
                }
            } else {
                return '/login';
            }
        },
        meta: { requiresAuth: false }
    },
    // 用户路由
    {
        path: '/user/dashboard',
        name: 'UserDashboard',
        component: () => import('../views/user/Dashboard.vue'),
        meta: {
            requiresAuth: true,
            roles: ['ROLE_USER', 'ROLE_ADMIN']
        }
    },
    // 新增用户信息修改路由
    {
        path: '/user/profile',
        name: 'UserProfile',
        component: () => import('../views/user/UserProfile.vue'),
        meta: {
            requiresAuth: true,
            roles: ['ROLE_USER', 'ROLE_ADMIN']
        }
    },
    // 新增用户中心详情页（与现有用户中心共用组件）
    {
        path: '/user/center',
        name: 'UserCenter',
        component: () => import('../views/user/Dashboard.vue'), // 确认路径是否正确
        meta: {
            requiresAuth: true,
            roles: ['ROLE_USER', 'ROLE_ADMIN']
        }
    },
    // 管理员路由
    {
        path: '/admin',
        component: () => import('../views/admin/MainLayout.vue'),
        meta: {
            requiresAuth: true,
            roles: ['ROLE_ADMIN']
        },
        children: [
            {
                path: 'orders',
                name: 'OrderManagement',
                component: () => import('../views/admin/OrderManagement.vue'),
                meta: { title: '订单管理' }
            },
            {
                path: 'dishes',
                name: 'DishManagement',
                component: () => import('../views/admin/DishManagement.vue'),
                meta: { title: '菜品管理' }
            },
        ]
    },
    {
        path: '/user/orders',
        name: 'OrderList',
        component: () => import('../views/user/OrderList.vue'),
        meta: {
            requiresAuth: true,
            roles: ['ROLE_USER', 'ROLE_ADMIN']
        }
    },
    {
        path: '/user/chat',
        name: 'Chat',
        component: Chat,
        meta: {
            requiresAuth: true,
            roles: ['ROLE_USER', 'ROLE_ADMIN']
        }
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 全局路由守卫
router.beforeEach((to, from, next) => {
    console.log('[路由守卫] 目标路由：', to.path);
    console.log('[路由守卫] 当前认证状态：', isAuthenticated() ? '已认证' : '未认证');
    
    if (to.meta.requiresAuth) {
        if (!isAuthenticated()) {
            console.log('[路由守卫] 未认证，跳转登录页');
            ElMessage.error('请先登录');
            return next('/login');
        }
        
        // 角色验证逻辑
        if (to.meta.roles) {
            const currentRoles = JSON.parse(localStorage.getItem('user') || '{}').roles || [];
            console.log(`目标路由需要角色: ${to.meta.roles.join(', ')}`);
            console.log(`当前用户角色: ${currentRoles.join(', ')}`);
            
            const hasPermission = to.meta.roles.some(requiredRole => 
              hasRole(requiredRole) // 检查用户是否有目标路由所需角色
            );
            
            console.log(`权限校验结果: ${hasPermission ? '通过' : '拒绝'}`);
            if (!hasPermission) {
                ElMessage.warning('无权限访问该页面');
                return next(hasRole('ROLE_ADMIN') ? '/admin' : '/user/center');
            }
        }
    }

    // 已登录访问登录页，重定向到首页
    if (to.path === '/login' && isAuthenticated()) {
        next({ path: '/' })
        return
    }

    next()
})

export default router
