import request from '@/utils/request'

export function getSubjects() {
  return request({ url: '/subjects', method: 'get' })
}

export function getKnowledgePoints(subjectId) {
  return request({ url: '/knowledge-points', method: 'get', params: { subjectId } })
}

export function getKnowledgePointTree(subjectId) {
  return request({ url: '/knowledge-points/tree', method: 'get', params: { subjectId } })
}

export function getNotices() {
  return request({ url: '/notices', method: 'get' })
}
