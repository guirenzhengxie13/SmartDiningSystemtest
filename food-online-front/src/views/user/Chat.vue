<template>
  <div class="customer-service">
    <Navbar />
    <div class="chat-container">
      <div class="sidebar">
        <div class="history-header">
          <h2>对话历史</h2>
          <button class="new-chat" @click="initiateNewConversation">
            <el-icon><Plus /></el-icon>
            开始新对话
          </button>
        </div>
        <div class="history-list">
          <div
            v-for="chat in conversationHistory"
            :key="chat.id"
            class="history-item"
            :class="{ 'active': activeConversationId === chat.chatId }"
            @click="switchConversation(chat.chatId)"
          >
            <el-icon class="icon"><ChatDotRound /></el-icon>
            <span class="title">{{ chat.title || '新对话' }}</span>
            <el-button
                class="delete-btn"
                type="text"
                @click.stop="removeConversation(chat.chatId)"
                title="删除对话"
              >
                <el-icon class="icon"><Delete /></el-icon>
              </el-button>
          </div>
        </div>
      </div>
      
      <div class="chat-main">
        <div class="service-header">
          <div class="service-info">
            <el-icon class="avatar"><ChatDotRound /></el-icon>
            <div class="info">
              <h3>智能小艾</h3>
              <p>您的专属AI顾问</p>
            </div>
          </div>
        </div>

        <div class="messages" ref="messagesContainer">
          <div v-for="(message, index) in activeMessages" :key="index" :class="['message-item', message.role]">
            <div class="message-content">
              <div class="message-text" v-if="message.role === 'user'">{{ message.content }}</div>
              <div class="message-text" v-else v-html="md.render(message.content)"></div>
              <div class="message-time">{{ formatTime(message.timestamp) }}</div>
            </div>
          </div>
          <div v-if="loading" class="message-item assistant">
            <div class="message-content">
              <div class="loading">
                <el-icon class="is-loading"><Loading /></el-icon>
                <span>小艾正在思考...</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="input-area">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="3"
            placeholder="请输入您的问题或需求..."
            @keyup.enter.ctrl="sendMessage"
            resize="none"
          />
          <el-button
            class="send-button"
            type="primary"
            @click="sendMessage"
            :loading="loading"
          >
            <el-icon><ChatDotRound /></el-icon>
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, triggerRef } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading, Plus, ChatDotRound, Delete } from '@element-plus/icons-vue'
import Navbar from '@/components/Navbar.vue'
import request from '../../utils/request'
import { getToken } from '../../utils/auth'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css' // 选择一个合适的代码高亮主题

// API基础URL，使用相对路径，由Vite代理转发到后端
const API_BASE_URL = ''

// 创建markdown-it实例，配置语法高亮
const md = new MarkdownIt({
  highlight: function (str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return hljs.highlight(str, { language: lang, ignoreIllegals: true }).value
      } catch (__) {}
    }
    return '' // 使用默认转义
  },
  breaks: true, // 转换换行符为<br>
  linkify: true // 自动识别链接
})

// 聊天状态
const activeMessages = ref([])
const inputMessage = ref('')
const loading = ref(false)
const messagesContainer = ref(null)
let activeConversationId = ref('')
const conversationHistory = ref([])

// 新增：用于存储跨数据块的残留行
let sseBuffer = ''

// 初始化聊天
onMounted(() => {
  loadConversationHistory()
})

// 滚动到底部
const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

