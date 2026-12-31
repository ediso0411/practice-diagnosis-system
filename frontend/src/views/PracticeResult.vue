<template>
  <div class="page" v-loading="loading" element-loading-text="正在加载练习结果...">
    <template v-if="result">
      <!-- 顶部成绩横幅 -->
      <div class="result-hero">
        <div class="hero-left">
          <div class="hero-title">
            <span>{{ result.subjectName }}</span>
            <el-tag :type="MODE_TAG_TYPES[result.mode] || 'info'" effect="dark" round size="small">
              {{ modeLabel(result.mode) }}
            </el-tag>
          </div>
          <div class="hero-sub">
            <span>交卷时间：{{ result.submitTime || '--' }}</span>
            <el-divider direction="vertical" />
            <span>开始时间：{{ result.startTime || '--' }}</span>
          </div>
        </div>
        <div class="hero-score">
          <span class="score-num">{{ formatScore(result.score) }}</span>
          <span class="score-total">/ {{ formatScore(result.totalScore) }} 分</span>
        </div>
      </div>

      <!-- 统计卡 -->
      <el-row :gutter="16">
        <el-col :xs="12" :sm="6">
          <el-card class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #409eff, #36cfc9)">
              <el-icon :size="22" color="#fff"><Trophy /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">得分 / 满分</div>
              <div class="stat-value">{{ formatScore(result.score) }} / {{ formatScore(result.totalScore) }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #67c23a, #95d475)">
              <el-icon :size="22" color="#fff"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">正确题数 / 总题数</div>
              <div class="stat-value">{{ result.correctCount ?? 0 }} / {{ result.totalCount ?? 0 }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #e6a23c, #f3c36b)">
              <el-icon :size="22" color="#fff"><Timer /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">用时</div>
              <div class="stat-value">{{ formatDuration(result.duration) }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #7c5cff, #b37feb)">
              <el-icon :size="22" color="#fff"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">练习模式</div>
              <div class="stat-value">{{ modeLabel(result.mode) }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 题目明细 -->
      <el-card>
        <template #header>
          <div class="flex-between detail-header">
            <span class="section-title" style="margin-bottom: 0">题目明细</span>
            <div class="detail-actions">
              <el-button @click="router.push('/practice')">
                <el-icon class="mr-4"><RefreshLeft /></el-icon>再来一组
              </el-button>
              <el-button type="primary" @click="goDiagnosis">
                <el-icon class="mr-4"><DataAnalysis /></el-icon>查看诊断报告
              </el-button>
            </div>
          </div>
        </template>

        <div v-for="(detail, idx) in details" :key="detail.itemId || idx" class="detail-item">
          <div class="detail-head">
            <span class="detail-no">第 {{ detail.sort || idx + 1 }} 题</span>
            <el-tag :type="TYPE_TAG_TYPES[detail.type] || 'info'" size="small" effect="light">
              {{ typeLabel(detail.type) }}
            </el-tag>
            <el-tag v-if="detail.isCorrect === 1" type="success" size="small" effect="light">
              <el-icon class="tag-icon"><CircleCheck /></el-icon>回答正确
            </el-tag>
            <el-tag v-else-if="Number(detail.score) > 0" type="warning" size="small" effect="light">
              <el-icon class="tag-icon"><Warning /></el-icon>部分得分 +{{ formatScore(detail.score) }} 分
            </el-tag>
            <el-tag v-else type="danger" size="small" effect="light">
              <el-icon class="tag-icon"><CircleClose /></el-icon>回答错误
            </el-tag>
            <span class="detail-meta">
              <span>得分 {{ formatScore(detail.score) }} 分</span>
              <span>用时 {{ Number(detail.spendTime) || 0 }} 秒</span>
            </span>
          </div>

          <div class="detail-content">{{ detail.content }}</div>

          <!-- 选择题选项 -->
          <div v-if="detail.type === 'SINGLE' || detail.type === 'MULTIPLE'" class="option-list">
            <div
              v-for="(opt, optIdx) in detail.options || []"
              :key="optIdx"
              class="option-line"
              :class="{
                'is-correct': isCorrectOption(detail, optIdx),
                'is-wrong': isUserOption(detail, optIdx) && !isCorrectOption(detail, optIdx)
              }"
            >
              <span class="option-letter">{{ letterAt(optIdx) }}.</span>
              <span class="option-text">{{ opt }}</span>
              <span class="option-tag">
                <el-tag v-if="isCorrectOption(detail, optIdx)" type="success" size="small" effect="light">正确答案</el-tag>
                <el-tag
                  v-if="isUserOption(detail, optIdx)"
                  :type="isCorrectOption(detail, optIdx) ? 'success' : 'danger'"
                  size="small"
                  effect="dark"
                >
                  你的答案
                </el-tag>
              </span>
            </div>
          </div>

          <!-- 判断 / 填空答案对比 -->
          <div v-else class="answer-compare">
            <div class="compare-item">
              <span class="compare-label">你的答案</span>
              <span
                class="compare-value"
                :class="detail.isCorrect === 1 ? 'text-success' : 'text-danger'"
              >
                {{ formatAnswerText(detail.type, detail.userAnswer) }}
              </span>
            </div>
            <div class="compare-item">
              <span class="compare-label">正确答案</span>
              <span class="compare-value text-success">{{ formatAnswerText(detail.type, detail.answer) }}</span>
            </div>
          </div>

          <div class="analysis-box">
            <span class="analysis-label">解析</span>
            <span class="pre-wrap">{{ detail.analysis || '暂无解析' }}</span>
          </div>
        </div>
      </el-card>
    </template>

    <el-result v-else-if="!loading" icon="error" title="结果加载失败" sub-title="练习结果不存在或尚未交卷">
      <template #extra>
        <el-button type="primary" @click="router.push('/records')">返回练习记录</el-button>
        <el-button @click="router.push('/practice')">重新练习</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPracticeResult } from '@/api/practice'
import { usePracticeStore } from '@/stores/practice'
import {
  TYPE_TAG_TYPES,
  MODE_TAG_TYPES,
  typeLabel,
  modeLabel,
  letterAt,
  formatDuration,
  formatScore,
  formatAnswerText
} from '@/utils/format'

const route = useRoute()
const router = useRouter()
const practiceStore = usePracticeStore()

const recordId = computed(() => route.params.recordId)
const loading = ref(true)
const result = ref(null)

const details = computed(() => (result.value && Array.isArray(result.value.details) ? result.value.details : []))

function answerLetters(value) {
  return String(value || '')
    .toUpperCase()
    .replace(/[^A-Z]/g, '')
}

function isCorrectOption(detail, optIdx) {
  return answerLetters(detail.answer).includes(letterAt(optIdx))
}

function isUserOption(detail, optIdx) {
  return answerLetters(detail.userAnswer).includes(letterAt(optIdx))
}

function goDiagnosis() {
  if (result.value && result.value.subjectId) {
    router.push({ path: '/diagnosis', query: { subjectId: String(result.value.subjectId) } })
  } else {
    router.push('/diagnosis')
  }
}

async function loadResult() {
  loading.value = true
  try {
    const data = await getPracticeResult(recordId.value)
    result.value = data || null
  } catch (e) {
    const cached = practiceStore.result
    if (cached && String(cached.recordId) === String(recordId.value)) {
      result.value = cached
    } else {
      result.value = null
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadResult()
})
</script>

<style scoped>
.result-hero {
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

.hero-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 10px;
}

.hero-sub {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.82);
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}

.hero-sub .el-divider {
  border-color: rgba(255, 255, 255, 0.35);
}

.hero-score {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.score-num {
  font-size: 46px;
  font-weight: 800;
  line-height: 1;
  letter-spacing: 1px;
}

.score-total {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.85);
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 18px;
}

.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  min-width: 0;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
  color: #1f2d3d;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.detail-header {
  flex-wrap: wrap;
  gap: 10px;
}

.detail-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.mr-4 {
  margin-right: 4px;
}

.detail-item {
  padding: 18px 0;
  border-bottom: 1px solid #f0f2f5;
}

.detail-item:first-child {
  padding-top: 4px;
}

.detail-item:last-child {
  border-bottom: none;
  padding-bottom: 4px;
}

.detail-head {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;
}

.detail-no {
  font-size: 15px;
  font-weight: 700;
  color: #1f2d3d;
}

.tag-icon {
  margin-right: 2px;
  vertical-align: -2px;
}

.detail-meta {
  margin-left: auto;
  display: flex;
  gap: 14px;
  font-size: 12px;
  color: #a8abb2;
}

.detail-content {
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
  white-space: pre-wrap;
  word-break: break-word;
}

.option-text {
  flex: 1;
  min-width: 0;
}

.answer-compare {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 12px;
}

.compare-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
}

.compare-label {
  display: inline-block;
  min-width: 68px;
  color: #909399;
}

.compare-value {
  font-weight: 600;
  word-break: break-word;
}
</style>
