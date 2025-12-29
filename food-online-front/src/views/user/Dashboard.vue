<template>
  <div class="dashboard-container">
    <!-- 浮动AI客服图标 -->
    <div class="floating-chat-btn" @click="goToChat">
      <el-icon class="chat-icon"><ChatDotRound /></el-icon>
    </div>
    <!-- 移除外层大卡片，改用自定义样式的头部区域 -->
    <div class="dashboard-header">
      <div class="header-left">
        <h2>用户中心</h2>
      </div>
      <div class="header-actions">
        <!-- 添加购物车入口 -->
        <span class="current-user-right">{{ currentUser.username }}</span>
        <div class="header-cart-entry" @click="toggleCart">
          <el-badge :value="cart.length" class="cart-badge">
            <el-icon class="cart-icon"><ShoppingCart /></el-icon>
          </el-badge>
        </div>
        <div class="header-buttons">
          <el-button type="primary" @click="gotoProfile">编辑资料</el-button>
          <el-button type="danger" @click="handleLogout">退出登录</el-button>
        </div>
        <div class="header-order-entry" @click="gotoOrderList">
          <el-badge :value="orders.length" class="order-badge">
            <img 
              src="https://pic.616pic.com/ys_bnew_img/00/13/78/7Dt7zk2M8p.jpg"
              class="order-icon"
              alt="订单图标"
            >
          </el-badge>
        </div>
      </div>
    </div>

    <!-- 购物车侧边栏 -->
    <div class="cart-sidebar" :class="{ 'cart-open': cartVisible }">
      <div class="cart-header">
        <h3>我的购物车</h3>
        <el-button type="text" icon @click="toggleCart"><Close /></el-button>
      </div>
      <div class="cart-body">
        <div v-if="cart.length === 0" class="empty-cart">
          <el-icon class="empty-cart-icon"><ShoppingBag /></el-icon>
          <p>购物车为空</p>
          <el-button type="text" @click="toggleCart">继续购物</el-button>
        </div>
        <div v-else class="cart-items">
          <div v-for="item in cart" :key="item.dishId" class="cart-item">
            <div class="item-info">
              <h4>{{ item.dishName }}</h4>
              <p class="item-price">¥{{ item.price.toFixed(2) }}</p>
            </div>
            <div class="item-quantity">
              <el-input-number 
                v-model="item.quantity" 
                :min="1" 
                :max="99" 
                @change="updateCartItem(item)"
              ></el-input-number>
            </div>
            <div class="item-total">
              ¥{{ (item.price * item.quantity).toFixed(2) }}
            </div>
            <el-button 
              type="text" 
              class="item-remove" 
              @click="removeCartItem(item.dishId)"
              style="margin-left: 8px; min-width: 30px;"
            >
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
      <div v-if="cart.length > 0" class="cart-footer">
        <div class="cart-summary">
          <span>总计：</span>
          <span class="total-price">¥{{ calculateTotal().toFixed(2) }}</span>
        </div>
        <!-- 添加加载状态和禁用逻辑 -->
        <el-button 
          type="primary" 
          class="checkout-button" 
          @click="handleCheckout" 
          :loading="checkoutLoading" 
          :disabled="checkoutLoading"
        >
          提交订单
        </el-button>
      </div>
    </div>

    <!-- 添加订单表单弹窗 -->
    <el-dialog
      v-model="orderFormVisible"
      title="提交订单"
      :close-on-click-modal="false"
      @close="handleDialogClose"
    >
      <el-form
        ref="orderFormRef"
        :model="orderForm"
        :rules="orderFormRules"
        label-width="100px"
      >
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="orderForm.phone" placeholder="请输入手机号码"></el-input>
        </el-form-item>
        <el-form-item label="配送地址" prop="address">
          <el-input v-model="orderForm.address" placeholder="请输入详细地址"></el-input>
        </el-form-item>
        <el-form-item label="备注信息" prop="remarks">
          <el-input v-model="orderForm.remarks" type="textarea" placeholder="选填备注信息"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="orderFormVisible = false">取消</el-button>
        <el-button type="primary" @click="submitOrderForm" :loading="checkoutLoading">
          确认提交
        </el-button>
      </template>
    </el-dialog>

    <!-- 遮罩层 -->
    <div v-if="cartVisible" class="cart-overlay" @click="toggleCart"></div>

    <!-- 热门菜品区域 - 使用更轻量的卡片样式 -->
    <div class="dishes-section">
      <div class="section-header">
        <h3>热门菜品</h3>
      </div>

      <!-- 加载状态 -->
      <el-skeleton v-if="loadingDishes" :count="6" :cols="3" style="padding: 20px;"></el-skeleton>

      <!-- 错误状态 -->
      <div v-else-if="dishError" class="error-state">
        <el-icon class="error-icon"><WarningFilled /></el-icon>
        <p>加载菜品失败，请点击重试</p>
        <el-button type="text" @click="fetchDishes">重试</el-button>
      </div>

      <!-- 空数据状态 -->
      <div v-else-if="dishList.length === 0" class="empty-state">
        <el-icon class="empty-icon"><ShoppingBag /></el-icon>
        <p>暂无菜品数据</p>
      </div>

      <!-- 列表展示 -->
      <el-row :gutter="24" v-else class="dishes-grid">
        <el-col :span="8" v-for="dish in dishList" :key="dish.dishId">
          <DishCard :dish="dish" @select-quantity="handleSelectQuantity" />
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<style scoped>
.current-user-right {
  color: #ffffff; /* 白色字体 */
  font-size: 14px;
  margin-right: 16px; /* 与右侧元素保持间距 */
  align-self: center; /* 垂直居中 */
}

