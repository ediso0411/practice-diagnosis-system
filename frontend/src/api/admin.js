import request from '@/utils/request'
import { cleanParams } from '@/utils/format'

/* ---------------- 用户管理 ---------------- */
export function getAdminUsers(params) {
  return request({ url: '/admin/users', method: 'get', params: cleanParams(params) })
}

export function createAdminUser(data) {
  return request({ url: '/admin/users', method: 'post', data })
}

export function updateAdminUser(data) {
  return request({ url: '/admin/users', method: 'put', data })
}

export function updateAdminUserStatus(id, status) {
  return request({ url: `/admin/users/${id}/status`, method: 'put', params: { status } })
}

export function resetAdminUserPassword(id, password) {
  return request({ url: `/admin/users/${id}/reset-password`, method: 'put', data: { password } })
}

export function deleteAdminUser(id) {
  return request({ url: `/admin/users/${id}`, method: 'delete' })
}

/* ---------------- 学科管理 ---------------- */
export function getAdminSubjects() {
  return request({ url: '/admin/subjects', method: 'get' })
}

export function createAdminSubject(data) {
  return request({ url: '/admin/subjects', method: 'post', data })
}

export function updateAdminSubject(data) {
  return request({ url: '/admin/subjects', method: 'put', data })
}

export function deleteAdminSubject(id) {
  return request({ url: `/admin/subjects/${id}`, method: 'delete' })
}

/* ---------------- 知识点管理 ---------------- */
export function getAdminKpTree(subjectId) {
  return request({ url: '/admin/knowledge-points/tree', method: 'get', params: { subjectId } })
}

export function getAdminKps(subjectId) {
  return request({ url: '/admin/knowledge-points', method: 'get', params: { subjectId } })
}

export function createAdminKp(data) {
  return request({ url: '/admin/knowledge-points', method: 'post', data })
}

export function updateAdminKp(data) {
  return request({ url: '/admin/knowledge-points', method: 'put', data })
}

export function deleteAdminKp(id) {
  return request({ url: `/admin/knowledge-points/${id}`, method: 'delete' })
}

/* ---------------- 题库管理 ---------------- */
export function getAdminQuestions(params) {
  return request({ url: '/admin/questions', method: 'get', params: cleanParams(params) })
}

export function getAdminQuestion(id) {
  return request({ url: `/admin/questions/${id}`, method: 'get' })
}

export function createAdminQuestion(data) {
  return request({ url: '/admin/questions', method: 'post', data })
}

export function updateAdminQuestion(data) {
  return request({ url: '/admin/questions', method: 'put', data })
}

export function deleteAdminQuestion(id) {
  return request({ url: `/admin/questions/${id}`, method: 'delete' })
}

/* ---------------- 公告管理 ---------------- */
export function getAdminNotices(params) {
  return request({ url: '/admin/notices', method: 'get', params: cleanParams(params) })
}

export function createAdminNotice(data) {
  return request({ url: '/admin/notices', method: 'post', data })
}

export function updateAdminNotice(data) {
  return request({ url: '/admin/notices', method: 'put', data })
}

export function deleteAdminNotice(id) {
  return request({ url: `/admin/notices/${id}`, method: 'delete' })
}

/* ---------------- 统计 ---------------- */
export function getAdminStatsOverview() {
  return request({ url: '/admin/stats/overview', method: 'get' })
}

export function getAdminStatsSubjects() {
  return request({ url: '/admin/stats/subjects', method: 'get' })
}

export function getAdminStatsQuestions(params) {
  return request({ url: '/admin/stats/questions', method: 'get', params: cleanParams(params) })
}

/* ---------------- 操作日志 ---------------- */
export function getAdminLogs(params) {
  return request({ url: '/admin/logs', method: 'get', params: cleanParams(params) })
}
