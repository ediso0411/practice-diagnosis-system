<template>
  <div class="home-page">
    <!-- 第一行：问候语 + 网站动态 -->
    <div class="home-top">
      <div class="greeting">
        <h2 class="greeting-title">{{ greeting }}，{{ auth.displayName || '同学' }}</h2>
        <div class="greeting-date">{{ dateText }}</div>
      </div>

      <div class="notice-panel" v-loading="loadingNotices">
        <div class="notice-panel-head">
          <span class="notice-panel-title">
            <el-icon><Bell /></el-icon>
            网站动态
          </span>
          <span v-if="notices.length" class="notice-panel-count">共 {{ notices.length }} 条</span>
        </div>
        <div v-if="topNotices.length" class="notice-rows">
          <div v-for="notice in topNotices" :key="notice.id" class="notice-row" @click="openNotice(notice)">
            <span class="notice-date">{{ formatNoticeDate(notice.createTime) }}</span>
            <span class="notice-row-title">{{ notice.title }}</span>
            <el-icon class="notice-row-arrow"><ArrowRight /></el-icon>
          </div>
        </div>
        <div v-else-if="!loadingNotices" class="notice-empty">暂无网站动态</div>
      </div>
    </div>

    <!-- 第二行：学习统计 -->
    <div class="stat-bar" v-loading="loadingRecords || loadingOverview">
      <div class="stat-cell">
        <span class="stat-label">今日记录</span>
        <span class="stat-value">{{ todayCount }}</span>
        <span class="stat-unit">题</span>
      </div>
      <div class="stat-cell">
        <span class="stat-label">累计做题</span>
        <span class="stat-value">{{ totalCount }}</span>
        <span class="stat-unit">题</span>
      </div>
      <div class="stat-cell">
        <span class="stat-label">活跃学习</span>
        <span class="stat-value">{{ activeDays }}</span>
        <span class="stat-unit">天</span>
      </div>
      <div class="stat-cell">
        <span class="stat-label">掌握进度</span>
        <span class="stat-value">{{ avgMasteryNumber }}</span>
        <span class="stat-unit">%</span>
      </div>
    </div>

    <!-- 第三行：快捷操作 -->
    <div class="action-row">
      <div class="action-card">
        <div class="action-info">
          <div class="action-title">继续练习</div>
          <div class="action-desc">随机抽题 / 按知识点练习</div>
        </div>
        <el-button type="primary" class="action-btn" @click="router.push('/practice')">
          开始练习 →
        </el-button>
      </div>
      <div class="action-card">
        <div class="action-info">
          <div class="action-title">考点巩固</div>
          <div class="action-desc">基于薄弱知识点的专项练习</div>
        </div>
        <el-button class="action-btn ghost-btn" @click="router.push('/diagnosis')">
          查看学习诊断
        </el-button>
      </div>
      <div class="action-card">
        <div class="action-info">
          <div class="action-title">错题复测</div>
          <div class="action-desc">回顾做错的题</div>
        </div>
        <el-button class="action-btn ghost-btn" @click="router.push('/wrong')">
          进入错题本
        </el-button>
      </div>
    </div>

    <!-- 第四行：学科掌握进度 + 最近练习 -->
    <div class="bottom-row">
      <div class="panel progress-panel" v-loading="loadingSubjects || loadingOverview">
        <div class="panel-head">
          <span class="panel-title">学科掌握进度</span>
          <span class="panel-sub">各学科平均掌握率 {{ avgMasteryText }}</span>
        </div>
        <div v-if="subjectCards.length" class="subject-grid">
          <div
            v-for="item in subjectCards"
            :key="item.id"
            class="subject-progress-card"
            @click="goDiagnosis(item.id)"
          >
            <div class="sp-head">
              <span class="sp-name">{{ item.name }}</span>
              <span class="sp-practiced">已练 {{ item.practicedCount }} 题</span>
            </div>
            <div class="sp-metrics">
              <span class="sp-metric">做题进度 <b>{{ item.progressText }}</b></span>
              <span class="sp-metric">掌握率 <b>{{ item.masteryText }}</b></span>
            </div>
            <div class="sp-bar">
              <div class="sp-bar-fill" :style="{ width: item.masteryPercent + '%' }"></div>
            </div>
            <div class="sp-stats">
              <span class="sp-stat is-good">掌握 <b>{{ item.goodCount }}</b></span>
              <span class="sp-stat is-weak">不熟 <b>{{ item.weakCount }}</b></span>
              <span class="sp-stat is-poor">不会 <b>{{ item.poorCount }}</b></span>
              <span class="sp-stat is-todo">未做 <b>{{ item.todoCount }}</b></span>
            </div>
          </div>
        </div>
        <el-empty v-else-if="!loadingSubjects" description="暂无可用学科" :image-size="80" />
      </div>

      <div class="panel recent-panel" v-loading="loadingRecords">
        <div class="panel-head">
          <span class="panel-title">最近练习</span>
          <span class="panel-more" @click="router.push('/records')">全部 →</span>
        </div>
        <div v-if="recentRecords.length" class="recent-list">
          <div v-for="record in recentRecords" :key="record.id" class="recent-item" @click="goResult(record)">
            <div class="recent-main">
              <div class="recent-subject">{{ record.subjectName || '练习' }}</div>
              <div class="recent-time">{{ record.submitTime }}</div>
            </div>
            <div class="recent-score">
              {{ formatScore(record.score) }}<span class="recent-total"> / {{ formatScore(record.totalScore) }}</span>
            </div>
          </div>
        </div>
        <div v-else-if="!loadingRecords" class="recent-empty">
          <el-empty description="还没有练习记录，快去开始第一次练习吧" :image-size="72">
            <el-button type="primary" @click="router.push('/practice')">开始练习</el-button>
          </el-empty>
        </div>
      </div>
    </div>

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="noticeDialogVisible" :title="activeNotice ? activeNotice.title : '公告详情'" width="560px">
      <div v-if="activeNotice" class="notice-detail">
        <div class="notice-detail-time">
          <el-icon><Clock /></el-icon>
          <span>{{ activeNotice.createTime }}</span>
        </div>
        <div class="notice-detail-content">{{ activeNotice.content }}</div>
      </div>
      <template #footer>
        <el-button type="primary" @click="noticeDialogVisible = false">我知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getSubjects, getNotices } from '@/api/basic'
