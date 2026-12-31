<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">学情诊断</h2>
        <div class="page-subtitle">基于练习作答数据，分析各知识点掌握情况并给出个性化学习建议</div>
      </div>
      <div class="header-actions">
        <el-select v-model="subjectId" placeholder="请选择学科" style="width: 180px" @change="handleSubjectChange">
          <el-option v-for="subject in subjects" :key="subject.id" :label="subject.name" :value="String(subject.id)" />
        </el-select>
        <el-button :loading="generating" :disabled="!subjectId" @click="handleGenerate">
          <el-icon class="mr-4"><Refresh /></el-icon>重新生成诊断报告
        </el-button>
        <el-button type="primary" :loading="recommending" :disabled="!subjectId" @click="handleRecommend">
          <el-icon class="mr-4"><Opportunity /></el-icon>推荐专项练习
        </el-button>
      </div>
    </div>

    <el-empty v-if="!loadingSubjects && subjects.length === 0" description="暂无学科数据，请联系管理员维护学科信息" />

    <template v-else>
      <!-- 概览统计卡 -->
      <el-row :gutter="16" v-loading="loadingOverview">
        <el-col :xs="12" :sm="12" :md="6">
          <el-card class="overview-card">
            <div class="overview-top">
              <span class="overview-label">总体掌握度</span>
              <div class="overview-icon" style="background: linear-gradient(135deg, #409eff, #36cfc9)">
                <el-icon :size="20" color="#fff"><DataAnalysis /></el-icon>
              </div>
            </div>
            <div class="overview-value">{{ formatPercent(ov.masteryScore) }}</div>
            <div class="overview-sub">{{ ov.subjectName || '--' }}</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6">
          <el-card class="overview-card">
            <div class="overview-top">
              <span class="overview-label">数据状态</span>
              <div class="overview-icon" :style="{ background: hasData ? 'linear-gradient(135deg, #67c23a, #95d475)' : 'linear-gradient(135deg, #909399, #c0c4cc)' }">
                <el-icon :size="20" color="#fff"><CircleCheck /></el-icon>
              </div>
            </div>
            <div class="overview-value small" :class="hasData ? 'text-success' : 'text-muted'">
              {{ hasData ? '数据充足' : '暂无足够数据' }}
            </div>
            <div class="overview-sub">知识点 {{ kpList.length }} 个 · 数据不足 {{ Number(ov.insufficientCount) || 0 }} 个</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6">
          <el-card class="overview-card">
            <div class="overview-top">
              <span class="overview-label">薄弱知识点</span>
              <div class="overview-icon" style="background: linear-gradient(135deg, #f56c6c, #f89898)">
                <el-icon :size="20" color="#fff"><Warning /></el-icon>
              </div>
            </div>
            <div class="overview-value">
              {{ weakPoints.length }}<span class="unit">个</span>
            </div>
            <div class="overview-sub">建议优先巩固薄弱知识点</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6">
          <el-card class="overview-card">
            <div class="overview-top">
              <span class="overview-label">报告时间</span>
              <div class="overview-icon" style="background: linear-gradient(135deg, #7c5cff, #b37feb)">
                <el-icon :size="20" color="#fff"><Clock /></el-icon>
              </div>
            </div>
            <div class="overview-value small">{{ ov.reportTime || '暂无报告' }}</div>
            <div class="overview-sub">历史诊断报告 {{ reports.length }} 份</div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 学习建议 -->
      <el-alert
        :title="hasData ? '学习建议' : '暂无足够数据'"
        :description="suggestionText"
        :type="hasData ? 'info' : 'warning'"
        :closable="false"
        show-icon
        class="suggestion-alert"
      />

      <el-row :gutter="16">
        <!-- 雷达图 -->
        <el-col :xs="24" :lg="12">
          <el-card v-loading="loadingOverview" class="chart-card">
            <template #header>
              <div class="flex-between">
                <span class="card-title">知识点掌握度雷达图</span>
                <el-tag type="info" size="small" effect="plain">{{ kpList.length }} 个知识点</el-tag>
              </div>
            </template>
            <div v-if="kpList.length" ref="radarChartRef" class="chart-box"></div>
            <div v-else class="chart-empty">
              <el-empty description="暂无知识点掌握度数据" :image-size="80" />
            </div>
          </el-card>
        </el-col>

        <!-- 薄弱知识点 -->
        <el-col :xs="24" :lg="12">
          <el-card v-loading="loadingOverview" class="chart-card">
            <template #header>
              <div class="flex-between">
                <span class="card-title">薄弱知识点</span>
                <el-tag :type="weakPoints.length ? 'danger' : 'success'" size="small" effect="light">
                  {{ weakPoints.length }} 个
                </el-tag>
              </div>
            </template>
            <el-table v-if="weakPoints.length" :data="weakPoints" height="320">
              <el-table-column prop="name" label="知识点" min-width="130" show-overflow-tooltip />
              <el-table-column label="掌握度" width="100" align="center">
                <template #default="{ row }">
                  <span class="text-danger strong">{{ formatPercent(row.mastery) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="answerCount" label="答题数" width="90" align="center" />
              <el-table-column prop="correctCount" label="正确数" width="90" align="center" />
            </el-table>
            <div v-else class="chart-empty">
              <el-empty description="暂无薄弱知识点" :image-size="80" />
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 知识点掌握度明细 -->
      <el-card v-loading="loadingOverview">
        <template #header>
          <div class="flex-between">
            <span class="card-title">知识点掌握度明细</span>
            <span class="text-muted card-hint">GOOD 良好 / WEAK 薄弱 / INSUFFICIENT 数据不足</span>
          </div>
        </template>
        <el-table v-if="kpList.length" :data="kpList" stripe>
          <el-table-column type="index" label="#" width="60" align="center" />
          <el-table-column prop="name" label="知识点" min-width="150" show-overflow-tooltip />
          <el-table-column label="掌握度" min-width="200">
            <template #default="{ row }">
              <div v-if="row.mastery !== null && row.mastery !== undefined" class="mastery-cell">
                <el-progress
                  :percentage="clampPercent(row.mastery)"
                  :stroke-width="10"
                  :show-text="false"
                  :color="masteryColor(row.status)"
                  class="mastery-progress"
                />
                <span class="mastery-num">{{ formatPercent(row.mastery) }}</span>
              </div>
              <span v-else class="text-muted">--</span>
            </template>
          </el-table-column>
          <el-table-column prop="answerCount" label="答题数" width="100" align="center" />
          <el-table-column prop="correctCount" label="正确数" width="100" align="center" />
          <el-table-column label="状态" width="110" align="center">
            <template #default="{ row }">
              <el-tag :type="KP_STATUS_TAG_TYPES[row.status] || 'info'" size="small" effect="light">
                {{ KP_STATUS_LABELS[row.status] || row.status || '-' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无知识点数据" :image-size="80" />
      </el-card>

      <!-- 学习趋势 -->
      <el-card v-loading="loadingTrend">
        <template #header>
          <div class="flex-between">
            <span class="card-title">学习趋势（最近 20 次练习得分率）</span>
            <el-tag type="info" size="small" effect="plain">{{ trend.length }} 条记录</el-tag>
          </div>
        </template>
        <div v-if="trend.length" ref="trendChartRef" class="chart-box"></div>
        <div v-else class="chart-empty">
          <el-empty description="暂无趋势数据，完成练习后即可查看得分率变化" :image-size="80" />
        </div>
      </el-card>

      <!-- 历史诊断报告 -->
      <el-card v-loading="loadingReports">
        <template #header>
          <div class="flex-between">
            <span class="card-title">历史诊断报告</span>
            <el-tag type="info" size="small" effect="plain">{{ reports.length }} 份</el-tag>
          </div>
        </template>
        <el-timeline v-if="reports.length">
          <el-timeline-item
            v-for="report in reports"
            :key="report.id"
            :timestamp="report.createTime"
            placement="top"
            type="primary"
          >
            <div class="report-item">
              <div class="report-head">
                <span class="report-subject">{{ report.subjectName }}</span>
                <el-tag type="primary" size="small" effect="light">
                  总体掌握度 {{ formatPercent(report.masteryScore) }}
                </el-tag>
                <el-tag
                  :type="report.weakPoints && report.weakPoints.length ? 'danger' : 'success'"
                  size="small"
                  effect="light"
                >
                  薄弱知识点 {{ report.weakPoints ? report.weakPoints.length : 0 }} 个
                </el-tag>
              </div>
              <div v-if="report.weakPoints && report.weakPoints.length" class="report-weak">
                薄弱知识点：{{ report.weakPoints.map((w) => w.name).join('、') }}
              </div>
              <div class="report-suggestion">{{ report.suggestion || '暂无建议' }}</div>
            </div>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无历史诊断报告，可点击「重新生成诊断报告」生成" :image-size="80" />
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getSubjects } from '@/api/basic'
import {
  getDiagnosisOverview,
  generateDiagnosis,
  getDiagnosisTrend,
  getDiagnosisReports,
  recommendPractice
} from '@/api/diagnosis'
import { usePracticeStore } from '@/stores/practice'
import {
  KP_STATUS_LABELS,
  KP_STATUS_TAG_TYPES,
  formatPercent,
  formatScore
} from '@/utils/format'

const route = useRoute()
const router = useRouter()
const practiceStore = usePracticeStore()

const subjects = ref([])
const subjectId = ref('')
const overview = ref(null)
const trend = ref([])
const reports = ref([])

const loadingSubjects = ref(true)
const loadingOverview = ref(false)
const loadingTrend = ref(false)
const loadingReports = ref(false)
const generating = ref(false)
const recommending = ref(false)

const radarChartRef = ref(null)
const trendChartRef = ref(null)
let radarChart = null
let trendChart = null

const ov = computed(() => overview.value || {})
const kpList = computed(() => (overview.value && Array.isArray(overview.value.kpList) ? overview.value.kpList : []))
const weakPoints = computed(() =>
  overview.value && Array.isArray(overview.value.weakPoints) ? overview.value.weakPoints : []
)
const hasData = computed(() => !!(overview.value && overview.value.hasData))
const suggestionText = computed(() => {
  if (overview.value && overview.value.suggestion) return overview.value.suggestion
  if (!hasData.value) return '暂无足够数据，请先完成一定数量的练习，系统将自动生成学情诊断建议。'
  return '当前各知识点掌握情况良好，建议继续保持练习节奏，巩固薄弱知识点。'
})

function clampPercent(value) {
  const n = Number(value)
  if (Number.isNaN(n)) return 0
  return Math.max(0, Math.min(100, n))
}

function masteryColor(status) {
  if (status === 'GOOD') return '#67c23a'
  if (status === 'WEAK') return '#f56c6c'
  return '#909399'
}

/* ---------------- 图表 ---------------- */
function disposeRadar() {
  if (radarChart) {
    radarChart.dispose()
    radarChart = null
  }
}

function disposeTrend() {
  if (trendChart) {
    trendChart.dispose()
    trendChart = null
  }
}

function renderRadar() {
  const list = kpList.value
  if (!radarChartRef.value || list.length === 0) {
    disposeRadar()
    return
  }
  if (!radarChart) {
    radarChart = echarts.init(radarChartRef.value)
  }
  const indicator = list.map((kp) => ({ name: kp.name || '-', max: 100 }))
  const values = list.map((kp) => (kp.mastery === null || kp.mastery === undefined ? 0 : Number(kp.mastery)))
  radarChart.setOption(
    {
      tooltip: {
        trigger: 'item',
        formatter: () => {
          const lines = list.map((kp, idx) => {
            const mastery = kp.mastery === null || kp.mastery === undefined ? '--' : `${Number(kp.mastery).toFixed(1)}%`
            return `${kp.name}：${mastery}`
          })
          return lines.join('<br/>')
        }
      },
      radar: {
        indicator,
        radius: '62%',
        center: ['50%', '54%'],
        axisName: { color: '#606266', fontSize: 12 },
        splitArea: { areaStyle: { color: ['rgba(64, 158, 255, 0.04)', 'rgba(64, 158, 255, 0.1)'] } },
        splitLine: { lineStyle: { color: '#e4e7ed' } },
        axisLine: { lineStyle: { color: '#e4e7ed' } }
      },
      series: [
        {
          type: 'radar',
          name: '知识点掌握度',
          symbolSize: 6,
          data: [
            {
              value: values,
              name: '掌握度',
              itemStyle: { color: '#409eff' },
              lineStyle: { color: '#409eff', width: 2 },
              areaStyle: { color: 'rgba(64, 158, 255, 0.3)' }
            }
          ]
        }
      ]
    },
    true
  )
  radarChart.resize()
}

function renderTrend() {
  const list = trend.value
  if (!trendChartRef.value || list.length === 0) {
    disposeTrend()
    return
  }
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
  const xData = list.map((item) => String(item.submitTime || ''))
  const yData = list.map((item) =>
    item.scoreRate === null || item.scoreRate === undefined ? 0 : Number(item.scoreRate)
  )
  trendChart.setOption(
    {
      tooltip: {
        trigger: 'axis',
        formatter: (params) => {
          const idx = params && params.length ? params[0].dataIndex : 0
          const item = list[idx] || {}
          const rate =
            item.scoreRate === null || item.scoreRate === undefined ? '--' : `${Number(item.scoreRate).toFixed(1)}%`
          return `${item.submitTime || ''}<br/>得分：${formatScore(item.score)} / ${formatScore(item.totalScore)}<br/>得分率：<b>${rate}</b>`
        }
      },
      grid: { left: 50, right: 24, top: 30, bottom: 54 },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: xData,
        axisLabel: {
          color: '#909399',
          fontSize: 11,
          formatter: (val) => {
            const str = String(val)
            return str.length >= 16 ? str.slice(5, 16) : str
          }
        },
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
          itemStyle: { color: '#67c23a' },
          lineStyle: { color: '#67c23a', width: 3 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(103, 194, 58, 0.28)' },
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

function handleResize() {
  if (radarChart) radarChart.resize()
  if (trendChart) trendChart.resize()
}

/* ---------------- 数据加载 ---------------- */
async function loadOverview() {
  if (!subjectId.value) {
    overview.value = null
    disposeRadar()
    return
  }
  loadingOverview.value = true
  try {
    const data = await getDiagnosisOverview(subjectId.value)
    overview.value = data || null
  } catch (e) {
    overview.value = null
  } finally {
    loadingOverview.value = false
    await nextTick()
    renderRadar()
  }
}

async function loadTrend() {
  if (!subjectId.value) {
    trend.value = []
    disposeTrend()
    return
  }
  loadingTrend.value = true
  try {
    const data = await getDiagnosisTrend({ subjectId: subjectId.value, limit: 20 })
    trend.value = Array.isArray(data) ? data : []
  } catch (e) {
    trend.value = []
  } finally {
    loadingTrend.value = false
    await nextTick()
    renderTrend()
  }
}

async function loadReports() {
  if (!subjectId.value) {
    reports.value = []
    return
  }
  loadingReports.value = true
  try {
    const data = await getDiagnosisReports(subjectId.value)
    reports.value = Array.isArray(data) ? data : []
  } catch (e) {
    reports.value = []
  } finally {
    loadingReports.value = false
  }
}

function loadAll() {
  return Promise.all([loadOverview(), loadTrend(), loadReports()])
}

function handleSubjectChange() {
  loadAll()
}

async function loadSubjects() {
  loadingSubjects.value = true
  try {
    const data = await getSubjects()
    subjects.value = Array.isArray(data) ? data : []
    const querySubjectId = route.query.subjectId ? String(route.query.subjectId) : ''
    if (querySubjectId && subjects.value.some((item) => String(item.id) === querySubjectId)) {
      subjectId.value = querySubjectId
    } else if (subjects.value.length > 0) {
      subjectId.value = String(subjects.value[0].id)
    } else {
      subjectId.value = ''
    }
  } catch (e) {
    subjects.value = []
    subjectId.value = ''
  } finally {
    loadingSubjects.value = false
  }
  if (subjectId.value) {
    await loadAll()
  }
}

async function handleGenerate() {
  if (!subjectId.value || generating.value) return
  generating.value = true
  try {
    const data = await generateDiagnosis(subjectId.value)
    if (data) {
      overview.value = data
    } else {
      await loadOverview()
      return
    }
    ElMessage.success('诊断报告已重新生成')
    await nextTick()
    renderRadar()
    loadReports()
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  } finally {
    generating.value = false
  }
}

async function handleRecommend() {
  if (!subjectId.value || recommending.value) return
  recommending.value = true
  try {
    const data = await recommendPractice({ subjectId: subjectId.value, count: 10 })
    if (data && data.recordId) {
      practiceStore.setCurrent(data)
      ElMessage.success('已为你生成推荐专项练习，开始答题吧')
      router.push(`/practice/do/${data.recordId}`)
    }
  } catch (e) {
    // 无薄弱知识点等错误提示已由响应拦截器统一处理
  } finally {
    recommending.value = false
  }
}

watch(
  () => route.query.subjectId,
  (val) => {
    if (!val) return
    const target = String(val)
    if (target !== subjectId.value && subjects.value.some((item) => String(item.id) === target)) {
      subjectId.value = target
      loadAll()
    }
  }
)

onMounted(async () => {
  window.addEventListener('resize', handleResize)
  await loadSubjects()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  disposeRadar()
  disposeTrend()
})
</script>

<style scoped>
.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.mr-4 {
  margin-right: 4px;
}

.overview-card {
  margin-bottom: 16px;
}

.overview-card :deep(.el-card__body) {
  padding: 18px;
}

.overview-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.overview-label {
  font-size: 13px;
  color: #909399;
}

.overview-icon {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.overview-value {
  font-size: 30px;
  font-weight: 700;
  color: #1f2d3d;
  line-height: 1.2;
  margin-bottom: 6px;
  word-break: break-all;
}

.overview-value.small {
  font-size: 18px;
  line-height: 1.5;
}

.unit {
  font-size: 14px;
  font-weight: 500;
  color: #909399;
  margin-left: 4px;
}

.overview-sub {
  font-size: 12px;
  color: #a8abb2;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.suggestion-alert {
  border-radius: 10px;
}

.suggestion-alert :deep(.el-alert__description) {
  margin-top: 4px;
  line-height: 1.7;
}

.chart-card {
  margin-bottom: 16px;
}

.chart-card :deep(.el-card__header) {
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

.strong {
  font-weight: 600;
}

.mastery-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.mastery-progress {
  flex: 1;
  min-width: 80px;
}

.mastery-num {
  width: 52px;
  text-align: right;
  font-size: 13px;
  color: #606266;
  font-weight: 600;
}

.report-item {
  padding: 4px 0 2px;
}

.report-head {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 8px;
}

.report-subject {
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
}

.report-weak {
  font-size: 13px;
  color: #f56c6c;
  margin-bottom: 6px;
  line-height: 1.6;
}

.report-suggestion {
  font-size: 13px;
  color: #606266;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
