import request from './request'

export function getTagList() {
  return request({ url: '/tags', method: 'get' })
}

export function createTag(data) {
  return request({ url: '/tags', method: 'post', data })
}

export function deleteTag(id) {
  return request({ url: `/tags/${id}`, method: 'delete' })
}
