<template>
  <div class="lostfound-container">
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索失物招领..."
        prefix-icon="Search"
        style="width: 400px"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
      <el-radio-group v-model="type" @change="handleTypeChange">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="lost">寻物启事</el-radio-button>
        <el-radio-button label="found">招领启事</el-radio-button>
      </el-radio-group>
      <el-button type="primary" @click="goPublish">
        <el-icon><Plus /></el-icon>
        发布信息
      </el-button>
    </div>

    <div class="items-container">
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" size="40"><Loading /></el-icon>
        <p>加载中...</p>
      </div>

      <el-empty v-else-if="items.length === 0" description="暂无失物招领信息" />

      <div v-else class="items-grid">
        <el-card
          v-for="item in items"
          :key="item.id"
          class="item-card"
          shadow="hover"
          @click="goDetail(item.id)"
        >
          <div class="item-type-badge" :class="item.type">
            {{ item.type === 'lost' ? '寻物启事' : '招领启事' }}
          </div>
          <div class="item-image" v-if="item.images">
            <img :src="getFirstImage(item.images)" alt="图片" />
          </div>
          <div class="item-image-placeholder" v-else>
            <el-icon size="48" color="#909399"><Picture /></el-icon>
          </div>
          <div class="item-content">
            <h3 class="item-title">{{ item.title }}</h3>
            <p class="item-desc">{{ truncateContent(item.description) }}</p>
            <div class="item-meta">
              <el-tag v-if="item.status === 'found'" type="success" size="small">
                已找到
              </el-tag>
              <span v-if="item.location">
                <el-icon><Location /></el-icon>
                {{ item.location }}
              </span>
            </div>
            <div class="item-footer">
              <div class="author" @click.stop="goUserProfile(item.user?.id)">
                <el-avatar :size="20">
                  <img v-if="item.user?.avatar" :src="item.user.avatar" />
                  <span v-else>{{ item.user?.nickname?.charAt(0) || 'U' }}</span>
                </el-avatar>
                <span>{{ item.user?.nickname }}</span>
              </div>
              <span class="time">{{ formatTime(item.createdAt) }}</span>
            </div>
          </div>
        </el-card>
      </div>

      <div v-if="total > 0" class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getLostFound } from '@/api'

const router = useRouter()
const loading = ref(false)
const items = ref([])
const searchKeyword = ref('')
const type = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadItems = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (type.value) params.type = type.value
    if (searchKeyword.value) params.keyword = searchKeyword.value
    
    const res = await getLostFound(params)
    if (res.data) {
      items.value = res.data.content || []
      total.value = res.data.totalElements || 0
    } else {
      items.value = []
      total.value = 0
    }
  } catch (error) {
    console.error(error)
    items.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadItems()
}

const handleTypeChange = () => {
  currentPage.value = 1
  loadItems()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadItems()
}

const handleCurrentChange = () => {
  loadItems()
}

const getFirstImage = (images) => {
  if (!images) return ''
  const list = images.split(',')
  return list[0] || ''
}

const truncateContent = (content) => {
  if (!content) return ''
  return content.length > 80 ? content.substring(0, 80) + '...' : content
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN')
}

const goDetail = (id) => {
  router.push(`/lostfound/${id}`)
}

const goUserProfile = (userId) => {
  if (userId) {
    router.push(`/user/${userId}`)
  }
}

const goPublish = () => {
  if (!localStorage.getItem('token')) {
    router.push({
      path: '/login',
      query: { redirect: '/publish-lostfound' }
    })
    return
  }
  router.push('/publish-lostfound')
}

onMounted(() => {
  loadItems()
})
</script>

<style scoped>
.lostfound-container {
  max-width: 1200px;
  margin: 0 auto;
}

.search-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
}

.items-container {
  min-height: 400px;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: #909399;
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.item-card {
  cursor: pointer;
  transition: transform 0.2s;
  position: relative;
}

.item-card:hover {
  transform: translateY(-4px);
}

.item-type-badge {
  position: absolute;
  top: 0;
  left: 0;
  padding: 4px 12px;
  font-size: 12px;
  font-weight: 600;
  border-radius: 4px 0 4px 0;
  z-index: 1;
}

.item-type-badge.lost {
  background: #f56c6c;
  color: #fff;
}

.item-type-badge.found {
  background: #67c23a;
  color: #fff;
}

.item-image {
  height: 160px;
  overflow: hidden;
  margin: -20px -20px 16px -20px;
  border-radius: 4px 4px 0 0;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-image-placeholder {
  height: 160px;
  margin: -20px -20px 16px -20px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px 4px 0 0;
}

.item-content {
  padding-top: 8px;
}

.item-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-desc {
  font-size: 14px;
  color: #606266;
  margin: 0 0 12px 0;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  font-size: 13px;
  color: #909399;
}

.item-meta .el-icon {
  margin-right: 4px;
}

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.author {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
}

.author:hover {
  color: #409eff;
}

.time {
  font-size: 12px;
  color: #c0c4cc;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding: 16px 0;
}
</style>
