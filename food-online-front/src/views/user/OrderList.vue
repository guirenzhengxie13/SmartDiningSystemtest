<template>
  <div class="order-list-container">
    <el-card>
      <template #header>
        <div class="header">
          <h2>我的订单</h2>
          <el-button @click="router.back()">返回用户中心</el-button>
        </div>
      </template>
      <div class="content">
        <el-table :data="orderList" style="width: 100%" v-loading="loading">
          <!-- 订单号：order_id → orderId -->
          <el-table-column prop="orderId" label="订单号" width="180" />
          
          <!-- 下单时间：create_time → createTime -->
          <el-table-column prop="createTime" label="下单时间" width="180" />
          
          <!-- 总金额：total_amount → totalAmount -->
          <el-table-column prop="totalAmount" label="总金额">
            <template #default="scope">
              ¥{{ scope.row.totalAmount?.toFixed(2) || '0.00' }}
            </template>
          </el-table-column>
          
          <el-table-column prop="status" label="状态" />
          
          <!-- 菜品明细：dishes → orderDishVOList -->
          <el-table-column label="菜品明细">
            <template #default="scope">
              <el-tag v-for="item in scope.row.orderDishVOList" :key="item.dishId" style="margin: 2px">
                {{ item.dishName }} x {{ item.quantity }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!loading && orderList.length === 0" style="text-align: center; padding: 20px;">暂无订单记录</div>
        <!-- 添加分页组件 -->
        <div class="pagination" style="margin-top: 15px; text-align: right;">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[5, 10, 20]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchOrderDetails"
            @current-change="fetchOrderDetails"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '../../utils/request'

const router = useRouter()
const loading = ref(false)
const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 获取订单详情（包含菜品信息）
const fetchOrderDetails = async () => {
  try {
    loading.value = true
    const { data } = await request('/api/user/orders/detail', {
      method: 'GET',
      headers: { 'Content-Type': 'application/json' },
      params: {
        page: currentPage.value,
        pageSize: pageSize.value
      }
    })
    // 修正：从 PageResult 中提取 records 数组和总条数
    orderList.value = data.records.map(order => ({
      ...order,
      dishes: order.orderDishVOList.map(dish => ({
        dishId: dish.dishId,
        dishName: dish.dishName,
        quantity: dish.quantity,
        price: dish.price
      }))
    }))
    total.value = data.total // 设置总记录数
  } catch (error) {
    console.error('获取订单详情失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchOrderDetails()
})
</script>

<style scoped>
.order-list-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>