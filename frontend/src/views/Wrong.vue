<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">错题本</h2>
        <div class="page-subtitle">练习中答错的题目会自动收录，支持标记掌握与错题重练</div>
      </div>
      <div class="practice-bar">
        <span class="practice-label">重练题量</span>
        <el-input-number v-model="practiceCount" :min="1" :max="50" size="default" controls-position="right" />
        <el-button type="primary" :loading="practicing" @click="handleWrongPractice">
          <el-icon class="mr-4"><RefreshLeft /></el-icon>错题重练
        </el-button>
      </div>
    </div>

    <el-card>
      <el-form :inline="true" class="filter-form">
        <el-form-item label="学科">
          <el-select v-model="query.subjectId" placeholder="全部学科" clearable style="width: 190px" @change="handleSearch">
            <el-option v-for="subject in subjects" :key="subject.id" :label="subject.name" :value="subject.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="掌握状态">
          <el-select v-model="query.mastered" style="width: 150px" @change="handleSearch">
            <el-option label="全部" value="" />
            <el-option label="未掌握" :value="0" />
            <el-option label="已掌握" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon class="mr-4"><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon class="mr-4"><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>

      <div v-loading="loading" class="wrong-list">
        <div v-for="item in list" :key="item.id" class="wrong-card">
          <div class="wrong-head">
            <div class="wrong-tags">
              <el-tag :type="TYPE_TAG_TYPES[item.type] || 'info'" size="small" effect="light">
                {{ typeLabel(item.type) }}
              </el-tag>
              <el-tag type="info" size="small" effect="plain">{{ item.subjectName }}</el-tag>
              <el-tag :type="DIFFICULTY_TAG_TYPES[item.difficulty] || 'info'" size="small" effect="plain">
                难度：{{ difficultyLabel(item.difficulty) }}
              </el-tag>
              <el-tag type="danger" size="small" effect="light">答错 {{ item.wrongCount }} 次</el-tag>
              <el-tag :type="item.mastered === 1 ? 'success' : 'danger'" size="small" effect="light">
                {{ item.mastered === 1 ? '已掌握' : '未掌握' }}
              </el-tag>
            </div>
            <div class="wrong-actions">
              <el-button v-if="item.mastered === 1" size="small" @click="toggleMaster(item, 0)">取消掌握</el-button>
              <el-button v-else size="small" type="success" plain @click="toggleMaster(item, 1)">标记掌握</el-button>
              <el-button size="small" type="danger" plain @click="removeItem(item)">移除</el-button>
            </div>
          </div>

          <div class="wrong-content">{{ item.content }}</div>

          <div v-if="item.type === 'SINGLE' || item.type === 'MULTIPLE'" class="option-list">
            <div
              v-for="(opt, idx) in item.options || []"
              :key="idx"
              class="option-line"
              :class="{ 'is-correct': isCorrectOption(item, idx) }"
            >
              <span class="option-letter">{{ letterAt(idx) }}.</span>
              <span class="option-text">{{ opt }}</span>
              <span class="option-tag">
                <el-tag v-if="isCorrectOption(item, idx)" type="success" size="small" effect="light">正确答案</el-tag>
              </span>
            </div>
          </div>

          <div class="wrong-foot">
            <span class="wrong-time">
              <el-icon><Clock /></el-icon>
              最近答错：{{ item.lastWrongTime || '--' }}
            </span>
            <el-button link type="primary" @click="toggleExpand(item.id)">
              {{ expanded[item.id] ? '收起答案与解析' : '查看答案与解析' }}
              <el-icon class="el-icon--right">
                <ArrowUp v-if="expanded[item.id]" />
                <ArrowDown v-else />
              </el-icon>
            </el-button>
          </div>

          <el-collapse-transition>
            <div v-show="expanded[item.id]" class="wrong-answer">
              <div class="answer-row">
                <span class="answer-label">正确答案：</span>
                <span class="answer-value text-success">{{ formatAnswerText(item.type, item.answer) }}</span>
              </div>
              <div class="answer-row">
                <span class="answer-label">解析：</span>
                <span class="answer-value pre-wrap">{{ item.analysis || '暂无解析' }}</span>
              </div>
            </div>
          </el-collapse-transition>
        </div>

        <el-empty v-if="!loading && list.length === 0" description="错题本为空，继续保持！" :image-size="90" />
      </div>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="loadList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSubjects } from '@/api/basic'
