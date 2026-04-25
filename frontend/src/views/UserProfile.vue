<template>
  <div class="user-profile-container">
    <el-card class="user-header-card">
      <div class="user-info-section">
        <el-avatar :size="80" :src="userInfo?.avatar" class="user-avatar">
          {{ userInfo?.nickname?.charAt(0) || 'U' }}
        </el-avatar>
        <div class="user-info">
          <h2 class="user-nickname">{{ userInfo?.nickname }}</h2>
          <p class="user-meta">
            <el-tag :type="userInfo?.role === 'ADMIN' ? 'danger' : 'primary'" size="small">
              {{ userInfo?.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
            <span class="join-date">注册于 {{ formatDate(userInfo?.createdAt) }}</span>
          </p>
          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-value">{{ userInfo?.points || 0 }}</span>
              <span class="stat-label">积分</span>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <el-tabs v-model="activeTab" class="content-tabs">
      <el-tab-pane label="发布的帖子" name="posts">
        <div v-if="postsLoading" class="loading-container">
          <el-icon class="is-loading" size="40"><Loading /></el-icon>
          <p>加载中...</p>
        </div>
        <el-empty v-else-if="posts.length === 0" description="暂无帖子" />
        <div v-else class="posts-grid">
          <el-card
            v-for="post in posts"
            :key="post.id"
            class="post-card"
            shadow="hover"
            @click="goPostDetail(post.id)"
          >
            <div class="post-image" v-if="post.images">
              <img :src="getFirstImage(post.images)" alt="帖子图片" />
            </div>
            <div class="post-image-placeholder" v-else>
              <el-icon size="36" color="#909399"><Picture /></el-icon>
            </div>
            <div class="post-content">
              <h3 class="post-title">{{ post.title }}</h3>
              <p class="post-desc">{{ truncateContent(post.content) }}</p>
              <div class="post-footer">
                <div class="post-meta">
                  <el-tag v-if="post.category" size="small" effect="plain">
                    {{ post.category }}
                  </el-tag>
                  <span class="price" v-if="post.price">
                    ¥{{ post.price }}
                  </span>
                </div>
                <span class="post-time">{{ formatDateTime(post.createdAt) }}</span>
              </div>
            </div>
          </el-card>
        </div>
        <div v-if="postsTotal > 0" class="pagination-container">
          <el-pagination
            v-model:current-page="postsPage"
            v-model:page-size="postsPageSize"
            :page-sizes="[10, 20, 50]"
            :total="postsTotal"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handlePostsSizeChange"
            @current-change="handlePostsPageChange"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="失物招领" name="lostfound">
        <div v-if="lostFoundLoading" class="loading-container">
          <el-icon class="is-loading" size="40"><Loading /></el-icon>
          <p>加载中...</p>
        </div>
        <el-empty v-else-if="lostFoundItems.length === 0" description="暂无失物招领信息" />
        <div v-else class="items-grid">
          <el-card
            v-for="item in lostFoundItems"
            :key="item.id"
            class="item-card"
            shadow="hover"
            @click="goLostFoundDetail(item.id)"
          >
            <div class="item-type-badge" :class="item.type">
              {{ item.type === 'lost' ? '寻物启事' : '招领启事' }}
            </div>
            <div class="item-image" v-if="item.images">
              <img :src="getFirstImage(item.images)" alt="图片" />
            </div>
            <div class="item-image-placeholder" v-else>
              <el-icon size="36" color="#909399"><Picture /></el-icon>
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
                <span class="item-time">{{ formatDateTime(item.createdAt) }}</span>
              </div>
            </div>
          </el-card>
        </div>
        <div v-if="lostFoundTotal > 0" class="pagination-container">
          <el-pagination
            v-model:current-page="lostFoundPage"
            v-model:page-size="lostFoundPageSize"
            :page-sizes="[10, 20, 50]"
            :total="lostFoundTotal"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleLostFoundSizeChange"
            @current-change="handleLostFoundPageChange"
          />
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getUserById, getPosts, getLostFound } from '@/api'

const route = useRoute()
const router = useRouter()

const activeTab = ref('posts')
const userInfo = ref(null)

const postsLoading = ref(false)
const posts = ref([])
const postsPage = ref(1)
const postsPageSize = ref(10)
const postsTotal = ref(0)

const lostFoundLoading = ref(false)
const lostFoundItems = ref([])
const lostFoundPage = ref(1)
const lostFoundPageSize = ref(10)
const lostFoundTotal = ref(0)

const loadUserInfo = async () => {
  const userId = route.params.id
  if (!userId) return

  try {
    const res = await getUserById(userId)
    userInfo.value = res.data
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

const loadPosts = async () => {
  const userId = route.params.id
  if (!userId) return

  postsLoading.value = true
  try {
    const params = {
      page: postsPage.value - 1,
      size: postsPageSize.value
    }
    const res = await getPosts({
      ...params,
      userId: userId
    })
    
    if (res.data) {
      const allPosts = res.data.content || []
      posts.value = allPosts.filter(p => p.user?.id === parseInt(userId))
      postsTotal.value = posts.value.length
    }
  } catch (error) {
    console.error('加载帖子失败:', error)
  } finally {
    postsLoading.value = false
  }
}

const handlePostsSizeChange = () => {
  postsPage.value = 1
  loadPosts()
}

const handlePostsPageChange = () => {
  loadPosts()
}

const loadLostFound = async () => {
  const userId = route.params.id
  if (!userId) return

  lostFoundLoading.value = true
  try {
    const params = {
      page: lostFoundPage.value - 1,
      size: lostFoundPageSize.value
    }
    const res = await getLostFound({
      ...params,
      userId: userId
    })
    
    if (res.data) {
      const allItems = res.data.content || []
      lostFoundItems.value = allItems.filter(p => p.user?.id === parseInt(userId))
      lostFoundTotal.value = lostFoundItems.value.length
    }
  } catch (error) {
    console.error('加载失物招领失败:', error)
  } finally {
    lostFoundLoading.value = false
  }
}

const handleLostFoundSizeChange = () => {
  lostFoundPage.value = 1
  loadLostFound()
}

const handleLostFoundPageChange = () => {
  loadLostFound()
}

const goPostDetail = (id) => {
  router.push(`/post/${id}`)
}

const goLostFoundDetail = (id) => {
  router.push(`/lostfound/${id}`)
}

const getFirstImage = (images) => {
  if (!images) return ''
  const list = images.split(',')
  return list[0] || ''
}

const truncateContent = (content) => {
  if (!content) return ''
  return content.length > 60 ? content.substring(0, 60) + '...' : content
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
  if (activeTab.value === 'posts') {
    loadPosts()
  } else if (activeTab.value === 'lostfound') {
    loadLostFound()
  }
}

watch(
  () => route.params.id,
  () => {
    loadUserInfo()
    loadTabData()
  },
  { immediate: true }
)

watch(activeTab, () => {
  loadTabData()
})

onMounted(() => {
  loadUserInfo()
  loadTabData()
})
</script>

<style scoped>
.user-profile-container {
  max-width: 1200px;
  margin: 0 auto;
}

.user-header-card {
  margin-bottom: 20px;
}

.user-info-section {
  display: flex;
  align-items: center;
  gap: 24px;
}

.user-avatar {
  border: 3px solid #f0f2f5;
}

.user-info {
  flex: 1;
}

.user-nickname {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #303133;
}

.user-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.join-date {
  font-size: 13px;
  color: #909399;
}

.user-stats {
  display: flex;
  align-items: center;
}

.stat-item {
  text-align: center;
  padding: 0 24px;
  border-right: 1px solid #ebeef5;
}

.stat-item:first-child {
  padding-left: 0;
}

.stat-item:last-child {
  border-right: none;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: 600;
  color: #409EFF;
}

.stat-label {
  display: block;
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.content-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 0 20px;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: #909399;
}

.posts-grid,
.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  padding: 20px 0;
}

.post-card,
.item-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.post-card:hover,
.item-card:hover {
  transform: translateY(-4px);
}

.post-image,
.item-image {
  height: 160px;
  overflow: hidden;
  margin: -20px -20px 12px -20px;
  border-radius: 4px 4px 0 0;
}

.post-image img,
.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.post-image-placeholder,
.item-image-placeholder {
  height: 160px;
  margin: -20px -20px 12px -20px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px 4px 0 0;
}

.post-content,
.item-content {
  padding-top: 8px;
}

.post-title,
.item-title {
  font-size: 15px;
  font-weight: 600;
  margin: 0 0 6px 0;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.post-desc,
.item-desc {
  font-size: 13px;
  color: #606266;
  margin: 0 0 10px 0;
  height: 36px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.post-footer,
.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.post-meta,
.item-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price {
  color: #f56c6c;
  font-weight: 600;
  font-size: 14px;
}

.post-time,
.item-time {
  font-size: 12px;
  color: #c0c4cc;
}

.item-card {
  position: relative;
}

.item-type-badge {
  position: absolute;
  top: 0;
  left: 0;
  padding: 4px 10px;
  font-size: 11px;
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

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
