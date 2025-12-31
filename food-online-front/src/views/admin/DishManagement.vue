<template>
  <div class="dish-management">
    <!-- 在卡片头部添加新增按钮 -->
    <el-card>
      <template #header>
        <div class="header">
          <h3>菜品管理</h3>
          <div class="header-actions">
            <el-button type="primary" @click="showAddDialog">新增菜品</el-button>
            <el-input
              v-model="searchKeyword"
              placeholder="搜索菜品名称"
              style="width: 300px"
              @keyup.enter="handleSearch"
            />
          </div>
        </div>
      </template>

      <el-table :data="dishList" border>
        <!-- 移除菜品ID列 -->
        <el-table-column prop="dishName" label="菜品名称" width="150" />
        <el-table-column prop="description" label="菜品描述" width="200" />
        <el-table-column prop="monthlySales" label="月销量" width="120" align="center" />
        <el-table-column prop="rating" label="评分" width="120" align="center">
          <template #default="scope">
            {{ scope.row.rating.toFixed(1) }}
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="120" align="right">
          <template #default="scope">
            ￥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button type="text" @click="editDish(scope.row)">编辑</el-button>
            <el-button type="text" @click="deleteDish(scope.row.dishId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 将分页组件移动到同一个template内 -->
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :current-page="currentPage"
        :page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        @current-change="handlePageChange"
        @size-change="(newSize) => { pageSize.value = newSize; fetchDishes() }"
      />

      <!-- 新增菜品对话框 -->
      <el-dialog v-model="dialogVisible" title="新增菜品" width="30%">
        <el-form :model="newDish" :rules="dishRules" ref="dishForm">
          <el-form-item label="菜品名称" prop="dishName">
            <el-input v-model="newDish.dishName" />
          </el-form-item>
          <el-form-item label="菜品描述" prop="description">
            <el-input v-model="newDish.description" type="textarea" />
          </el-form-item>
          <el-form-item label="价格" prop="price">
            <el-input-number v-model="newDish.price" :min="0" :precision="2" />
          </el-form-item>
          <el-form-item label="初始评分" prop="rating">
            <el-input-number v-model="newDish.rating" :min="0" :max="5" :precision="1" />
          </el-form-item>
          <el-form-item label="菜品图片" prop="imageUrl">
            <el-upload
              class="avatar-uploader"
              action="/api/admin/dishes/upload"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :before-upload="beforeUpload"
              :headers="{ Authorization: getToken() }"
            >
              <img v-if="newDish.imageUrl" :src="newDish.imageUrl" class="avatar">
              <i v-else class="el-icon-plus avatar-uploader-icon"></i>
            </el-upload>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitDish">确认添加</el-button>
        </template>
      </el-dialog>
      <!-- 编辑菜品对话框 -->
      <!-- 编辑菜品对话框 -->
      <el-dialog v-model="editDialogVisible" title="编辑菜品" width="30%">
        <el-form :model="editDishData" :rules="dishRules" ref="editDishForm">
          <!-- 原有表单字段保持不变 -->
          <el-form-item label="菜品名称" prop="dishName">
            <el-input v-model="editDishData.dishName" />
          </el-form-item>
          <el-form-item label="菜品描述" prop="description">
            <el-input v-model="editDishData.description" type="textarea" />
          </el-form-item>
          <el-form-item label="价格" prop="price">
            <el-input-number v-model="editDishData.price" :min="0" :precision="2" />
          </el-form-item>
          <el-form-item label="评分" prop="rating">
            <el-input-number v-model="editDishData.rating" :min="0" :max="5" :precision="1" />
          </el-form-item>
          
          <!-- 添加图片上传表单项 -->
          <el-form-item label="菜品图片" prop="imageUrl">
            <el-upload
              class="avatar-uploader"
              action="/api/admin/dishes/upload"
              :show-file-list="false"
              :on-success="handleEditUploadSuccess"
              :before-upload="beforeUpload"
              :headers="{ Authorization: getToken() }"
            >
              <img v-if="editDishData.imageUrl" :src="editDishData.imageUrl" class="avatar">
              <i v-else class="el-icon-plus avatar-uploader-icon"></i>
            </el-upload>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitEditDish">确认修改</el-button>
        </template>
      </el-dialog>

    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'  // 新增ElMessageBox导入


