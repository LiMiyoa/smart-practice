<template>
  <div class="dashboard-container">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in stats" :key="item.label">
        <el-card>
          <div class="stat-item">
            <div class="stat-number" :style="{ color: item.color }">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>📈 学习趋势</span>
              <el-radio-group v-model="trendDays" size="small" @change="loadDailyStats">
                <el-radio-button :label="7">7天</el-radio-button>
                <el-radio-button :label="14">14天</el-radio-button>
                <el-radio-button :label="30">30天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span>🎯 知识点掌握度</span></template>
          <div ref="radarChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 学习记录表格 -->
    <el-row style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>📊 学习记录</span>
              <el-pagination
                v-model:current-page="page"
                v-model:page-size="size"
                :total="total"
                size="small"
                layout="prev, pager, next, total"
                @current-change="loadSessions"
              />
            </div>
          </template>
          <el-table :data="records" style="width: 100%;" v-loading="loading">
            <el-table-column prop="date" label="日期" width="180">
              <template #default="{ row }">
                {{ dayjs(row.date).format('YYYY-MM-DD HH:mm') }}
              </template>
            </el-table-column>
            <el-table-column prop="total" label="练习题数" width="120" align="center" />
            <el-table-column prop="correct" label="正确数" width="120" align="center" />
            <el-table-column prop="rate" label="正确率" align="center">
              <template #default="{ row }">
                <el-progress :percentage="row.rate" :color="row.rate >= 80 ? '#67c23a' : row.rate >= 60 ? '#e6a23c' : '#f56c6c'" />
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loading && records.length === 0" description="暂无学习记录" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { getStats, getDailyStats, getKnowledgeStats, getSessions } from '@/api/practice'

// 加载状态
const loading = ref(false)

// 统计卡片
const stats = reactive([
  { label: '总题数', value: 0, color: '#409EFF' },
  { label: '练习次数', value: 0, color: '#67c23a' },
  { label: '正确数', value: 0, color: '#409EFF' },
  { label: '正确率', value: '0%', color: '#E6A23C' }
])

// 趋势图
const trendDays = ref(7)
const trendChartRef = ref(null)
let trendChart = null

// 雷达图
const radarChartRef = ref(null)
let radarChart = null

// 学习记录
const records = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

// ========== 加载数据 ==========

