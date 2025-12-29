<template>
  <nav class="navbar">
    <el-row>
      <el-col :span="8"><a href="/">智能订餐</a></el-col>
      <el-col :span="16" style="text-align: right">
        <!-- 未登录时显示登录按钮 -->
        <template v-if="!userRole">
          <el-button type="text" @click="toLogin">登录</el-button>
        </template>
        <!-- 已登录时显示用户信息和退出按钮 -->
        <template v-else>
          <el-button type="text" disabled>{{ userPhone }}</el-button>
          <el-button type="text" @click="logout">退出登录</el-button>
          <!-- 仅管理员显示管理后台入口 -->
          <el-button v-if="isAdmin" type="text" @click="toAdmin">管理后台</el-button>
        </template>
      </el-col>
    </el-row>
  </nav>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ref, computed, onMounted } from 'vue'
// 新增：引入统一权限方法
import { isAdmin as checkIsAdmin, clearUserInfo } from '../utils/auth'

const router = useRouter()
// 从localStorage获取登录状态和用户信息（改为从auth工具获取）
const userPhone = ref(localStorage.getItem('userPhone'))  // 需确保登录时存储手机号

// 计算属性：是否为管理员（改为调用工具方法）
const isAdmin = computed(() => checkIsAdmin())  // 替换原逻辑：userRole.value === 'admin'

// 退出登录逻辑（改为调用工具方法）
const logout = () => {
  // 原逻辑：localStorage.removeItem('userRole'); localStorage.removeItem('userPhone');
  clearUserInfo()  // 统一清除用户信息
  router.push('/login')
  userPhone.value = null
}

// 初始化时同步localStorage数据（改为从auth工具获取）
onMounted(() => {
  // 原逻辑：userRole.value = localStorage.getItem('userRole');
  userPhone.value = localStorage.getItem('userPhone')
})

const toLogin = () => router.push('/login')
const toAdmin = () => router.push('/admin')
</script>

<style scoped>
.navbar {
  padding: 1rem;
  background: #f8f9fa;
  margin-bottom: 20px;
}
</style>