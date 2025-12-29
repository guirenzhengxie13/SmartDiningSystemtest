import request from '../utils/request'

// 使用相对路径，由Vite代理转发到后端
// 不再设置硬编码的IP地址

// 获取菜品列表（支持分页）
export const getDishList = (params) => {
  return request({
    url: '/api/dish/list',
    method: 'get',
    params
  })
}

// 管理员添加菜品
export const addDish = (data) => {
  return request({
    url: '/api/admin/dish',
    method: 'post',
    data
  })
}