import { getPracticeRecords } from '@/api/practice'
import { getDiagnosisOverview } from '@/api/diagnosis'
import { formatScore } from '@/utils/format'

const router = useRouter()
const auth = useAuthStore()

const subjects = ref([])
const notices = ref([])
const records = ref([])
const overviewMap = ref({})

const loadingSubjects = ref(false)
const loadingNotices = ref(false)
const loadingRecords = ref(false)
const loadingOverview = ref(false)

const noticeDialogVisible = ref(false)
const activeNotice = ref(null)

function pad2(n) {
  return String(n).padStart(2, '0')
}

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const dateText = computed(() => {
  const now = new Date()
  const weekdays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  return `${now.getMonth() + 1}月${now.getDate()}日${weekdays[now.getDay()]}`
})

const topNotices = computed(() => notices.value.slice(0, 3))

const submittedRecords = computed(() =>
  records.value.filter((record) => record.status === 'SUBMITTED')
)

const todayCount = computed(() => {
  const now = new Date()
  const today = `${now.getFullYear()}-${pad2(now.getMonth() + 1)}-${pad2(now.getDate())}`
  return submittedRecords.value
    .filter((record) => String(record.submitTime || '').slice(0, 10) === today)
    .reduce((sum, record) => sum + (Number(record.totalCount) || 0), 0)
})

const totalCount = computed(() =>
  submittedRecords.value.reduce((sum, record) => sum + (Number(record.totalCount) || 0), 0)
)

const activeDays = computed(() => {
  const days = new Set()
  submittedRecords.value.forEach((record) => {
    const day = String(record.submitTime || '').slice(0, 10)
    if (day) days.add(day)
  })
  return days.size
})

const avgMastery = computed(() => {
  const values = []
  subjects.value.forEach((subject) => {
    const overview = overviewMap.value[String(subject.id)]
    if (!overview) return
    const score = overview.masteryScore
    if (score === null || score === undefined || score === '') return
    const num = Number(score)
    if (Number.isNaN(num)) return
    values.push(num)
  })
  if (!values.length) return null
  return values.reduce((sum, value) => sum + value, 0) / values.length
})

const avgMasteryNumber = computed(() =>
  avgMastery.value === null ? '0.0' : avgMastery.value.toFixed(1)
)

const avgMasteryText = computed(() => `${avgMasteryNumber.value}%`)

