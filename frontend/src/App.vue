<template>
  <div id="app">
    <el-container>
      <el-header class="header">
        <div class="logo" @click="goHome">
          <el-icon size="24"><School /></el-icon>
          <span>校园集市</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="nav-menu"
          mode="horizontal"
          background-color="transparent"
          text-color="#303133"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/" @click="goHome">
            <el-icon><Goods /></el-icon>
            <span>集市首页</span>
          </el-menu-item>
          <el-menu-item index="/lostfound" @click="goLostFound">
            <el-icon><Search /></el-icon>
            <span>失物招领</span>
          </el-menu-item>
          <el-menu-item index="/points-shop" @click="goPointsShop">
            <el-icon><Coin /></el-icon>
            <span>积分商城</span>
          </el-menu-item>
          <el-menu-item index="/check-in" @click="goCheckIn">
            <el-icon><Calendar /></el-icon>
            <span>每日签到</span>
          </el-menu-item>
          <el-menu-item v-if="isAdmin" index="/admin" @click="goAdmin">
            <el-icon><Setting /></el-icon>
            <span>管理后台</span>
          </el-menu-item>
        </el-menu>
        <div class="user-area">
          <template v-if="isLoggedIn">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
              <el-dropdown @visible-change="onNotificationDropdownChange" trigger="click">
                <el-icon class="notification-icon" size="20"><Bell /></el-icon>
                <template #dropdown>
                  <el-dropdown-menu class="notification-dropdown">
                    <div class="notification-header">
                      <span>通知</span>
                      <el-link type="primary" v-if="unreadCount > 0" @click="handleMarkAllRead">全部已读</el-link>
                    </div>
                    <el-dropdown-item divided v-if="notifications.length === 0" disabled>
                      <el-empty description="暂无通知" :image-size="60" />
                    </el-dropdown-item>
                    <div v-else class="notification-list">
                      <div
                        v-for="notification in notifications"
                        :key="notification.id"
                        class="notification-item"
                        :class="{ unread: !notification.isRead }"
                        @click="handleNotificationClick(notification)"
                      >
                        <div class="notification-content">
                          <div class="notification-title">{{ notification.title }}</div>
                          <div class="notification-desc">{{ notification.content }}</div>
                          <div class="notification-time">{{ formatTime(notification.createdAt) }}</div>
                        </div>
                        <div v-if="!notification.isRead" class="unread-dot"></div>
                      </div>
                    </div>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </el-badge>
            <el-button type="primary" @click="goPublishPost">
              <el-icon><Edit /></el-icon>
              发布帖子
            </el-button>
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" :src="userInfo?.avatar">
                  {{ userInfo?.nickname?.charAt(0) || 'U' }}
                </el-avatar>
                <span class="username">{{ userInfo?.nickname }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="changePassword">修改密码</el-dropdown-item>
                  <el-dropdown-item command="myPosts">我的帖子</el-dropdown-item>
                  <el-dropdown-item command="myLostFound">我的失物招领</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button @click="goLogin">登录</el-button>
            <el-button type="primary" @click="goRegister">注册</el-button>
          </template>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
      <el-footer class="footer">
        <p>© 2024 校园集市 - 为学生服务的交易平台</p>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCurrentUser, getUnreadCount, getUnreadNotifications, markNotificationAsRead, markAllNotificationsAsRead } from '@/api'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => {
  if (route.path === '/' || route.path.startsWith('/post')) return '/'
  if (route.path.startsWith('/lostfound')) return '/lostfound'
  if (route.path === '/points-shop') return '/points-shop'
  if (route.path === '/check-in') return '/check-in'
  if (route.path === '/admin') return '/admin'
  return route.path
})

const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const userInfo = ref(null)
const notifications = ref([])
const unreadCount = ref(0)
let notificationInterval = null

const isAdmin = computed(() => {
  return userInfo.value?.role === 'ADMIN'
})

const loadUserInfo = async () => {
  if (!isLoggedIn.value) {
    userInfo.value = null
    return
  }
  
  try {
    const res = await getCurrentUser()
    if (res.data) {
      userInfo.value = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
    }
  } catch (error) {
    const stored = localStorage.getItem('userInfo')
    if (stored) {
      userInfo.value = JSON.parse(stored)
    }
  }
}

