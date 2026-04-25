import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

export function getCurrentUser() {
  return request({
    url: '/auth/me',
    method: 'get'
  })
}

export function getPosts(params) {
  return request({
    url: '/posts',
    method: 'get',
    params
  })
}

export function getPostById(id) {
  return request({
    url: `/posts/${id}`,
    method: 'get'
  })
}

export function createPost(data) {
  return request({
    url: '/posts',
    method: 'post',
    data
  })
}

export function updatePost(id, data) {
  return request({
    url: `/posts/${id}`,
    method: 'put',
    data
  })
}

export function deletePost(id) {
  return request({
    url: `/posts/${id}`,
    method: 'delete'
  })
}

export function getCommentsByPostId(postId) {
  return request({
    url: `/comments/post/${postId}`,
    method: 'get'
  })
}

export function createComment(data) {
  return request({
    url: '/comments',
    method: 'post',
    data
  })
}

export function deleteComment(id) {
  return request({
    url: `/comments/${id}`,
    method: 'delete'
  })
}

export function getLostFound(params) {
  return request({
    url: '/lostfound',
    method: 'get',
    params
  })
}

export function getLostFoundById(id) {
  return request({
    url: `/lostfound/${id}`,
    method: 'get'
  })
}

export function createLostFound(data) {
  return request({
    url: '/lostfound',
    method: 'post',
    data
  })
}

export function updateLostFound(id, data) {
  return request({
    url: `/lostfound/${id}`,
    method: 'put',
    data
  })
}

export function deleteLostFound(id) {
  return request({
    url: `/lostfound/${id}`,
    method: 'delete'
  })
}

export function markAsFound(id) {
  return request({
    url: `/lostfound/${id}/found`,
    method: 'put'
  })
}
