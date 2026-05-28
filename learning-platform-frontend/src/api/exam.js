import api from './index'

/** 手动组卷 */
export function createManualExam(params) {
  return api.post('/exam/manual', null, { params })
}

/** 自动组卷 */
export function createAutoExam(data) {
  return api.post('/exam/auto', data)
}

/** 获取试卷列表 */
export function getExamPapers(params) {
  return api.get('/exam/papers', { params })
}

/** 获取试卷详情 */
export function getExamPaper(id) {
  return api.get(`/exam/paper/${id}`)
}

/** 提交答案 */
export function submitAnswers(data) {
  return api.post('/exam/submit', data)
}

/** 获取错题本 */
export function getWrongQuestions(params) {
  return api.get('/exam/wrong-questions', { params })
}

/** 移除错题 */
export function removeWrongQuestion(questionId) {
  return api.delete(`/exam/wrong-questions/${questionId}`)
}

/** 获取答题记录 */
export function getAnswerRecords() {
  return api.get('/exam/records')
}