// 加载顶部统计
const loadStats = async () => {
  try {
    const res = await getStats()
    if (res.code === 200) {
      const data = res.data
      stats[0].value = data.totalQuestions || 0
      stats[1].value = data.totalSessions || 0
      stats[2].value = data.totalCorrect || 0
      stats[3].value = data.accuracy ? Math.round(data.accuracy * 100) + '%' : '0%'
    }
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

// 加载每日练习统计（趋势图）
const loadDailyStats = async () => {
  try {
    const res = await getDailyStats(trendDays.value)
    if (res.code === 200 && trendChart) {
      const data = res.data || []
      const dates = data.map(d => d.date)
      const counts = data.map(d => d.count)
      const corrects = data.map(d => d.correct)

      trendChart.setOption({
        xAxis: { data: dates },
        series: [
          {
            name: '练习总数',
            data: counts,
            type: 'line',
            smooth: true,
            areaStyle: { color: 'rgba(64, 158, 255, 0.2)' },
            lineStyle: { color: '#409EFF' }
          },
          {
            name: '正确数',
            data: corrects,
            type: 'line',
            smooth: true,
            areaStyle: { color: 'rgba(103, 194, 58, 0.2)' },
            lineStyle: { color: '#67c23a' }
          }
        ]
      })
    }
  } catch (error) {
    console.error('加载每日统计失败', error)
  }
}

// 加载知识点掌握度（雷达图）
// ========== 加载知识点掌握度（雷达图） ==========
const loadKnowledgeStats = async () => {
  try {
    const res = await getKnowledgeStats()
    if (res.code === 200 && radarChart) {
      const data = res.data || []
      
      // 如果没有数据，显示提示
      if (data.length === 0 || (data.length === 1 && data[0].name === '暂无数据')) {
        radarChart.setOption({
          title: {
            text: '暂无知识点数据\n请先刷题积累',
            left: 'center',
            top: 'center',
            textStyle: { color: '#909399', fontSize: 14, lineHeight: 24 }
          },
          radar: { indicator: [{ name: '暂无数据', max: 100 }] },
          series: [{ type: 'radar', data: [{ value: [0] }] }]
        })
        return
      }

      const indicators = data.map(k => ({ name: k.name, max: 100 }))
      const values = data.map(k => k.value)

      radarChart.setOption({
        title: { show: false },
        radar: { indicator: indicators },
        series: [{
          type: 'radar',
          data: [{
            value: values,
            name: '掌握度'
          }],
          areaStyle: { color: 'rgba(64, 158, 255, 0.3)' },
          lineStyle: { color: '#409EFF' }
        }]
      })
    }
  } catch (error) {
    console.error('加载知识点统计失败', error)
    if (radarChart) {
      radarChart.setOption({
        title: {
          text: '加载失败',
          left: 'center',
          top: 'center',
          textStyle: { color: '#f56c6c', fontSize: 14 }
        }
      })
    }
  }
}

// 加载学习记录（表格）
const loadSessions = async () => {
  loading.value = true
  try {
    const res = await getSessions(page.value, size.value)
    if (res.code === 200) {
      const data = res.data
      records.value = data.records || []
      total.value = data.total || 0
    }
  } catch (error) {
    console.error('加载学习记录失败', error)
  } finally {
    loading.value = false
  }
}

// ========== 初始化图表 ==========

const initCharts = () => {
  // 学习趋势图
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        let result = `<strong>${params[0].axisValue}</strong><br/>`
        params.forEach(p => {
          result += `${p.marker} ${p.seriesName}: ${p.value} 题<br/>`
        })
        return result
      }
    },
    legend: {
      data: ['练习总数', '正确数'],
      bottom: 0
    },
    grid: {
      left: 40,
      right: 20,
      top: 20,
      bottom: 40
    },
    xAxis: {
      type: 'category',
      data: []
    },
    yAxis: {
      type: 'value',
      minInterval: 1
    },
    series: [
      {
        name: '练习总数',
        type: 'line',
        smooth: true,
        data: [],
        areaStyle: { color: 'rgba(64, 158, 255, 0.2)' },
        lineStyle: { color: '#409EFF' },
        itemStyle: { color: '#409EFF' }
      },
      {
        name: '正确数',
        type: 'line',
        smooth: true,
        data: [],
        areaStyle: { color: 'rgba(103, 194, 58, 0.2)' },
        lineStyle: { color: '#67c23a' },
        itemStyle: { color: '#67c23a' }
      }
    ]
  })

  // 知识点雷达图
  radarChart = echarts.init(radarChartRef.value)
  radarChart.setOption({
    title: {
      text: '暂无数据',
      left: 'center',
      top: 'center',
      textStyle: { color: '#909399', fontSize: 14 }
    },
    radar: { indicator: [{ name: '暂无数据', max: 100 }] },
    series: [{ type: 'radar', data: [{ value: [0] }] }]
  })

  // 窗口自适应
  window.addEventListener('resize', () => {
    trendChart?.resize()
    radarChart?.resize()
  })
}

// ========== 生命周期 ==========

onMounted(() => {
  nextTick(() => {
    initCharts()
    loadStats()
    loadDailyStats()
    loadKnowledgeStats()
    loadSessions()
  })
})

// 监听天数变化
watch(trendDays, () => {
  loadDailyStats()
})
</script>

<style scoped>
.stat-item {
  text-align: center;
  padding: 10px 0;
}
.stat-number {
  font-size: 32px;
  font-weight: bold;
}
.stat-label {
  color: #909399;
  font-size: 14px;
  margin-top: 6px;
}
</style>