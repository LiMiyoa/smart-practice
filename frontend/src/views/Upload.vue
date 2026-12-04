<template>
  <div class="upload-container">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>📄 导入复习资料</span>
          <div>
            <el-button type="danger" plain size="small" @click="openDeleteDialog">
              <el-icon><Delete /></el-icon> 删除题目
            </el-button>
          </div>
        </div>
      </template>

      <!-- 格式说明 -->
      <el-alert
        title="Word文档格式要求"
        type="info"
        :closable="false"
        style="margin-bottom: 20px;"
      >
        <template #default>
          <ul style="margin: 10px 0 0 20px; line-height: 1.8;">
            <li>支持 <code>.docx</code> 格式</li>
            <li>每道题需包含：题号、题干、选项(A-D)、答案、解析</li>
            <li>答案格式：<code>答案：X</code> 或 <code>**答案：X**</code></li>
            <li>解析格式：<code>解析：xxxx</code> 或 <code>**解析：xxxx**</code></li>
          </ul>
        </template>
      </el-alert>

      <!-- 科目选择 -->
      <el-form-item label="选择科目" style="margin-bottom: 15px;">
        <el-select
          v-model="selectedSubject"
          placeholder="请选择或输入科目"
          style="width: 200px;"
          filterable
          allow-create
          default-first-option
          >
        <el-option
          v-for="item in subjectOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
        </el-select>
        <span style="margin-left: 12px; color: #909399; font-size: 13px;">
          可选择已有科目或输入新科目
        </span>
      </el-form-item>

      <!-- 上传组件 -->
      <el-upload
        ref="uploadRef"
        drag
        :action="uploadUrl"
        :on-success="handleSuccess"
        :on-error="handleError"
        :before-upload="beforeUpload"
        :data="{ subject: selectedSubject }"
        multiple
        accept=".docx,.doc"
        :headers="uploadHeaders"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          拖拽文件到这里或 <em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            仅支持 .docx 格式，一次可上传多个文件
          </div>
        </template>
      </el-upload>

      <!-- 上传历史 -->
      <div v-if="uploadHistory.length > 0" style="margin-top: 20px;">
        <el-table :data="uploadHistory" style="width: 100%;">
          <el-table-column prop="fileName" label="文件名" />
          <el-table-column prop="subject" label="科目" width="120" />
          <el-table-column prop="questionCount" label="题目数" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === '成功' ? 'success' : 'danger'">
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="time" label="上传时间" width="180" />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button type="danger" size="small" link @click="deleteDocument(row.docId)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 删除对话框 -->
    <el-dialog v-model="deleteDialogVisible" title="删除题目" width="400px">
      <el-form>
        <el-form-item label="删除方式">
          <el-radio-group v-model="deleteMode">
            <el-radio value="subject">按科目删除</el-radio>
            <el-radio value="all">清空全部</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="deleteMode === 'subject'" label="选择科目">
          <el-select v-model="deleteSubject" placeholder="请选择要删除的科目" style="width: 100%;">
            <el-option
              v-for="item in subjectOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-alert
          v-if="deleteMode === 'all'"
          title="⚠️ 警告：将删除所有题目和文档，此操作不可恢复！"
          type="warning"
          :closable="false"
        />
      </el-form>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmDelete" :loading="deleting">
          确认删除
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { useUserStore } from '@/stores/user'
import { uploadWord, getSubjects, deleteBySubject, deleteDocument as deleteDoc, deleteAll } from '@/api/upload'

const store = useUserStore()
const uploadRef = ref(null)
const uploadUrl = '/api/upload/word'

// 科目相关
const selectedSubject = ref('未分类')
const subjectOptions = ref([
  { label: '未分类', value: '未分类' },
  { label: '数学', value: '数学' },
  { label: '英语', value: '英语' },
  { label: '计算机', value: '计算机' },
  { label: '其他', value: '其他' }
])

// 上传历史
const uploadHistory = ref([])

// 上传请求头
const uploadHeaders = ref({
  Authorization: `Bearer ${store.token}`
})

// 删除对话框
const deleteDialogVisible = ref(false)
const deleteMode = ref('subject')
const deleteSubject = ref('')
const deleting = ref(false)

// ========== 加载科目列表 ==========
const loadSubjects = async () => {
  try {
    const res = await getSubjects()
    if (res.code === 200) {
      const subjects = res.data || []
      // 合并预定义科目和已导入科目，去重
      const allSubjects = new Set()
      subjectOptions.value.forEach(s => allSubjects.add(s.value))
      subjects.forEach(s => allSubjects.add(s))
      
      subjectOptions.value = Array.from(allSubjects).map(s => ({ label: s, value: s }))
    }
  } catch (error) {
    console.error('加载科目列表失败', error)
  }
}

// ========== 上传相关 ==========
const beforeUpload = (file) => {
  const isDocx = file.name.endsWith('.docx') || file.name.endsWith('.doc')
  if (!isDocx) {
    ElMessage.error('请上传 .docx 或 .doc 格式的文件')
    return false
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过 10MB')
    return false
  }
  return true
}

const handleSuccess = (response, file) => {
  if (response.code === 200) {
    uploadHistory.value.unshift({
      docId: Date.now(), // 实际应从后端返回
      fileName: file.name,
      subject: selectedSubject.value,
      questionCount: response.data || 0,
      status: '成功',
      time: dayjs().format('YYYY-MM-DD HH:mm:ss')
    })
    ElMessage.success(`✅ 上传成功！共导入 ${response.data} 道题目（${selectedSubject.value}）`)
    loadSubjects()
  } else {
    handleError(new Error(response.message), file)
  }
}

const handleError = (error, file) => {
  uploadHistory.value.unshift({
    docId: Date.now(),
    fileName: file.name,
    subject: selectedSubject.value,
    questionCount: 0,
    status: '失败',
    time: dayjs().format('YYYY-MM-DD HH:mm:ss')
  })
  ElMessage.error(`❌ 上传失败：${error.message || '未知错误'}`)
}

// ========== 删除功能 ==========
const openDeleteDialog = () => {
  deleteMode.value = 'subject'
  deleteSubject.value = ''
  deleteDialogVisible.value = true
}

const confirmDelete = async () => {
  if (deleteMode.value === 'subject' && !deleteSubject.value) {
    ElMessage.warning('请选择要删除的科目')
    return
  }

  deleting.value = true
  try {
    let res
    if (deleteMode.value === 'subject') {
      res = await deleteBySubject(deleteSubject.value)
    } else {
      res = await deleteAll()
    }
    
    if (res.code === 200) {
      ElMessage.success(`✅ 删除成功！共删除 ${res.data || 0} 道题目`)
      deleteDialogVisible.value = false
      // 刷新上传历史
      uploadHistory.value = uploadHistory.value.filter(h => h.status === '成功')
      loadSubjects()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    ElMessage.error('删除失败：' + error.message)
  } finally {
    deleting.value = false
  }
}

const deleteDocument = (docId) => {
  ElMessageBox.confirm('确定要删除该文档及其所有题目吗？', '提示', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteDoc(docId)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        uploadHistory.value = uploadHistory.value.filter(h => h.docId !== docId)
        loadSubjects()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// ========== 生命周期 ==========
onMounted(() => {
  loadSubjects()
})
</script>