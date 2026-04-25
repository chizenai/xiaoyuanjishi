<template>
  <div class="publish-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <el-icon><Edit /></el-icon>
          <span>发布失物招领</span>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" label-position="left">
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio label="lost">
              <el-icon size="18"><Warning /></el-icon>
              寻物启事（我丢失了物品）
            </el-radio>
            <el-radio label="found">
              <el-icon size="18"><CircleCheck /></el-icon>
              招领启事（我捡到了物品）
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题，例如：丢失黑色钱包" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入丢失/发现的地点" maxlength="100" />
        </el-form-item>

        <el-form-item label="联系方式" prop="contact">
          <el-input v-model="form.contact" placeholder="请输入联系方式，方便他人联系你" maxlength="100" />
        </el-form-item>

        <el-form-item label="详细描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            placeholder="请详细描述物品特征、丢失/发现时间等信息..."
            maxlength="5000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="图片">
          <el-upload
            class="image-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :on-remove="handleRemove"
            :file-list="fileList"
            list-type="picture-card"
            :limit="9"
            :multiple="true"
            :auto-upload="true"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">
                支持 JPG、PNG、GIF、WEBP 格式，单张图片不超过 10MB，最多上传 9 张
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            发布
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createLostFound } from '@/api'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const fileList = ref([])

const uploadUrl = computed(() => {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api'
  return `${baseUrl}/upload/lostfound-images`
})

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return {
    'Authorization': token ? `Bearer ${token}` : ''
  }
})

const form = reactive({
  type: 'lost',
  title: '',
  location: '',
  contact: '',
  description: '',
  images: ''
})

const rules = {
  type: [
    { required: true, message: '请选择类型', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 5, max: 100, message: '标题长度在5-100个字符之间', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入详细描述', trigger: 'blur' },
    { min: 10, message: '详细描述至少10个字符', trigger: 'blur' }
  ]
}

const handleUploadSuccess = (response, file, uploadFiles) => {
  if (response && response.success) {
    const uploadedUrls = response.data
    if (Array.isArray(uploadedUrls)) {
      uploadedUrls.forEach((url, index) => {
        const targetFile = uploadFiles[uploadFiles.length - uploadedUrls.length + index]
        if (targetFile) {
          targetFile.url = url
          targetFile.response = { url }
        }
      })
    }
    updateImagesFromFileList()
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response?.message || '上传失败')
  }
}

const handleUploadError = (error) => {
  console.error('Upload error:', error)
  ElMessage.error('图片上传失败')
}

const handleRemove = (file, uploadFiles) => {
  fileList.value = uploadFiles
  updateImagesFromFileList()
}

const updateImagesFromFileList = () => {
  const urls = fileList.value
    .filter(file => file.url || (file.response && file.response.url))
    .map(file => file.url || file.response.url)
  form.images = urls.join(',')
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const data = {
      title: form.title,
      description: form.description,
      type: form.type,
      location: form.location || null,
      contact: form.contact || null,
      images: form.images || null
    }
    const res = await createLostFound(data)
    ElMessage.success('发布成功')
    router.push(`/lostfound/${res.data.id}`)
  } catch (error) {
    console.error(error)
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  formRef.value.resetFields()
  fileList.value = []
  form.images = ''
}
</script>

<style scoped>
.publish-container {
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
}

.image-uploader :deep(.el-upload-list--picture-card) {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.image-uploader :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 100px;
  height: 100px;
}

.image-uploader :deep(.el-upload--picture-card) {
  width: 100px;
  height: 100px;
}

.el-upload__tip {
  margin-top: 8px;
  font-size: 13px;
  color: #909399;
}

.el-radio {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
}

.el-radio .el-icon {
  vertical-align: middle;
}
</style>
