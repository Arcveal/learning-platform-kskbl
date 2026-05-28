import api from './index'

/** 分页查询题目 */
export function getQuestions(params) {
  return api.get('/questions', { params })
}

/** 获取题目详情 */
export function getQuestion(id) {
  return api.get(`/questions/${id}`)
}

/** 新增题目 */
export function addQuestion(data) {
  return api.post('/questions', data)
}

/** 批量新增题目 */
export function batchAddQuestions(data) {
  return api.post('/questions/batch', data)
}

/** 修改题目 */
export function updateQuestion(id, data) {
  return api.put(`/questions/${id}`, data)
}

/** 删除题目 */
export function deleteQuestion(id) {
  return api.delete(`/questions/${id}`)
}
