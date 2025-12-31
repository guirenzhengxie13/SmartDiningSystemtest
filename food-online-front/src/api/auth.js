import request from '@/utils/request'

export const register = (data) => {
  return request({
    url: '/api/auth/register',
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    data
  })
}