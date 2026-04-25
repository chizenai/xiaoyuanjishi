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
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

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
const userInfo = computed(() => {
  const user = localStorage.getItem('userInfo')
  return user ? JSON.parse(user) : null
})

const isAdmin = computed(() => {
  return userInfo.value?.role === 'ADMIN'
})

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
        ElMessage.success('已退出登录')
        window.location.href = '/'
      }).catch(() => {})
      break
  }
}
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
