// 权限配置
export const PERMISSIONS = {
    // 管理员权限
    ADMIN: {
        name: 'ADMIN',
        code: 'admin',
        description: '管理员权限'
    },
    // 用户权限
    USER: {
        name: 'USER',
        code: 'user',
        description: '普通用户权限'
    }
}

// 权限对应的路由
export const PERMISSION_ROUTES = {
    // 管理员路由
    ADMIN: [
        '/api/admin',
        '/api/admin/statistics',
        '/api/admin/users',
        '/api/admin/orders'
    ],
    // 用户路由
    USER: [
        '/api/user',
        '/api/user/orders',
        '/api/user/profile'
    ],
    // 公共路由
    PUBLIC: [
        '/login',
        '/'
    ]
}

// 用户类型
export const USER_TYPES = {
    ADMIN: 'admin',
    USER: 'user'
}

// 接口权限
export const API_PERMISSIONS = {
    // 管理员接口
    ADMIN: {
        prefix: '/api/admin',
        permissions: ['ADMIN']
    },
    // 用户接口
    USER: {
        prefix: '/api/user',
        permissions: ['USER', 'ADMIN']
    }
} 