// 发送消息
const sendMessage = async () => {
  if (!inputMessage.value.trim() || loading.value) return
  
  const userMessage = inputMessage.value.trim()
  inputMessage.value = ''
  
  // 添加用户消息到聊天记录
  activeMessages.value.push({
    role: 'user',
    content: userMessage,
    timestamp: new Date()
  })
  
  scrollToBottom()
  
  loading.value = true
  
  // 创建AI回复消息（初始内容为空）
  const aiMessage = {
    role: 'assistant',
    content: '',
    timestamp: new Date()
  }
  activeMessages.value.push(aiMessage)
  
  // 记录AI消息在数组中的索引
  const aiMessageIndex = activeMessages.value.length - 1
  
  try {
    // 调用后端API获取AI回复
    // 流式响应暂时保留fetch实现
    const token = getToken();
    
    const response = await fetch(`${API_BASE_URL}/chat?prompt=${encodeURIComponent(userMessage)}&chatId=${encodeURIComponent(activeConversationId.value)}`, {
      headers: {
        'Authorization': token || ''
      }
    })
      
      if (!response.ok) {
        throw new Error('Network response was not ok')
      }
      
      // 处理流式响应
      const reader = response.body.getReader()
      const decoder = new TextDecoder('utf-8')
      
      // 每次发送新消息时，清空 SSE 缓冲区
      sseBuffer = ''
      
      while (true) {
        const { done, value } = await reader.read()
        if (done) break
        
        // 1. 解码当前数据块并拼接到缓冲区
        const chunk = decoder.decode(value, { stream: true })
        sseBuffer += chunk
        
        // 2. 以 \n\n (标准 SSE 消息分隔符) 分割所有消息
        const parts = sseBuffer.split('\n\n')
        sseBuffer = parts.pop() // 将最后一个可能不完整的元素放回缓冲区
        
        // 3. 遍历并解析完整的消息部分
        for (const message of parts) {
            const lines = message.trim().split('\n')
            
            for (const line of lines) {
                const cleanLine = line.trim()
                
                if (cleanLine.startsWith('data:')) {
                    const content = cleanLine.substring(5)
                    
                    // 🔥 使用数组索引访问，确保Vue能检测到变化
                    activeMessages.value[aiMessageIndex].content += content
                    
                    // 🔥 添加微小延迟，让浏览器有机会渲染
                    await new Promise(resolve => setTimeout(resolve, 10))
                    await nextTick()
                    scrollToBottom()
                }
            }
        }
      }
      
      // 确保所有数据都被解码
      reader.releaseLock()
      
      // 确保所有数据都被解码
      reader.releaseLock()
    } catch (error) {
      ElMessage.error('抱歉，小艾暂时无法回复，请稍后再试')
      console.error('Chat API error:', error)
      // 如果发生错误，移除空的AI回复
      activeMessages.value.pop()
    } finally {
      loading.value = false
      scrollToBottom()
    }
  }

// 切换对话
const switchConversation = async (chatId) => {
  activeConversationId.value = chatId
  try {
      // 从后端获取对话消息
      const response = await fetch(`${API_BASE_URL}/chat/history/message/list?chatId=${encodeURIComponent(chatId)}`, {
        headers: {
          'Authorization': getToken() || ''
        }
      })
      if (!response.ok) {
        throw new Error('Network response was not ok')
      }
      const data = await response.json();
      // 确保消息的timestamp字段格式正确
      activeMessages.value = data.map(message => ({
        ...message,
        // 如果timestamp是字符串或数字，转换为Date对象
        timestamp: message.timestamp instanceof Date ? message.timestamp : new Date(message.timestamp)
      }));
  } catch (error) {
    console.error('加载对话消息失败:', error)
    activeMessages.value = []
  }
}

// 加载聊天历史
const loadConversationHistory = async () => {
  try {
      // 从后端获取所有对话历史
      const response = await fetch(`${API_BASE_URL}/chat/history/list`, {
        headers: {
          'Authorization': getToken() || ''
        }
      })
      if (!response.ok) {
        throw new Error('Network response was not ok')
      }
      const data = await response.json();
      conversationHistory.value = data || [];
      if (conversationHistory.value.length > 0) {
        switchConversation(conversationHistory.value[0].chatId)
      } else {
        initiateNewConversation()
      }
    } catch (error) {
    console.error('加载聊天历史失败:', error)
    conversationHistory.value = []
    initiateNewConversation()
  }
}

