import { jwtDecode } from 'jwt-decode';  // 改为命名导入

export const isAuthenticated = () => {
  const token = localStorage.getItem('token');
  if (!token) {
    console.log('[认证] 未找到token');
    return false;
  }
  
  try {
    const decoded = jwtDecode(token);
    console.log('[认证] token解析成功，过期时间：', new Date(decoded.exp * 1000).toISOString());
    console.log('[认证] 当前时间：', new Date().toISOString());
    
    // 修复：使用严格的数值比较，避免类型错误
    if (Number(decoded.exp) * 1000< Date.now()) {
      console.log('[认证] token已过期');
      clearUserInfo();
      return false;
    }
    return true;
  } catch (error) {
    console.error('[认证] token解析失败：', error.message);
    clearUserInfo();
    return false;
  }
};

// 获取token
export const getToken = () => {
    return localStorage.getItem('token');
};

// 保存用户信息和token（简化存储）
// 存储用户信息到 localStorage
export function setUserInfo(token, userInfo) {
  localStorage.setItem('token', token);        // 存储 token
  localStorage.setItem('user', JSON.stringify(userInfo)); // 存储用户信息（含 roles）
}

// 获取用户角色（直接从user对象读取）
export const getUserRoles = () => {
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    return user.roles || [];
};

// 清除用户信息
export const clearUserInfo = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
};

export const isAdmin = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}');
  return user.roles?.includes('ROLE_ADMIN') || false; // 无角色时默认非管理员
};

export const isUser = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}');
  return user.roles?.includes('ROLE_USER') || false; // 无角色时默认非普通用户
};

export function hasRole(role) {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  return user.roles && user.roles.includes(role)
}

