<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">控制台</h2>
        <div class="page-subtitle">平台用户、题库与练习数据整体概览</div>
      </div>
      <el-button :loading="loadingOverview || loadingSubjects" @click="loadAll">
        <el-icon class="mr-4"><Refresh /></el-icon>刷新数据
      </el-button>
    </div>

    <!-- 统计卡 -->
    <el-row :gutter="16" v-loading="loadingOverview">
      <el-col v-for="card in statCards" :key="card.key" :xs="12" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-icon" :style="{ background: card.bg }">
            <el-icon :size="24" color="#ffffff"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">{{ card.label }}</div>
            <div class="stat-value">{{ card.value }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 近 7 天趋势 -->
    <el-card v-loading="loadingOverview">
      <template #header>
        <div class="flex-between">
          <span class="card-title">近 7 天练习次数 / 活跃用户趋势</span>
          <el-tag type="info" size="small" effect="plain">共 {{ trend.length }} 天</el-tag>
        </div>
      </template>
      <div v-if="trend.length" ref="trendChartRef" class="chart-box"></div>
      <div v-else class="chart-empty">
        <el-empty description="暂无趋势数据" :image-size="80" />
      </div>
    </el-card>

    <!-- 学科统计 -->
    <el-card v-loading="loadingSubjects">
      <template #header>
        <div class="flex-between">
          <span class="card-title">各学科练习次数与平均得分率</span>
          <el-tag type="info" size="small" effect="plain">{{ subjectStats.length }} 个学科</el-tag>
        </div>
      </template>
      <div v-if="subjectStats.length" ref="subjectChartRef" class="chart-box"></div>
      <div v-else class="chart-empty">
        <el-empty description="暂无学科统计数据" :image-size="80" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getAdminStatsOverview, getAdminStatsSubjects } from '@/api/admin'

const loadingOverview = ref(false)
const loadingSubjects = ref(false)

const overview = ref({})
const trend = ref([])
const subjectStats = ref([])

const trendChartRef = ref(null)
const subjectChartRef = ref(null)
let trendChart = null
let subjectChart = null

const statCards = computed(() => {
  const data = overview.value || {}
  return [
    {
      key: 'userCount',
      label: '用户数',
      value: Number(data.userCount) || 0,
      icon: 'UserFilled',
      bg: 'linear-gradient(135deg, #409eff, #36cfc9)'
    },
    {
      key: 'questionCount',
      label: '题目数',
      value: Number(data.questionCount) || 0,
      icon: 'Tickets',
      bg: 'linear-gradient(135deg, #7c5cff, #b37feb)'
    },
    {
      key: 'practiceCount',
      label: '累计练习次数',
      value: Number(data.practiceCount) || 0,
      icon: 'EditPen',
      bg: 'linear-gradient(135deg, #e6a23c, #f3c36b)'
    },
    {
      key: 'activeUsers7d',
      label: '近 7 天活跃用户',
      value: Number(data.activeUsers7d) || 0,
      icon: 'TrendCharts',
      bg: 'linear-gradient(135deg, #67c23a, #95d475)'
    }
  ]
})

function disposeTrend() {
  if (trendChart) {
    trendChart.dispose()
    trendChart = null
  }
}

function disposeSubject() {
  if (subjectChart) {
    subjectChart.dispose()
    subjectChart = null
  }
}

function renderTrendChart() {
  const list = trend.value
  if (!trendChartRef.value || list.length === 0) {
    disposeTrend()
    return
  }
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
  const xData = list.map((item) => item.date)
  const practiceData = list.map((item) => Number(item.practiceCount) || 0)
  const activeData = list.map((item) => Number(item.activeUsers) || 0)
  trendChart.setOption(
    {
      tooltip: { trigger: 'axis' },
      legend: { data: ['练习次数', '活跃用户'], top: 0, textStyle: { color: '#606266' } },
      grid: { left: 50, right: 24, top: 44, bottom: 30 },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: xData,
        axisLabel: { color: '#909399' },
        axisLine: { lineStyle: { color: '#dcdfe6' } }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        axisLabel: { color: '#909399' },
        splitLine: { lineStyle: { color: '#f0f2f5' } }
      },
      series: [
        {
          name: '练习次数',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 7,
          data: practiceData,
          itemStyle: { color: '#409eff' },
          lineStyle: { width: 3, color: '#409eff' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.28)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.02)' }
            ])
          }
        },
        {
          name: '活跃用户',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 7,
          data: activeData,
          itemStyle: { color: '#67c23a' },
          lineStyle: { width: 3, color: '#67c23a' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(103, 194, 58, 0.24)' },
              { offset: 1, color: 'rgba(103, 194, 58, 0.02)' }
            ])
          }
        }
      ]
    },
    true
  )
  trendChart.resize()
}

