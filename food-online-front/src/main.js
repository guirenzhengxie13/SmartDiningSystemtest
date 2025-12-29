import { createApp } from 'vue'
import App from './App.vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import router from './router'
import { createPinia } from 'pinia'
import { ElMessage } from 'element-plus'  // 新增：导入消息组件

const app = createApp(App)
const pinia = createPinia()

// 全局注册 ElMessage（关键修复）
app.config.globalProperties.$message = ElMessage

app.use(ElementPlus)
app.use(router)
app.use(pinia)
app.mount('#app')