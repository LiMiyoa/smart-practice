<template>
  <div class="wrongbook-container">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>📕 错题本</span>
          <div>
            <el-tag type="danger" size="large">共 {{ wrongQuestions.length }} 道错题</el-tag>
            <el-button type="primary" size="small" style="margin-left: 12px;" @click="practiceWrong" :disabled="wrongQuestions.length === 0">
              错题重练
            </el-button>
            <el-button size="small" @click="clearAll" :disabled="wrongQuestions.length === 0">清空错题</el-button>
          </div>
        </div>
      </template>

      <el-empty v-if="wrongQuestions.length === 0" description="🎉 暂无错题，继续保持！" />

      <div v-else>
        <div v-for="(q, index) in wrongQuestions" :key="q.id" class="wrong-item">
          <div class="wrong-header">
            <span class="wrong-number">错题 {{ index + 1 }}</span>
            <el-tag size="small" type="danger">错误 1 次</el-tag>
          </div>
          <!-- 显示题目内容 -->
          <div class="wrong-content">{{ q.content || '题目内容已删除' }}</div>
          <!-- 显示选项（如果是选择题） -->
          <div v-if="q.options" class="wrong-options">
            <div v-for="(value, key) in JSON.parse(q.options)" :key="key">
              {{ key }}. {{ value }}
            </div>
          </div>
          <div style="margin-top: 8px; font-size: 14px; color: #606266;">
            你的答案：<el-tag size="small" type="danger">{{ q.user_answer || '未作答' }}</el-tag>
          </div>
          <div v-if="q.answer" class="wrong-answer">
            正确答案：<el-tag size="small" type="success">{{ q.answer }}</el-tag>
          </div>
          <div v-if="q.analysis" class="wrong-analysis">📖 解析：{{ q.analysis }}</div>
          <div v-if="q.ai_comment" class="wrong-ai-comment">🤖 AI评语：{{ q.ai_comment }}</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getWrongQuestions } from '@/api/practice'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const wrongQuestions = ref([])
const loading = ref(false)

const loadWrong = async () => {
  loading.value = true
  try {
    const res = await getWrongQuestions()
    if (res.code === 200) {
      wrongQuestions.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载错题失败')
  } finally {
    loading.value = false
  }
}

const practiceWrong = () => {
  const ids = wrongQuestions.value.map(q => q.question_id)
  if (ids.length === 0) {
    ElMessage.warning('没有错题可练习')
    return
  }
  ElMessage.info(`即将练习 ${ids.length} 道错题`)
  router.push('/practice')
}

const clearAll = () => {
  ElMessageBox.confirm('确定要清空所有错题吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    wrongQuestions.value = []
    ElMessage.success('已清空错题')
  }).catch(() => {})
}

onMounted(() => {
  loadWrong()
})
</script>

<style scoped>
.wrong-item {
  border-bottom: 1px solid #ebeef5;
  padding: 16px 0;
}
.wrong-item:last-child {
  border-bottom: none;
}
.wrong-header {
  margin-bottom: 10px;
}
.wrong-number {
  font-weight: bold;
  margin-right: 12px;
}
.wrong-content {
  font-size: 15px;
  line-height: 1.8;
  margin-bottom: 6px;
}
.wrong-options {
  font-size: 14px;
  color: #606266;
  margin: 6px 0 8px 20px;
}
.wrong-answer {
  margin-top: 8px;
}
.wrong-analysis {
  margin-top: 8px;
  color: #606266;
  font-size: 14px;
  background: #f5f7fa;
  padding: 8px 12px;
  border-radius: 4px;
}
.wrong-ai-comment {
  margin-top: 8px;
  color: #409EFF;
  font-size: 14px;
  background: #ecf5ff;
  padding: 8px 12px;
  border-radius: 4px;
}
</style>