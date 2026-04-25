<template>
  <div class="my-lostfound-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <el-icon><Search /></el-icon>
          <span>我的失物招领</span>
        </div>
      </template>

      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" size="40"><Loading /></el-icon>
        <p>加载中...</p>
      </div>

      <el-empty v-else-if="items.length === 0" description="暂无失物招领记录">
        <template #action>
          <el-button type="primary" @click="goPublish">去发布</el-button>
        </template>
      </el-empty>

      <el-table v-else :data="items" style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="scope">
            <el-link type="primary" @click="goDetail(scope.row.id)">
              {{ scope.row.title }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'lost' ? 'danger' : 'success'" size="small">
              {{ scope.row.type === 'lost' ? '寻物启事' : '招领启事' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="150">
          <template #default="scope">
            <span v-if="scope.row.location">{{ scope.row.location }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'active' ? 'warning' : 'success'" size="small">
              {{ scope.row.status === 'active' ? '进行中' : '已找到' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="发布时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="goDetail(scope.row.id)">
              查看
            </el-button>
            <el-button
              type="success"
              link
              size="small"
              @click="handleMarkFound(scope.row)"
              :disabled="scope.row.status !== 'active'"
            >
              标记已找到
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              @click="handleDelete(scope.row)"
              :disabled="scope.row.status === 'deleted'"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getLostFound, markAsFound, deleteLostFound } from '@/api'

const router = useRouter()
const loading = ref(false)
const items = ref([])

const userInfo = computed(() => {
  const user = localStorage.getItem('userInfo')
  return user ? JSON.parse(user) : null
})

const loadItems = async () => {
  if (!userInfo.value?.id) return

  loading.value = true
  try {
    const res = await getLostFound({})
    const allItems = res.data || []
    items.value = allItems.filter(p => p.user?.id === userInfo.value.id)
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const goDetail = (id) => {
  router.push(`/lostfound/${id}`)
}

const goPublish = () => {
  router.push('/publish-lostfound')
}

const handleMarkFound = (row) => {
  ElMessageBox.confirm('确定要标记为已找到吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await markAsFound(row.id)
      ElMessage.success('标记成功')
      loadItems()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteLostFound(row.id)
      ElMessage.success('删除成功')
      loadItems()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadItems()
})
</script>

<style scoped>
.my-lostfound-container {
  max-width: 1000px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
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
</style>