// 开始新对话
const initiateNewConversation = () => {
  // 生成唯一chatId（使用时间戳+随机数）
  const newChatId = `chat_${Date.now()}_${Math.floor(Math.random() * 1000)}`
  activeConversationId.value = newChatId
  
  // 初始化消息列表，包含AI问候语
  activeMessages.value = [
    {
      role: 'assistant',
      content: '同学你好呀～我是智能小艾！想点什么类型的食物呀？可以告诉我你的口味、预算或就餐场景，我帮你推荐合适的菜品～',
      timestamp: new Date()
    }
  ]
  
  // 添加新对话到历史列表
  const newChat = {
    chatId: newChatId,
    title: '新的咨询'
  }
  conversationHistory.value = [newChat, ...conversationHistory.value]
  
  // 保存对话历史列表
  saveConversationHistory()
  // 保存初始消息
  saveChatHistory()
  
  scrollToBottom()
}

// 删除对话
const removeConversation = async (chatId) => {
  if (!confirm('确定要删除这个对话吗？')) {
    return
  }
  
  try {
      // 调用后端API删除对话
      const response = await fetch(`${API_BASE_URL}/chat/delete?chatId=${encodeURIComponent(chatId)}`, {
        method: 'DELETE',
        headers: {
          'Authorization': getToken() || ''
        }
      })
      
      if (!response.ok) {
        throw new Error('Network response was not ok')
      }
      
      // 处理响应
      const result = await response.json();
      if (result.code === 200) {
        // 从历史记录中移除
        conversationHistory.value = conversationHistory.value.filter(chat => chat.chatId !== chatId)
        
        // 保存更新后的对话历史列表
        saveConversationHistory()
        
        // 如果删除的是当前对话，则切换到其他对话
        if (activeConversationId.value === chatId) {
          if (conversationHistory.value.length > 0) {
            // 切换到最新的对话
            switchConversation(conversationHistory.value[0].chatId)
          } else {
            // 没有对话了，才创建新对话
            initiateNewConversation()
          }
        }
      } else {
        ElMessage.error(result.msg || '删除失败')
      }
    } catch (error) {
    console.error('删除对话失败:', error)
    ElMessage.error('删除对话失败，请稍后重试')
  }
}

// 清空历史
const clearHistory = () => {
  activeMessages.value = [
    {
      role: 'assistant',
      content: '同学你好呀～我是智能小艾！想点什么类型的食物呀？可以告诉我你的口味、预算或就餐场景，我帮你推荐合适的菜品～',
      timestamp: new Date()
    }
  ]
  saveChatHistory()
  scrollToBottom()
}

// 保存聊天历史到localStorage
const saveChatHistory = () => {
  try {
    localStorage.setItem(`chat_history_${activeConversationId.value}`, JSON.stringify(activeMessages.value))
  } catch (error) {
    console.error('Failed to save chat history:', error)
  }
}

// 保存对话历史列表到localStorage
const saveConversationHistory = () => {
  try {
    localStorage.setItem('chat_conversation_history', JSON.stringify(conversationHistory.value))
  } catch (error) {
    console.error('Failed to save conversation history:', error)
  }
}

