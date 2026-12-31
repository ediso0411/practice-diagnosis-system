<template>
  <div class="page practice-do" v-loading="loading" element-loading-text="正在加载练习...">
    <template v-if="practice && currentItem">
      <!-- 顶部信息条 -->
      <div class="do-header">
        <div class="do-header-left">
          <el-button text @click="goRecords">
            <el-icon><ArrowLeft /></el-icon>返回记录
          </el-button>
          <el-divider direction="vertical" />
          <span class="do-subject">{{ practice.subjectName }}</span>
          <el-tag :type="MODE_TAG_TYPES[practice.mode] || 'info'" size="small" effect="light">
            {{ modeLabel(practice.mode) }}
          </el-tag>
          <el-tag type="info" size="small" effect="plain">
            共 {{ items.length }} 题 · 满分 {{ formatScore(practice.totalScore) }} 分
          </el-tag>
        </div>
        <div class="do-header-right">
          <el-tag type="success" size="small" effect="plain">已答 {{ answeredCount }} / {{ items.length }}</el-tag>
        </div>
      </div>

      <el-row :gutter="16">
        <!-- 左侧题目区 -->
        <el-col :xs="24" :md="17">
          <el-card class="question-card">
            <div class="question-head">
              <div class="question-no">
                <span class="q-index">{{ currentIndex + 1 }}</span>
                <span class="q-total">/ {{ items.length }}</span>
              </div>
              <el-tag :type="TYPE_TAG_TYPES[currentItem.type] || 'info'" effect="light">
                {{ typeLabel(currentItem.type) }}
              </el-tag>
              <span class="q-hint">{{ typeHint }}</span>
            </div>

            <div class="question-content">{{ currentItem.content }}</div>

            <div class="question-answer">
              <!-- 单选题 -->
              <el-radio-group
                v-if="currentItem.type === 'SINGLE'"
                :model-value="answerState[String(currentItem.id)]"
                class="choice-group"
                @change="onChoiceChange"
              >
                <el-radio
                  v-for="(opt, idx) in currentItem.options || []"
                  :key="idx"
                  :value="letterAt(idx)"
                  class="choice-item"
                >
                  <span class="choice-text">
                    <b class="choice-letter">{{ letterAt(idx) }}.</b>
                    {{ opt }}
                  </span>
                </el-radio>
              </el-radio-group>

              <!-- 多选题 -->
              <el-checkbox-group
                v-else-if="currentItem.type === 'MULTIPLE'"
                :model-value="answerState[String(currentItem.id)]"
                class="choice-group"
                @change="onChoiceChange"
              >
                <el-checkbox
                  v-for="(opt, idx) in currentItem.options || []"
                  :key="idx"
                  :value="letterAt(idx)"
                  class="choice-item"
                >
                  <span class="choice-text">
                    <b class="choice-letter">{{ letterAt(idx) }}.</b>
                    {{ opt }}
                  </span>
                </el-checkbox>
              </el-checkbox-group>

              <!-- 判断题 -->
              <el-radio-group
                v-else-if="currentItem.type === 'JUDGE'"
                :model-value="answerState[String(currentItem.id)]"
                class="judge-group"
                @change="onChoiceChange"
              >
                <el-radio-button value="对" size="large">对</el-radio-button>
                <el-radio-button value="错" size="large">错</el-radio-button>
              </el-radio-group>

              <!-- 填空题 -->
              <el-input
                v-else-if="currentItem.type === 'FILL'"
                :model-value="answerState[String(currentItem.id)]"
                size="large"
                placeholder="请输入答案"
                maxlength="200"
                clearable
                class="fill-input"
                @update:model-value="onFillInput"
              />
            </div>

            <div class="question-footer">
              <el-button :disabled="currentIndex === 0" @click="prevQuestion">
                <el-icon><ArrowLeft /></el-icon>上一题
              </el-button>
              <el-button v-if="currentIndex < items.length - 1" type="primary" plain @click="nextQuestion">
                下一题<el-icon class="el-icon--right"><ArrowRight /></el-icon>
              </el-button>
              <el-button v-else type="primary" @click="handleSubmitClick">交卷</el-button>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧答题卡 -->
        <el-col :xs="24" :md="7">
          <el-card class="side-card">
            <div class="countdown" :class="{ danger: timeDanger }">
              <el-icon :size="20"><Timer /></el-icon>
              <span class="countdown-label">剩余时间</span>
              <span class="countdown-time">{{ formatDuration(remaining) }}</span>
            </div>

            <div class="progress-row">
              <span>答题进度</span>
              <span>{{ answeredCount }} / {{ items.length }}</span>
            </div>
            <el-progress
              :percentage="progressPercent"
              :stroke-width="8"
              :show-text="false"
              :status="progressPercent === 100 ? 'success' : ''"
            />

            <el-divider />

            <div class="sheet-title">答题卡</div>
            <div class="answer-sheet">
              <button
                v-for="(item, idx) in items"
                :key="item.id"
                type="button"
                class="sheet-cell"
                :class="{ 'is-current': idx === currentIndex, 'is-answered': itemAnswered(item) }"
                @click="goTo(idx)"
              >
                {{ idx + 1 }}
              </button>
            </div>
            <div class="sheet-legend">
              <span><i class="dot current"></i>当前</span>
              <span><i class="dot answered"></i>已答</span>
              <span><i class="dot"></i>未答</span>
            </div>

            <el-divider />

            <el-button type="primary" size="large" class="submit-btn" :loading="submitting" @click="handleSubmitClick">
              交 卷
            </el-button>
            <div class="save-tip">
              <el-icon><CircleCheck /></el-icon>
              <span>作答后答案会自动暂存</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <el-result
      v-else-if="!loading && loadError"
      icon="error"
      title="练习加载失败"
      sub-title="练习不存在、无权访问或已失效"
    >
      <template #extra>
        <el-button type="primary" @click="router.push('/records')">返回练习记录</el-button>
        <el-button @click="loadPractice">重新加载</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPractice, savePracticeAnswer, submitPractice, getPracticeResult } from '@/api/practice'
