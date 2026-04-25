<template>
  <div class="checkin-container">
    <div class="checkin-card">
      <div class="card-header">
        <el-icon size="48" color="#409EFF"><Calendar /></el-icon>
        <h2>每日签到</h2>
      </div>

      <div class="user-info" v-if="userInfo">
        <el-avatar :size="64" :src="userInfo.avatar">
          {{ userInfo.nickname?.charAt(0) || 'U' }}
        </el-avatar>
        <div class="info-text">
          <h3>{{ userInfo.nickname }}</h3>
          <p>当前积分: <span class="points">{{ userPoints }}</span></p>
        </div>
      </div>

      <div class="checkin-status" v-if="!loading">
        <div class="status-icon" :class="{ checked: hasCheckedInToday }">
          <el-icon v-if="hasCheckedInToday" size="48"><CircleCheck /></el-icon>
          <el-icon v-else size="48"><Clock /></el-icon>
        </div>
        <div class="status-text">
          <h3 v-if="hasCheckedInToday">今日已签到</h3>
          <h3 v-else>今日未签到</h3>
          <p v-if="lastCheckIn">上次签到: {{ formatDate(lastCheckIn) }}</p>
          <p v-else>还没有签到记录</p>
        </div>
      </div>

      <div class="loading-container" v-else>
        <el-icon class="is-loading" size="40"><Loading /></el-icon>
        <p>加载中...</p>
      </div>

      <el-button
        type="primary"
        size="large"
        class="checkin-btn"
        :loading="checkingIn"
        :disabled="hasCheckedInToday || loading"
        @click="handleCheckIn"
      >
        <el-icon><Present /></el-icon>
        立即签到
      </el-button>

      <div class="reward-info">
        <div class="reward-item">
          <el-icon size="24" color="#409EFF"><Coin /></el-icon>
          <span>每次签到 +10 积分</span>
        </div>
        <div class="reward-item">
          <el-icon size="24" color="#67c23a"><Coin /></el-icon>
          <span>发布帖子 +5 积分</span>
        </div>
        <div class="reward-item">
          <el-icon size="24" color="#e6a23c"><Coin /></el-icon>
          <span>评论帖子 +2 积分</span>
        </div>
      </div>
    </div>

    <div class="records-card">
      <h3>签到记录</h3>
      <div class="loading-container" v-if="recordsLoading">
        <el-icon class="is-loading" size="40"><Loading /></el-icon>
        <p>加载中...</p>
      </div>
      <el-empty v-else-if="pointsRecords.length === 0" description="暂无签到记录" />
      <el-table v-else :data="pointsRecords" stripe style="width: 100%">
        <el-table-column prop="id" label="序号" width="80">
          <template #default="{ $index }">
            {{ $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getRecordTypeTag(row.type)">
              {{ getRecordTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分变动" width="120">
          <template #default="{ row }">
            <span :class="{ positive: row.points > 0, negative: row.points < 0 }">
              {{ row.points > 0 ? '+' : '' }}{{ row.points }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="createdAt" label="时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPointsStatus, checkIn, getPointsRecords } from '@/api'

const router = useRouter()
const loading = ref(false)
const recordsLoading = ref(false)
const checkingIn = ref(false)
const userPoints = ref(0)
const lastCheckIn = ref(null)
const userInfo = ref(null)
const pointsRecords = ref([])

const hasCheckedInToday = computed(() => {
  if (!lastCheckIn.value) return false
  const today = new Date().toDateString()
  const checkInDate = new Date(lastCheckIn.value).toDateString()
  return today === checkInDate
})

const loadStatus = async () => {
  loading.value = true
  try {
    const res = await getPointsStatus()
    if (res.data) {
      userPoints.value = res.data.points || 0
      lastCheckIn.value = res.data.lastCheckIn
    }
    
    const userStr = localStorage.getItem('userInfo')
    if (userStr) {
      userInfo.value = JSON.parse(userStr)
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadRecords = async () => {
  recordsLoading.value = true
  try {
    const res = await getPointsRecords()
    pointsRecords.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    recordsLoading.value = false
  }
}

const handleCheckIn = async () => {
  if (hasCheckedInToday.value) {
    ElMessage.warning('今日已签到')
    return
  }
  
  checkingIn.value = true
  try {
    const res = await checkIn()
    if (res.data) {
      ElMessage.success(res.data.message || '签到成功')
      userPoints.value = res.data.totalPoints
      lastCheckIn.value = new Date().toISOString().split('T')[0]
      loadRecords()
      
      const userStr = localStorage.getItem('userInfo')
      if (userStr) {
        const user = JSON.parse(userStr)
        user.points = res.data.totalPoints
        localStorage.setItem('userInfo', JSON.stringify(user))
      }
    }
  } catch (error) {
    console.error(error)
  } finally {
    checkingIn.value = false
  }
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

const formatDateTime = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const getRecordTypeTag = (type) => {
  switch (type) {
    case 'CHECK_IN':
      return 'success'
    case 'CREATE_POST':
      return 'primary'
    case 'CREATE_COMMENT':
      return 'warning'
    case 'EXCHANGE':
      return 'danger'
    case 'LOST_FOUND_APPROVED':
      return 'success'
    case 'ADMIN_GRANT':
      return 'info'
    default:
      return 'info'
  }
}

const getRecordTypeText = (type) => {
  switch (type) {
    case 'CHECK_IN':
      return '每日签到'
    case 'CREATE_POST':
      return '发布帖子'
    case 'CREATE_COMMENT':
      return '发布评论'
    case 'EXCHANGE':
      return '积分兑换'
    case 'LOST_FOUND_APPROVED':
      return '失物招领'
    case 'ADMIN_GRANT':
      return '管理员发放'
    default:
      return type
  }
}

onMounted(() => {
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  loadStatus()
  loadRecords()
})
</script>

<style scoped>
.checkin-container {
  max-width: 800px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.checkin-card {
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  margin-bottom: 24px;
}

.card-header h2 {
  margin: 12px 0 0 0;
  font-size: 24px;
  color: #303133;
}

.user-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-bottom: 24px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.info-text h3 {
  margin: 0 0 4px 0;
  font-size: 18px;
  color: #303133;
}

.info-text p {
  margin: 0;
  color: #606266;
}

.info-text .points {
  color: #409EFF;
  font-weight: 600;
  font-size: 18px;
}

.checkin-status {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  margin-bottom: 24px;
}

.status-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.status-icon.checked {
  background: #ecf5ff;
  color: #409EFF;
}

.status-text h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #303133;
}

.status-text p {
  margin: 0;
  color: #909399;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #909399;
}

.checkin-btn {
  width: 200px;
  height: 50px;
  font-size: 18px;
  border-radius: 25px;
  margin-bottom: 24px;
}

.reward-info {
  display: flex;
  justify-content: space-around;
  padding-top: 24px;
  border-top: 1px solid #ebeef5;
}

.reward-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
}

.records-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.records-card h3 {
  margin: 0 0 16px 0;
  font-size: 18px;
  color: #303133;
}

.positive {
  color: #67c23a;
  font-weight: 600;
}

.negative {
  color: #f56c6c;
  font-weight: 600;
}
</style>