function renderSubjectChart() {
  const list = subjectStats.value
  if (!subjectChartRef.value || list.length === 0) {
    disposeSubject()
    return
  }
  if (!subjectChart) {
    subjectChart = echarts.init(subjectChartRef.value)
  }
  const names = list.map((item) => item.subjectName || '-')
  const practiceData = list.map((item) => Number(item.practiceCount) || 0)
  const rateData = list.map((item) =>
    item.avgScoreRate === null || item.avgScoreRate === undefined ? 0 : Number(item.avgScoreRate)
  )
  subjectChart.setOption(
    {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' },
        formatter: (params) => {
          if (!params || !params.length) return ''
          const idx = params[0].dataIndex
          const item = list[idx] || {}
          const rate =
            item.avgScoreRate === null || item.avgScoreRate === undefined
              ? '--'
              : `${Number(item.avgScoreRate).toFixed(1)}%`
          return `${item.subjectName || ''}<br/>练习次数：<b>${Number(item.practiceCount) || 0}</b><br/>平均得分率：<b>${rate}</b>`
        }
      },
      legend: { data: ['练习次数', '平均得分率'], top: 0, textStyle: { color: '#606266' } },
      grid: { left: 50, right: 60, top: 44, bottom: 30 },
      xAxis: {
        type: 'category',
        data: names,
        axisLabel: { color: '#909399' },
        axisLine: { lineStyle: { color: '#dcdfe6' } }
      },
      yAxis: [
        {
          type: 'value',
          name: '练习次数',
          minInterval: 1,
          nameTextStyle: { color: '#909399' },
          axisLabel: { color: '#909399' },
          splitLine: { lineStyle: { color: '#f0f2f5' } }
        },
        {
          type: 'value',
          name: '得分率(%)',
          min: 0,
          max: 100,
          nameTextStyle: { color: '#909399' },
          axisLabel: { color: '#909399', formatter: '{value}%' },
          splitLine: { show: false }
        }
      ],
      series: [
        {
          name: '练习次数',
          type: 'bar',
          barWidth: 34,
          data: practiceData,
          itemStyle: {
            borderRadius: [6, 6, 0, 0],
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#409eff' },
              { offset: 1, color: '#79bbff' }
            ])
          }
        },
        {
          name: '平均得分率',
          type: 'line',
          yAxisIndex: 1,
          smooth: true,
          symbol: 'circle',
          symbolSize: 7,
          data: rateData,
          itemStyle: { color: '#e6a23c' },
          lineStyle: { width: 3, color: '#e6a23c' }
        }
      ]
    },
    true
  )
  subjectChart.resize()
}

function handleResize() {
  if (trendChart) trendChart.resize()
  if (subjectChart) subjectChart.resize()
}

async function loadOverview() {
  loadingOverview.value = true
  try {
    const data = await getAdminStatsOverview()
    overview.value = data || {}
    trend.value = data && Array.isArray(data.trend) ? data.trend : []
  } catch (e) {
    overview.value = {}
    trend.value = []
  } finally {
    loadingOverview.value = false
    await nextTick()
    renderTrendChart()
  }
}

async function loadSubjectStats() {
  loadingSubjects.value = true
  try {
    const data = await getAdminStatsSubjects()
    subjectStats.value = Array.isArray(data) ? data : []
  } catch (e) {
    subjectStats.value = []
  } finally {
    loadingSubjects.value = false
    await nextTick()
    renderSubjectChart()
  }
}

function loadAll() {
  return Promise.all([loadOverview(), loadSubjectStats()])
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
  loadAll()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  disposeTrend()
  disposeSubject()
})
</script>

<style scoped>
.mr-4 {
  margin-right: 4px;
}

.stat-card {
  margin-bottom: 16px;
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  min-width: 0;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #1f2d3d;
  line-height: 1.2;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
}
</style>
