import request from '@/utils/request'
import { cleanParams } from '@/utils/format'

export function getWrongQuestions(params) {
  return request({ url: '/wrong-questions', method: 'get', params: cleanParams(params) })
}

export function setWrongMastered(id, mastered) {
  return request({ url: `/wrong-questions/${id}/master`, method: 'put', params: { mastered } })
}

export function deleteWrongQuestion(id) {
  return request({ url: `/wrong-questions/${id}`, method: 'delete' })
}

export function practiceWrongQuestions(data) {
  return request({ url: '/wrong-questions/practice', method: 'post', data })
}
