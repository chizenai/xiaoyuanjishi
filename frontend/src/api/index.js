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
    params,
    silentError: true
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
    params,
    silentError: true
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

export function getPointsStatus() {
  return request({
    url: '/points/status',
    method: 'get'
  })
}

export function checkIn() {
  return request({
    url: '/points/check-in',
    method: 'post'
  })
}

export function getPointsRecords(params) {
  return request({
    url: '/points/records',
    method: 'get',
    params
  })
}

export function getPrizes(params) {
  return request({
    url: '/prizes',
    method: 'get',
    params
  })
}

export function getPrizeById(id) {
  return request({
    url: `/prizes/${id}`,
    method: 'get'
  })
}

export function getMyOrders(params) {
  return request({
    url: '/exchange-orders',
    method: 'get',
    params
  })
}

export function exchangePrize(data) {
  return request({
    url: '/exchange-orders/exchange',
    method: 'post',
    data
  })
}

export function getAdminUsers(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

export function updateUserRole(id, role) {
  return request({
    url: `/admin/users/${id}/role`,
    method: 'put',
    data: { role }
  })
}

export function updateUserPoints(id, points) {
  return request({
    url: `/admin/users/${id}/points`,
    method: 'put',
    data: { points }
  })
}

export function deleteUser(id) {
  return request({
    url: `/admin/users/${id}`,
    method: 'delete'
  })
}

export function getAdminPrizes() {
  return request({
    url: '/admin/prizes',
    method: 'get'
  })
}

export function createPrize(data) {
  return request({
    url: '/admin/prizes',
    method: 'post',
    data
  })
}

export function updatePrize(id, data) {
  return request({
    url: `/admin/prizes/${id}`,
    method: 'put',
    data
  })
}

export function deletePrize(id) {
  return request({
    url: `/admin/prizes/${id}`,
    method: 'delete'
  })
}

export function getAdminAnnouncements() {
  return request({
    url: '/admin/announcements',
    method: 'get'
  })
}

export function createAnnouncement(data) {
  return request({
    url: '/admin/announcements',
    method: 'post',
    data
  })
}

export function updateAnnouncement(id, data) {
  return request({
    url: `/admin/announcements/${id}`,
    method: 'put',
    data
  })
}

export function deleteAnnouncement(id) {
  return request({
    url: `/admin/announcements/${id}`,
    method: 'delete'
  })
}

export function getAdminLostFound() {
  return request({
    url: '/admin/lostfound',
    method: 'get'
  })
}

export function getAdminExchangeOrders() {
  return request({
    url: '/admin/exchange-orders',
    method: 'get'
  })
}

export function getNotifications(params) {
  return request({
    url: '/notifications',
    method: 'get',
    params
  })
}

export function getUnreadNotifications() {
  return request({
    url: '/notifications/unread',
    method: 'get',
    silentError: true
  })
}

export function getUnreadCount() {
  return request({
    url: '/notifications/count',
    method: 'get',
    silentError: true
  })
}

export function markNotificationAsRead(id) {
  return request({
    url: `/notifications/${id}/read`,
    method: 'put'
  })
}

export function markAllNotificationsAsRead() {
  return request({
    url: '/notifications/read-all',
    method: 'put'
  })
}

export function uploadAvatar(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/upload/avatar',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function uploadPostImages(files) {
  const formData = new FormData()
  for (let i = 0; i < files.length; i++) {
    formData.append('files', files[i])
  }
  return request({
    url: '/upload/post-images',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function uploadLostFoundImages(files) {
  const formData = new FormData()
  for (let i = 0; i < files.length; i++) {
    formData.append('files', files[i])
  }
  return request({
    url: '/upload/lostfound-images',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function updateUserProfile(data) {
  return request({
    url: '/users/profile',
    method: 'put',
    data
  })
}

export function updatePassword(data) {
  return request({
    url: '/users/password',
    method: 'put',
    data
  })
}

export function getUserById(id) {
  return request({
    url: `/users/${id}`,
    method: 'get'
  })
}
