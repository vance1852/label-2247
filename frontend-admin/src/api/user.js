import request from './request'

export function getUserList(params) {
  return request.get('/admin/user/list', { params })
}

export function toggleUserStatus(id) {
  return request.post(`/admin/user/${id}/toggle-status`)
}