/* 调整header-actions布局，确保内容右对齐 */
.header-actions {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-left: auto; /* 使header-actions整体靠右 */
}
.dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.dashboard-header {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%); /* 渐变背景 */
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15); /* 更柔和的阴影 */
  padding: 20px 32px; /* 增加上下内边距 */
  margin-bottom: 32px; /* 增大与内容区的间距 */
}

.header-left h2 {
  color: #ffffff; /* 标题白色突出 */
  font-size: 24px; /* 增大标题字号 */
}

.current-user {
  color: rgba(255, 255, 255, 0.8); /* 半透明用户信息 */
  font-size: 14px;
  margin-left: 12px;
}

.header-actions {
  gap: 20px; /* 增大操作区间距 */
}

.cart-icon, .order-icon {
  color: #ffffff; /* 图标白色统一 */
  font-size: 28px; /* 增大图标尺寸 */
}

.el-badge__content {
  background-color: #f56c6c; /* 徽章红色强调 */
  font-weight: normal; /* 取消加粗 */
}

.dishes-section {
  background: #ffffff;
  border-radius: 12px; /* 增大圆角 */
  padding: 32px; /* 增大内容内边距 */
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.05); /* 更柔和的阴影 */
}

.section-header h3 {
  color: #303133;
  font-size: 20px; /* 增大标题字号 */
  font-weight: 500; /* 中等字重 */
}

.dishes-grid {
  margin-top: 24px; /* 增大与标题间距 */
}

.el-col {
  transition: transform 0.2s; /* 添加卡片悬停动画 */
}

.el-col:hover {
  transform: translateY(-4px); /* 悬停上移效果 */
}

.section-header {
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f2f3f5;
}

.dishes-grid {
  margin-top: 20px;
}

/* 保持原有其他样式 */
.content {
  margin-top: 20px;
}

/* 保持热门菜品列表的核心显示 */
.el-row {
  margin: 10px 0;
}