import { usePracticeStore } from '@/stores/practice'
import {
  TYPE_TAG_TYPES,
  MODE_TAG_TYPES,
  typeLabel,
  modeLabel,
  letterAt,
  formatDuration,
  formatScore,
  parseDateTime,
  hasAnswer
} from '@/utils/format'

const route = useRoute()
const router = useRouter()
const practiceStore = usePracticeStore()

const recordId = computed(() => route.params.recordId)

const loading = ref(true)
const loadError = ref(false)
const practice = ref(null)
const currentIndex = ref(0)
const remaining = ref(0)
const submitting = ref(false)

// 每题作答状态：itemId -> string（单选/判断/填空）或 string[]（多选）
const answerState = reactive({})
// 每题累计作答时长（秒）
const spendMap = reactive({})
// 最近一次已提交到后端的答案 / 时长，避免重复请求
const savedAnswer = reactive({})
const savedSpend = reactive({})

let timer = null
let enterAt = Date.now()
let submitted = false
let lastAutoAttempt = 0
let timerEnabled = false
const saveTimers = new Map()

const items = computed(() => (practice.value && Array.isArray(practice.value.items) ? practice.value.items : []))
const currentItem = computed(() => items.value[currentIndex.value] || null)

const typeHint = computed(() => {
  const type = currentItem.value ? currentItem.value.type : ''
  if (type === 'SINGLE') return '请选择一个正确答案'
  if (type === 'MULTIPLE') return '请选择所有正确答案（漏选得一半分，错选不得分）'
  if (type === 'JUDGE') return '请判断正误'
  if (type === 'FILL') return '请在下方输入答案'
  return ''
})

const answeredCount = computed(() => items.value.filter((item) => itemAnswered(item)).length)
const unansweredCount = computed(() => items.value.length - answeredCount.value)
const progressPercent = computed(() => {
  if (items.value.length === 0) return 0
  return Math.round((answeredCount.value / items.value.length) * 100)
})
const timeDanger = computed(() => timerEnabled && remaining.value <= 60)

