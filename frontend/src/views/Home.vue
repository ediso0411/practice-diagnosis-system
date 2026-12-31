<template>
  <div class="page">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="welcome-text">
        <div class="welcome-title">你好，{{ auth.displayName }}！欢迎回来</div>
        <div class="welcome-sub">
          <span>{{ todayText }}</span>
          <el-divider direction="vertical" />
          <span>{{ auth.isAdmin ? '管理员' : '学习者' }}，坚持每日练习，稳步提升成绩</span>
        </div>
      </div>
      <div class="welcome-actions">
        <el-button type="primary" size="large" round @click="router.push('/practice')">
          <el-icon class="mr-4"><EditPen /></el-icon>开始练习
        </el-button>
        <el-button size="large" round class="ghost-btn" @click="router.push('/wrong')">
          <el-icon class="mr-4"><Collection /></el-icon>错题本
        </el-button>
        <el-button size="large" round class="ghost-btn" @click="router.push('/diagnosis')">
          <el-icon class="mr-4"><DataAnalysis /></el-icon>学情诊断
        </el-button>
      </div>
    </div>

    <el-row :gutter="16">
      <!-- 学科列表 -->
      <el-col :xs="24" :lg="16">
        <el-card class="block-card" v-loading="loadingSubjects">
          <template #header>
            <div class="flex-between">
              <span class="card-title">选择学科开始练习</span>
              <span class="text-muted card-hint">点击学科卡片即可进入练习</span>
            </div>
          </template>
          <div v-if="subjects.length" class="subject-grid">
            <div
              v-for="(subject, index) in subjects"
              :key="subject.id"
              class="subject-card"
              @click="goPractice(subject.id)"
            >
              <div class="subject-icon" :style="{ background: iconColors[index % iconColors.length] }">
                <el-icon :size="22" color="#ffffff"><Reading /></el-icon>
              </div>
              <div class="subject-info">
                <div class="subject-name">{{ subject.name }}</div>
                <div class="subject-desc">{{ subject.description || '暂无学科描述' }}</div>
              </div>
              <el-icon class="subject-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
          <el-empty v-else-if="!loadingSubjects" description="暂无可用学科" :image-size="80" />
        </el-card>
      </el-col>

      <!-- 公告 -->
      <el-col :xs="24" :lg="8">
        <el-card class="block-card" v-loading="loadingNotices">
          <template #header>
            <div class="flex-between">
              <span class="card-title">系统公告</span>
              <el-tag type="info" size="small" effect="plain">{{ notices.length }} 条</el-tag>
            </div>
          </template>
          <div v-if="notices.length" class="notice-list">
            <div v-for="notice in notices" :key="notice.id" class="notice-item">
              <div class="notice-head">
                <el-icon class="notice-icon"><Bell /></el-icon>
                <span class="notice-title">{{ notice.title }}</span>
              </div>
              <div class="notice-content">{{ notice.content }}</div>
              <div class="notice-time">
                <el-icon><Clock /></el-icon>
                <span>{{ notice.createTime }}</span>
              </div>
            </div>
          </div>
          <el-empty v-else-if="!loadingNotices" description="暂无公告" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 最近练习 -->
      <el-col :xs="24" :lg="13">
        <el-card class="block-card" v-loading="loadingRecords">
          <template #header>
            <div class="flex-between">
              <span class="card-title">最近练习</span>
              <el-button link type="primary" @click="router.push('/records')">
                查看全部<el-icon class="el-icon--right"><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <div v-if="records.length" class="record-list">
            <div v-for="record in records" :key="record.id" class="record-item" @click="goRecord(record)">
              <div class="record-main">
                <span class="record-subject">{{ record.subjectName }}</span>
                <el-tag :type="MODE_TAG_TYPES[record.mode] || 'info'" size="small" effect="light">
                  {{ modeLabel(record.mode) }}
                </el-tag>
                <el-tag :type="record.status === 'SUBMITTED' ? 'success' : 'warning'" size="small" effect="plain">
                  {{ record.status === 'SUBMITTED' ? '已提交' : '进行中' }}
                </el-tag>
              </div>
              <div class="record-meta">
                <span v-if="record.status === 'SUBMITTED'" class="record-score">
                  {{ formatScore(record.score) }} / {{ formatScore(record.totalScore) }} 分
                </span>
                <span v-else class="text-muted">共 {{ record.totalCount }} 题</span>
                <span class="text-muted">{{ record.startTime }}</span>
              </div>
            </div>
          </div>
          <el-empty v-else-if="!loadingRecords" description="还没有练习记录，快去开始第一次练习吧" :image-size="80">
            <el-button type="primary" @click="router.push('/practice')">开始练习</el-button>
          </el-empty>
        </el-card>
      </el-col>

      <!-- 学习趋势 -->
      <el-col :xs="24" :lg="11">
        <el-card class="block-card" v-loading="loadingTrend">
          <template #header>
            <div class="flex-between">
              <span class="card-title">学习趋势（最近 10 次）</span>
              <el-button link type="primary" @click="router.push('/diagnosis')">
                学情诊断<el-icon class="el-icon--right"><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <div v-if="trend.length" ref="trendChartRef" class="chart-box home-chart"></div>
          <div v-else-if="!loadingTrend" class="chart-empty">
            <el-empty description="暂无趋势数据，完成练习后即可查看得分率变化" :image-size="80" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { useAuthStore } from '@/stores/auth'