/* 新增订单入口样式 */
.order-entry {
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.order-entry:hover {
  background-color: #e9f2fd;
}

/* 添加状态样式 */
.empty-state,
.error-state {
  text-align: center;
  padding: 40px 0;
  color: #666;
}

.empty-icon,
.error-icon {
  font-size: 48px;
  margin-bottom: 16px;
  color: #ffffff;
}
/* 购物车样式 */
.header-cart-entry {
  margin-right: 16px;
  cursor: pointer;
}

.cart-icon {
  font-size: 24px;
  color: #ffffff;
}

.cart-badge {
  margin-right: 8px;
}

.cart-sidebar {
  position: fixed;
  right: 0;
  top: 0;
  width: 420x; /* 调整宽度可减小背景空间感 */
  height: 100vh;
  background-color: #ffffff; /* 可修改为更柔和的背景色 */
  box-shadow: -2px 0 10px rgba(0, 0, 0, 0.1);
  z-index: 1001;
  transform: translateX(100%);
  transition: transform 0.3s ease;
  display: flex;
  flex-direction: column;
  padding: 16px; /* 增加内边距使内容更紧凑 */
}

.cart-open {
  transform: translateX(0);
}

.cart-header {
  padding: 16px;
  border-bottom: 1px solid #383c44;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cart-body {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.cart-footer {
  padding: 16px;
  border-top: 1px solid #f2f3f5;
  background-color: #f9f9f9;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f2f3f5;
}

.item-info {
  flex: 2;
}

.item-quantity {
  flex: 1;
}

.item-total {
  flex: 1;
  text-align: right;
  font-weight: bold;
}

.item-remove {
  color: #f56c6c; /* 红色确保醒目 */
  cursor: pointer; /* 显示手型指针 */
  padding: 4px; /* 增加点击区域 */
}

/* 确保购物车项有足够空间容纳所有元素 */
.cart-item {
  display: flex;
  align-items: center;
  padding: 8px 0; /* 缩小上下内边距 */
  border-bottom: 1px solid #f2f3f5;
  gap: 12px; /* 增加元素间横向间距 */
}

.item-info {
  flex: 2;
}

.item-quantity {
  flex: 1;
}

.item-total {
  flex: 1;
  text-align: right;
  font-weight: bold;
}

.item-remove {
  color: #f56c6c;
}

.cart-summary {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
  font-size: 16px;
}

.total-price {
  font-weight: bold;
  color: #f56c6c;
  font-size: 18px;
}

.checkout-button {
  width: 100%;
}

.empty-cart {
  text-align: center;
  padding: 40px 0;
  color: #909399;
}

.empty-cart-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.cart-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1000;
}

</style>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { clearUserInfo } from '../../utils/auth'
import request from '../../utils/request'
import DishCard from '../../components/DishCard.vue'
import { ShoppingCart, Close, Delete, ShoppingBag, WarningFilled, ChatDotRound } from '@element-plus/icons-vue'

const router = useRouter()

// 跳转到聊天页面
const goToChat = () => {
  console.log('点击了客服按钮，准备跳转');
  console.log('当前路由:', router.currentRoute.value.path);
  console.log('目标路由:', '/user/chat');
  router.push('/user/chat')
    .then(() => {
      console.log('跳转成功');
    })
    .catch(error => {
      console.error('跳转失败:', error);
    });
}
const loading = ref(false)
const orders = ref([])
const dishList = ref([])
const cartVisible = ref(false)

// 只保留这一个cart变量声明
const cart = ref([])

// 移除其他所有`const cart = ref([])`声明

// 跳转订单列表页方法
const gotoOrderList = () => {
  router.push({ name: 'OrderList' })
}

// 跳转个人资料页
const gotoProfile = () => {
  router.push({ name: 'UserProfile' })
}

const currentUser = computed(() => {
  try {
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    console.log('当前用户信息:', user); // 添加此行调试
    return user;
  } catch (error) {
    console.error('解析用户信息失败:', error);
    return {};
  }
});


const userRoles = computed(() => {
  return currentUser.value.roles || []
})

// 获取菜品列表
// 添加状态变量
const loadingDishes = ref(false)
const dishError = ref(false)

// 修改fetchDishes方法
const fetchDishes = async () => {
  loadingDishes.value = true
  dishError.value = false
  try {
    const { data } = await request('/api/user/dishes', {
      params: {
        page: 1,
        pageSize: 10
      }
    })
    // 新增：在控制台输出后端返回的完整数据
    console.log('后端返回的菜品数据:', data)
    dishList.value = data.records || []
  } catch (error) {
    dishError.value = true
    ElMessage.error('加载菜品失败，请稍后重试')
  } finally {
    loadingDishes.value = false
  }
}


// 切换购物车显示/隐藏
const toggleCart = () => {
  cartVisible.value = !cartVisible.value
}

// 处理用户选择菜品数量
const handleSelectQuantity = (selectedDish) => {
  const existingItemIndex = cart.value.findIndex(item => item.dishId === selectedDish.dishId)
  
  if (existingItemIndex >= 0) {
    cart.value[existingItemIndex].quantity = selectedDish.quantity
  } else {
    cart.value.push(selectedDish)
  }
  
  ElMessage.success(`已选择 ${selectedDish.dishName} x ${selectedDish.quantity}`)
  cartVisible.value = true
}