function itemAnswered(item) {
  if (!item) return false
  return hasAnswer(answerState[String(item.id)])
}

/** 将本地答案状态转换为提交给后端的字符串 */
function currentAnswerString(item) {
  if (!item) return ''
  const val = answerState[String(item.id)]
  if (item.type === 'MULTIPLE') {
    const arr = Array.isArray(val) ? val.slice() : []
    return arr
      .map((v) => String(v).toUpperCase())
      .sort()
      .join('')
  }
  if (val === null || val === undefined) return ''
  return String(val)
}

/** 把当前题已停留的秒数累加到 spendMap */
function flushSpend() {
  const item = currentItem.value
  if (!item) return
  const id = String(item.id)
  const now = Date.now()
  const sec = Math.floor((now - enterAt) / 1000)
  if (sec > 0) {
    spendMap[id] = (spendMap[id] || 0) + sec
    enterAt = now
  }
}

/** 暂存单题答案（答案或耗时变化时才发送请求） */
function sendAnswer(item, force = false) {
  if (!item || !practice.value) return Promise.resolve()
  const id = String(item.id)
  flushSpend()
  const userAnswer = currentAnswerString(item)
  const spend = spendMap[id] || 0
  if (!force && savedAnswer[id] === userAnswer && savedSpend[id] === spend) {
    return Promise.resolve()
  }
  savedAnswer[id] = userAnswer
  savedSpend[id] = spend
  return savePracticeAnswer(recordId.value, {
    itemId: id,
    userAnswer,
    spendTime: spend
  }).catch(() => {
    // 保存失败：重置标记，下一次变更或切题时会重试
    savedAnswer[id] = null
  })
}

function cancelSaveTimer(id) {
  if (saveTimers.has(id)) {
    clearTimeout(saveTimers.get(id))
    saveTimers.delete(id)
  }
}

function scheduleSave(item) {
  if (!item) return
  const id = String(item.id)
  cancelSaveTimer(id)
  saveTimers.set(id, setTimeout(() => {
    saveTimers.delete(id)
    sendAnswer(item)
  }, 500))
}

function clearAllSaveTimers() {
  saveTimers.forEach((t) => clearTimeout(t))
  saveTimers.clear()
}

function onChoiceChange(val) {
  const item = currentItem.value
  if (!item) return
  const id = String(item.id)
  answerState[id] = val
  cancelSaveTimer(id)
  sendAnswer(item)
}

function onFillInput(val) {
  const item = currentItem.value
  if (!item) return
  const id = String(item.id)
  answerState[id] = val
  scheduleSave(item)
}

function goTo(index) {
  if (index < 0 || index >= items.value.length || index === currentIndex.value) return
  const prev = currentItem.value
  if (prev) {
    cancelSaveTimer(String(prev.id))
    sendAnswer(prev)
  }
  currentIndex.value = index
  enterAt = Date.now()
}

function prevQuestion() {
  goTo(currentIndex.value - 1)
}

function nextQuestion() {
  goTo(currentIndex.value + 1)
}

function goRecords() {
  ElMessageBox.confirm('离开后当前作答进度会保留，可在「练习记录」中继续答题。确定离开吗？', '提示', {
    confirmButtonText: '确定离开',
    cancelButtonText: '继续答题',
    type: 'warning'
  })
    .then(() => {
      const cur = currentItem.value
      if (cur) {
        cancelSaveTimer(String(cur.id))
        sendAnswer(cur)
      }
      router.push('/records')
    })
    .catch(() => {})
}

function stopTimer() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

function handleTick() {
  if (remaining.value > 0) {
    remaining.value -= 1
  }
  if (remaining.value <= 0 && !submitted && !submitting.value) {
    const now = Date.now()
    if (now - lastAutoAttempt > 5000) {
      lastAutoAttempt = now
      doSubmit(true)
    }
  }
}

function startTimerIfNeeded() {
  stopTimer()
  if (!timerEnabled) return
  timer = setInterval(handleTick, 1000)
}

