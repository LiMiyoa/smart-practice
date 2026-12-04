<template>
  <div class="practice-container">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>📝 刷题练习</span>
          <div>
            <!-- 科目筛选 -->
            <el-select
              v-model="selectedSubject"
              placeholder="选择科目"
              size="small"
              style="width: 130px; margin-right: 10px;"
            >
              <el-option
                v-for="item in subjectOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
            <el-button-group>
              <el-button type="primary" plain size="small" @click="loadQuestions(10)">10题</el-button>
              <el-button type="primary" plain size="small" @click="loadQuestions(20)">20题</el-button>
              <el-button type="primary" plain size="small" @click="loadQuestions(30)">30题</el-button>
              <el-button type="success" size="small" @click="loadQuestions(10)" :loading="loading">
                <el-icon><Refresh /></el-icon> 换一批
              </el-button>
            </el-button-group>
          </div>
        </div>
      </template>

      <!-- 加载状态 -->
      <div v-if="loading" style="text-align: center; padding: 60px 0;">
        <el-icon class="is-loading" style="font-size: 40px; color: #409EFF;"><Loading /></el-icon>
        <p style="color: #909399; margin-top: 10px;">加载题目中...</p>
      </div>

      <!-- 题目列表 -->
      <div v-else-if="questions.length > 0">
        <div v-for="(q, index) in questions" :key="q.id" class="question-item">
          <div class="question-header">
            <span class="question-number">第 {{ index + 1 }} 题</span>
            <el-tag :type="getTypeTag(q.type)" size="small">{{ getTypeLabel(q.type) }}</el-tag>
            <el-tag size="small" type="info">难度 {{ q.difficulty || 1 }}</el-tag>
          </div>
          <div class="question-content" v-html="q.content" />

          <!-- 选择题 -->
          <div v-if="q.type === 'single_choice' && q.options" class="options">
            <el-radio-group v-model="answers[q.id]" @change="onAnswerChange(q)">
              <el-radio v-for="(value, key) in JSON.parse(q.options)" :key="key" :value="key">
                {{ key }}. {{ value }}
              </el-radio>
            </el-radio-group>
          </div>

          <!-- 主观题 -->
          <div v-if="q.type === 'subjective'" class="subjective">
            <el-input
              v-model="answers[q.id]"
              type="textarea"
              :rows="4"
              placeholder="请在此输入你的答案..."
              @input="onSubjectiveInput(q)"
            />
            <el-button
              v-if="answers[q.id] && answers[q.id].trim()"
              type="primary"
              size="small"
              style="margin-top: 10px;"
              @click="handleGrade(q)"
              :loading="gradingIds.includes(q.id)"
            >
              <el-icon><Check /></el-icon> AI批改
            </el-button>
          </div>

          <!-- 反馈区域 -->
          <div v-if="feedback[q.id]" class="feedback" :class="feedback[q.id].isCorrect !== undefined ? (feedback[q.id].isCorrect ? 'correct' : 'wrong') : ''">
            <div v-if="feedback[q.id].isCorrect !== undefined" class="result-icon">
              {{ feedback[q.id].isCorrect ? '✅' : '❌' }}
              <span style="margin-left: 8px;">{{ feedback[q.id].isCorrect ? '回答正确！' : '回答错误' }}</span>
              <span v-if="feedback[q.id].answer" style="margin-left: 12px; color: #909399; font-size: 13px;">
                正确答案：{{ feedback[q.id].answer }}
              </span>
            </div>
            <div v-if="feedback[q.id].analysis" class="analysis">📖 解析：{{ feedback[q.id].analysis }}</div>
            <div v-if="feedback[q.id].aiComment" class="ai-comment">
              🤖 AI评语：{{ feedback[q.id].aiComment }}
              <span v-if="feedback[q.id].aiScore !== undefined" style="margin-left: 12px; color: #409EFF;">
                得分：{{ feedback[q.id].aiScore }}
              </span>
            </div>
          </div>
        </div>

        <div style="text-align: center; margin-top: 30px;">
          <el-button type="primary" @click="submitAll" :loading="submitting">
            📤 提交全部
          </el-button>
          <el-button @click="clearAll">清空答案</el-button>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty v-else description="暂无题目，请先上传复习资料">
        <el-button type="primary" @click="$router.push('/upload')">去上传</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRandomQuestions, getRandomQuestionsBySubject, gradeSubjective, submitPractice } from '@/api/practice'
import { getSubjects } from '@/api/upload'

const loading = ref(false)
const submitting = ref(false)
const questions = ref([])
const answers = reactive({})
const feedback = reactive({})
const gradingIds = ref([])
const selectedSubject = ref('')
const subjectOptions = ref([])

