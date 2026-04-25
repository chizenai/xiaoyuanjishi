<template>
  <div class="post-detail-container">
    <div v-if="loading" class="loading-container">
      <el-icon class="is-loading" size="40"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <div v-else-if="!post" class="error-container">
      <el-empty description="帖子不存在或已被删除" />
    </div>

    <div v-else class="content-container">
      <el-card class="post-card">
        <div class="post-header">
          <div class="author-info">
            <el-avatar :size="48">
              {{ post.user?.nickname?.charAt(0) || 'U' }}
            </el-avatar>
            <div class="author-detail">
              <span class="author-name">{{ post.user?.nickname }}</span>
              <span class="post-time">{{ formatTime(post.createdAt) }}</span>
            </div>
          </div>
          <div class="post-meta">
            <el-tag v-if="post.category" effect="plain" size="large">
              {{ post.category }}
            </el-tag>
            <span v-if="post.price" class="price">¥{{ post.price }}</span>
          </div>
        </div>

        <el-divider />

        <div class="post-body">
          <h1 class="post-title">{{ post.title }}</h1>
          
          <div v-if="post.images" class="post-images">
            <el-image
              v-for="(img, index) in imageList"
              :key="index"
              :src="img"
              :preview-src-list="imageList"
              fit="cover"
              class="post-image"
            />
          </div>

          <div class="post-content">
            {{ post.content }}
          </div>
        </div>
      </el-card>

      <el-card class="comments-card">
        <template #header>
          <div class="comments-header">
            <span>评论 ({{ comments.length }})</span>
          </div>
        </template>

        <div v-if="isLoggedIn" class="comment-input-area">
          <el-input
            v-model="commentContent"
            type="textarea"
            :rows="3"
            placeholder="发表你的评论..."
            maxlength="500"
            show-word-limit
          />
          <div class="comment-actions">
            <el-button type="primary" :loading="submitting" @click="submitComment">
              发表评论
            </el-button>
          </div>
        </div>

        <div v-else class="login-tip">
          <el-link type="primary" @click="goLogin">登录</el-link>
          <span>后才能发表评论</span>
        </div>

        <el-divider v-if="comments.length > 0" />

        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-header">
            <el-avatar :size="32">
              {{ comment.user?.nickname?.charAt(0) || 'U' }}
            </el-avatar>
            <div class="comment-info">
              <span class="comment-author">{{ comment.user?.nickname }}</span>
              <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
            </div>
          </div>
          <div class="comment-content">{{ comment.content }}</div>
        </div>

        <el-empty v-if="comments.length === 0" description="暂无评论，快来抢沙发吧！" />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPostById, getCommentsByPostId, createComment } from '@/api'

const route = useRoute()
const router = useRouter()
const postId = computed(() => route.params.id)

const loading = ref(false)
const post = ref(null)
const comments = ref([])
const commentContent = ref('')
const submitting = ref(false)

const isLoggedIn = computed(() => !!localStorage.getItem('token'))

const imageList = computed(() => {
  if (!post.value?.images) return []
  return post.value.images.split(',').filter(img => img.trim())
})

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const loadPost = async () => {
  loading.value = true
  try {
    const res = await getPostById(postId.value)
    post.value = res.data
    comments.value = res.data?.comments || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  submitting.value = true
  try {
    await createComment({
      content: commentContent.value.trim(),
      postId: postId.value
    })
    ElMessage.success('评论发表成功')
    commentContent.value = ''
    loadPost()
  } catch (error) {
    console.error(error)
  } finally {
    submitting.value = false
  }
}

const goLogin = () => {
  router.push({
    path: '/login',
    query: { redirect: route.fullPath }
  })
}

onMounted(() => {
  loadPost()
})
</script>

<style scoped>
.post-detail-container {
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

.post-card {
  padding: 24px;
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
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

.post-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.price {
  color: #f56c6c;
  font-weight: 700;
  font-size: 20px;
}

.post-body {
  padding: 8px 0;
}

.post-title {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 20px 0;
  color: #303133;
}

.post-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
  margin-bottom: 20px;
}

.post-image {
  height: 200px;
  cursor: pointer;
}

.post-content {
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
  white-space: pre-wrap;
}

.comments-card {
  padding: 24px;
}

.comments-header {
  font-size: 16px;
  font-weight: 600;
}

.comment-input-area {
  margin-bottom: 16px;
}

.comment-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}

.login-tip {
  text-align: center;
  padding: 20px;
  color: #909399;
}

.comment-item {
  padding: 16px 0;
  border-bottom: 1px solid #ebeef5;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.comment-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.comment-author {
  font-weight: 500;
  color: #303133;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  padding-left: 42px;
}
</style>