import { getSubjects, getNotices } from '@/api/basic'
import { getPracticeRecords } from '@/api/practice'
import { getDiagnosisTrend } from '@/api/diagnosis'
import { MODE_TAG_TYPES, modeLabel, formatScore } from '@/utils/format'

const router = useRouter()
const auth = useAuthStore()

const subjects = ref([])
const notices = ref([])
const records = ref([])
const trend = ref([])

const loadingSubjects = ref(false)
const loadingNotices = ref(false)
const loadingRecords = ref(false)
const loadingTrend = ref(false)

const trendChartRef = ref(null)
let trendChart = null

const iconColors = [
  'linear-gradient(135deg, #409eff, #36cfc9)',
  'linear-gradient(135deg, #7c5cff, #b37feb)',
  'linear-gradient(135deg, #ff9a5c, #ffbf6b)',
  'linear-gradient(135deg, #36cfc9, #52c41a)',
  'linear-gradient(135deg, #f759ab, #ff85c0)',
  'linear-gradient(135deg, #597ef7, #85a5ff)'
]

const todayText = computed(() => {
  const now = new Date()
  const weekdays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  return `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 ${weekdays[now.getDay()]}`
})

function goPractice(subjectId) {
  router.push({ path: '/practice', query: { subjectId: String(subjectId) } })
}

function goRecord(record) {
  if (record.status === 'SUBMITTED') {
    router.push(`/practice/result/${record.id}`)
  } else {
    router.push(`/practice/do/${record.id}`)
  }
}

function renderTrendChart() {
  if (!trendChartRef.value) return
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
  const xData = trend.value.map((item) => {
    const str = String(item.submitTime || '')
    return str.length >= 16 ? str.slice(5, 16) : str
  })
  const yData = trend.value.map((item) => (item.scoreRate === null || item.scoreRate === undefined ? 0 : Number(item.scoreRate)))
  trendChart.setOption(
    {
      tooltip: {
        trigger: 'axis',
        formatter: (params) => {
          const p = params[0]
          return `${p.name}<br/>得分率：<b>${p.value}%</b>`
        }
      },
      grid: { left: 40, right: 20, top: 30, bottom: 40 },
      xAxis: {
        type: 'category',
        data: xData,
        boundaryGap: false,
        axisLabel: { color: '#909399', fontSize: 11, rotate: xData.length > 6 ? 30 : 0 },
        axisLine: { lineStyle: { color: '#dcdfe6' } }
      },
      yAxis: {
        type: 'value',
        min: 0,
        max: 100,
        axisLabel: { color: '#909399', formatter: '{value}%' },
        splitLine: { lineStyle: { color: '#f0f2f5' } }
      },
      series: [
        {
          name: '得分率',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 7,
          data: yData,
          itemStyle: { color: '#409eff' },
          lineStyle: { width: 3, color: '#409eff' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.28)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.02)' }
            ])
          }
        }
      ]
    },
    true
  )
}

