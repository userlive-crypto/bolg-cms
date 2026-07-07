import request from './request'

export function getUserList(params) {
  return request({ url: '/users', method: 'get', params })
}

export function updateUserStatus(id, status) {
  return request({ url: `/users/${id}/status`, method: 'put', params: { status } })
}
