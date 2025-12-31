<template>
  <div class="payment-container">
    <Navbar />
    <el-card class="payment-card">
      <h2>支付页面</h2>
      <p>需支付金额：¥{{ total.toFixed(2) }}</p>
      <el-button type="primary" @click="handlePay">立即支付</el-button>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import Navbar from '../components/Navbar.vue'

const router = useRouter()
const route = useRoute()
// 从路由参数获取订单总金额
const total = route.query.total || 0

const handlePay = () => {
  // 模拟支付成功（实际需调用支付接口）
  ElMessage.success('支付成功！感谢您的订购~')
  router.push('/')  // 支付成功后跳转回首页
}
</script>

<style scoped>
.payment-container {
  padding: 20px;
}
.payment-card {
  max-width: 400px;
  margin: 50px auto;
  padding: 2rem;
  text-align: center;
}
</style>