<template>
  <div class="order-management">
    <el-card>
      <template #header>
        <div class="header flex justify-between items-center">
          <h3>订单管理</h3>
          <div class="flex items-center">
            <el-input v-model="userId" placeholder="搜索用户ID" style="width: 200px;"></el-input>
            <el-button type="primary" @click="handleSearch" style="margin-right: 15px;">搜索</el-button>
            <el-select v-model="statusFilter" placeholder="订单状态" @change="handleSearch" style="width: 120px;">
              <el-option label="全部" value=""></el-option>
              <el-option label="已下单" value="已下单"></el-option>
              <el-option label="已支付" value="已支付"></el-option>
              <el-option label="已取消" value="已取消"></el-option>
              <el-option label="已完成" value="已完成"></el-option>
            </el-select>
          </div>
        </div>
      </template>

      <el-table :data="orderList" border stripe class="mt-4">
        <el-table-column type="index" label="序号" width="80" />
        <el-table-column prop="orderId" label="订单号" width="180" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="createTime" label="下单时间" width="180" />
        <el-table-column prop="totalAmount" label="总金额" width="120" :formatter="formatCurrency" />
        <el-table-column prop="status" label="订单状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetails(scope.row)">详情</el-button>
            <el-button type="danger" size="small" @click="deleteOrder(scope.row.orderId)">删除</el-button>
            <el-button type="warning" size="small" @click="showStatusUpdateDialog(scope.row)">修改状态</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="flex justify-center mt-4">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[5, 10, 20]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>

      <!-- 订单状态修改对话框 -->
      <el-dialog v-model="statusDialogVisible" title="修改订单状态">
        <el-form :model="currentOrder">
          <el-form-item label="订单号" prop="orderId">
            <el-input v-model="currentOrder.orderId" disabled />
          </el-form-item>
          <el-form-item label="当前状态" prop="status">
            <el-tag :type="getStatusTagType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag>
          </el-form-item>
          <el-form-item label="新状态" prop="newStatus">
            <el-select v-model="currentOrder.newStatus" placeholder="请选择新状态">
              <el-option label="已下单" value="已下单"></el-option>
              <el-option label="已支付" value="已支付"></el-option>
              <el-option label="已取消" value="已取消"></el-option>
              <el-option label="已完成" value="已完成"></el-option>
            </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="statusDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="updateOrderStatus">确认修改</el-button>
        </template>
      </el-dialog>

      <!-- 订单详情对话框 -->
      <el-dialog v-model="detailDialogVisible" title="订单详情" width="60%">
        <el-descriptions :column="1" border class="mb-4">
          <el-descriptions-item label="订单号">{{ currentOrderDetail.orderId }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ currentOrderDetail.userId }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ currentOrderDetail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="总金额">{{ formatCurrency(null, null, currentOrderDetail.totalAmount) }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusTagType(currentOrderDetail.status)">{{ getStatusText(currentOrderDetail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="备注">{{ currentOrderDetail.note || '无' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 菜品列表 -->
        <div class="dish-list">
          <h4 class="mb-2">菜品信息</h4>
          <el-table :data="currentOrderDetail.orderDishVOList" border size="small">
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="dishName" label="菜品名称" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="price" label="单价" width="100" :formatter="formatCurrency" />
            <el-table-column label="小计" width="100" :formatter="(row) => formatCurrency(null, null, row.price * row.quantity)"></el-table-column>
          </el-table>
        </div>

        <template #footer>
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const searchKeyword = ref('')
const statusFilter = ref('')
const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const statusDialogVisible = ref(false)
const currentOrder = reactive({})
const detailDialogVisible = ref(false);
const currentOrderDetail = reactive({})
const userId = ref('')

const handleSearch = () => {
  currentPage.value = 1; // 重置到第一页
  fetchOrders();
}

const fetchOrders = async () => {
  try {
    // 动态构建参数，仅包含非空值
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      userId: userId.value // 将orderId改为userId
    }
    // 仅当statusFilter有值时才添加status参数
    if (statusFilter.value) {
      params.status = statusFilter.value
    }

    const { data } = await request('/api/admin/orders', { params })
    orderList.value = data.records
    total.value = data.total
  } catch (error) {
    console.error('获取订单列表失败:', error)
    ElMessage.error('获取订单列表失败')
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchOrders()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchOrders()
}

const viewDetails = (order) => {
  // 直接使用列表接口返回的订单数据
  Object.assign(currentOrderDetail, order)
  detailDialogVisible.value = true
}

const deleteOrder = async (orderId) => {
  try {
    // 将 request 调用格式修改为 URL 作为第一个参数，配置对象作为第二个参数
    await request(
      `/api/admin/orders/${orderId}`,
      {
        method: 'delete'
      }
    )
    fetchOrders()
    ElMessage.success('订单删除成功')
  } catch (error) {
    console.error('删除订单失败:', error)
    ElMessage.error('删除订单失败')
  }
}

const showStatusUpdateDialog = (order) => {
  currentOrder.orderId = order.orderId; // 修正为order.orderId
  currentOrder.status = order.status;
  currentOrder.newStatus = order.status;
  statusDialogVisible.value = true;
}

const updateOrderStatus = async () => {
  try {
    // 将URL作为第一个参数，配置对象作为第二个参数
    await request(
      `/api/admin/orders/${currentOrder.orderId}/status`,
      {
        method: 'put',
        data: {
          status: currentOrder.newStatus
        }
      }
    )
    statusDialogVisible.value = false
    fetchOrders()
    ElMessage.success('订单状态更新成功')
  } catch (error) {
    console.error('更新订单状态失败:', error)
    ElMessage.error('更新订单状态失败')
  }
}

const getStatusText = (status) => {
  const statusMap = {
    '已下单': '已下单',
    '已支付': '已支付',
    '已取消': '已取消',
    '已完成': '已完成'
  }
  return statusMap[status] || '未知状态'
}

const getStatusTagType = (status) => {
  const typeMap = {
    '已下单': 'warning',
    '已支付': 'primary',
    '已取消': 'danger',
    '已完成': 'success'
  }
  return typeMap[status] || 'info'
}

const formatCurrency = (row, column, cellValue) => {
  return `¥${cellValue.toFixed(2)}`
}

fetchOrders()
</script>

<style scoped>
.order-management { padding: 20px; }
.header { margin-bottom: 16px; }
::v-deep .el-card__header { padding: 15px 20px; }
::v-deep .el-table th { background-color: #f5f7fa; }
</style>