const subjectCards = computed(() =>
  subjects.value.map((subject) => {
    const overview = overviewMap.value[String(subject.id)] || {}
    const kpList = Array.isArray(overview.kpList) ? overview.kpList : []
    const totalKp = kpList.length
    const answeredKp = kpList.filter((kp) => Number(kp.answerCount) > 0).length
    const progress = totalKp > 0 ? Math.round((answeredKp / totalKp) * 100) : 0
    const mastery =
      overview.masteryScore === null || overview.masteryScore === undefined
        ? 0
        : Number(overview.masteryScore) || 0
    const practicedCount = submittedRecords.value
      .filter((record) => String(record.subjectId) === String(subject.id))
      .reduce((sum, record) => sum + (Number(record.totalCount) || 0), 0)
    return {
      id: subject.id,
      name: subject.name,
      practicedCount,
      progressText: `${progress}%`,
      masteryText: `${Number.isInteger(mastery) ? mastery : mastery.toFixed(1)}%`,
      masteryPercent: Math.max(0, Math.min(100, mastery)),
      goodCount: kpList.filter((kp) => kp.status === 'GOOD').length,
      weakCount: kpList.filter((kp) => kp.status === 'WEAK').length,
      poorCount: kpList.filter((kp) => kp.status === 'INSUFFICIENT' && Number(kp.answerCount) > 0).length,
      todoCount: kpList.filter((kp) => !(Number(kp.answerCount) > 0)).length
    }
  })
)

const recentRecords = computed(() =>
  [...submittedRecords.value]
    .sort((a, b) => String(b.submitTime || '').localeCompare(String(a.submitTime || '')))
    .slice(0, 5)
)

function formatNoticeDate(value) {
  const str = String(value || '')
  const match = str.match(/^\d{4}-(\d{1,2})-(\d{1,2})/)
  if (!match) return str
  return `${match[1].padStart(2, '0')}.${match[2].padStart(2, '0')}`
}

function openNotice(notice) {
  activeNotice.value = notice
  noticeDialogVisible.value = true
}

function goDiagnosis(subjectId) {
  router.push({ path: '/diagnosis', query: { subjectId: String(subjectId) } })
}

function goResult(record) {
  router.push(`/practice/result/${record.id}`)
}

async function loadAll() {
  loadingNotices.value = true
  loadingRecords.value = true
  loadingSubjects.value = true

  const pNotices = getNotices()
    .then((data) => {
      notices.value = Array.isArray(data) ? data : []
    })
    .catch(() => {})
    .finally(() => {
      loadingNotices.value = false
    })

  const pRecords = getPracticeRecords({ pageNum: 1, pageSize: 100 })
    .then((data) => {
      records.value = data && Array.isArray(data.records) ? data.records : []
    })
    .catch(() => {})
    .finally(() => {
      loadingRecords.value = false
    })

  const pSubjects = getSubjects()
    .then(async (data) => {
      subjects.value = Array.isArray(data) ? data : []
      loadingSubjects.value = false
      if (!subjects.value.length) return
      loadingOverview.value = true
      try {
        const results = await Promise.all(
          subjects.value.map((subject) =>
            getDiagnosisOverview(subject.id)
              .then((overview) => [String(subject.id), overview])
              .catch(() => [String(subject.id), null])
          )
        )
        const map = {}
        results.forEach(([id, overview]) => {
          if (overview) map[id] = overview
        })
        overviewMap.value = map
      } finally {
        loadingOverview.value = false
      }
    })
    .catch(() => {
      loadingSubjects.value = false
    })

  await Promise.all([pNotices, pRecords, pSubjects])
}

onMounted(() => {
  loadAll()
})
</script>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* ---------- 第一行：问候 + 网站动态 ---------- */
.home-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  flex-wrap: wrap;
}

.greeting {
  padding-top: 4px;
}

.greeting-title {
  margin: 0 0 8px;
  font-size: 22px;
  font-weight: 700;
  color: #1f2d3d;
  letter-spacing: 0.3px;
}

.greeting-date {
  font-size: 13px;
  color: #909399;
}

.notice-panel {
  flex: 0 1 400px;
  min-width: 280px;
  background: #ffffff;
  border: 1px solid var(--app-border);
  border-radius: var(--app-card-radius);
  box-shadow: var(--app-card-shadow);
  padding: 12px 16px;
}

.notice-panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.notice-panel-title {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #606266;
}

.notice-panel-title .el-icon {
  color: var(--app-green);
}

.notice-panel-count {
  font-size: 12px;
  color: #a3ada7;
}

.notice-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 2px;
  border-bottom: 1px solid #f1f5f2;
  cursor: pointer;
  font-size: 13px;
}

.notice-row:last-child {
  border-bottom: none;
}

.notice-date {
  color: #909399;
  flex-shrink: 0;
  font-variant-numeric: tabular-nums;
}

.notice-row-title {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #303133;
}

.notice-row-arrow {
  color: #b8c2bc;
  flex-shrink: 0;
  transition: color 0.2s, transform 0.2s;
}

.notice-row:hover .notice-row-title {
  color: var(--app-green);
}

.notice-row:hover .notice-row-arrow {
  color: var(--app-green);
  transform: translateX(2px);
}

.notice-empty {
  padding: 10px 0 6px;
  font-size: 13px;
  color: #909399;
}