// 计算购物车总价
const calculateTotal = () => {
  return cart.value.reduce((total, item) => {
    return total + (item.price * item.quantity)
  }, 0)
}

// 新增：从购物车移除商品 - 确保此方法存在
const removeCartItem = (dishId) => {
  // 过滤掉要删除的商品
  cart.value = cart.value.filter(item => item.dishId !== dishId)
  ElMessage.success('商品已从购物车中移除')
  // 可选：如果购物车为空，可以关闭购物车面板
  if (cart.value.length === 0) {
    cartVisible.value = false
  }
}

// 原有：获取订单列表
// 修改fetchOrders方法
const fetchOrders = async () => {
  try {
    loading.value = true
    // 修复1：使用正确的订单列表API地址
    const { data } = await request('/api/user/orders/detail', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    // 修复2：正确处理分页响应数据
    orders.value = data.records || []
    console.log('获取到的订单数据:', orders.value)
  } catch (error) {
    console.error('获取订单列表失败:', error)
    // 修复3：添加用户可见的错误提示
    ElMessage.error('获取订单失败，请刷新页面重试')
  } finally {
    loading.value = false
  }
}

// 退出登录
const handleLogout = () => {
  clearUserInfo()
  ElMessage.success('已退出登录')
  router.push('/login')
}
const checkoutLoading = ref(false)

// 提交订单处理
// 订单信息表单状态
const orderFormVisible = ref(false)
const orderFormRef = ref(null)

// 订单表单数据
const orderForm = ref({
  // 自动填入当前用户的电话号码，如果存在的话
  phone: currentUser.value.phone || '', 
  address: '',       // 配送地址
  remarks: ''        // 备注信息
})

// 订单表单验证规则
const orderFormRules = ref({
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码格式', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入配送地址', trigger: 'blur' },
    { min: 1, message: '地址长度不能少于1个字符', trigger: 'blur' }
  ]
})

// 处理对话框关闭
const handleDialogClose = () => {
  // 重置表单
  orderFormRef.value?.resetFields()
}

// 修改原handleCheckout方法，改为显示表单弹窗
const handleCheckout = async () => {
  if (cart.value.length === 0) {
    ElMessage.warning('购物车为空，无法结算')
    return
  }

  // 显示订单信息表单
  orderFormVisible.value = true
}

// 提交订单表单并创建订单
async function submitOrderForm() {
  // 表单验证
  const valid = await orderFormRef.value.validate()
  if (!valid) return

  checkoutLoading.value = true
  try {
    // 准备完整订单数据
    const orderData = {
      userId: currentUser.value.userId,
      totalAmount: calculateTotal(),
      contactPhone: orderForm.value.phone,  // 添加.value
      deliveryAddress: orderForm.value.address,  // 添加.value
      note: orderForm.value.remarks,  // 添加.value
      orderDishes: cart.value.map(item => ({
        dishId: item.dishId,
        quantity: item.quantity,
        price: item.price
      }))
    }

    // 添加调试代码
    console.log('订单数据:', orderData)
    console.log('用户ID:', currentUser.value.userId)
    console.log('购物车数据:', cart.value)
    // 调用后端创建订单API
    // 在订单提交请求后添加日志
    const response = await request('/api/user/orders', { method: 'POST', data: orderData });
    console.log('后端完整响应数据:', response); // 添加此行
    
    if (response.code === 200) {
      ElMessage.success('订单提交成功！');
      const orderId = response.data.orderId; // 当前第602行
      cart.value = [] 
      cartVisible.value = false 
      orderFormVisible.value = false 
      orderFormRef.value.resetFields() 
      if (response.data && response.data.orderId) {
        router.push({
          name: 'OrderList', // 修改为OrderList路由名称
          params: { orderId: response.data.orderId } // 保持参数传递
        });
      }
    } else {
      ElMessage.error(`提交失败：${JSON.stringify(data)}`)
    }
  } catch (error) {
    console.error('订单提交失败:', error)
    ElMessage.error('网络异常，请稍后重试')
  } finally {
    checkoutLoading.value = false
  }
}

// 初始化时加载数据（合并原有和新增逻辑）
// 在onMounted中添加调试代码
onMounted(() => {
  fetchOrders()
  fetchDishes()
  console.log('当前用户信息:', currentUser.value)  // 检查控制台输出是否包含id
})
</script>