// 格式化时间
const formatTime = (timestamp) => {
  if (!timestamp) return ''
  
  let date
  // 检查timestamp类型并转换为Date对象
  if (timestamp instanceof Date) {
    date = timestamp
  } else if (typeof timestamp === 'string' || typeof timestamp === 'number') {
    date = new Date(timestamp)
  } else {
    return ''
  }
  
  // 检查Date对象是否有效
  if (isNaN(date.getTime())) return ''
  
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${hours}:${minutes}`
}
</script>

<style scoped>
/* 聊天主容器 */
.customer-service {
  position: fixed;
  inset: 64px 0 0 0;
  display: flex;
  background: #f5f5f5;
  overflow: hidden;
}

/* 聊天容器 */
.customer-service .chat-container {
  flex: 1;
  display: flex;
  max-width: 1800px;
  width: 100%;
  margin: 0 auto;
  padding: 1.5rem 2rem;
  gap: 1.5rem;
  height: 100%;
  overflow: hidden;
}

/* 侧边栏 */
.customer-service .sidebar {
  width: 300px;
  display: flex;
  flex-direction: column;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 1rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s ease;
}

/* 历史记录头部 */
.customer-service .sidebar .history-header {
  flex-shrink: 0;
  padding: 1rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.customer-service .sidebar .history-header h2 {
  font-size: 1.25rem;
  font-weight: 600;
}

/* 开始新对话按钮 */
.customer-service .sidebar .history-header .new-chat {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  border-radius: 0.5rem;
  background: #333;
  color: white;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
}

.customer-service .sidebar .history-header .new-chat:hover {
  background: #000;
  transform: translateY(-1px);
}

.customer-service .sidebar .history-header .new-chat:active {
  transform: translateY(0);
}

/* 历史记录列表 */
.customer-service .sidebar .history-list {
  flex: 1;
  overflow-y: auto;
  padding: 0.5rem;
  scrollbar-width: thin;
  scrollbar-color: rgba(0, 0, 0, 0.2) transparent;
}

.customer-service .sidebar .history-list::-webkit-scrollbar {
  width: 6px;
}

.customer-service .sidebar .history-list::-webkit-scrollbar-track {
  background: transparent;
}

.customer-service .sidebar .history-list::-webkit-scrollbar-thumb {
  background-color: rgba(0, 0, 0, 0.2);
  border-radius: 3px;
}

/* 历史记录项 */
.customer-service .sidebar .history-list .history-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem;
  border-radius: 0.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 0.25rem;
}

.customer-service .sidebar .history-list .history-item:hover {
  background: rgba(0, 0, 0, 0.05);
  transform: translateX(2px);
}

.customer-service .sidebar .history-list .history-item:hover .delete-btn {
  opacity: 1;
}

.customer-service .sidebar .history-list .history-item.active {
  background: rgba(0, 0, 0, 0.1);
  font-weight: 500;
}

.customer-service .sidebar .history-list .history-item .title {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 0.95rem;
}

/* 删除按钮 */
.customer-service .sidebar .history-list .history-item .delete-btn {
  opacity: 0;
  background: none;
  border: none;
  padding: 0.25rem;
  cursor: pointer;
  color: #666;
  transition: all 0.3s ease;
  border-radius: 0.25rem;
}

.customer-service .sidebar .history-list .history-item .delete-btn:hover {
  color: #ff4d4f;
  background: rgba(255, 77, 79, 0.1);
}

/* 主聊天区域 */
.customer-service .chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 1rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  transition: all 0.3s ease;
}

/* 服务头部 */
.customer-service .chat-main .service-header {
  flex-shrink: 0;
  padding: 1rem 2rem;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  background: rgba(255, 255, 255, 0.98);
  transition: all 0.3s ease;
}

.customer-service .chat-main .service-header .service-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.customer-service .chat-main .service-header .service-info .avatar {
  width: 48px;
  height: 48px;
  color: #333;
  padding: 0;
  background: transparent;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.customer-service .chat-main .service-header .service-info .avatar:hover {
  transform: scale(1.05);
}

.customer-service .chat-main .service-header .service-info .info h3 {
  font-size: 1.25rem;
  margin-bottom: 0.25rem;
  font-weight: 600;
}

.customer-service .chat-main .service-header .service-info .info p {
  font-size: 0.875rem;
  color: #666;
}

/* 消息区域 */
.customer-service .chat-main .messages {
  flex: 1;
  overflow-y: auto;
  padding: 2rem;
  scrollbar-width: thin;
  scrollbar-color: rgba(0, 0, 0, 0.2) transparent;
}

.customer-service .chat-main .messages::-webkit-scrollbar {
  width: 6px;
}

.customer-service .chat-main .messages::-webkit-scrollbar-track {
  background: transparent;
}

.customer-service .chat-main .messages::-webkit-scrollbar-thumb {
  background-color: rgba(0, 0, 0, 0.2);
  border-radius: 3px;
}

/* 消息项 */
.customer-service .chat-main .messages .message-item {
  display: flex;
  margin-bottom: 1rem;
  max-width: 100%;
}

.customer-service .chat-main .messages .message-item.user {
  justify-content: flex-end;
}

.customer-service .chat-main .messages .message-item.assistant {
  justify-content: flex-start;
}

/* 消息内容 */
.customer-service .chat-main .messages .message-content {
  max-width: 70%;
  padding: 0.75rem 1rem;
  border-radius: 0.75rem;
  word-wrap: break-word;
}

/* Markdown 内容样式 - 使用 :deep() 穿透到 v-html 生成的内容 */
.customer-service .chat-main .messages .message-content :deep(h1),
.customer-service .chat-main .messages .message-content :deep(h2),
.customer-service .chat-main .messages .message-content :deep(h3),
.customer-service .chat-main .messages .message-content :deep(h4),
.customer-service .chat-main .messages .message-content :deep(h5),
.customer-service .chat-main .messages .message-content :deep(h6) {
  margin: 0.5rem 0;
  font-weight: 600;
  line-height: 1.2;
}

.customer-service .chat-main .messages .message-content :deep(h1) { font-size: 1.5rem; }
.customer-service .chat-main .messages .message-content :deep(h2) { font-size: 1.3rem; }
.customer-service .chat-main .messages .message-content :deep(h3) { font-size: 1.2rem; }
.customer-service .chat-main .messages .message-content :deep(h4),
.customer-service .chat-main .messages .message-content :deep(h5),
.customer-service .chat-main .messages .message-content :deep(h6) { font-size: 1.1rem; }

.customer-service .chat-main .messages .message-content :deep(p) {
  margin: 0.5rem 0;
  line-height: 1.5;
}

.customer-service .chat-main .messages .message-content :deep(ul),
.customer-service .chat-main .messages .message-content :deep(ol) {
  margin: 0.5rem 0;
  padding-left: 1.5rem;
}

.customer-service .chat-main .messages .message-content :deep(li) {
  margin: 0.25rem 0;
  line-height: 1.5;
}

.customer-service .chat-main .messages .message-content :deep(a) {
  color: #409eff;
  text-decoration: underline;
}

.customer-service .chat-main .messages .message-content :deep(blockquote) {
  margin: 0.5rem 0;
  padding: 0.5rem 1rem;
  border-left: 4px solid #ddd;
  background-color: rgba(0, 0, 0, 0.02);
  border-radius: 0 0.5rem 0.5rem 0;
}

.customer-service .chat-main .messages .message-content :deep(code) {
  padding: 0.2rem 0.4rem;
  background-color: rgba(0, 0, 0, 0.05);
  border-radius: 0.25rem;
  font-family: 'Courier New', Courier, monospace;
  font-size: 0.9em;
}

.customer-service .chat-main .messages .message-content :deep(pre) {
  margin: 0.5rem 0;
  padding: 1rem;
  background-color: rgba(0, 0, 0, 0.05);
  border-radius: 0.5rem;
  overflow-x: auto;
}

.customer-service .chat-main .messages .message-content :deep(pre code) {
  padding: 0;
  background-color: transparent;
  border-radius: 0;
}

.customer-service .chat-main .messages .message-content :deep(table) {
  border-collapse: collapse;
  width: 100%;
  margin: 0.5rem 0;
}

.customer-service .chat-main .messages .message-content :deep(th),
.customer-service .chat-main .messages .message-content :deep(td) {
  border: 1px solid #ddd;
  padding: 0.5rem;
  text-align: left;
}

.customer-service .chat-main .messages .message-content :deep(th) {
  background-color: rgba(0, 0, 0, 0.05);
  font-weight: 600;
}

.customer-service .chat-main .messages .message-item.user .message-content {
  background-color: #409eff;
  color: #fff;
  border-bottom-right-radius: 0;
}

.customer-service .chat-main .messages .message-item.assistant .message-content {
  background-color: #f5f7fa;
  color: #333;
  border-bottom-left-radius: 0;
}

/* 消息时间 */
.customer-service .chat-main .messages .message-time {
  font-size: 0.75rem;
  opacity: 0.7;
  margin-top: 0.25rem;
  text-align: right;
}

.customer-service .chat-main .messages .message-item.assistant .message-time {
  text-align: left;
}

/* 加载状态 */
.customer-service .chat-main .messages .loading {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #666;
}

/* 输入区域 */
.customer-service .chat-main .input-area {
  flex-shrink: 0;
  padding: 1.5rem 2rem;
  background: rgba(255, 255, 255, 0.98);
  border-top: 1px solid rgba(0, 0, 0, 0.05);
  display: flex;
  gap: 1rem;
  align-items: flex-end;
  transition: all 0.3s ease;
}

/* 输入框 */
.customer-service .chat-main .input-area textarea {
  flex: 1;
  resize: none;
  border: 1px solid rgba(0, 0, 0, 0.1);
  background: white;
  border-radius: 0.75rem;
  padding: 1rem;
  color: inherit;
  font-family: inherit;
  font-size: 1rem;
  line-height: 1.5;
  max-height: 150px;
  transition: all 0.3s ease;
}

.customer-service .chat-main .input-area textarea:focus {
  outline: none;
  border-color: #333;
  box-shadow: 0 0 0 2px rgba(0, 0, 0, 0.1);
}

/* 发送按钮 */
.customer-service .chat-main .input-area .send-button {
  background: #f5f5f5;
  color: #333;
  border: 1px solid #e0e0e0;
  border-radius: 0.75rem;
  width: 3.5rem;
  height: 3.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  padding: 0;
}

.customer-service .chat-main .input-area .send-button:hover:not(:disabled) {
  background: #e8e8e8;
  transform: scale(1.05);
}

.customer-service .chat-main .input-area .send-button:active:not(:disabled) {
  transform: scale(0.95);
}

.customer-service .chat-main .input-area .send-button:disabled {
  background: #f5f5f5;
  border-color: #e0e0e0;
  cursor: not-allowed;
  opacity: 0.6;
}

/* 订单创建模态框 */
.customer-service .create-order-modal {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
  animation: fadeIn 0.3s ease;
}

.customer-service .create-order-modal .modal-content {
  background: white;
  padding: 2rem;
  border-radius: 1rem;
  max-width: 500px;
  width: 90%;
  text-align: center;
  animation: slideUp 0.3s ease;
}

.customer-service .create-order-modal .modal-content h3 {
  font-size: 1.5rem;
  margin-bottom: 1rem;
  color: #333;
  font-weight: 600;
}

.customer-service .create-order-modal .modal-content .create-order-info {
  margin: 1.5rem 0;
  text-align: left;
  line-height: 1.6;
  color: #666;
  max-height: 60vh;
  overflow-y: auto;
  padding-right: 0.5rem;
  scrollbar-width: thin;
  scrollbar-color: rgba(0, 0, 0, 0.2) transparent;
}

.customer-service .create-order-modal .modal-content .create-order-info::-webkit-scrollbar {
  width: 6px;
}

.customer-service .create-order-modal .modal-content .create-order-info::-webkit-scrollbar-track {
  background: transparent;
}

.customer-service .create-order-modal .modal-content .create-order-info::-webkit-scrollbar-thumb {
  background-color: rgba(0, 0, 0, 0.2);
  border-radius: 3px;
}

.customer-service .create-order-modal .modal-content button {
  padding: 0.75rem 2rem;
  background: #333;
  color: white;
  border: none;
  border-radius: 0.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.customer-service .create-order-modal .modal-content button:hover {
  background: #000;
  transform: translateY(-1px);
}

.customer-service .create-order-modal .modal-content button:active {
  transform: translateY(0);
}

/* 动画 */
@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideUp {
  from {
    transform: translateY(20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .customer-service .chat-container {
    padding: 0;
  }
  
  .customer-service .sidebar {
    position: fixed;
    left: -300px;
    top: 64px;
    bottom: 0;
    z-index: 100;
  }
  
  .customer-service .sidebar.show {
    transform: translateX(300px);
  }
  
  .customer-service .chat-main {
    border-radius: 0;
  }
  
  .customer-service .chat-main .service-header {
    padding: 1rem;
  }
  
  .customer-service .chat-main .messages {
    padding: 1rem;
  }
  
  .customer-service .chat-main .input-area {
    padding: 1rem;
  }
}

@media (max-width: 480px) {
  .customer-service .chat-main .service-header .service-info .info h3 {
    font-size: 1.1rem;
  }
  
  .customer-service .chat-main .service-header .service-info .info p {
    font-size: 0.8rem;
  }
  
  .customer-service .chat-main .input-area textarea {
    font-size: 0.95rem;
  }
}
</style>