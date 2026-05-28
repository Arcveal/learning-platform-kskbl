<template>
  <div class="ai-assistant">
    <div class="ai-layout">
      <!-- 左侧：对话列表 -->
      <div class="ai-sidebar">
        <div class="ai-sidebar-header">
          <el-button type="primary" size="small" @click="startNewChat" style="width: 100%">
            <el-icon><Plus /></el-icon> 新对话
          </el-button>
        </div>
        <div class="conversation-list">
          <div
            v-for="conv in conversations"
            :key="conv.id"
            class="conv-item"
            :class="{ active: currentConvId === conv.id }"
            @click="selectConversation(conv)"
          >
            <div class="conv-title">{{ conv.title }}</div>
            <div class="conv-time">{{ formatDate(conv.updatedAt) }}</div>
            <el-button
              type="danger"
              link
              :icon="Delete"
              size="small"
              class="conv-delete"
              @click.stop="deleteConv(conv.id)"
            />
          </div>
          <el-empty v-if="conversations.length === 0" description="暂无对话" :image-size="60" />
        </div>
      </div>

      <!-- 右侧：对话区 -->
      <div class="ai-chat-area">
        <!-- 消息列表 -->
        <div class="chat-messages" ref="msgContainer">
          <div v-if="messages.length === 0" class="chat-empty">
            <el-icon :size="64" color="#2a2f52"><ChatDotRound /></el-icon>
            <h3>AI学习助手</h3>
            <p>可以问我学习问题、请求题目解析、生成练习题</p>
            <div class="quick-prompts">
              <el-tag
                v-for="(prompt, i) in quickPrompts"
                :key="i"
                class="prompt-tag"
                @click="sendQuickPrompt(prompt.text)"
              >
                {{ prompt.label }}
              </el-tag>
            </div>
          </div>

          <div
            v-for="msg in messages"
            :key="msg.id"
            class="message-row"
            :class="msg.role === 'USER' ? 'msg-user' : 'msg-ai'"
          >
            <div class="msg-avatar">
              <el-avatar :size="36" v-if="msg.role === 'USER'">
                <el-icon><User /></el-icon>
              </el-avatar>
              <el-avatar :size="36" v-else style="background: var(--primary-color)">
                <el-icon><Cpu /></el-icon>
              </el-avatar>
            </div>
            <div class="msg-bubble" :class="msg.role === 'USER' ? 'bubble-user' : 'bubble-ai'">
              <div class="msg-content" v-html="formatContent(msg.content)"></div>
              <div class="msg-time">{{ formatTime(msg.createdAt) }}</div>
            </div>
          </div>

          <!-- AI思考中 -->
          <div class="message-row msg-ai" v-if="thinking">
            <div class="msg-avatar">
              <el-avatar :size="36" style="background: var(--primary-color)">
                <el-icon><Cpu /></el-icon>
              </el-avatar>
            </div>
            <div class="msg-bubble bubble-ai">
              <span class="thinking-dots">思考中<span class="dots"></span></span>
            </div>
          </div>
        </div>

        <!-- 输入区 -->
        <div class="chat-input-area">
          <el-input
            v-model="inputMsg"
            type="textarea"
            :rows="3"
            placeholder="输入你的学习问题，Enter发送，Shift+Enter换行"
            @keydown.enter.exact.prevent="sendMessage"
            :disabled="thinking"
          />
          <div class="input-actions flex-between mt-8">
            <div class="input-tools">
              <el-button size="small" @click="showGenerateDialog">AI生成题目</el-button>
              <el-button size="small" @click="showAnalyzeDialog">题目解析</el-button>
            </div>
            <el-button type="primary" :disabled="!inputMsg.trim() || thinking" @click="sendMessage">
              <el-icon><Promotion /></el-icon> 发送
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- AI生成题目对话框 -->
    <el-dialog v-model="genDialogVisible" title="AI生成题目" width="500px">
      <el-form :model="genForm" label-width="80px">
        <el-form-item label="科目">
          <el-select v-model="genForm.subject" style="width: 100%">
            <el-option label="数学" value="数学" /><el-option label="语文" value="语文" />
            <el-option label="英语" value="英语" /><el-option label="计算机" value="计算机" />
          </el-select>
        </el-form-item>
        <el-form-item label="题型">
          <el-select v-model="genForm.type" style="width: 100%">
            <el-option label="单选题" value="SINGLE" /><el-option label="多选题" value="MULTI" />
            <el-option label="填空题" value="FILL" /><el-option label="主观题" value="SUBJECTIVE" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="genForm.count" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="genForm.difficulty" style="width: 100%">
            <el-option label="简单" value="EASY" /><el-option label="中等" value="MEDIUM" /><el-option label="困难" value="HARD" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="genDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="genLoading" @click="handleGenerate">生成并入库</el-button>
      </template>
    </el-dialog>

    <!-- 题目解析对话框 -->
    <el-dialog v-model="analyzeDialogVisible" title="AI题目解析" width="600px">
      <p class="text-secondary mb-16">选择题库中的题目，让AI为你生成详细解析和知识点拓展</p>
      <el-select v-model="analyzeQuestionId" placeholder="搜索并选择题库题目" filterable remote
        :remote-method="searchQuestions" :loading="searchLoading" style="width: 100%">
        <el-option
          v-for="q in searchResults"
          :key="q.id"
          :label="q.title.substring(0, 50)"
          :value="q.id"
        />
      </el-select>
      <template #footer>
        <el-button @click="analyzeDialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!analyzeQuestionId" @click="handleAnalyze">开始解析</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import { Plus, Delete, ChatDotRound, User, Cpu, Promotion } from '@element-plus/icons-vue'