import { getWrongQuestions, setWrongMastered, deleteWrongQuestion, practiceWrongQuestions } from '@/api/wrong'
import { usePracticeStore } from '@/stores/practice'
import {
  TYPE_TAG_TYPES,
  DIFFICULTY_TAG_TYPES,
  typeLabel,
  difficultyLabel,
  letterAt,
  formatAnswerText
} from '@/utils/format'

const router = useRouter()
const practiceStore = usePracticeStore()

const subjects = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const practicing = ref(false)
const practiceCount = ref(10)
const expanded = reactive({})

const query = reactive({
  subjectId: '',
  mastered: '',
  pageNum: 1,
  pageSize: 10
})

function isCorrectOption(item, optIdx) {
  const letters = String(item.answer || '')
    .toUpperCase()
    .replace(/[^A-Z]/g, '')
  return letters.includes(letterAt(optIdx))
}

function toggleExpand(id) {
  expanded[id] = !expanded[id]
}

async function loadSubjects() {
  try {
    const data = await getSubjects()
    subjects.value = Array.isArray(data) ? data : []
  } catch (e) {
    subjects.value = []
  }
}

async function loadList() {
  loading.value = true
  try {
    const data = await getWrongQuestions({
      subjectId: query.subjectId,
      mastered: query.mastered === '' ? undefined : query.mastered,
      pageNum: query.pageNum,
      pageSize: query.pageSize
    })
    list.value = data && Array.isArray(data.records) ? data.records : []
    total.value = Number(data && data.total) || 0
  } catch (e) {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadList()
}

function handleReset() {
  query.subjectId = ''
  query.mastered = ''
  query.pageNum = 1
  loadList()
}

function handleSizeChange() {
  query.pageNum = 1
  loadList()
}

async function toggleMaster(item, mastered) {
  try {
    await setWrongMastered(item.id, mastered)
    ElMessage.success(mastered === 1 ? '已标记为掌握' : '已取消掌握标记')
    loadList()
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  }
}

async function removeItem(item) {
  try {
    await ElMessageBox.confirm('移除后该错题将不再出现在错题本中，确定移除吗？', '移除错题', {
      confirmButtonText: '确定移除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  try {
    await deleteWrongQuestion(item.id)
    ElMessage.success('已移除该错题')
    if (list.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1
    }
    loadList()
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  }
}

async function handleWrongPractice() {
  if (!query.subjectId) {
    ElMessage.warning('请先选择学科，再进行错题重练')
    return
  }
  if (!practiceCount.value || practiceCount.value < 1) {
    ElMessage.warning('请设置练习题量（1~50 题）')
    return
  }
  practicing.value = true
  try {
    const data = await practiceWrongQuestions({
      subjectId: query.subjectId,
      count: Number(practiceCount.value)
    })
    if (data && data.recordId) {
      practiceStore.setCurrent(data)
      ElMessage.success('错题重练已生成，开始答题吧')
      router.push(`/practice/do/${data.recordId}`)
    }
  } catch (e) {
    // 错误提示已由响应拦截器统一处理（如该学科暂无未掌握错题）
  } finally {
    practicing.value = false
  }
}

onMounted(() => {
  loadSubjects()
  loadList()
})
</script>

<style scoped>
.mr-4 {
  margin-right: 4px;
}

.practice-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.practice-label {
  font-size: 13px;
  color: #606266;
}

.wrong-list {
  min-height: 160px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.wrong-card {
  padding: 16px 18px;
  border-radius: 10px;
  border: 1px solid #ebeef5;
  background: #ffffff;
  transition: box-shadow 0.2s ease;
}

.wrong-card:hover {
  box-shadow: 0 4px 14px rgba(31, 45, 61, 0.08);
}

.wrong-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 12px;
}

.wrong-tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.wrong-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.wrong-content {
  font-size: 15px;
  line-height: 1.8;
  color: #1f2d3d;
  white-space: pre-wrap;
  word-break: break-word;
}

.option-text {
  flex: 1;
  min-width: 0;
}

.wrong-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
  padding-top: 10px;
  border-top: 1px dashed #ebeef5;
}

.wrong-time {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #a8abb2;
}

.wrong-answer {
  margin-top: 10px;
  padding: 12px 14px;
  border-radius: 8px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.answer-row {
  display: flex;
  align-items: flex-start;
  font-size: 14px;
  line-height: 1.7;
}

.answer-label {
  flex-shrink: 0;
  color: #909399;
}

.answer-value {
  word-break: break-word;
}
</style>
