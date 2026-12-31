import request from '@/utils/request'
import { cleanParams } from '@/utils/format'

export function getDiagnosisOverview(subjectId) {
  return request({ url: '/diagnosis/overview', method: 'get', params: { subjectId } })
}

export function generateDiagnosis(subjectId) {
  return request({ url: '/diagnosis/generate', method: 'post', params: { subjectId } })
}

export function getDiagnosisTrend(params) {
  return request({ url: '/diagnosis/trend', method: 'get', params: cleanParams(params) })
}

export function getDiagnosisReports(subjectId) {
  return request({ url: '/diagnosis/reports', method: 'get', params: cleanParams({ subjectId }) })
}

export function recommendPractice(data) {
  return request({ url: '/diagnosis/recommend-practice', method: 'post', data })
}