import {
  getConversations, getMessages, createConversation, deleteConversation,
  sendMessage as sendMessageApi, generateQuestions, analyzeQuestion
} from '@/api/ai'
import { getQuestions } from '@/api/question'
import { ElMessage, ElMessageBox } from 'element-plus'

// ==================== 对话列表 ====================

const conversations = ref([])
const currentConvId = ref(null)
const messages = ref([])
const inputMsg = ref('')
const thinking = ref(false)
const msgContainer = ref(null)

const quickPrompts = [
  { label: '解释微积分基本定理', text: '请详细解释微积分基本定理，包括它的物理意义和数学推导过程。' },
  { label: '英语语法：虚拟语气', text: '请讲解英语虚拟语气的用法，包括与过去、现在、将来事实相反的三种情况，并给出例句。' },
  { label: '数据结构：二叉树遍历', text: '请讲解二叉树的三种遍历方式（前序、中序、后序），包括递归和非递归实现思路。' },
  { label: '生成5道一元二次方程题', text: '请生成5道关于一元二次方程的选择题，难度为中等，带解析。' },
]

onMounted(fetchConversations)

const fetchConversations = async () => {
  try {
    const res = await getConversations()
    conversations.value = res.data || []
  } catch {}
}

// 选择/创建对话
const selectConversation = async (conv) => {
  currentConvId.value = conv.id
  try {
    const res = await getMessages(conv.id)
    messages.value = res.data || []
    await nextTick()
    scrollToBottom()
  } catch {}
}

const startNewChat = () => {
  currentConvId.value = null
  messages.value = []
  inputMsg.value = ''
}

const deleteConv = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该对话吗？', '确认', { type: 'warning' })
    await deleteConversation(id)
    conversations.value = conversations.value.filter(c => c.id !== id)
    if (currentConvId.value === id) startNewChat()
    ElMessage.success('已删除')
  } catch {}
}

// 发送消息
const sendMessage = async () => {
  const text = inputMsg.value.trim()
  if (!text || thinking.value) return

  // 在UI上立即显示用户消息
  const tempUserMsg = { id: Date.now(), role: 'USER', content: text, createdAt: new Date().toISOString() }
  messages.value.push(tempUserMsg)
  inputMsg.value = ''
  thinking.value = true
  await nextTick()
  scrollToBottom()

  try {
    const res = await sendMessageApi({
      conversationId: currentConvId.value,
      message: text,
    })

    // 移除临时消息，添加正式消息
    messages.value.pop()
    messages.value.push(res.data.userMessage)
    messages.value.push(res.data.aiMessage)
    currentConvId.value = res.data.conversationId

    // 刷新对话列表
    fetchConversations()
    await nextTick()
    scrollToBottom()
  } catch {
    messages.value.pop()
  } finally {
    thinking.value = false
  }
}

const sendQuickPrompt = (text) => {
  inputMsg.value = text
  sendMessage()
}

const scrollToBottom = () => {
  if (msgContainer.value) {
    msgContainer.value.scrollTop = msgContainer.value.scrollHeight
  }
}

// ==================== 题目解析 ====================

const analyzeDialogVisible = ref(false)
const analyzeQuestionId = ref(null)
const searchResults = ref([])
const searchLoading = ref(false)

const showAnalyzeDialog = () => { analyzeDialogVisible.value = true }

const searchQuestions = async (query) => {
  if (!query) { searchResults.value = []; return }
  searchLoading.value = true
  try {
    const res = await getQuestions({ keyword: query, page: 0, size: 10 })
    searchResults.value = res.data.records || []
  } finally {
    searchLoading.value = false
  }
}

