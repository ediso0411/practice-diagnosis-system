import request from '@/utils/request'
import { cleanParams } from '@/utils/format'

export function startPractice(data) {
  return request({ url: '/practice/start', method: 'post', data })
}

export function getPracticeRecords(params) {
  return request({ url: '/practice/records', method: 'get', params: cleanParams(params) })
}

export function getPractice(recordId) {
  return request({ url: `/practice/${recordId}`, method: 'get' })
}

export function savePracticeAnswer(recordId, data) {
  return request({ url: `/practice/${recordId}/answer`, method: 'put', data })
}

export function submitPractice(recordId) {
  return request({ url: `/practice/${recordId}/submit`, method: 'post' })
}

export function getPracticeResult(recordId) {
  return request({ url: `/practice/${recordId}/result`, method: 'get' })
}
