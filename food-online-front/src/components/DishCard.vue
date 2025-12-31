<template>
  <el-card class="dish-card">
    <img :src="dish.imageUrl" class="dish-image" alt="菜品图片"> 
    <h3>{{ dish.name }}</h3>
    <div>菜品名称：{{ dish.dishName }}</div>
    <div>价格：¥{{ dish.price.toFixed(2) }}</div>
    <div>评分：★{{ dish.rating }}</div>
    <div>月售：{{ dish.monthlySales }}份</div>
    <p>{{ dish.description }}</p>
    <!-- 新增数量选择器 -->
    <el-input-number
      v-model="quantity"
      :min="1"
      :max="20"
      size="small"
      style="margin: 10px 0"
      label="选择数量"
    ></el-input-number>
    <el-button type="primary" @click="handleAddOrder">选择数量</el-button>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  dish: {
    type: Object,
    required: true
  }
})

// 数量状态
const quantity = ref(1)
// 定义事件传递选择的数量
const emit = defineEmits(['select-quantity'])

const handleAddOrder = () => {
  emit('select-quantity', {
    ...props.dish,
    quantity: quantity.value  // 传递菜品信息+选择的数量
  })
  quantity.value = 1  // 重置数量选择器
}
</script>

<style scoped>
.dish-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 1rem;
  height: 100%;
}
.dish-image {
  width: 100%;
  height: 150px;
  object-fit: cover;
  border-radius: 4px;
  margin-bottom: 10px;
}
</style>