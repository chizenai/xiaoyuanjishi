<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="user-card">
          <div class="avatar-section">
            <el-avatar :size="100" :src="userInfo?.avatar" class="main-avatar">
              {{ userInfo?.nickname?.charAt(0) || 'U' }}
            </el-avatar>
            <el-upload
              class="avatar-uploader"
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              accept="image/*"
            >
              <div class="avatar-overlay">
                <el-icon><Edit /></el-icon>
                <span>更换头像</span>
              </div>
            </el-upload>
          </div>
          <h2 class="username">{{ userInfo?.nickname }}</h2>
          <p class="user-role">
            <el-tag :type="userInfo?.role === 'ADMIN' ? 'danger' : 'primary'" size="small">
              {{ userInfo?.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </p>
          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-value">{{ userInfo?.points || 0 }}</span>
              <span class="stat-label">积分</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-value">{{ formatDate(userInfo?.createdAt) }}</span>
              <span class="stat-label">注册时间</span>
            </div>
          </div>
        </el-card>

        <el-card class="menu-card">
          <el-menu
            :default-active="activeTab"
            class="side-menu"
            background-color="transparent"
            text-color="#303133"
            active-text-color="#409EFF"
            @select="handleMenuSelect"
          >
            <el-menu-item index="profile">
              <el-icon><User /></el-icon>
              <span>个人资料</span>
            </el-menu-item>
            <el-menu-item index="security">
              <el-icon><Lock /></el-icon>
              <span>安全设置</span>
            </el-menu-item>
            <el-menu-item index="points">
              <el-icon><Coin /></el-icon>
              <span>积分明细</span>
            </el-menu-item>
            <el-menu-item index="orders">
              <el-icon><Document /></el-icon>
              <span>兑换订单</span>
            </el-menu-item>
            <el-menu-item index="notifications">
              <el-icon><Bell /></el-icon>
              <span>通知消息</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>{{ tabTitles[activeTab] }}</span>
            </div>
          </template>

          <div v-if="activeTab === 'profile'" class="profile-content">
            <el-form :model="profileForm" :rules="profileRules" ref="profileFormRef" label-width="100px">
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="profileLoading" @click="saveProfile">保存修改</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div v-else-if="activeTab === 'security'" class="security-content">
            <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="passwordLoading" @click="changePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div v-else-if="activeTab === 'points'" class="points-content">
            <div v-if="pointsLoading" class="loading-container">
              <el-icon class="is-loading" size="40"><Loading /></el-icon>
              <p>加载中...</p>
            </div>
            <el-empty v-else-if="pointsRecords.length === 0" description="暂无积分记录" />
            <el-table v-else :data="pointsRecords" style="width: 100%">
              <el-table-column prop="type" label="类型" width="120">
                <template #default="scope">
                  <el-tag :type="scope.row.points > 0 ? 'success' : 'danger'" size="small">
                    {{ getPointsTypeText(scope.row.type) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="描述" min-width="200" />
              <el-table-column prop="points" label="积分" width="100">
                <template #default="scope">
                  <span :class="scope.row.points > 0 ? 'positive' : 'negative'">
                    {{ scope.row.points > 0 ? '+' : '' }}{{ scope.row.points }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="时间" width="180">
                <template #default="scope">
                  {{ formatDateTime(scope.row.createdAt) }}
                </template>
              </el-table-column>
            </el-table>
            <div v-if="pointsTotal > 0" class="pagination-container">
              <el-pagination
                v-model:current-page="pointsPage"
                v-model:page-size="pointsPageSize"
                :page-sizes="[10, 20, 50]"
                :total="pointsTotal"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handlePointsSizeChange"
                @current-change="handlePointsPageChange"
              />
            </div>
          </div>

          <div v-else-if="activeTab === 'orders'" class="orders-content">
            <div v-if="ordersLoading" class="loading-container">
              <el-icon class="is-loading" size="40"><Loading /></el-icon>
              <p>加载中...</p>
            </div>
            <el-empty v-else-if="orders.length === 0" description="暂无兑换订单" />
            <el-table v-else :data="orders" style="width: 100%">
              <el-table-column prop="prize.name" label="奖品名称" min-width="150">
                <template #default="scope">
                  {{ scope.row.prize?.name }}
                </template>
              </el-table-column>
              <el-table-column prop="points" label="消耗积分" width="100">
                <template #default="scope">
                  <span class="negative">-{{ scope.row.points }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getOrderStatusType(scope.row.status)" size="small">
                    {{ getOrderStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="时间" width="180">
                <template #default="scope">
                  {{ formatDateTime(scope.row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="备注" min-width="150">
                <template #default="scope">
                  {{ scope.row.remark || '-' }}
                </template>
              </el-table-column>
            </el-table>
            <div v-if="ordersTotal > 0" class="pagination-container">
              <el-pagination
                v-model:current-page="ordersPage"
                v-model:page-size="ordersPageSize"
                :page-sizes="[10, 20, 50]"
                :total="ordersTotal"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleOrdersSizeChange"
                @current-change="handleOrdersPageChange"
              />
            </div>
          </div>

          <div v-else-if="activeTab === 'notifications'" class="notifications-content">
            <div v-if="notificationsLoading" class="loading-container">
              <el-icon class="is-loading" size="40"><Loading /></el-icon>
              <p>加载中...</p>
            </div>
            <el-empty v-else-if="notifications.length === 0" description="暂无通知消息" />
            <div v-else class="notification-list">
              <div
                v-for="notification in notifications"
                :key="notification.id"
                class="notification-item"
                :class="{ unread: !notification.isRead }"
                @click="handleNotificationClick(notification)"
              >
                <div class="notification-icon-wrapper">
                  <el-icon :size="24"><Bell /></el-icon>
                  <div v-if="!notification.isRead" class="unread-dot"></div>
                </div>
                <div class="notification-content">
                  <div class="notification-title">{{ notification.title }}</div>
                  <div class="notification-desc">{{ notification.content }}</div>
                  <div class="notification-time">{{ formatDateTime(notification.createdAt) }}</div>
                </div>
              </div>
            </div>
            <div v-if="notificationsTotal > 0" class="pagination-container">
              <el-pagination
                v-model:current-page="notificationsPage"
                v-model:page-size="notificationsPageSize"
                :page-sizes="[10, 20, 50]"
                :total="notificationsTotal"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleNotificationsSizeChange"
                @current-change="handleNotificationsPageChange"
              />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getCurrentUser,
  updateUserProfile,
  updatePassword,
  getPointsRecords,
  getMyOrders,
  getNotifications,
  markNotificationAsRead
} from '@/api'

const route = useRoute()

const activeTab = ref('profile')
const tabTitles = {
  profile: '个人资料',
  security: '安全设置',
  points: '积分明细',
  orders: '兑换订单',
  notifications: '通知消息'
}

const userInfo = ref(null)
const profileFormRef = ref(null)
const passwordFormRef = ref(null)
const profileLoading = ref(false)
const passwordLoading = ref(false)

const uploadUrl = computed(() => {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api'
  return `${baseUrl}/upload/avatar`
})

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return {
    'Authorization': token ? `Bearer ${token}` : ''
  }
})

const profileForm = reactive({
  nickname: '',
  email: '',
  avatar: ''
})

const profileRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ]
}

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const pointsLoading = ref(false)
const pointsRecords = ref([])
const pointsPage = ref(1)
const pointsPageSize = ref(10)
const pointsTotal = ref(0)

const ordersLoading = ref(false)
const orders = ref([])
const ordersPage = ref(1)
const ordersPageSize = ref(10)
const ordersTotal = ref(0)

const notificationsLoading = ref(false)
const notifications = ref([])
const notificationsPage = ref(1)
const notificationsPageSize = ref(10)
const notificationsTotal = ref(0)

const handleMenuSelect = (index) => {
  activeTab.value = index
  loadTabData()
}

const loadUserInfo = async () => {
  try {
    const res = await getCurrentUser()
    userInfo.value = res.data
    profileForm.nickname = res.data?.nickname || ''
    profileForm.email = res.data?.email || ''
    profileForm.avatar = res.data?.avatar || ''
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

const handleAvatarSuccess = async (response, file) => {
  if (response && response.success) {
    const newAvatar = response.data
    profileForm.avatar = newAvatar
    try {
      await updateUserProfile({ avatar: newAvatar })
      userInfo.value.avatar = newAvatar
      const stored = localStorage.getItem('userInfo')
      if (stored) {
        const user = JSON.parse(stored)
        user.avatar = newAvatar
        localStorage.setItem('userInfo', JSON.stringify(user))
      }
      ElMessage.success('头像更新成功')
    } catch (error) {
      console.error('更新头像失败:', error)
      ElMessage.error('头像更新失败')
    }
  } else {
    ElMessage.error(response?.message || '上传失败')
  }
}

const saveProfile = async () => {
  const valid = await profileFormRef.value.validate().catch(() => false)
  if (!valid) return

  profileLoading.value = true
  try {
    const data = {
      nickname: profileForm.nickname,
      email: profileForm.email || null
    }
    await updateUserProfile(data)
    userInfo.value.nickname = profileForm.nickname
    userInfo.value.email = profileForm.email
    
    const stored = localStorage.getItem('userInfo')
    if (stored) {
      const user = JSON.parse(stored)
      user.nickname = profileForm.nickname
      user.email = profileForm.email
      localStorage.setItem('userInfo', JSON.stringify(user))
    }
    
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    profileLoading.value = false
  }
}

const changePassword = async () => {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return

  passwordLoading.value = true
  try {
    await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordFormRef.value.resetFields()
  } catch (error) {
    console.error('密码修改失败:', error)
    ElMessage.error(error.response?.data?.message || '密码修改失败')
  } finally {
    passwordLoading.value = false
  }
}

const loadPointsRecords = async () => {
  pointsLoading.value = true
  try {
    const params = {
      page: pointsPage.value - 1,
      size: pointsPageSize.value
    }
    const res = await getPointsRecords(params)
    if (res.data) {
      pointsRecords.value = res.data.content || []
      pointsTotal.value = res.data.totalElements || 0
    }
  } catch (error) {
    console.error('加载积分记录失败:', error)
  } finally {
    pointsLoading.value = false
  }
}

const handlePointsSizeChange = () => {
  pointsPage.value = 1
  loadPointsRecords()
}

const handlePointsPageChange = () => {
  loadPointsRecords()
}

const getPointsTypeText = (type) => {
  const typeMap = {
    'CHECK_IN': '签到',
    'CREATE_POST': '发布帖子',
    'CREATE_COMMENT': '回复帖子',
    'LOST_FOUND_APPROVED': '失物招领',
    'EXCHANGE': '兑换',
    'REFUND': '返还'
  }
  return typeMap[type] || type
}

const loadOrders = async () => {
  ordersLoading.value = true
  try {
    const params = {
      page: ordersPage.value - 1,
      size: ordersPageSize.value
    }
    const res = await getMyOrders(params)
    if (res.data) {
      orders.value = res.data.content || []
      ordersTotal.value = res.data.totalElements || 0
    }
  } catch (error) {
    console.error('加载订单失败:', error)
  } finally {
    ordersLoading.value = false
  }
}

const handleOrdersSizeChange = () => {
  ordersPage.value = 1
  loadOrders()
}

const handleOrdersPageChange = () => {
  loadOrders()
}

const getOrderStatusText = (status) => {
  const statusMap = {
    'PENDING': '待处理',
    'COMPLETED': '已完成',
    'REJECTED': '已拒绝'
  }
  return statusMap[status] || status
}

const getOrderStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'COMPLETED': 'success',
    'REJECTED': 'danger'
  }
  return typeMap[status] || 'info'
}

const loadNotifications = async () => {
  notificationsLoading.value = true
  try {
    const params = {
      page: notificationsPage.value - 1,
      size: notificationsPageSize.value
    }
    const res = await getNotifications(params)
    if (res.data) {
      notifications.value = res.data.content || []
      notificationsTotal.value = res.data.totalElements || 0
    }
  } catch (error) {
    console.error('加载通知失败:', error)
  } finally {
    notificationsLoading.value = false
  }
}

const handleNotificationsSizeChange = () => {
  notificationsPage.value = 1
  loadNotifications()
}

const handleNotificationsPageChange = () => {
  loadNotifications()
}

const handleNotificationClick = async (notification) => {
  if (!notification.isRead) {
    try {
      await markNotificationAsRead(notification.id)
      notification.isRead = true
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }
}

const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleDateString('zh-CN')
}

const formatDateTime = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleString('zh-CN')
}

const loadTabData = () => {
  switch (activeTab.value) {
    case 'points':
      loadPointsRecords()
      break
    case 'orders':
      loadOrders()
      break
    case 'notifications':
      loadNotifications()
      break
  }
}

const initFromRoute = () => {
  const tabParam = route.query.tab
  if (tabParam && ['profile', 'security', 'points', 'orders', 'notifications'].includes(tabParam)) {
    activeTab.value = tabParam
    loadTabData()
  }
}

watch(
  () => route.query.tab,
  () => {
    initFromRoute()
  }
)

onMounted(() => {
  loadUserInfo()
  initFromRoute()
})
</script>

<style scoped>
.profile-container {
  max-width: 1200px;
  margin: 0 auto;
}

.user-card {
  text-align: center;
  margin-bottom: 20px;
}

.avatar-section {
  position: relative;
  display: inline-block;
  margin-bottom: 16px;
}

.main-avatar {
  border: 4px solid #f0f2f5;
}

.avatar-uploader {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  cursor: pointer;
}

.avatar-uploader:hover .avatar-overlay {
  opacity: 1;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
  font-size: 12px;
}

.avatar-overlay .el-icon {
  font-size: 20px;
  margin-bottom: 4px;
}

.username {
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #303133;
}

.user-role {
  margin-bottom: 16px;
}

.user-stats {
  display: flex;
  align-items: center;
  justify-content: center;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 20px;
  font-weight: 600;
  color: #409EFF;
}

.stat-label {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: #ebeef5;
  margin: 0 32px;
}

.menu-card {
  padding: 0;
}

.side-menu {
  border-right: none;
}

.side-menu .el-menu-item {
  border-bottom: 1px solid #f5f7fa;
}

.card-header {
  font-size: 18px;
  font-weight: 600;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #909399;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.positive {
  color: #67c23a;
  font-weight: 600;
}

.negative {
  color: #f56c6c;
  font-weight: 600;
}

.notification-list {
  max-height: 500px;
  overflow-y: auto;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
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

.notification-icon-wrapper {
  position: relative;
  color: #909399;
}

.unread-dot {
  position: absolute;
  top: 0;
  right: 0;
  width: 8px;
  height: 8px;
  background-color: #f56c6c;
  border-radius: 50%;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.notification-desc {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
  line-height: 1.5;
}

.notification-time {
  font-size: 12px;
  color: #909399;
}
</style>