function initFromPractice(data) {
  practice.value = data
  const list = Array.isArray(data.items) ? data.items : []
  list.forEach((item) => {
    const id = String(item.id)
    spendMap[id] = Number(item.spendTime) || 0
    savedSpend[id] = Number(item.spendTime) || 0
    savedAnswer[id] = item.userAnswer || ''
    if (item.type === 'MULTIPLE') {
      answerState[id] = item.userAnswer
        ? String(item.userAnswer)
            .toUpperCase()
            .replace(/[^A-Z]/g, '')
            .split('')
        : []
    } else {
      answerState[id] = item.userAnswer || ''
    }
  })
  // 默认定位到第一道未作答的题目
  const firstUnanswered = list.findIndex((item) => !itemAnswered(item))
  currentIndex.value = firstUnanswered >= 0 ? firstUnanswered : 0

  const duration = Number(data.duration) || 0
  timerEnabled = duration > 0
  if (timerEnabled) {
    const start = parseDateTime(data.startTime)
    if (start) {
      const elapsed = Math.floor((Date.now() - start.getTime()) / 1000)
      remaining.value = Math.min(duration, Math.max(0, duration - elapsed))
    } else {
      remaining.value = duration
    }
  } else {
    remaining.value = 0
  }
}

async function loadPractice() {
  loading.value = true
  loadError.value = false
  submitted = false
  try {
    const data = await getPractice(recordId.value)
    if (!data) {
      loadError.value = true
      return
    }
    if (data.status === 'SUBMITTED') {
      router.replace(`/practice/result/${recordId.value}`)
      return
    }
    if (!Array.isArray(data.items) || data.items.length === 0) {
      loadError.value = true
      return
    }
    initFromPractice(data)
    enterAt = Date.now()
    lastAutoAttempt = 0
    startTimerIfNeeded()
  } catch (e) {
    loadError.value = true
  } finally {
    loading.value = false
  }
}

async function doSubmit(auto = false) {
  if (submitting.value || submitted.value) return
  submitting.value = true
  try {
    const cur = currentItem.value
    if (cur) {
      cancelSaveTimer(String(cur.id))
      await sendAnswer(cur, true)
    }
    const res = await submitPractice(recordId.value)
    submitted = true
    stopTimer()
    clearAllSaveTimers()
    if (res) {
      practiceStore.setResult(res)
    }
    ElMessage.success(auto ? '时间到，已自动交卷' : '交卷成功')
    router.replace(`/practice/result/${recordId.value}`)
  } catch (e) {
    if (auto) {
      // 自动交卷失败（可能已交卷），尝试直接获取结果页
      try {
        const result = await getPracticeResult(recordId.value)
        if (result) {
          submitted = true
          stopTimer()
          clearAllSaveTimers()
          practiceStore.setResult(result)
          router.replace(`/practice/result/${recordId.value}`)
          return
        }
      } catch (err) {
        // 忽略，稍后重试
      }
    }
    submitting.value = false
  }
}

function handleSubmitClick() {
  if (submitting.value || submitted.value) return
  const unanswered = unansweredCount.value
  const message = unanswered > 0
    ? `还有 ${unanswered} 题未作答，确认交卷吗？`
    : '所有题目均已作答，确认交卷吗？'
  ElMessageBox.confirm(message, '交卷确认', {
    confirmButtonText: '确认交卷',
    cancelButtonText: '再检查一下',
    type: unanswered > 0 ? 'warning' : 'info'
  })
    .then(() => {
      doSubmit(false)
    })
    .catch(() => {})
}

onMounted(() => {
  loadPractice()
})

onBeforeUnmount(() => {
  stopTimer()
  clearAllSaveTimers()
})
</script>

<style scoped>
.practice-do {
  min-height: 300px;
}

.do-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
  padding: 12px 16px;
  background: #ffffff;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(31, 45, 61, 0.06);
}