const handleAnalyze = async () => {
  if (!analyzeQuestionId.value) return
  try {
    const res = await analyzeQuestion(analyzeQuestionId.value)
    currentConvId.value = res.data.conversationId
    const msgs = await getMessages(res.data.conversationId)
    messages.value = msgs.data || []
    analyzeDialogVisible.value = false
    analyzeQuestionId.value = null
    fetchConversations()
    await nextTick()
    scrollToBottom()
    ElMessage.success('解析完成')
  } catch {}
}

// ==================== 生成题目 ====================

const genDialogVisible = ref(false)
const genLoading = ref(false)
const genForm = reactive({ subject: '数学', type: 'SINGLE', count: 5, difficulty: 'MEDIUM' })

const showGenerateDialog = () => { genDialogVisible.value = true }

const handleGenerate = async () => {
  genLoading.value = true
  try {
    await generateQuestions(genForm)
    ElMessage.success('题目已生成并入库')
    genDialogVisible.value = false
  } catch {} finally {
    genLoading.value = false
  }
}

// ==================== 工具函数 ====================

const formatDate = (d) => {
  if (!d) return ''
  const date = new Date(d)
  const now = new Date()
  if (date.toDateString() === now.toDateString()) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return date.toLocaleDateString('zh-CN')
}

const formatTime = (d) => {
  if (!d) return ''
  return new Date(d).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const formatContent = (text) => {
  if (!text) return ''
  return text
    .replace(/\n/g, '<br>')
    .replace(/```(\w*)\n([\s\S]*?)```/g, '<pre><code>$2</code></pre>')
    .replace(/\*\*(.*?)\*\*/g, '<b>$1</b>')
}
</script>

<style scoped>
.ai-layout { display: flex; height: calc(100vh - 140px); gap: 0; }

/* 左侧对话列表 */
.ai-sidebar {
  width: 220px;
  min-width: 220px;
  background: var(--bg-sidebar);
  border-right: 1px solid var(--border-color);
  border-radius: 8px 0 0 8px;
  display: flex;
  flex-direction: column;
}
.ai-sidebar-header { padding: 12px; border-bottom: 1px solid var(--border-color); }
.conversation-list { flex: 1; overflow-y: auto; padding: 8px; }
.conv-item {
  padding: 10px 12px;
  border-radius: 6px;
  cursor: pointer;
  margin-bottom: 4px;
  position: relative;
  transition: all 0.2s;
}
.conv-item:hover { background: rgba(22,93,255,0.1); }
.conv-item.active { background: rgba(22,93,255,0.15); border-left: 3px solid var(--primary-color); }
.conv-title { font-size: 13px; color: var(--text-primary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; padding-right: 24px; }
.conv-time { font-size: 11px; color: var(--text-muted); margin-top: 4px; }
.conv-delete { position: absolute; right: 4px; top: 8px; opacity: 0; }
.conv-item:hover .conv-delete { opacity: 1; }

/* 右侧对话区 */
.ai-chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: var(--bg-card);
  border-radius: 0 8px 8px 0;
  border: 1px solid var(--border-color);
  border-left: none;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}
.chat-empty {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-muted);
}
.chat-empty h3 { margin: 16px 0 8px; color: var(--text-secondary); }
.quick-prompts { display: flex; flex-wrap: wrap; gap: 8px; justify-content: center; margin-top: 16px; }
.prompt-tag { cursor: pointer; transition: all 0.2s; }
.prompt-tag:hover { background: var(--primary-color); color: #fff; }

/* 消息气泡 */
.message-row { display: flex; gap: 12px; margin-bottom: 20px; }
.msg-user { flex-direction: row-reverse; }
.msg-avatar { flex-shrink: 0; }
.msg-bubble { max-width: 75%; padding: 12px 16px; border-radius: 12px; }
.bubble-user {
  background: var(--primary-color);
  color: #fff;
  border-bottom-right-radius: 4px;
}
.bubble-ai {
  background: var(--bg-input);
  color: var(--text-primary);
  border: 1px solid var(--border-color);
  border-bottom-left-radius: 4px;
}
.msg-content { font-size: 14px; line-height: 1.8; word-break: break-word; }
.msg-content pre { background: rgba(0,0,0,0.3); padding: 8px 12px; border-radius: 6px; overflow-x: auto; margin: 6px 0; font-size: 13px; }
.msg-time { font-size: 11px; color: var(--text-muted); margin-top: 6px; }
.bubble-user .msg-time { color: rgba(255,255,255,0.7); }

/* 思考动画 */
.thinking-dots { color: var(--text-muted); font-size: 14px; }
.dots::after { content: ''; animation: dots 1.5s infinite; }
@keyframes dots { 0% { content: ''; } 25% { content: '.'; } 50% { content: '..'; } 75% { content: '...'; } }

/* 输入区 */
.chat-input-area { padding: 16px; border-top: 1px solid var(--border-color); }
.input-tools { display: flex; gap: 8px; }
</style>
