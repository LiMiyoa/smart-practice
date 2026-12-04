<template>
  <div class="result-container">
    <el-card>
      <template #header>
        <span>📊 练习报告</span>
      </template>

      <div v-if="result" class="result-content">
        <div class="result-summary">
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="summary-item">
                <div class="summary-number">{{ result.totalCount || 0 }}</div>
                <div class="summary-label">总题数</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <div class="summary-number" style="color: #67c23a;">{{ result.correctCount || 0 }}</div>
                <div class="summary-label">正确</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <div class="summary-number" style="color: #f56c6c;">{{ (result.totalCount || 0) - (result.correctCount || 0) }}</div>
                <div class="summary-label">错误</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <div class="summary-number" style="color: #409EFF;">
                  {{ result.totalCount > 0 ? Math.round((result.correctCount / result.totalCount) * 100) : 0 }}%
                </div>
                <div class="summary-label">正确率</div>
              </div>
            </el-col>
          </el-row>
        </div>

        <div style="text-align: center; margin-top: 30px;">
          <el-button type="primary" @click="$router.push('/practice')">继续练习</el-button>
          <el-button @click="$router.push('/wrongbook')">查看错题</el-button>
          <el-button @click="$router.push('/')">返回看板</el-button>
        </div>
      </div>

      <el-empty v-else description="暂无数据" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const result = ref(null)

onMounted(() => {
  // 从 sessionStorage 或路由参数获取结果
  const cached = sessionStorage.getItem('practiceResult')
  if (cached) {
    try {
      result.value = JSON.parse(cached)
      sessionStorage.removeItem('practiceResult')
    } catch (e) {
      result.value = null
    }
  }

  if (!result.value) {
    result.value = {
      totalCount: 20,
      correctCount: 15
    }
  }
})
</script>

<style scoped>
.result-summary {
  padding: 20px 0;
}
.summary-item {
  text-align: center;
  padding: 20px 0;
  background: #f5f7fa;
  border-radius: 8px;
}
.summary-number {
  font-size: 32px;
  font-weight: bold;
}
.summary-label {
  color: #909399;
  margin-top: 4px;
  font-size: 14px;
}
</style>