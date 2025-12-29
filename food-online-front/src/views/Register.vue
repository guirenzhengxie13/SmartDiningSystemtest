<template>
  <div class="register-container">
    <h2>用户注册</h2>
    <p class="tip">此页面为普通用户注册入口，管理员请联系系统管理员开通账号</p>

    <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入用户账号" />
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input type="password" v-model="form.password" placeholder="请输入登录密码" />
      </el-form-item>

      <el-form-item label="手机号" prop="phone">
        <el-input v-model="form.phone" placeholder="请输入11位手机号" />
      </el-form-item>

      <el-form-item>
        <!-- 修正点击事件绑定为已存在的handleRegister方法 -->
        <el-button type="primary" @click="handleRegister">立即注册</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { register } from '@/api/auth'
import request from '@/utils/request'

const router = useRouter()

// 表单数据新增phone字段
const form = ref({ 
  username: '', 
  password: '', 
  phone: '' 
})

// 添加手机号验证规则（11位数字）
const rules = { 
  userType: [
    { required: true, message: '请选择用户类型', trigger: 'change' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的11位手机号', trigger: 'blur' }
  ]
}

// 提交时包含手机号数据
const handleRegister = async () => {
  try {
    // 直接使用相对路径，由Vite代理转发到后端
    console.log('发送注册请求到：/api/auth/register');

    const response = await request('/api/auth/register', {
      method: 'POST',
      data: {
        username: form.value.username,
        password: form.value.password,
        phone: form.value.phone
      },
      headers: {
        'Content-Type': 'application/json'
      }
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    ElMessage.error(error.message || '注册失败')
  }
}

const goLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.register-container {
  max-width: 400px;
  margin: 100px auto;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}

.tip {
  color: #666;
  font-size: 14px;
  margin: 10px 0 20px;
}
</style>