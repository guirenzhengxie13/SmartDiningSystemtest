<template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <h2>个人信息修改</h2>
      </template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名（选填）" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号（选填）" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm">保存修改</el-button>
          <el-button @click="router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'

const router = useRouter()
const formRef = ref(null)
const form = ref({
  username: '',
  phone: ''
})

const rules = {
  username: [
    { min: 3, max: 20, message: '用户名长度3-20个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的11位手机号', trigger: 'blur' }
  ]
}


// 提交修改
const submitForm = async () => {
  await formRef.value.validate()
  try {
    const response = await request('/api/user/profile', {
      method: 'PUT',
      data: form.value
    })
    // 合并用户基本信息和权限信息
    const userData = {
      userId: response.data.user.userId,
      username: response.data.user.username,
      phone: response.data.user.phone,
      userType: response.data.userType,
      roles: response.data.roles
    }
    localStorage.setItem('user', JSON.stringify(userData))
    ElMessage.success('信息修改成功')
    router.push('/user/center')
  } catch (error) {
    ElMessage.error(error.message || '修改失败')
  }
}


</script>

<style scoped>
.profile-container {
  max-width: 600px;
  margin: 20px auto;
  padding: 0 20px;
}
</style>