.do-header-left {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.do-subject {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
}

.question-card {
  min-height: 460px;
  display: flex;
  flex-direction: column;
}

.question-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.question-head {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  padding-bottom: 14px;
  border-bottom: 1px solid #f0f2f5;
}

.question-no {
  display: flex;
  align-items: baseline;
  gap: 2px;
  color: var(--el-color-primary);
}

.q-index {
  font-size: 26px;
  font-weight: 700;
  line-height: 1;
}

.q-total {
  font-size: 14px;
  color: #909399;
}

.q-hint {
  margin-left: auto;
  font-size: 12px;
  color: #a8abb2;
}

.question-content {
  margin: 20px 0 22px;
  font-size: 16px;
  line-height: 1.8;
  color: #1f2d3d;
  white-space: pre-wrap;
  word-break: break-word;
}

.question-answer {
  flex: 1;
}

.choice-group {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 10px;
  width: 100%;
}

.choice-item {
  margin-right: 0;
  height: auto;
  padding: 12px 14px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  background: #fafbfc;
  white-space: normal;
  transition: all 0.2s ease;
  align-items: flex-start;
}

.choice-item:hover {
  border-color: #b7e3cd;
  background: #f5fbf8;
}

.choice-item.is-checked {
  border-color: var(--el-color-primary);
  background: #e7f6ef;
}

.choice-item :deep(.el-radio__input),
.choice-item :deep(.el-checkbox__input) {
  margin-top: 4px;
}

.choice-item :deep(.el-radio__label),
.choice-item :deep(.el-checkbox__label) {
  white-space: normal;
  word-break: break-word;
  line-height: 1.7;
  color: #303133;
  font-size: 15px;
  font-weight: normal;
  padding-left: 8px;
}

.choice-text {
  display: inline-block;
}

.choice-letter {
  color: var(--el-color-primary);
  margin-right: 4px;
}

.judge-group {
  display: flex;
  gap: 16px;
}

.judge-group :deep(.el-radio-button__inner) {
  padding: 12px 40px;
  font-size: 15px;
}

.fill-input {
  max-width: 520px;
}

.question-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 28px;
  padding-top: 18px;
  border-top: 1px solid #f0f2f5;
}

.side-card {
  position: sticky;
  top: 0;
}

.countdown {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 14px;
  border-radius: 10px;
  background: linear-gradient(120deg, #e7f6ef 0%, #f0faf5 100%);
  color: var(--el-color-primary);
  margin-bottom: 16px;
}

.countdown.danger {
  background: #fef0f0;
  color: #f56c6c;
}

.countdown-label {
  font-size: 13px;
}

.countdown-time {
  margin-left: auto;
  font-size: 24px;
  font-weight: 700;
  font-family: Consolas, Monaco, 'Courier New', monospace;
  letter-spacing: 1px;
}

.progress-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
}

.sheet-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 12px;
}

.answer-sheet {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
}

.sheet-cell {
  height: 38px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
  background: #ffffff;
  color: #606266;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.15s ease;
  outline: none;
}

.sheet-cell:hover {
  border-color: var(--el-color-primary);
  color: var(--el-color-primary);
}

.sheet-cell.is-answered {
  background: #e7f6ef;
  border-color: #b7e3cd;
  color: var(--el-color-primary);
  font-weight: 600;
}

.sheet-cell.is-current {
  background: var(--el-color-primary);
  border-color: var(--el-color-primary);
  color: #ffffff;
  font-weight: 600;
  box-shadow: 0 3px 8px rgba(16, 163, 90, 0.35);
}

.sheet-legend {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 12px;
  font-size: 12px;
  color: #909399;
}

.sheet-legend span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.dot {
  display: inline-block;
  width: 12px;
  height: 12px;
  border-radius: 3px;
  border: 1px solid #dcdfe6;
  background: #ffffff;
}

.dot.answered {
  background: #e7f6ef;
  border-color: #b7e3cd;
}

.dot.current {
  background: var(--el-color-primary);
  border-color: var(--el-color-primary);
}

.submit-btn {
  width: 100%;
  letter-spacing: 4px;
  font-weight: 600;
}

.save-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  margin-top: 10px;
  font-size: 12px;
  color: #a8abb2;
}

@media (max-width: 992px) {
  .side-card {
    position: static;
    margin-top: 16px;
  }
}
</style>
