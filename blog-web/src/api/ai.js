import request from './request'

export function generateSummary(data) {
  return request({ url: '/ai/summary', method: 'post', data })
}

export function recommendTags(data) {
  return request({ url: '/ai/tags', method: 'post', data })
}
