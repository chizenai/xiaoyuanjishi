<template>
  <div class="home-container">
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索帖子..."
        prefix-icon="Search"
        style="width: 400px"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
      <el-radio-group v-model="category" @change="handleCategoryChange">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="二手交易">二手交易</el-radio-button>
        <el-radio-button label="求购">求购</el-radio-button>
        <el-radio-button label="互助">互助</el-radio-button>
        <el-radio-button label="其他">其他</el-radio-button>
      </el-radio-group>
    </div>

    <div class="posts-container">
      <div v-if="loading" class="loading-container">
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
            <el-icon size="48" color="#909399"><Picture /></el-icon>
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
              <div class="post-author" @click.stop="goUserProfile(post.user?.id)">
                <el-avatar :size="24">
                  <img v-if="post.user?.avatar" :src="post.user.avatar" />
                  <span v-else>{{ post.user?.nickname?.charAt(0) || 'U' }}</span>
                </el-avatar>
                <span>{{ post.user?.nickname }}</span>
              </div>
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
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getPosts } from '@/api'

const router = useRouter()
const loading = ref(false)
const posts = ref([])
const searchKeyword = ref('')
const category = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadPosts = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (category.value) params.category = category.value
    if (searchKeyword.value) params.keyword = searchKeyword.value
    
    const res = await getPosts(params)
    if (res.data) {
      posts.value = res.data.content || []
      total.value = res.data.totalElements || 0
    } else {
      posts.value = []
      total.value = 0
    }
  } catch (error) {
    console.error(error)
    posts.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadPosts()
}

const handleCategoryChange = () => {
  currentPage.value = 1
  loadPosts()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadPosts()
}

const handleCurrentChange = () => {
  loadPosts()
}

const getFirstImage = (images) => {
  if (!images) return ''
  const list = images.split(',')
  return list[0] || ''
}

const truncateContent = (content) => {
  if (!content) return ''
  return content.length > 100 ? content.substring(0, 100) + '...' : content
}

const goPostDetail = (id) => {
  router.push(`/post/${id}`)
}

const goUserProfile = (userId) => {
  if (userId) {
    router.push(`/user/${userId}`)
  }
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.home-container {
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

.posts-container {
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

.posts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.post-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.post-card:hover {
  transform: translateY(-4px);
}

.post-image {
  height: 180px;
  overflow: hidden;
  margin: -20px -20px 16px -20px;
  border-radius: 4px 4px 0 0;
}

.post-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.post-image-placeholder {
  height: 180px;
  margin: -20px -20px 16px -20px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px 4px 0 0;
}

.post-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.post-desc {
  font-size: 14px;
  color: #606266;
  margin: 0 0 12px 0;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price {
  color: #f56c6c;
  font-weight: 600;
  font-size: 16px;
}

.post-author {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
  cursor: pointer;
}

.post-author:hover {
  color: #409eff;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding: 16px 0;
}
</style>
