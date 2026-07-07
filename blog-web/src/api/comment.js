import request from './request'

export function getComments(articleId) {
  return request({ url: '/comments', method: 'get', params: { articleId } })
}

export function createComment(data) {
  return request({ url: '/comments', method: 'post', data })
}

export function deleteComment(id) {
  return request({ url: `/comments/${id}`, method: 'delete' })
}
