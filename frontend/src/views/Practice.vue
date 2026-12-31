<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">在线练习</h2>
        <div class="page-subtitle">选择学科、知识点与难度，系统将随机抽取题目生成练习</div>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="15">
        <el-card v-loading="loadingSubjects">
          <template #header>
            <span class="section-title" style="margin-bottom: 0">练习设置</span>
          </template>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="96px" size="large">
            <el-form-item label="学科" prop="subjectId">
              <el-select
                v-model="form.subjectId"
                placeholder="请选择学科"
                class="full-width"
                :loading="loadingSubjects"
                @change="handleSubjectChange"
              >
                <el-option v-for="subject in subjects" :key="subject.id" :label="subject.name" :value="subject.id">
                  <div class="subject-option">
                    <span>{{ subject.name }}</span>
                    <span class="subject-option-desc">{{ subject.description || '' }}</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="知识点">
              <el-tree-select
                v-model="form.knowledgePointIds"
                :data="kpTree"
                :props="treeProps"
                node-key="id"
                multiple
                show-checkbox
                check-strictly
                clearable
                collapse-tags
                collapse-tags-tooltip
                :max-collapse-tags="3"
                :render-after-expand="false"
                :loading="loadingKps"
                :disabled="!form.subjectId"
                placeholder="不选表示该学科全部知识点"
                class="full-width"
              />
              <div class="form-tip">可不选，默认从该学科全部知识点中抽题</div>
            </el-form-item>

            <el-form-item label="题量" prop="count">
              <el-input-number v-model="form.count" :min="1" :max="50" :step="1" step-strictly controls-position="right" />
              <span class="form-tip inline-tip">题量范围 1 ~ 50 题</span>
            </el-form-item>

            <el-form-item label="难度">
              <el-radio-group v-model="form.difficulty">
                <el-radio-button value="">不限</el-radio-button>
                <el-radio-button :value="1">易</el-radio-button>
                <el-radio-button :value="2">中</el-radio-button>
                <el-radio-button :value="3">难</el-radio-button>
              </el-radio-group>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" size="large" :loading="starting" @click="handleStart">
                <el-icon class="mr-4"><EditPen /></el-icon>开始练习
              </el-button>
              <el-button size="large" @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="9">
        <el-card class="summary-card">
          <template #header>
            <span class="section-title" style="margin-bottom: 0">本次练习预览</span>
          </template>
          <div class="summary-item">
            <span class="summary-label">学科</span>
            <span class="summary-value">{{ currentSubjectName || '未选择' }}</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">知识点</span>
            <span class="summary-value">{{ kpSummary }}</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">题量</span>
            <span class="summary-value">{{ form.count }} 题</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">难度</span>
            <span class="summary-value">{{ difficultyText }}</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">总分</span>
            <span class="summary-value highlight">{{ form.count * 10 }} 分</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">限时</span>
            <span class="summary-value">{{ formatDuration(form.count * 90) }}</span>
          </div>
        </el-card>

        <el-card class="tips-card">
          <template #header>
            <span class="section-title" style="margin-bottom: 0">练习说明</span>
          </template>
          <ul class="tips-list">
            <li>每题 10 分，每题建议作答时间 90 秒，练习总时长为题量 × 90 秒。</li>
            <li>单选题、判断题答对得满分；多选题漏选得一半分，错选不得分；填空题需与参考答案一致。</li>
            <li>作答过程中答案会自动暂存，可随时中断，在「练习记录」中继续答题。</li>
            <li>倒计时结束将自动交卷，交卷后可查看得分、答案与解析。</li>
            <li>答错的题目会自动进入错题本，并在学习诊断中生成薄弱知识点分析。</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getSubjects, getKnowledgePointTree } from '@/api/basic'
import { startPractice } from '@/api/practice'
import { usePracticeStore } from '@/stores/practice'
import { formatDuration, normalizeTree } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const practiceStore = usePracticeStore()

const formRef = ref(null)
const subjects = ref([])
const kpTree = ref([])
const loadingSubjects = ref(false)
const loadingKps = ref(false)
const starting = ref(false)

const treeProps = {
  label: 'name',
  children: 'children',
  value: 'id'
}

const form = reactive({
  subjectId: '',
  knowledgePointIds: [],
  count: 10,
  difficulty: ''
})

