import request from './index'

export const getRandomQuestions = (count = 10) => {
  return request.get('/practice/random', { params: { count } })
}

export const gradeSubjective = (data) => {
  return request.post('/practice/grade', data)
}

export const submitPractice = (data) => {
  return request.post('/practice/submit', data)
}

export const getWrongQuestions = () => {
  return request.get('/practice/wrong')
}

export const getStats = () => {
  return request.get('/practice/stats')
}

export const startSession = () => {
  return request.post('/practice/session/start')
}

export const finishSession = (sessionId) => {
  return request.post(`/practice/session/finish/${sessionId}`)
}

// ===== 新增统计API =====

export const getDailyStats = (days = 7) => {
  return request.get('/practice/daily-stats', { params: { days } })
}

export const getKnowledgeStats = () => {
  return request.get('/practice/knowledge-stats')
}

export const getSessions = (page = 1, size = 10) => {
  return request.get('/practice/sessions', { params: { page, size } })
}

/**
 * 按科目随机抽题
 */
export const getRandomQuestionsBySubject = (count, subject) => {
  return request.get('/practice/random/by-subject', { params: { count, subject } })
}