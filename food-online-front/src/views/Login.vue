<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <h2>登录</h2>
      </template>
      <el-form ref="formRef" :model="loginForm" :rules="rules" @submit.prevent="handleLogin">
        <el-form-item label="用户类型" prop="userType">
          <el-radio-group v-model="loginForm.userType">
            <el-radio value="ADMIN">管理员</el-radio>
            <el-radio value="USER">普通用户</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="loginForm.username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="loginForm.password" type="password" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="loading">登录</el-button>
          <!-- 仅保留修改后的 link 按钮 -->
          <el-button link @click="router.push({ name: 'Register' })" class="register-btn">立即注册</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <div class="login-tips">提示：请先选择用户类型再输入账号密码</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { setUserInfo } from '../utils/auth'
import request from '../utils/request'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const formRef = ref(null)
const loginForm = ref({
  userType: 'USER', // 默认选择普通用户
  username: '',
  password: ''
})

// 修改：移除密码复杂度正则验证，仅保留长度和必填
const rules = ref({
  userType: [
    { required: true, message: '请选择用户类型', trigger: 'change' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需为6-20个字符', trigger: 'blur' }
  ]
})

const handleLogin = async () => {
  try {
    // 新增：验证表单是否通过
    console.log('开始表单验证...');
    const isValid = await formRef.value.validate();
    console.log('表单验证结果:', isValid); // 关键日志：确认是否通过验证
    if (!isValid) return;

    console.log('开始发送登录请求...'); // 关键日志：确认是否执行到请求
    loading.value = true;
    const response = await request('/api/auth/login', {
      method: 'POST',
      data: {
        userType: loginForm.value.userType,
        username: loginForm.value.username,
        password: loginForm.value.password
      },
      headers: { 'Content-Type': 'application/json' }
    });

    // 关键修复：直接访问 response.code（不再需要 .data）
    if (response.code === 200) {
      setUserInfo(response.data.token, {  
        userId : response.data.user.userId,
        username: loginForm.value.username,
        userType: response.data.user.userType,  // 确保使用后端返回的用户类型
        roles: (response.data.user?.roles || []).map(role => `ROLE_${role}`) || ['ROLE_USER'],  
        phone: response.data.user.phone
      });
  
      // 新增：显式确认localStorage已写入
      console.log('[登录] 确认存储后token：', localStorage.getItem('token'));
      
      if (loginForm.value.userType === 'ADMIN') {
        router.replace('/admin/dishes');
      } else {
        router.replace('/user/center');  // 修改这里从 /dashboard 改为 /user/center
      }
      ElMessage.success({ 
        message: response.data.msg || '登录成功', 
        type: 'success',
        icon: 'el-icon-check'
      });
    } else {
      const errorMsg = response.msg || '未知错误';
      console.error(`业务失败，错误信息: ${errorMsg}`);
      ElMessage.error(`登录失败：${errorMsg}`);
    }
  } catch (error) {
    console.error('请求过程中发生错误:', error); 
    
    // 仅处理真正的网络错误或 HTTP 非 2xx 错误（移除 error.code === 200 判断）
    if (error.isAxiosError) {
      const errorData = error.response?.data || {};
      ElMessage.error(`网络请求异常：${errorData.msg || error.response?.statusText || error.message}`);
    } else if (error.message?.includes('Network Error')) {
      ElMessage.error('网络连接失败，请检查网络设置');
    } else if (error.message?.includes('timeout')) {
      ElMessage.error('请求超时，请重试');
    } else {
      console.error('未分类错误:', error);
      ElMessage.error(`登录异常：${error.message || '请稍后再试'}`);
    }
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f5f7fa;
}

.login-card {
  width: 400px;
}

.login-tips {
  text-align: center;
  color: #666;
  margin-top: 20px;
}

.el-radio-group {
  width: 100%;
  display: flex;
  justify-content: space-around;
}

.register-btn {
  margin-left: 20px;
  color: #409eff;
}
</style>