const rules = {
  subjectId: [{ required: true, message: '请选择学科', trigger: 'change' }],
  count: [{ required: true, message: '请选择题量', trigger: 'change' }]
}

const currentSubjectName = computed(() => {
  const subject = subjects.value.find((item) => String(item.id) === String(form.subjectId))
  return subject ? subject.name : ''
})

const kpSummary = computed(() => {
  if (!form.knowledgePointIds || form.knowledgePointIds.length === 0) return '全部知识点'
  return `已选 ${form.knowledgePointIds.length} 个知识点`
})

const difficultyText = computed(() => {
  if (form.difficulty === '' || form.difficulty === null || form.difficulty === undefined) return '不限'
  return { 1: '易', 2: '中', 3: '难' }[Number(form.difficulty)] || '不限'
})

async function loadKnowledgePoints(subjectId) {
  if (!subjectId) {
    kpTree.value = []
    return
  }
  loadingKps.value = true
  try {
    const data = await getKnowledgePointTree(subjectId)
    kpTree.value = normalizeTree(Array.isArray(data) ? data : [])
  } catch (e) {
    kpTree.value = []
  } finally {
    loadingKps.value = false
  }
}

function handleSubjectChange(subjectId) {
  form.knowledgePointIds = []
  loadKnowledgePoints(subjectId)
}

async function loadSubjects() {
  loadingSubjects.value = true
  try {
    const data = await getSubjects()
    subjects.value = Array.isArray(data) ? data : []
    const querySubjectId = route.query.subjectId ? String(route.query.subjectId) : ''
    let selected = ''
    if (querySubjectId && subjects.value.some((item) => String(item.id) === querySubjectId)) {
      selected = querySubjectId
    } else if (subjects.value.length > 0) {
      selected = String(subjects.value[0].id)
    }
    form.subjectId = selected
    if (selected) {
      await loadKnowledgePoints(selected)
    }
  } catch (e) {
    subjects.value = []
  } finally {
    loadingSubjects.value = false
  }
}

function handleReset() {
  form.knowledgePointIds = []
  form.count = 10
  form.difficulty = ''
  if (subjects.value.length > 0) {
    form.subjectId = String(subjects.value[0].id)
    loadKnowledgePoints(form.subjectId)
  } else {
    form.subjectId = ''
    kpTree.value = []
  }
}

async function handleStart() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  if (!form.subjectId) {
    ElMessage.warning('请选择学科')
    return
  }
  starting.value = true
  try {
    const payload = {
      subjectId: form.subjectId,
      count: Number(form.count),
      difficulty: form.difficulty === '' ? undefined : Number(form.difficulty)
    }
    if (form.knowledgePointIds && form.knowledgePointIds.length > 0) {
      payload.knowledgePointIds = form.knowledgePointIds.map((id) => String(id))
    }
    const data = await startPractice(payload)
    if (data && data.recordId) {
      practiceStore.setCurrent(data)
      ElMessage.success('练习已生成，开始答题吧')
      router.push(`/practice/do/${data.recordId}`)
    }
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  } finally {
    starting.value = false
  }
}

onMounted(() => {
  loadSubjects()
})
</script>

<style scoped>
.full-width {
  width: 100%;
}

.mr-4 {
  margin-right: 4px;
}

.subject-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.subject-option-desc {
  color: #a8abb2;
  font-size: 12px;
  max-width: 220px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.form-tip {
  font-size: 12px;
  color: #a8abb2;
  line-height: 1.6;
  margin-top: 4px;
  width: 100%;
}

.inline-tip {
  display: inline-block;
  width: auto;
  margin-top: 0;
  margin-left: 12px;
}

.summary-card {
  margin-bottom: 16px;
}

.summary-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 11px 0;
  border-bottom: 1px dashed #ebeef5;
  font-size: 14px;
}

.summary-item:last-child {
  border-bottom: none;
}

.summary-label {
  color: #909399;
}

.summary-value {
  color: #1f2d3d;
  font-weight: 600;
}

.summary-value.highlight {
  color: var(--el-color-primary);
  font-size: 18px;
}

.tips-list {
  margin: 0;
  padding-left: 18px;
  color: #606266;
  font-size: 13px;
  line-height: 1.9;
}

.tips-list li {
  margin-bottom: 4px;
}
</style>