const searchKeyword = ref('')
const dishList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const fetchDishes = async () => {
  try {
    const { data } = await request(
      '/api/admin/dishes',  // 改为参数位置传递url
      {  // 第二个参数传配置对象
        params: {
          page: currentPage.value,
          pageSize: pageSize.value,
          dishName: searchKeyword.value
        }
      }
    )
    
    console.log('[接口调试] 预期响应结构:', {
      code: 200,
      msg: 'success',
      data: {
        total: 'number',
        records: [{
          dishId: 'number',
          dishName: 'string',
          description: 'string',
          monthlySales: 'number',
          rating: 'number',
          price: 'number'
        }]
      }
    })
    
    console.log('[接口调试] 实际响应:', data)
    
    dishList.value = data.records
    total.value = data.total
  } catch (error) {
    console.error('获取菜品列表失败:', error)
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchDishes()
}

const handlePageChange = (newPage) => {
  currentPage.value = newPage
  fetchDishes()
}

fetchDishes()

const dialogVisible = ref(false)
const dishForm = ref(null);

const newDish = ref({
  dishName: '',
  description: '',
  price: 0,
  rating: 5.0,
  imageUrl: '' // 添加图片URL字段
})

const dishRules = {
  dishName: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const showAddDialog = () => {
  dialogVisible.value = true
}

const submitDish = async () => {
  try {
    await dishForm.value.validate();
    // 统一API调用格式
    await request('/api/admin/dishes', {
      method: 'POST',
      data: newDish.value
    });
    ElMessage.success('新增菜品成功');
    dialogVisible.value = false;
    fetchDishes();
  } catch (error) {
    ElMessage.error('新增菜品失败：' + (error.data?.msg || error.message));
  }
};

// 新增编辑相关变量
const editDialogVisible = ref(false)
const editDishData = ref({})

// 编辑菜品方法（绑定到编辑按钮）
const editDish = (row) => {
  editDishData.value = { ...row } // 复制当前行数据用于编辑
  // 使用相对路径，由前端自动处理
  editDialogVisible.value = true
}

// 提交编辑后的菜品数据
const submitEditDish = async () => {
  try {
    await request(
      `/api/admin/dishes/${editDishData.value.dishId}`,
      { method: 'PUT', data: editDishData.value }
    )
    ElMessage.success('菜品编辑成功')
    editDialogVisible.value = false
    fetchDishes() // 刷新列表
  } catch (error) {
    ElMessage.error('编辑失败：' + (error.data?.msg || error.message))
  }
}

// 删除菜品方法（绑定到删除按钮）
const deleteDish = async (dishId) => {
  try {
    const confirmResult = await ElMessageBox.confirm(
      '确定删除该菜品？删除后无法恢复',
      '提示',
      { type: 'warning' }
    )
    if (confirmResult === 'confirm') {
      await request(`/api/admin/dishes/${dishId}`, { method: 'DELETE' })
      ElMessage.success('菜品删除成功')
      fetchDishes() // 刷新列表
    }
  } catch (error) {
    if (error.type !== 'cancel') {
      ElMessage.error('删除失败：' + (error.data?.msg || error.message))
    }
  }
}
// 新增菜品图片上传成功处理函数
const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    // 使用相对路径，由前端自动处理
    newDish.value.imageUrl = response.data;
    console.log('新增菜品图片URL:', newDish.value.imageUrl);
    ElMessage.success('图片上传成功');
  } else {
    ElMessage.error('图片上传失败');
  }
};

// 编辑图片上传成功处理函数
const handleEditUploadSuccess = (response) => {
  if (response.code === 200) {
    // 使用相对路径，由前端自动处理
    editDishData.value.imageUrl = response.data;
    console.log('编辑菜品图片URL:', editDishData.value.imageUrl);
    ElMessage.success('图片上传成功');
  } else {
    ElMessage.error('图片上传失败');
  }
};
const beforeUpload = (file) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png';
  const isLt2M = file.size / 1024 / 1024 < 2;
  if (!isJPG) {
    ElMessage.error('只能上传JPG/PNG格式的图片');
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB');
  }
  return isJPG && isLt2M;
};
const getToken = () => {
  // 从localStorage获取token，键名需与登录时存储的一致
  return localStorage.getItem('token') || '';
};
</script>
<style scoped>
.dish-management {
  padding: 20px;
}
</style>

<style>
/* 图片预览样式 */
.avatar {
  width: 178px;
  height: 178px;
  display: block;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  line-height: 178px;
  text-align: center;
}
</style>