/* ---------- 第二行：统计条 ---------- */
.stat-bar {
  display: flex;
  align-items: center;
  padding: 18px 0;
  background: #ffffff;
  border: 1px solid var(--app-border);
  border-radius: var(--app-card-radius);
  box-shadow: var(--app-card-shadow);
}

.stat-cell {
  position: relative;
  flex: 1;
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 6px;
}

.stat-cell + .stat-cell::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 1px;
  height: 22px;
  background: #edf2ee;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #1f2d3d;
  line-height: 1;
}

.stat-unit {
  font-size: 13px;
  color: #909399;
}

/* ---------- 第三行：操作卡片 ---------- */
.action-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.action-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 18px 20px;
  background: #ffffff;
  border: 1px solid var(--app-border);
  border-radius: var(--app-card-radius);
  box-shadow: var(--app-card-shadow);
}

.action-info {
  min-width: 0;
}

.action-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 6px;
}

.action-desc {
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}

.action-btn {
  flex-shrink: 0;
  height: 36px;
  padding: 0 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
}

.ghost-btn {
  color: var(--app-green);
  border-color: var(--app-green);
  background: #ffffff;
}

.ghost-btn:hover {
  color: var(--app-green);
  border-color: var(--app-green);
  background: var(--app-green-soft);
}

/* ---------- 第四行：学科掌握进度 + 最近练习 ---------- */
.bottom-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 16px;
  align-items: start;
}

.panel {
  background: #ffffff;
  border: 1px solid var(--app-border);
  border-radius: var(--app-card-radius);
  box-shadow: var(--app-card-shadow);
  padding: 18px 20px;
  min-height: 160px;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
}

.panel-sub {
  font-size: 12px;
  color: #909399;
}

.panel-more {
  font-size: 12px;
  color: #909399;
  cursor: pointer;
  transition: color 0.2s;
}

.panel-more:hover {
  color: var(--app-green);
}

.subject-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.subject-progress-card {
  padding: 14px 16px;
  border: 1px solid #e9efeb;
  border-radius: 10px;
  background: #ffffff;
  cursor: pointer;
  transition: border-color 0.2s, box-shadow 0.2s, transform 0.2s;
}

.subject-progress-card:hover {
  border-color: #b7e3cd;
  box-shadow: 0 6px 16px rgba(16, 163, 90, 0.1);
  transform: translateY(-1px);
}

.sp-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 10px;
}

.sp-name {
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sp-practiced {
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
}

.sp-metrics {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 8px;
}

.sp-metric {
  font-size: 12px;
  color: #909399;
}

.sp-metric b {
  margin-left: 4px;
  font-size: 17px;
  font-weight: 700;
  color: #1f2d3d;
}

.sp-bar {
  height: 6px;
  border-radius: 999px;
  background: #edf3ef;
  overflow: hidden;
  margin-bottom: 12px;
}

.sp-bar-fill {
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, #10a35a 0%, #2fc27a 100%);
  transition: width 0.4s ease;
}

.sp-stats {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  flex-wrap: wrap;
  font-size: 12px;
}

.sp-stat {
  white-space: nowrap;
}

.sp-stat b {
  margin-left: 2px;
  font-weight: 700;
  font-size: 13px;
}

.sp-stat.is-good {
  color: #10a35a;
}

.sp-stat.is-weak {
  color: #f0a020;
}

.sp-stat.is-poor {
  color: #f56c6c;
}

.sp-stat.is-todo {
  color: #909399;
}

.recent-list {
  display: flex;
  flex-direction: column;
}

.recent-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 11px 6px;
  border-bottom: 1px solid #f1f5f2;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.recent-item:last-child {
  border-bottom: none;
}

.recent-item:hover {
  background: #f5faf7;
}

.recent-main {
  min-width: 0;
}

.recent-subject {
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 3px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.recent-time {
  font-size: 12px;
  color: #a3ada7;
  white-space: nowrap;
}

.recent-score {
  font-size: 16px;
  font-weight: 700;
  color: var(--app-green);
  white-space: nowrap;
}

.recent-total {
  font-size: 12px;
  font-weight: 400;
  color: #909399;
}

.recent-empty {
  padding: 6px 0;
}

/* ---------- 公告详情 ---------- */
.notice-detail-time {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #909399;
  margin-bottom: 12px;
}

.notice-detail-content {
  font-size: 14px;
  line-height: 1.8;
  color: #303133;
  white-space: pre-wrap;
  word-break: break-word;
  max-height: 60vh;
  overflow-y: auto;
}

@media (max-width: 1200px) {
  .bottom-row {
    grid-template-columns: minmax(0, 1fr);
  }
}

@media (max-width: 900px) {
  .action-row {
    grid-template-columns: minmax(0, 1fr);
  }

  .subject-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
