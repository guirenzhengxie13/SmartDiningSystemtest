import { defineStore } from 'pinia'

export const useCartStore = defineStore('cart', {
  state: () => ({
    items: [],  // 购物车商品列表
    total: 0    // 订单总金额
  }),
  actions: {
    // 添加商品到购物车
    addToCart(dish) {
      const existingItem = this.items.find(item => item.dishId === dish.dishId)
      if (existingItem) {
        existingItem.quantity++
      } else {
        this.items.push({ ...dish, quantity: 1 })
      }
      this.calculateTotal()
    },
    // 计算总金额
    calculateTotal() {
      this.total = this.items.reduce((sum, item) => sum + (item.price * item.quantity), 0)
    },
    // 清空购物车（提交订单后调用）
    clearCart() {
      this.items = []
      this.total = 0
    }
  }
})