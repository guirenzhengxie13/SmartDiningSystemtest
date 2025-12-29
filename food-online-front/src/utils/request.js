import { ElMessage } from 'element-plus'
import axios from 'axios';
const service = axios.create({
  // 不再设置baseURL，使用相对路径，由Vite代理转发到后端
  timeout: 30000, // 增加超时时间到30秒，确保流式响应有足够的时间完成
  withCredentials: true
});

// 使用普通函数而不是箭头函数，以便支持arguments对象
const request = async function(config, ...rest) {
  try {
    // 支持两种调用方式：request(url, options) 和 request({url, method, data, ...})
    let url, options;
    if (typeof config === 'string') {
      url = config;
      options = rest[0] || {};
    } else {
      url = config.url;
      // 创建新对象，不包含url属性，避免覆盖
      options = {};
      Object.keys(config).forEach(key => {
        if (key !== 'url') {
          options[key] = config[key];
        }
      });
    }
    
    // 增加类型检查确保url为字符串
    console.log('[请求调试] url参数类型:', typeof url)
    console.log('[请求调试] 原始url:', url)
    
    // 强制转换为字符串处理
    const stringUrl = String(url).trim()
    console.log('[请求调试] 处理后的请求路径:', stringUrl)
    
    // 添加更多调试信息
    const requestConfig = {
      url: stringUrl,  // 使用转换后的字符串
      ...options
    };
    console.log('[请求调试] service调用配置:', JSON.stringify(requestConfig, null, 2));
    
    // 统一使用普通请求处理方式
    const response = await service(requestConfig);
    
    // 检查响应是否为JSON格式（包含code、msg、data字段）
    if (response.data && typeof response.data === 'object' && 'code' in response.data) {
      // JSON格式响应处理
      if (response.data.code === 200) {
        return response.data;  // 返回完整数据
      } else {
        ElMessage.error(response.data.msg || '操作失败');
        return Promise.reject(response.data);
      }
    } else {
      // 纯文本响应处理（如聊天接口返回的直接文本）
      return { code: 200, data: response.data };
    }
  } catch (error) {
    if (error.response && error.response.status === 403) {
      ElMessage.error(error.response.data.msg || '请求被拒绝，无访问权限');
      return Promise.reject({ code: 403, msg: error.response.data.msg || '请求被拒绝，无访问权限', data: null });
    }
    ElMessage.error('系统错误，请稍后重试');
    return Promise.reject(error);
  }
}

service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `${token}`;
    }
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 配置service实例的响应拦截器，而不是全局axios
// 这样可以确保我们的响应处理逻辑一致
// 注意：这里的拦截器主要是为了处理可能的网络错误，具体的业务逻辑在request函数中处理
service.interceptors.response.use(
  (response) => {
    // 直接返回原始响应，不做业务逻辑处理
    return response;
  },
  (error) => {
    // 网络错误处理
    return Promise.reject(error);
  }
);

export default request