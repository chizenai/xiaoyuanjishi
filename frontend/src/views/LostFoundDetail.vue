<template>
  <div class="lostfound-detail-container">
    <div v-if="loading" class="loading-container">
      <el-icon class="is-loading" size="40"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <div v-else-if="!item" class="error-container">
      <el-empty description="记录不存在或已被删除" />
    </div>

    <div v-else class="content-container">
      <el-card class="item-card">
        <div class="item-header">
          <div class="item-type-badge" :class="item.type">
            {{ item.type === 'lost' ? '寻物启事' : '招领启事' }}
          </div>
          <el-tag v-if="item.status === 'found'" type="success" size="large">
            已找到
          </el-tag>
        </div>

        <div class="author-info">
          <el-avatar :size="48">
            {{ item.user?.nickname?.charAt(0) || 'U' }}
          </el-avatar>
          <div class="author-detail">
            <span class="author-name">{{ item.user?.nickname }}</span>
            <span class="post-time">{{ formatTime(item.createdAt) }}</span>
          </div>
        </div>

        <el-divider />

        <div class="item-body">
          <h1 class="item-title">{{ item.title }}</h1>

          <div class="item-info-grid">
            <div class="info-item" v-if="item.location">
              <el-icon><Location /></el-icon>
              <span class="label">地点：</span>
              <span>{{ item.location }}</span>
            </div>
            <div class="info-item" v-if="item.contact">
              <el-icon><Phone /></el-icon>
              <span class="label">联系方式：</span>
              <span>{{ item.contact }}</span>
            </div>
          </div>

          <div v-if="item.images" class="item-images">
            <el-image
              v-for="(img, index) in imageList"
              :key="index"
              :src="img"
              :preview-src-list="imageList"
              fit="cover"
              class="item-image"
            />
          </div>

          <div class="item-description">
            <h4>详细描述</h4>
            <p>{{ item.description }}</p>
          </div>
        </div>

        <el-divider v-if="isOwner" />

        <div v-if="isOwner" class="actions">
          <el-button
            v-if="item.status === 'active'"
            type="success"
            @click="handleMarkFound"
          >
            标记为已找到
          </el-button>
          <el-button type="danger" @click="handleDelete">
            删除
          </el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getLostFoundById, markAsFound, deleteLostFound } from '@/api'

const route = useRoute()
const router = useRouter()
const itemId = computed(() => route.params.id)

const loading = ref(false)
const item = ref(null)

const userInfo = computed(() => {
  const user = localStorage.getItem('userInfo')
  return user ? JSON.parse(user) : null
})

const isOwner = computed(() => {
  return userInfo.value?.id === item.value?.user?.id
})

const imageList = computed(() => {
  if (!item.value?.images) return []
  return item.value.images.split(',').filter(img => img.trim())
})

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const loadItem = async () => {
  loading.value = true
  try {
    const res = await getLostFoundById(itemId.value)
    item.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleMarkFound = () => {
  ElMessageBox.confirm('确定要标记为已找到吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await markAsFound(itemId.value)
      ElMessage.success('标记成功')
      loadItem()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleDelete = () => {
  ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteLostFound(itemId.value)
      ElMessage.success('删除成功')
      router.push('/lostfound')
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadItem()
})
</script>

<style scoped>
.lostfound-detail-container {
  max-width: 900px;
  margin: 0 auto;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: #909399;
}

.error-container {
  padding: 80px;
}

.content-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.item-card {
  padding: 24px;
}

.item-header {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.item-type-badge {
  padding: 6px 16px;
  font-size: 14px;
  font-weight: 600;
  border-radius: 4px;
}

.item-type-badge.lost {
  background: #fef0f0;
  color: #f56c6c;
}

.item-type-badge.found {
  background: #f0f9eb;
  color: #67c23a;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.author-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.author-name {
  font-weight: 600;
  color: #303133;
}

.post-time {
  font-size: 13px;
  color: #909399;
}

.item-body {
  padding: 8px 0;
}

.item-title {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 20px 0;
  color: #303133;
}

.item-info-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #606266;
}

.info-item .label {
  color: #909399;
}

.item-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
  margin-bottom: 20px;
}

.item-image {
  height: 200px;
  cursor: pointer;
}

.item-description h4 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #303133;
}

.item-description p {
  font-size: 15px;
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
  margin: 0;
}

.actions {
  display: flex;
  gap: 12px;
}
</style>