const loadQuestions = async (count = 10) => {
  loading.value = true
  try {
    let res
    if (selectedSubject.value) {
      res = await getRandomQuestionsBySubject(count, selectedSubject.value)
    } else {
      res = await getRandomQuestions(count)
    }
    if (res.code === 200) {
      questions.value = res.data || []
      Object.keys(answers).forEach(key => delete answers[key])
      Object.keys(feedback).forEach(key => delete feedback[key])
      if (questions.value.length === 0) {
        const msg = selectedSubject.value ? `该科目暂无题目` : '题库为空'
        ElMessage.warning(msg + '，请先上传复习资料')
      }
    }
  } catch (error) {
    ElMessage.error('加载题目失败')
  } finally {
    loading.value = false
  }
}

const loadSubjects = async () => {
  const res = await getSubjects()
  if (res.code === 200) {
    subjectOptions.value = res.data.map(s => ({ label: s, value: s }))
    subjectOptions.value.unshift({ label: '全部科目', value: '' })
  }
}

const onSubjectChange = () => {
  loadQuestions(10)
}

// 监听科目变化（另一种方式）
watch(selectedSubject, () => {
  loadQuestions(10)
})

const onAnswerChange = (q) => {
  const userAnswer = answers[q.id]
  if (q.type === 'single_choice') {
    feedback[q.id] = {
      isCorrect: userAnswer === q.answer,
      answer: q.answer,
      analysis: q.analysis
    }
  }
}

const onSubjectiveInput = (q) => {
  // 用户输入时清除之前的反馈
  if (feedback[q.id] && feedback[q.id].aiComment) {
    delete feedback[q.id]
  }
}

const handleGrade = async (q) => {
  const userAnswer = answers[q.id]
  if (!userAnswer || !userAnswer.trim()) {
    ElMessage.warning('请先输入答案')
    return
  }

  gradingIds.value.push(q.id)
  try {
    const res = await gradeSubjective({
      question: q.content,
      standardAnswer: q.answer || '无参考答案',
      studentAnswer: userAnswer
    })
    if (res.code === 200 && res.data) {
      feedback[q.id] = {
        ...feedback[q.id],
        aiComment: res.data.comment || 'AI批改完成',
        aiScore: res.data.score || 0,
        isCorrect: (res.data.score || 0) >= 60,
        answer: q.answer,
        analysis: q.analysis
      }
      ElMessage.success('AI批改完成！')
    } else {
      ElMessage.error(res.message || '批改失败')
    }
  } catch (error) {
    ElMessage.error('AI批改失败：' + error.message)
  } finally {
    gradingIds.value = gradingIds.value.filter(id => id !== q.id)
  }
}

const submitAll = async () => {
  const total = questions.value.length
  const answered = Object.keys(answers).filter(key => answers[key] && answers[key].trim()).length

  if (answered < total) {
    try {
      await ElMessageBox.confirm(
        `还有 ${total - answered} 道题未作答，确定提交吗？`,
        '提示',
        { type: 'warning' }
      )
    } catch {
      return
    }
  }

  submitting.value = true
  try {
    const data = questions.value.map(q => ({
      questionId: q.id,
      userAnswer: answers[q.id] || ''
    }))
    const res = await submitPractice({ answers: data })
    if (res.code === 200) {
      const stats = res.data
      ElMessage.success(`提交成功！正确率：${Math.round(stats.accuracy * 100)}% (${stats.correctCount}/${stats.totalCount})`)
      setTimeout(() => {
        ElMessage.info('查看错题请前往"错题本"')
      }, 1500)
    }
  } catch (error) {
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
}

const clearAll = () => {
  Object.keys(answers).forEach(key => delete answers[key])
  Object.keys(feedback).forEach(key => delete feedback[key])
  ElMessage.success('已清空所有答案')
}

const getTypeLabel = (type) => {
  const map = { single_choice: '单选题', multiple_choice: '多选题', judgment: '判断题', subjective: '主观题' }
  return map[type] || type
}

const getTypeTag = (type) => {
  const map = { single_choice: 'primary', multiple_choice: 'warning', judgment: 'info', subjective: 'success' }
  return map[type] || 'info'
}

onMounted(() => {
  loadSubjects()
  loadQuestions(10)
})
</script>

<style scoped>
.question-item {
  border-bottom: 1px solid #ebeef5;
  padding: 20px 0;
}
.question-item:last-child {
  border-bottom: none;
}
.question-header {
  margin-bottom: 12px;
}
.question-number {
  font-weight: bold;
  margin-right: 12px;
}
.question-content {
  font-size: 15px;
  line-height: 1.8;
  margin-bottom: 12px;
}
.options {
  margin: 10px 0 8px 20px;
}
.feedback {
  margin-top: 12px;
  padding: 12px 16px;
  border-radius: 6px;
  background-color: #f5f7fa;
}
.feedback.correct {
  border-left: 4px solid #67c23a;
}
.feedback.wrong {
  border-left: 4px solid #f56c6c;
}
.analysis {
  margin-top: 8px;
  color: #606266;
  font-size: 14px;
}
.ai-comment {
  margin-top: 8px;
  color: #409EFF;
  font-size: 14px;
  background: #ecf5ff;
  padding: 10px 14px;
  border-radius: 4px;
}
</style>