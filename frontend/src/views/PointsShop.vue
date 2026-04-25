<template>
  <div class="points-shop-container">
    <div class="shop-header">
      <div class="user-points">
        <el-icon size="24"><Coin /></el-icon>
        <span>我的积分: <strong>{{ userPoints }}</strong></span>
      </div>
      <el-button type="primary" @click="goCheckIn">
        <el-icon><Calendar /></el-icon>
        每日签到
      </el-button>
    </div>

    <div class="tabs-container">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="积分商城" name="shop">
          <div class="prizes-grid">
            <div v-if="loading" class="loading-container">
              <el-icon class="is-loading" size="40"><Loading /></el-icon>
              <p>加载中...</p>
            </div>

            <el-empty v-else-if="prizes.length === 0" description="暂无奖品" />

            <el-card
              v-for="prize in prizes"
              :key="prize.id"
              class="prize-card"
              shadow="hover"
            >
              <div class="prize-image">
                <img :src="prize.image || defaultImage" alt="奖品图片" />
              </div>
              <div class="prize-info">
                <h3 class="prize-name">{{ prize.name }}</h3>
                <p class="prize-desc">{{ prize.description || '暂无描述' }}</p>
                <div class="prize-footer">
                  <span class="points-cost">
                    <el-icon><Coin /></el-icon>
                    {{ prize.points }} 积分
                  </span>
                  <span class="stock" v-if="prize.stock !== null">
                    库存: {{ prize.stock }}
                  </span>
                </div>
                <el-button
                  type="primary"
                  size="small"
                  class="exchange-btn"
                  :disabled="prize.stock === 0 || userPoints < prize.points"
                  @click="handleExchange(prize)"
                >
                  立即兑换
                </el-button>
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <el-tab-pane label="我的订单" name="orders">
          <div class="orders-container">
            <div v-if="ordersLoading" class="loading-container">
              <el-icon class="is-loading" size="40"><Loading /></el-icon>
              <p>加载中...</p>
            </div>

            <el-empty v-else-if="orders.length === 0" description="暂无兑换订单" />

            <el-table v-else :data="orders" stripe style="width: 100%">
              <el-table-column prop="id" label="订单号" width="100" />
              <el-table-column prop="prizeName" label="奖品名称">
                <template #default="{ row }">
                  {{ row.prize?.name || '-' }}
                </template>
              </el-table-column>
              <el-table-column prop="pointsCost" label="消耗积分" width="120">
                <template #default="{ row }">
                  {{ row.prize?.points || '-' }} 积分
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)">
                    {{ getStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="兑换时间" width="180">
                <template #default="{ row }">
                  {{ formatDate(row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="PIN码" v-if="hasPinCode">
                <template #default="{ row }">
                  <span v-if="row.pinCode" class="pin-code">{{ row.pinCode }}</span>
                  <span v-else>-</span>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="exchangeDialogVisible" title="确认兑换" width="400px">
      <div v-if="currentPrize" class="exchange-confirm">
        <div class="prize-preview">
          <img :src="currentPrize.image || defaultImage" alt="奖品图片" />
        </div>
        <div class="prize-details">
          <h3>{{ currentPrize.name }}</h3>
          <p>{{ currentPrize.description }}</p>
          <p class="cost">
            消耗积分: <strong>{{ currentPrize.points }}</strong>
          </p>
          <p class="current-points">
            当前积分: <strong>{{ userPoints }}</strong>
          </p>
        </div>
      </div>
      <template #footer>
        <el-button @click="exchangeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="exchanging" @click="confirmExchange">
          确认兑换
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPrizes, getMyOrders, exchangePrize, getPointsStatus } from '@/api'

const router = useRouter()
const activeTab = ref('shop')
const loading = ref(false)
const ordersLoading = ref(false)
const prizes = ref([])
const orders = ref([])
const userPoints = ref(0)
const exchangeDialogVisible = ref(false)
const currentPrize = ref(null)
const exchanging = ref(false)

const defaultImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=gift%20box%20reward%20prize%20icon%20simple%20flat%20design&image_size=square'

const hasPinCode = computed(() => {
  return orders.value.some(order => order.pinCode)
})

const loadPrizes = async () => {
  loading.value = true
  try {
    const res = await getPrizes({})
    prizes.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadOrders = async () => {
  ordersLoading.value = true
  try {
    const res = await getMyOrders()
    orders.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    ordersLoading.value = false
  }
}

const loadUserPoints = async () => {
  try {
    const res = await getPointsStatus()
    userPoints.value = res.data?.points || 0
  } catch (error) {
    console.error(error)
  }
}

const handleExchange = (prize) => {
  if (userPoints.value < prize.points) {
    ElMessage.warning('积分不足，无法兑换')
    return
  }
  if (prize.stock === 0) {
    ElMessage.warning('库存不足')
    return
  }
  currentPrize.value = prize
  exchangeDialogVisible.value = true
}

const confirmExchange = async () => {
  if (!currentPrize.value) return
  exchanging.value = true
  try {
    await exchangePrize({ prizeId: currentPrize.value.id })
    ElMessage.success('兑换成功！')
    exchangeDialogVisible.value = false
    loadPrizes()
    loadUserPoints()
    loadOrders()
  } catch (error) {
    console.error(error)
  } finally {
    exchanging.value = false
  }
}

const goCheckIn = () => {
  router.push('/check-in')
}

const getStatusType = (status) => {
  switch (status) {
    case 'PENDING':
      return 'warning'
    case 'COMPLETED':
      return 'success'
    case 'CANCELLED':
      return 'info'
    default:
      return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'PENDING':
      return '待处理'
    case 'COMPLETED':
      return '已完成'
    case 'CANCELLED':
      return '已取消'
    default:
      return status
  }
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

onMounted(() => {
  loadPrizes()
  loadUserPoints()
})
</script>

<style scoped>
.points-shop-container {
  max-width: 1200px;
  margin: 0 auto;
}

.shop-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
}

.user-points {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  color: #303133;
}

.user-points strong {
  color: #409EFF;
  font-size: 20px;
}

.tabs-container {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
}

.prizes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  min-height: 400px;
}

.loading-container {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: #909399;
}

.prize-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.prize-card:hover {
  transform: translateY(-4px);
}

.prize-image {
  height: 160px;
  overflow: hidden;
  margin: -20px -20px 16px -20px;
  border-radius: 4px 4px 0 0;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.prize-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.prize-info {
  display: flex;
  flex-direction: column;
}

.prize-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #303133;
}

.prize-desc {
  font-size: 14px;
  color: #606266;
  margin: 0 0 12px 0;
  flex: 1;
}

.prize-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.points-cost {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #f56c6c;
  font-weight: 600;
  font-size: 16px;
}

.stock {
  color: #909399;
  font-size: 13px;
}

.exchange-btn {
  width: 100%;
}

.orders-container {
  min-height: 400px;
}

.pin-code {
  font-family: monospace;
  background: #f5f7fa;
  padding: 4px 8px;
  border-radius: 4px;
  color: #409EFF;
  font-weight: 600;
}

.exchange-confirm {
  display: flex;
  gap: 20px;
}

.prize-preview {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f7fa;
  flex-shrink: 0;
}

.prize-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.prize-details h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
}

.prize-details p {
  margin: 0 0 8px 0;
  color: #606266;
}

.prize-details .cost,
.prize-details .current-points {
  font-size: 16px;
}

.prize-details strong {
  color: #409EFF;
}
</style>
