import api from './index'

/** 获取对话列表 */
export function getConversations() {
  return api.get('/ai/conversations')
}

/** 获取对话消息 */
export function getMessages(conversationId) {
  return api.get(`/ai/conversations/${conversationId}/messages`)
}

/** 创建新对话 */
export function createConversation(title) {
  return api.post('/ai/conversations', null, { params: { title } })
}

/** 删除对话 */
export function deleteConversation(id) {
  return api.delete(`/ai/conversations/${id}`)
}

/** 发送消息 */
export function sendMessage(data) {
  return api.post('/ai/chat', data)
}

/** 题目AI解析 */
export function analyzeQuestion(questionId) {
  return api.post(`/ai/analyze/${questionId}`)
}

/** AI生成题目 */
export function generateQuestions(data) {
  return api.post('/ai/generate-questions', data)
}