<style scoped>
.dashboard-container {
  max-width: 1000px;
  margin: 20px auto;
  padding: 0 20px;
  position: relative; /* 添加相对定位 */
}

/* 主卡片样式 */
.main-card {
  margin-bottom: 20px;
}

.header {
  display: flex;
  justify-content: space-between; /* 确保左侧和右侧内容分开 */
  align-items: center;
  width: 100%;
}

/* 新增：头部操作容器样式 */
.header-actions {
  display: flex;
  align-items: center;
  gap: 15px; /* 按钮组和订单图标之间的间距 */
}

/* 调整按钮组样式 */
.header-buttons {
  display: flex;
  gap: 10px;
  margin-right: 10px; /* 向左移动一点 */
}

/* 修改订单图标容器样式 */
.header-order-entry {
  cursor: pointer;
  display: flex;
  align-items: center;
}

/* 调整订单图标大小 */
.order-icon {
  width: 24px;
  height: 24px;
  object-fit: contain;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px; /* 标题与用户信息间距 */
}

.current-user {
  color: #666;
  font-size: 14px; /* 缩小字体，弱化显示 */
}

.header-buttons {
  display: flex;
  gap: 10px;
}

.content {
  margin-top: 20px;
}

/* 保持热门菜品列表的核心显示 */
.el-row {
  margin: 10px 0;
}

/* 新增订单入口样式 */
.order-entry {
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.order-entry:hover {
  background-color: #e9f2fd;
}

/* 添加状态样式 */
.empty-state,
.error-state {
  text-align: center;
  padding: 40px 0;
  color: #666;
}

.empty-icon,
.error-icon {
  font-size: 48px;
  margin-bottom: 16px;
  color: #ccc;
}
/* 新增：购物车样式 */
.cart-preview {
  margin-top: 24px; /* 减小与上方内容的间距 */
  padding: 20px; /* 增大内边距 */
  background-color: #f8f9fa; /* 更柔和的浅灰背景 */
  border-radius: 8px; /* 增大圆角 */
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1); /* 添加蓝色调阴影 */
}

.cart-items {
  margin: 12px 0; /* 调整上下间距 */
  padding: 12px; /* 增大内边距 */
  border: 1px solid #e6f4ff; /* 改为与主题色匹配的浅蓝边框 */
  border-radius: 6px; /* 圆角与容器统一 */
}

.cart-item {
  margin: 8px 0; /* 增大行间距 */
  padding: 8px 0; /* 增大上下内边距 */
  border-bottom: 1px dashed #d9ecff; /* 更浅的虚线分隔线 */
  transition: all 0.2s; /* 添加过渡动画 */
}
.cart-item:hover {
  background-color: #f0f7ff; /* 悬停时背景变浅蓝 */
  transform: translateX(4px); /* 轻微右移增强交互 */

}

/* 新增：角落订单入口样式 */
.corner-order-entry {
  position: absolute;
  top: 20px;
  right: 20px;
  cursor: pointer;
  z-index: 10;
}

.order-icon {
  font-size: 24px;
  color: #409eff;
}

.order-badge {
  margin-right: 5px;
}

.order-tooltip {
  position: absolute;
  top: 30px;
  right: 0;
  width: 180px;
  padding: 10px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  border-radius: 4px;
  font-size: 12px;
  color: #666;
  display: none;
}

.corner-order-entry:hover .order-tooltip {
  display: block;
}

/* 修改订单图标样式 */
.order-icon {
  width: 24px;  /* 设置图片宽度 */
  height: 24px; /* 设置图片高度 */
  object-fit: contain; /* 保持图片比例 */
}

/* 调整徽章位置 */
.order-badge {
  position: relative;
}

.el-badge__content {
  position: absolute;
  top: -5px;
  right: -5px;
}

/* 浮动AI客服图标样式 */
.floating-chat-btn {
  position: fixed;
  bottom: 40px;
  right: 40px;
  width: 60px;
  height: 60px;
  background-color: #409eff;
  color: white;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  transition: all 0.3s ease;
  z-index: 1000;
}

.floating-chat-btn:hover {
  background-color: #66b1ff;
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
}

.chat-icon {
  font-size: 28px;
}
</style>