const loadUnreadCount = async () => {
  if (!isLoggedIn.value) {
    unreadCount.value = 0
    return
  }
  
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data?.count || 0
  } catch (error) {
    console.error('加载未读通知数量失败:', error)
  }
}

const loadNotifications = async () => {
  if (!isLoggedIn.value) {
    notifications.value = []
    return
  }
  
  try {
    const res = await getUnreadNotifications()
    notifications.value = res.data || []
  } catch (error) {
    console.error('加载通知失败:', error)
  }
}

const onNotificationDropdownChange = async (visible) => {
  if (visible) {
    await loadNotifications()
  }
}

const handleNotificationClick = async (notification) => {
  if (!notification.isRead) {
    try {
      await markNotificationAsRead(notification.id)
      notification.isRead = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }
  
  if (notification.relatedId) {
    if (notification.type === 'LOSTFOUND_NEW' || notification.type === 'LOSTFOUND_FOUND') {
      router.push('/admin')
    }
  }
}

const handleMarkAllRead = async () => {
  try {
    await markAllNotificationsAsRead()
    unreadCount.value = 0
    notifications.value.forEach(n => n.isRead = true)
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    console.error('全部标记已读失败:', error)
  }
}

const formatTime = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const now = new Date()
  const diff = now - d
  
  if (diff < 60000) {
    return '刚刚'
  } else if (diff < 3600000) {
    return Math.floor(diff / 60000) + '分钟前'
  } else if (diff < 86400000) {
    return Math.floor(diff / 3600000) + '小时前'
  } else {
    return d.toLocaleDateString('zh-CN')
  }
}

const goHome = () => router.push('/')
const goLostFound = () => router.push('/lostfound')
const goPointsShop = () => router.push('/points-shop')
const goCheckIn = () => router.push('/check-in')
const goAdmin = () => router.push('/admin')
const goLogin = () => router.push('/login')
const goRegister = () => router.push('/register')
const goPublishPost = () => router.push('/publish')

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'changePassword':
      router.push('/profile?tab=security')
      break
    case 'myPosts':
      router.push('/my-posts')
      break
    case 'myLostFound':
      router.push('/my-lostfound')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        userInfo.value = null
        unreadCount.value = 0
        notifications.value = []
        ElMessage.success('已退出登录')
        window.location.href = '/'
      }).catch(() => {})
      break
  }
}

onMounted(() => {
  const stored = localStorage.getItem('userInfo')
  if (stored) {
    userInfo.value = JSON.parse(stored)
  }
  
  loadUserInfo()
  
  if (isLoggedIn.value) {
    loadUnreadCount()
    notificationInterval = setInterval(() => {
      loadUnreadCount()
    }, 30000)
  }
})

onUnmounted(() => {
  if (notificationInterval) {
    clearInterval(notificationInterval)
  }
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
}

.el-container {
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: bold;
  color: #409EFF;
  cursor: pointer;
}

.nav-menu {
  border-bottom: none;
}

.nav-menu .el-menu-item {
  border-bottom: none !important;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 16px;
}

.notification-badge {
  cursor: pointer;
}

.notification-icon {
  color: #606266;
  transition: color 0.2s;
}

.notification-icon:hover {
  color: #409EFF;
}

.notification-dropdown {
  width: 360px;
  padding: 0;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  font-weight: 600;
  border-bottom: 1px solid #ebeef5;
}

.notification-list {
  max-height: 400px;
  overflow-y: auto;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px 16px;
  border-bottom: 1px solid #f5f7fa;
  cursor: pointer;
  transition: background-color 0.2s;
}

.notification-item:hover {
  background-color: #f5f7fa;
}

.notification-item.unread {
  background-color: #ecf5ff;
}

.notification-item.unread:hover {
  background-color: #d9ecff;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-desc {
  font-size: 13px;
  color: #606266;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-time {
  font-size: 12px;
  color: #909399;
}

.unread-dot {
  width: 8px;
  height: 8px;
  background-color: #f56c6c;
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 6px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.username {
  font-size: 14px;
  color: #303133;
}

.main-content {
  flex: 1;
  background-color: #f5f7fa;
  padding: 20px;
}

.footer {
  background-color: #303133;
  color: #909399;
  text-align: center;
  padding: 20px;
  font-size: 14px;
}
</style>
