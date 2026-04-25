<template>
  <div class="publish-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <el-icon><Edit /></el-icon>
          <span>发布帖子</span>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" label-position="left">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 200px">
            <el-option label="二手交易" value="二手交易" />
            <el-option label="求购" value="求购" />
            <el-option label="互助" value="互助" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>

        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" placeholder="可选" />
          <span class="price-tip">元（可选，闲置物品可填写价格）</span>
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            placeholder="请输入详细内容..."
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
            发布帖子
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
import { createPost } from '@/api'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const fileList = ref([])

const uploadUrl = computed(() => {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api'
  return `${baseUrl}/upload/post-images`
})

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return {
    'Authorization': token ? `Bearer ${token}` : ''
  }
})

const form = reactive({
  title: '',
  category: '',
  price: null,
  content: '',
  images: ''
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在2-100个字符之间', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' },
    { min: 10, message: '内容至少10个字符', trigger: 'blur' }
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
      content: form.content,
      category: form.category,
      price: form.price,
      images: form.images || null
    }
    const res = await createPost(data)
    ElMessage.success('发布成功')
    router.push(`/post/${res.data.id}`)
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

.price-tip {
  margin-left: 12px;
  color: #909399;
  font-size: 13px;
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
</style>
