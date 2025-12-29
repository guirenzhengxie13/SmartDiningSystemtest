<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <el-aside width="200px" class="sidebar">
      <div class="logo-container">
        <span class="brand">FoodAdmin</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical"
        @select="handleMenuSelect"
        :collapse="false"
      >

        <!-- 订单管理 -->
        <el-menu-item index="/admin/orders">
          <el-icon><List /></el-icon>
          <span>订单管理</span>
        </el-menu-item>

        <!-- 菜品管理 -->
        <el-menu-item index="/admin/dishes">
          <el-icon><Menu /></el-icon>
          <span>菜品管理</span>
        </el-menu-item>


        <!-- 退出登录 -->
        <el-menu-item index="logout">
          <el-icon><SwitchButton /></el-icon>
          <span>退出登录</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-main class="main-content">
      <router-view /> <!-- 确保有路由出口 -->
    </el-main>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { User, List, Menu, Setting } from '@element-plus/icons-vue'
import { watchEffect } from 'vue'  // 添加缺失的导入
import { SwitchButton } from '@element-plus/icons-vue' // 添加退出图标

const router = useRouter()
const route = useRoute()

// 动态设置页面标题
watchEffect(() => {
  document.title = route.meta.title ? `${route.meta.title} - 管理后台` : '管理后台'
})

const activeMenu = computed(() => route.path)

const handleMenuSelect = (index) => {
  if (index === 'logout') {
    // 清除用户信息
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    // 跳转登录页
    router.replace('/login')
    ElMessage.success('已安全退出')
  } else {
    router.push(index)
  }
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
}

.sidebar {
  background: #1c2438;
  transition: width 0.3s;
}

.logo-container {
  display: flex;
  align-items: center;
  height: 60px;
  padding: 0 20px;
  background: #161a24;
  border-bottom: 1px solid #2d2d2d;
}

.logo {
  width: 30px;
  height: 30px;
  margin-right: 10px;
}

.brand {
  color: #fff;
  font-weight: bold;
  white-space: nowrap;
}

.el-menu-vertical {
  border-right: none;
  background: #1c2438;
}

.el-menu-vertical:not(.el-menu--collapse) {
  width: 200px;
}

.el-menu-item,
.el-sub-menu__title {
  color: #b0b0b0 !important;
}

.el-menu-item:hover,
.el-sub-menu__title:hover {
  background-color: #2d2d2d !important;
}

.el-menu-item.is-active {
  background-color: #409eff !important;
  color: #fff !important;
}

.main-content {
  padding: 20px;
  background: #f5f7fa;
}
</style>