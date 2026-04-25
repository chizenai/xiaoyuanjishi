<template>
  <div class="admin-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="sidebar-card">
          <h3 class="sidebar-title">管理控制台</h3>
          <el-menu
            :default-active="activeMenu"
            class="sidebar-menu"
            background-color="#fff"
            text-color="#303133"
            active-text-color="#409EFF"
            @select="handleMenuSelect"
          >
            <el-menu-item index="users">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="prizes">
              <el-icon><Goods /></el-icon>
              <span>奖品管理</span>
            </el-menu-item>
            <el-menu-item index="announcements">
              <el-icon><Bell /></el-icon>
              <span>公告管理</span>
            </el-menu-item>
            <el-menu-item index="orders">
              <el-icon><Document /></el-icon>
              <span>兑换订单</span>
            </el-menu-item>
            <el-menu-item index="lostfound">
              <el-icon><Search /></el-icon>
              <span>失物招领管理</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>

      <el-col :span="18">
        <div v-if="activeMenu === 'users'">
          <el-card class="content-card">
            <template #header>
              <div class="card-header">
                <span>用户管理</span>
                <el-input
                  v-model="userSearchKeyword"
                  placeholder="搜索用户名或昵称"
                  style="width: 200px"
                  clearable
                  @clear="loadUsers"
                  @keyup.enter="searchUsers"
                >
                  <template #append>
                    <el-button @click="searchUsers">搜索</el-button>
                  </template>
                </el-input>
              </div>
            </template>

            <div v-if="usersLoading" class="loading-container">
              <el-icon class="is-loading" size="40"><Loading /></el-icon>
              <p>加载中...</p>
            </div>

            <el-table v-else :data="filteredUsers" stripe style="width: 100%">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="username" label="用户名" width="120" />
              <el-table-column prop="nickname" label="昵称" width="120" />
              <el-table-column prop="email" label="邮箱" />
              <el-table-column prop="role" label="角色" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'">
                    {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="points" label="积分" width="100">
                <template #default="{ row }">
                  <strong style="color: #409EFF">{{ row.points }}</strong>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="注册时间" width="180">
                <template #default="{ row }">
                  {{ formatDateTime(row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <el-button size="small" @click="editUserRole(row)">
                    修改角色
                  </el-button>
                  <el-button size="small" @click="editUserPoints(row)">
                    修改积分
                  </el-button>
                  <el-button
                    size="small"
                    type="danger"
                    :disabled="row.role === 'ADMIN'"
                    @click="deleteUser(row)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>

        <div v-else-if="activeMenu === 'prizes'">
          <el-card class="content-card">
            <template #header>
              <div class="card-header">
                <span>奖品管理</span>
                <el-button type="primary" @click="openPrizeDialog()">
                  <el-icon><Plus /></el-icon>
                  添加奖品
                </el-button>
              </div>
            </template>

            <div v-if="prizesLoading" class="loading-container">
              <el-icon class="is-loading" size="40"><Loading /></el-icon>
              <p>加载中...</p>
            </div>

            <el-table v-else :data="prizes" stripe style="width: 100%">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="name" label="奖品名称" width="150" />
              <el-table-column prop="description" label="描述" min-width="150" />
              <el-table-column prop="points" label="所需积分" width="100">
                <template #default="{ row }">
                  <strong style="color: #f56c6c">{{ row.points }}</strong>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="类型" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.type === 'PIN' ? 'warning' : 'success'">
                    {{ row.type === 'PIN' ? '虚拟卡密' : '实物' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="stock" label="库存" width="80">
                <template #default="{ row }">
                  {{ row.stock === null ? '不限' : row.stock }}
                </template>
              </el-table-column>
              <el-table-column prop="isActive" label="状态" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.isActive ? 'success' : 'info'">
                    {{ row.isActive ? '上架' : '下架' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="{ row }">
                  <el-button size="small" @click="openPrizeDialog(row)">
                    编辑
                  </el-button>
                  <el-button size="small" type="danger" @click="deletePrize(row)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>

        <div v-else-if="activeMenu === 'announcements'">
          <el-card class="content-card">
            <template #header>
              <div class="card-header">
                <span>公告管理</span>
                <el-button type="primary" @click="openAnnouncementDialog()">
                  <el-icon><Plus /></el-icon>
                  发布公告
                </el-button>
              </div>
            </template>

            <div v-if="announcementsLoading" class="loading-container">
              <el-icon class="is-loading" size="40"><Loading /></el-icon>
              <p>加载中...</p>
            </div>

            <el-table v-else :data="announcements" stripe style="width: 100%">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="title" label="标题" width="200" />
              <el-table-column prop="content" label="内容" min-width="200">
                <template #default="{ row }">
                  {{ truncateContent(row.content) }}
                </template>
              </el-table-column>
              <el-table-column prop="priority" label="优先级" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.priority === 'HIGH' ? 'danger' : row.priority === 'MEDIUM' ? 'warning' : 'info'">
                    {{ row.priority === 'HIGH' ? '高' : row.priority === 'MEDIUM' ? '中' : '低' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="isActive" label="状态" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.isActive ? 'success' : 'info'">
                    {{ row.isActive ? '显示' : '隐藏' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="发布时间" width="180">
                <template #default="{ row }">
                  {{ formatDateTime(row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="{ row }">
                  <el-button size="small" @click="openAnnouncementDialog(row)">
                    编辑
                  </el-button>
                  <el-button size="small" type="danger" @click="deleteAnnouncement(row)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>

        <div v-else-if="activeMenu === 'orders'">
          <el-card class="content-card">
            <template #header>
              <span>兑换订单管理</span>
            </template>

            <div v-if="ordersLoading" class="loading-container">
              <el-icon class="is-loading" size="40"><Loading /></el-icon>
              <p>加载中...</p>
            </div>

            <el-table v-else :data="orders" stripe style="width: 100%">
              <el-table-column prop="id" label="订单号" width="100" />
              <el-table-column prop="user" label="用户" width="120">
                <template #default="{ row }">
                  {{ row.user?.nickname || row.user?.username || '-' }}
                </template>
              </el-table-column>
              <el-table-column prop="prize" label="奖品" width="150">
                <template #default="{ row }">
                  {{ row.prize?.name || '-' }}
                </template>
              </el-table-column>
              <el-table-column prop="pointsCost" label="消耗积分" width="100">
                <template #default="{ row }">
                  {{ row.prize?.points || '-' }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)">
                    {{ getStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="pinCode" label="PIN码" width="150">
                <template #default="{ row }">
                  <span v-if="row.pinCode" class="pin-code">{{ row.pinCode }}</span>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" width="180">
                <template #default="{ row }">
                  {{ formatDateTime(row.createdAt) }}
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>

        <div v-else-if="activeMenu === 'lostfound'">
          <el-card class="content-card">
            <template #header>
              <span>失物招领管理</span>
            </template>

            <div v-if="lostFoundLoading" class="loading-container">
              <el-icon class="is-loading" size="40"><Loading /></el-icon>
              <p>加载中...</p>
            </div>

            <el-table v-else :data="lostFoundItems" stripe style="width: 100%">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="type" label="类型" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.type === 'LOST' ? 'warning' : 'success'">
                    {{ row.type === 'LOST' ? '寻物' : '招领' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="title" label="标题" width="200" />
              <el-table-column prop="user" label="发布者" width="120">
                <template #default="{ row }">
                  {{ row.user?.nickname || row.user?.username || '-' }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.isFound ? 'success' : 'warning'">
                    {{ row.isFound ? '已找到' : '进行中' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="发布时间" width="180">
                <template #default="{ row }">
                  {{ formatDateTime(row.createdAt) }}
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>
      </el-col>
    </el-row>

    <el-dialog v-model="prizeDialogVisible" :title="editingPrize ? '编辑奖品' : '添加奖品'" width="600px">
      <el-form :model="prizeForm" label-width="100px">
        <el-form-item label="奖品名称" required>
          <el-input v-model="prizeForm.name" placeholder="请输入奖品名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="prizeForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入奖品描述"
          />
        </el-form-item>
        <el-form-item label="图片">
          <el-input v-model="prizeForm.image" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="所需积分" required>
          <el-input-number v-model="prizeForm.points" :min="1" />
        </el-form-item>
        <el-form-item label="奖品类型" required>
          <el-select v-model="prizeForm.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="虚拟卡密" value="PIN" />
            <el-option label="实物" value="PHYSICAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="PIN天数" v-if="prizeForm.type === 'PIN'">
          <el-input-number v-model="prizeForm.pinDays" :min="1" placeholder="卡密有效天数" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="prizeForm.stock" :min="0" placeholder="留空表示不限" />
        </el-form-item>
        <el-form-item label="上架状态">
          <el-switch v-model="prizeForm.isActive" active-text="上架" inactive-text="下架" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="prizeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="prizeSaving" @click="savePrize">
          保存
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="announcementDialogVisible" :title="editingAnnouncement ? '编辑公告' : '发布公告'" width="600px">
      <el-form :model="announcementForm" label-width="100px">
        <el-form-item label="标题" required>
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input
            v-model="announcementForm.content"
            type="textarea"
            :rows="5"
            placeholder="请输入公告内容"
          />
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="announcementForm.priority" placeholder="请选择优先级" style="width: 100%">
            <el-option label="高" value="HIGH" />
            <el-option label="中" value="MEDIUM" />
            <el-option label="低" value="LOW" />
          </el-select>
        </el-form-item>
        <el-form-item label="显示状态">
          <el-switch v-model="announcementForm.isActive" active-text="显示" inactive-text="隐藏" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="announcementDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="announcementSaving" @click="saveAnnouncement">
          保存
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="userRoleDialogVisible" title="修改用户角色" width="400px">
      <el-form label-width="80px">
        <el-form-item label="用户">
          <span>{{ editingUser?.nickname || editingUser?.username }}</span>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="userRoleForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userRoleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="userRoleSaving" @click="saveUserRole">
          保存
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="userPointsDialogVisible" title="修改用户积分" width="400px">
      <el-form label-width="80px">
        <el-form-item label="用户">
          <span>{{ editingUser?.nickname || editingUser?.username }}</span>
        </el-form-item>
        <el-form-item label="当前积分">
          <span style="color: #409EFF; font-weight: bold">{{ editingUser?.points }}</span>
        </el-form-item>
        <el-form-item label="设置积分">
          <el-input-number v-model="userPointsForm.points" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userPointsDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="userPointsSaving" @click="saveUserPoints">
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAdminUsers,
  updateUserRole,
  updateUserPoints,
  deleteUser,
  getAdminPrizes,
  createPrize,
  updatePrize,
  deletePrize,
  getAdminAnnouncements,
  createAnnouncement,
  updateAnnouncement,
  deleteAnnouncement,
  getAdminLostFound,
  getAdminExchangeOrders
} from '@/api'

const router = useRouter()
const activeMenu = ref('users')
const userSearchKeyword = ref('')

const usersLoading = ref(false)
const prizesLoading = ref(false)
const announcementsLoading = ref(false)
const ordersLoading = ref(false)
const lostFoundLoading = ref(false)

const users = ref([])
const prizes = ref([])
const announcements = ref([])
const orders = ref([])
const lostFoundItems = ref([])

const prizeDialogVisible = ref(false)
const announcementDialogVisible = ref(false)
const userRoleDialogVisible = ref(false)
const userPointsDialogVisible = ref(false)

const editingPrize = ref(null)
const editingAnnouncement = ref(null)
const editingUser = ref(null)

const prizeSaving = ref(false)
const announcementSaving = ref(false)
const userRoleSaving = ref(false)
const userPointsSaving = ref(false)

const prizeForm = ref({
  name: '',
  description: '',
  image: '',
  points: 10,
  type: 'PIN',
  pinDays: 7,
  stock: null,
  isActive: true
})

const announcementForm = ref({
  title: '',
  content: '',
  priority: 'LOW',
  isActive: true
})

const userRoleForm = ref({
  role: 'USER'
})

const userPointsForm = ref({
  points: 0
})

const filteredUsers = computed(() => {
  if (!userSearchKeyword.value) {
    return users.value
  }
  const keyword = userSearchKeyword.value.toLowerCase()
  return users.value.filter(
    user => user.username?.toLowerCase().includes(keyword) ||
            user.nickname?.toLowerCase().includes(keyword)
  )
})

const handleMenuSelect = (index) => {
  activeMenu.value = index
  switch (index) {
    case 'users':
      loadUsers()
      break
    case 'prizes':
      loadPrizes()
      break
    case 'announcements':
      loadAnnouncements()
      break
    case 'orders':
      loadOrders()
      break
    case 'lostfound':
      loadLostFound()
      break
  }
}

const loadUsers = async () => {
  usersLoading.value = true
  try {
    const res = await getAdminUsers({})
    users.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    usersLoading.value = false
  }
}

const searchUsers = () => {
}

const loadPrizes = async () => {
  prizesLoading.value = true
  try {
    const res = await getAdminPrizes()
    prizes.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    prizesLoading.value = false
  }
}

const loadAnnouncements = async () => {
  announcementsLoading.value = true
  try {
    const res = await getAdminAnnouncements()
    announcements.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    announcementsLoading.value = false
  }
}

const loadOrders = async () => {
  ordersLoading.value = true
  try {
    const res = await getAdminExchangeOrders()
    orders.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    ordersLoading.value = false
  }
}

const loadLostFound = async () => {
  lostFoundLoading.value = true
  try {
    const res = await getAdminLostFound()
    lostFoundItems.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    lostFoundLoading.value = false
  }
}

const openPrizeDialog = (prize = null) => {
  editingPrize.value = prize
  if (prize) {
    prizeForm.value = {
      name: prize.name || '',
      description: prize.description || '',
      image: prize.image || '',
      points: prize.points || 10,
      type: prize.type || 'PIN',
      pinDays: prize.pinDays || 7,
      stock: prize.stock,
      isActive: prize.isActive !== false
    }
  } else {
    prizeForm.value = {
      name: '',
      description: '',
      image: '',
      points: 10,
      type: 'PIN',
      pinDays: 7,
      stock: null,
      isActive: true
    }
  }
  prizeDialogVisible.value = true
}

const savePrize = async () => {
  if (!prizeForm.value.name) {
    ElMessage.warning('请输入奖品名称')
    return
  }
  if (!prizeForm.value.points || prizeForm.value.points <= 0) {
    ElMessage.warning('所需积分必须大于0')
    return
  }

  prizeSaving.value = true
  try {
    if (editingPrize.value) {
      await updatePrize(editingPrize.value.id, prizeForm.value)
      ElMessage.success('更新成功')
    } else {
      await createPrize(prizeForm.value)
      ElMessage.success('添加成功')
    }
    prizeDialogVisible.value = false
    loadPrizes()
  } catch (error) {
    console.error(error)
  } finally {
    prizeSaving.value = false
  }
}

const deletePrize = async (prize) => {
  try {
    await ElMessageBox.confirm('确定要删除该奖品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deletePrize(prize.id)
    ElMessage.success('删除成功')
    loadPrizes()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const openAnnouncementDialog = (announcement = null) => {
  editingAnnouncement.value = announcement
  if (announcement) {
    announcementForm.value = {
      title: announcement.title || '',
      content: announcement.content || '',
      priority: announcement.priority || 'LOW',
      isActive: announcement.isActive !== false
    }
  } else {
    announcementForm.value = {
      title: '',
      content: '',
      priority: 'LOW',
      isActive: true
    }
  }
  announcementDialogVisible.value = true
}

const saveAnnouncement = async () => {
  if (!announcementForm.value.title) {
    ElMessage.warning('请输入公告标题')
    return
  }
  if (!announcementForm.value.content) {
    ElMessage.warning('请输入公告内容')
    return
  }

  announcementSaving.value = true
  try {
    if (editingAnnouncement.value) {
      await updateAnnouncement(editingAnnouncement.value.id, announcementForm.value)
      ElMessage.success('更新成功')
    } else {
      await createAnnouncement(announcementForm.value)
      ElMessage.success('发布成功')
    }
    announcementDialogVisible.value = false
    loadAnnouncements()
  } catch (error) {
    console.error(error)
  } finally {
    announcementSaving.value = false
  }
}

const deleteAnnouncement = async (announcement) => {
  try {
    await ElMessageBox.confirm('确定要删除该公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAnnouncement(announcement.id)
    ElMessage.success('删除成功')
    loadAnnouncements()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const editUserRole = (user) => {
  editingUser.value = user
  userRoleForm.value.role = user.role
  userRoleDialogVisible.value = true
}

const saveUserRole = async () => {
  if (!editingUser.value) return
  userRoleSaving.value = true
  try {
    await updateUserRole(editingUser.value.id, userRoleForm.value.role)
    ElMessage.success('角色更新成功')
    userRoleDialogVisible.value = false
    loadUsers()
  } catch (error) {
    console.error(error)
  } finally {
    userRoleSaving.value = false
  }
}

const editUserPoints = (user) => {
  editingUser.value = user
  userPointsForm.value.points = user.points || 0
  userPointsDialogVisible.value = true
}

const saveUserPoints = async () => {
  if (!editingUser.value) return
  userPointsSaving.value = true
  try {
    await updateUserPoints(editingUser.value.id, userPointsForm.value.points)
    ElMessage.success('积分更新成功')
    userPointsDialogVisible.value = false
    loadUsers()
  } catch (error) {
    console.error(error)
  } finally {
    userPointsSaving.value = false
  }
}

const deleteUser = async (user) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteUser(user.id)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const formatDateTime = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const truncateContent = (content) => {
  if (!content) return ''
  return content.length > 50 ? content.substring(0, 50) + '...' : content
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

onMounted(() => {
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    const user = JSON.parse(userStr)
    if (user.role !== 'ADMIN') {
      ElMessage.error('您没有管理员权限')
      router.push('/')
      return
    }
  }

  loadUsers()
})
</script>

<style scoped>
.admin-container {
  max-width: 1400px;
  margin: 0 auto;
}

.sidebar-card {
  padding: 0;
}

.sidebar-title {
  margin: 0;
  padding: 20px;
  font-size: 18px;
  border-bottom: 1px solid #ebeef5;
}

.sidebar-menu {
  border-right: none;
}

.content-card {
  min-height: 500px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: #909399;
}

.pin-code {
  font-family: monospace;
  background: #f5f7fa;
  padding: 4px 8px;
  border-radius: 4px;
  color: #409EFF;
  font-weight: 600;
}
</style>
