<template>
  <div class="admin-container">
    <Navbar />
    <el-tabs v-model="activeTab" type="card">
      <el-tab-pane label="菜品管理" name="dish">
        <!-- 菜品管理面板 -->
        <el-button type="primary" @click="showAddDishDialog">新增菜品</el-button>
        <el-table :data="dishList" style="margin-top: 20px" border>
          <el-table-column prop="dishId" label="菜品ID" width="100" />
          <el-table-column prop="name" label="菜品名称" width="120" />
          <el-table-column prop="price" label="价格（元）" width="100" />
          <el-table-column prop="description" label="描述" />
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button type="text" @click="showEditDishDialog(scope.row)">编辑</el-button>
              <el-button type="text" @click="deleteDish(scope.row.dishId)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 新增/编辑菜品模态框 -->
        <el-dialog :model-value="dishDialogVisible" title="菜品管理" width="40%">
          <el-form :model="currentDish" label-width="80px">
            <el-form-item label="名称">
              <el-input v-model="currentDish.name" />
            </el-form-item>
            <el-form-item label="价格">
              <el-input-number v-model="currentDish.price" :min="0" />
            </el-form-item>
            <el-form-item label="描述">
              <el-input v-model="currentDish.description" />
            </el-form-item>
            <el-form-item label="图片链接">
              <el-input v-model="currentDish.imageUrl" />
            </el-form-item>
          </el-form>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="dishDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="saveDish">保存</el-button>
            </span>
          </template>
        </el-dialog>
      </el-tab-pane>

      <el-tab-pane label="订单管理" name="order">
        <!-- 订单管理面板 -->
        <el-table :data="orderList" style="margin-top: 20px" border>
          <el-table-column prop="orderId" label="订单ID" width="120" />
          <el-table-column prop="userPhone" label="用户手机号" width="150" />
          <el-table-column label="订单内容">
            <template #default="scope">
              <div v-for="item in scope.row.items" :key="item.dishId">
                {{ item.name }} × {{ item.quantity }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="total" label="总金额（元）" width="120" />
        </el-table>
      </el-tab-pane>

      <!-- 新增用户管理标签 -->
      <el-tab-pane label="用户管理" name="user">
        <el-button type="primary" @click="showAddUserDialog">新增用户</el-button>
        <el-table :data="userList" style="margin-top: 20px" border>
          <el-table-column prop="userId" label="用户ID" width="100" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="phone" label="手机号" width="150" />
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button type="text" @click="showEditUserDialog(scope.row)">编辑</el-button>
              <el-button type="text" @click="deleteUser(scope.row.userId)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <!-- 新增/编辑用户模态框 -->
        <el-dialog :model-value="userDialogVisible" title="用户管理" width="40%">
          <el-form :model="currentUser" label-width="80px">
            <el-form-item label="用户名">
              <el-input v-model="currentUser.username" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="currentUser.phone" />
            </el-form-item>
          </el-form>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="userDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="saveUser">保存</el-button>
            </span>
          </template>
        </el-dialog>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import Navbar from '../components/Navbar.vue'
import { ElMessage } from 'element-plus'

// 从localStorage读取数据（模拟数据库）
const dishList = ref(JSON.parse(localStorage.getItem('dishList') || '[]'))
const orderList = ref(JSON.parse(localStorage.getItem('orderList') || '[]'))

// 模态框状态
const activeTab = ref('dish')
const dishDialogVisible = ref(false)
const currentDish = reactive({
  dishId: null,
  name: '',
  price: 0,
  description: '',
  imageUrl: 'https://via.placeholder.com/250x150'
})

// 初始化时同步数据（模拟加载数据库）
onMounted(() => {
  // 若本地无数据则初始化模拟数据
  if (!localStorage.getItem('dishList')) {
    const mockDishes = [
      { dishId: 1, name: "宫保鸡丁", price: 38, description: "经典川味，辣而不燥", imageUrl: "https://via.placeholder.com/250x150?text=宫保鸡丁" },
      { dishId: 2, name: "鱼香肉丝", price: 32, description: "酸甜可口，下饭神器", imageUrl: "https://via.placeholder.com/250x150?text=鱼香肉丝" }
    ]
    localStorage.setItem('dishList', JSON.stringify(mockDishes))
    dishList.value = mockDishes
  }
})

// 新增菜品
const showAddDishDialog = () => {
  currentDish.dishId = Date.now()  // 生成唯一ID
  currentDish.name = ''
  currentDish.price = 0
  currentDish.description = ''
  dishDialogVisible.value = true
}

// 编辑菜品
const showEditDishDialog = (dish) => {
  Object.assign(currentDish, dish)  // 复制原数据到临时对象
  dishDialogVisible.value = true
}

// 保存菜品（新增/编辑）
const saveDish = () => {
  const index = dishList.value.findIndex(item => item.dishId === currentDish.dishId)
  if (index !== -1) {
    // 编辑模式：更新现有数据
    dishList.value.splice(index, 1, currentDish)
  } else {
    // 新增模式：添加到列表
    dishList.value.push(currentDish)
  }
  localStorage.setItem('dishList', JSON.stringify(dishList.value))  // 同步到localStorage
  dishDialogVisible.value = false
  ElMessage.success('菜品保存成功！')
}

// 删除菜品
const deleteDish = (dishId) => {
  dishList.value = dishList.value.filter(item => item.dishId !== dishId)
  localStorage.setItem('dishList', JSON.stringify(dishList.value))  // 同步到localStorage
  ElMessage.success('菜品删除成功！')
}
</script>

<style scoped>
.admin-container {
  padding: 20px;
}
</style>