function handleResize() {
  if (trendChart) trendChart.resize()
}

async function loadAll() {
  loadingSubjects.value = true
  loadingNotices.value = true
  loadingRecords.value = true
  loadingTrend.value = true

  const pSubjects = getSubjects()
    .then((data) => {
      subjects.value = Array.isArray(data) ? data : []
    })
    .catch(() => {})
    .finally(() => {
      loadingSubjects.value = false
    })

  const pNotices = getNotices()
    .then((data) => {
      notices.value = Array.isArray(data) ? data : []
    })
    .catch(() => {})
    .finally(() => {
      loadingNotices.value = false
    })

  const pRecords = getPracticeRecords({ pageNum: 1, pageSize: 5 })
    .then((data) => {
      records.value = (data && Array.isArray(data.records) ? data.records : []).slice(0, 5)
    })
    .catch(() => {})
    .finally(() => {
      loadingRecords.value = false
    })

  const pTrend = getDiagnosisTrend({ limit: 10 })
    .then((data) => {
      trend.value = Array.isArray(data) ? data : []
    })
    .catch(() => {})
    .finally(() => {
      loadingTrend.value = false
    })

  await Promise.all([pSubjects, pNotices, pRecords, pTrend])
  await nextTick()
  if (trend.value.length) {
    renderTrendChart()
  }
}

onMounted(() => {
  loadAll()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (trendChart) {
    trendChart.dispose()
    trendChart = null
  }
})
</script>

<style scoped>
.welcome-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
  padding: 24px 28px;
  border-radius: 12px;
  background: linear-gradient(120deg, #2b5876 0%, #3a7bd5 55%, #409eff 100%);
  color: #ffffff;
  box-shadow: 0 6px 18px rgba(58, 123, 213, 0.25);
}

.welcome-title {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 8px;
}

.welcome-sub {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.82);
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}

.welcome-sub .el-divider {
  border-color: rgba(255, 255, 255, 0.35);
}

.welcome-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.ghost-btn {
  background: rgba(255, 255, 255, 0.16);
  border-color: rgba(255, 255, 255, 0.4);
  color: #ffffff;
}

.ghost-btn:hover {
  background: rgba(255, 255, 255, 0.28);
  border-color: rgba(255, 255, 255, 0.6);
  color: #ffffff;
}

.mr-4 {
  margin-right: 4px;
}

.block-card {
  margin-bottom: 16px;
}

.block-card :deep(.el-card__header) {
  padding: 14px 18px;
  border-bottom: 1px solid #f0f2f5;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
}

.card-hint {
  font-size: 12px;
}

.subject-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 14px;
}

.subject-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-radius: 10px;
  border: 1px solid #ebeef5;
  background: #ffffff;
  cursor: pointer;
  transition: all 0.2s ease;
}

.subject-card:hover {
  border-color: #b3d8ff;
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.16);
  transform: translateY(-2px);
}

.subject-icon {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.subject-info {
  flex: 1;
  min-width: 0;
}

.subject-name {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 4px;
}

.subject-desc {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.subject-arrow {
  color: #c0c4cc;
  flex-shrink: 0;
}

.subject-card:hover .subject-arrow {
  color: #409eff;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 340px;
  overflow-y: auto;
}

.notice-item {
  padding: 12px 14px;
  border-radius: 8px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
}

.notice-head {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
}

.notice-icon {
  color: #e6a23c;
  flex-shrink: 0;
}

.notice-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
  word-break: break-word;
}

.notice-content {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notice-time {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 8px;
  font-size: 12px;
  color: #a8abb2;
}

.record-list {
  display: flex;
  flex-direction: column;
}

.record-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 8px;
  border-bottom: 1px solid #f0f2f5;
  cursor: pointer;
  border-radius: 6px;
  transition: background-color 0.2s;
}

.record-item:last-child {
  border-bottom: none;
}

.record-item:hover {
  background-color: #f5f9ff;
}

.record-main {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.record-subject {
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
}

.record-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  white-space: nowrap;
}

.record-score {
  font-size: 14px;
  font-weight: 600;
  color: #409eff;
}

.home-chart {
  height: 260px;
}
</style>
