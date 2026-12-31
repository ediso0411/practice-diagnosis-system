<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">题库管理</h2>
        <div class="page-subtitle">维护各学科题目，支持单选、多选、判断、填空四种题型</div>
      </div>
      <el-button type="primary" @click="openCreate">
        <el-icon class="mr-4"><Plus /></el-icon>新增题目
      </el-button>
    </div>

    <el-card>
      <el-form :inline="true" class="filter-form">
        <el-form-item label="学科">
          <el-select
            v-model="query.subjectId"
            placeholder="全部学科"
            clearable
            style="width: 150px"
            @change="handleFilterSubjectChange"
          >
            <el-option v-for="subject in subjects" :key="subject.id" :label="subject.name" :value="String(subject.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="知识点">
          <el-cascader
            v-model="query.knowledgePointId"
            :options="filterKpTree"
            :props="cascaderProps"
            :disabled="!query.subjectId || filterKpTree.length === 0"
            placeholder="全部知识点"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="题型">
          <el-select v-model="query.type" placeholder="全部题型" clearable style="width: 130px">
            <el-option label="单选题" value="SINGLE" />
            <el-option label="多选题" value="MULTIPLE" />
            <el-option label="判断题" value="JUDGE" />
            <el-option label="填空题" value="FILL" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="query.difficulty" placeholder="全部难度" clearable style="width: 120px">
            <el-option label="易" :value="1" />
            <el-option label="中" :value="2" />
            <el-option label="难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键字">
          <el-input
            v-model.trim="query.keyword"
            placeholder="题干关键字"
            clearable
            style="width: 180px"
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          />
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

      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="content" label="题干摘要" min-width="260" show-overflow-tooltip />
        <el-table-column prop="subjectName" label="学科" width="100" show-overflow-tooltip />
        <el-table-column label="题型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="TYPE_TAG_TYPES[row.type] || 'info'" size="small" effect="light">
              {{ typeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="知识点" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.knowledgePointNames && row.knowledgePointNames.length ? row.knowledgePointNames.join('、') : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="难度" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="DIFFICULTY_TAG_TYPES[Number(row.difficulty)] || 'info'" size="small" effect="plain">
              {{ difficultyLabel(row.difficulty) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="Number(row.status) === 0 ? 'info' : 'success'" size="small" effect="light">
              {{ Number(row.status) === 0 ? '禁用' : '启用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无题目数据" :image-size="80" />
        </template>
      </el-table>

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

    <!-- 新增 / 编辑题目 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑题目' : '新增题目'"
      width="760px"
      top="5vh"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px" v-loading="dialogLoading">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="学科" prop="subjectId">
              <el-select
                v-model="form.subjectId"
                placeholder="请选择学科"
                style="width: 100%"
                @change="handleFormSubjectChange"
              >
                <el-option v-for="subject in subjects" :key="subject.id" :label="subject.name" :value="String(subject.id)" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="题型" prop="type">
              <el-select v-model="form.type" placeholder="请选择题型" style="width: 100%" @change="handleTypeChange">
                <el-option label="单选题" value="SINGLE" />
                <el-option label="多选题" value="MULTIPLE" />
                <el-option label="判断题" value="JUDGE" />
                <el-option label="填空题" value="FILL" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="知识点" prop="knowledgePointIds">
          <el-tree-select
            v-model="form.knowledgePointIds"
            :data="formKpTree"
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
            :disabled="!form.subjectId"
            placeholder="请选择知识点（可多选，至少 1 个）"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="题干" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="3"
            placeholder="请输入题干内容"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <!-- 选择题：选项与答案 -->
        <template v-if="isChoice">
          <el-form-item label="选项" required>
            <div class="options-editor">
              <div v-for="(opt, idx) in form.options" :key="idx" class="option-edit-row">
                <span class="option-letter-badge">{{ letterAt(idx) }}</span>
                <el-input
                  v-model="form.options[idx]"
                  :placeholder="`请输入选项 ${letterAt(idx)} 的内容`"
                  maxlength="300"
                />
                <el-button
                  type="danger"
                  text
                  :icon="Delete"
                  :disabled="form.options.length <= 2"
                  @click="removeOption(idx)"
                />
              </div>
              <div>
                <el-button type="primary" plain size="small" :disabled="form.options.length >= 8" @click="addOption">
                  <el-icon><Plus /></el-icon>添加选项
                </el-button>
                <span class="form-tip-inline">至少 2 个选项，最多 8 个选项</span>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="正确答案" required>
            <el-radio-group v-if="form.type === 'SINGLE'" v-model="form.answerSingle">
              <el-radio-button
                v-for="(opt, idx) in form.options"
                :key="idx"
                :value="letterAt(idx)"
                :disabled="!(opt || '').trim()"
              >
                {{ letterAt(idx) }}
              </el-radio-button>
            </el-radio-group>
            <el-checkbox-group v-else v-model="form.answerMultiple">
              <el-checkbox-button
                v-for="(opt, idx) in form.options"
                :key="idx"
                :value="letterAt(idx)"
                :disabled="!(opt || '').trim()"
              >
                {{ letterAt(idx) }}
              </el-checkbox-button>
            </el-checkbox-group>
            <span class="form-tip-inline">{{ form.type === 'MULTIPLE' ? '多选题可选择多个正确答案' : '单选题只能选择一个正确答案' }}</span>
          </el-form-item>
        </template>

        <!-- 判断题答案 -->
        <el-form-item v-else-if="form.type === 'JUDGE'" label="正确答案" required>
          <el-radio-group v-model="form.answerJudge">
            <el-radio-button value="对">对</el-radio-button>
            <el-radio-button value="错">错</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <!-- 填空题答案 -->
        <el-form-item v-else label="正确答案" required>
          <el-input
            v-model="form.answerFill"
            placeholder="请输入答案；多个可接受答案用 | 分隔，如：北京|北京市"
            maxlength="255"
          />
          <div class="form-tip">多个可接受答案用 | 分隔，作答匹配任意一个即视为正确</div>
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="难度" prop="difficulty">
              <el-radio-group v-model="form.difficulty">
                <el-radio-button :value="1">易</el-radio-button>
                <el-radio-button :value="2">中</el-radio-button>
                <el-radio-button :value="3">难</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio-button :value="1">启用</el-radio-button>
                <el-radio-button :value="0">禁用</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="解析" prop="analysis">
          <el-input
            v-model="form.analysis"
            type="textarea"
            :rows="3"
            placeholder="请输入答案解析（选填）"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { getAdminSubjects, getAdminQuestions, getAdminQuestion, createAdminQuestion, updateAdminQuestion, deleteAdminQuestion } from '@/api/admin'
import { getKnowledgePointTree } from '@/api/basic'
import {
  TYPE_TAG_TYPES,
  DIFFICULTY_TAG_TYPES,
  typeLabel,
  difficultyLabel,
  letterAt,
  normalizeTree
} from '@/utils/format'

const subjects = ref([])
const filterKpTree = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)

const query = reactive({
  subjectId: '',
  knowledgePointId: '',
  type: '',
  difficulty: '',
  status: '',
  keyword: '',
  pageNum: 1,
  pageSize: 10
})

const cascaderProps = {
  value: 'id',
  label: 'name',
  children: 'children',
  emitPath: false,
  checkStrictly: true
}

const treeProps = {
  label: 'name',
  children: 'children',
  value: 'id'
}

/* ---------------- 列表 ---------------- */
async function loadSubjects() {
  try {
    const data = await getAdminSubjects()
    subjects.value = Array.isArray(data) ? data : []
  } catch (e) {
    subjects.value = []
  }
}

async function loadFilterKpTree(subjectId) {
  if (!subjectId) {
    filterKpTree.value = []
    return
  }
  try {
    const data = await getKnowledgePointTree(subjectId)
    filterKpTree.value = normalizeTree(Array.isArray(data) ? data : [])
  } catch (e) {
    filterKpTree.value = []
  }
}

function handleFilterSubjectChange(subjectId) {
  query.knowledgePointId = ''
  loadFilterKpTree(subjectId)
}

async function loadList() {
  loading.value = true
  try {
    const data = await getAdminQuestions({
      subjectId: query.subjectId,
      knowledgePointId: query.knowledgePointId,
      type: query.type,
      difficulty: query.difficulty,
      status: query.status,
      keyword: query.keyword,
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
  query.knowledgePointId = ''
  query.type = ''
  query.difficulty = ''
  query.status = ''
  query.keyword = ''
  query.pageNum = 1
  filterKpTree.value = []
  loadList()
}

function handleSizeChange() {
  query.pageNum = 1
  loadList()
}

/* ---------------- 表单 ---------------- */
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const formKpTree = ref([])

const form = reactive({
  id: '',
  subjectId: '',
  knowledgePointIds: [],
  type: 'SINGLE',
  content: '',
  options: ['', '', '', ''],
  answerSingle: '',
  answerMultiple: [],
  answerJudge: '',
  answerFill: '',
  analysis: '',
  difficulty: 2,
  status: 1
})

const isChoice = computed(() => form.type === 'SINGLE' || form.type === 'MULTIPLE')

const formRules = {
  subjectId: [{ required: true, message: '请选择学科', trigger: 'change' }],
  knowledgePointIds: [
    {
      required: true,
      validator: (rule, value, callback) => {
        if (!Array.isArray(value) || value.length === 0) {
          callback(new Error('请至少选择一个知识点'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ],
  type: [{ required: true, message: '请选择题型', trigger: 'change' }],
  content: [{ required: true, message: '请输入题干', trigger: 'blur' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }]
}

function resetForm() {
  form.id = ''
  form.subjectId = ''
  form.knowledgePointIds = []
  form.type = 'SINGLE'
  form.content = ''
  form.options = ['', '', '', '']
  form.answerSingle = ''
  form.answerMultiple = []
  form.answerJudge = ''
  form.answerFill = ''
  form.analysis = ''
  form.difficulty = 2
  form.status = 1
  formKpTree.value = []
}

async function loadFormKpTree(subjectId) {
  if (!subjectId) {
    formKpTree.value = []
    return
  }
  try {
    const data = await getKnowledgePointTree(subjectId)
    formKpTree.value = normalizeTree(Array.isArray(data) ? data : [])
  } catch (e) {
    formKpTree.value = []
  }
}

function handleFormSubjectChange(subjectId) {
  form.knowledgePointIds = []
  loadFormKpTree(subjectId)
}

function handleTypeChange(type) {
  const choice = type === 'SINGLE' || type === 'MULTIPLE'
  if (choice) {
    if (!Array.isArray(form.options) || form.options.length < 2) {
      form.options = ['', '', '', '']
    }
  }
  form.answerSingle = ''
  form.answerMultiple = []
  form.answerJudge = ''
  form.answerFill = ''
}

function addOption() {
  if (form.options.length >= 8) return
  form.options.push('')
}

function removeOption(idx) {
  if (form.options.length <= 2) return
  form.options.splice(idx, 1)
  const maxLetter = letterAt(form.options.length - 1)
  if (form.answerSingle && form.answerSingle > maxLetter) {
    form.answerSingle = ''
  }
  form.answerMultiple = (form.answerMultiple || []).filter((letter) => letter <= maxLetter)
}

function openCreate() {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
  if (query.subjectId) {
    form.subjectId = String(query.subjectId)
    loadFormKpTree(form.subjectId)
  }
  nextTick(() => {
    if (formRef.value) formRef.value.clearValidate()
  })
}

function fillFormFromQuestion(question) {
  form.id = question.id ? String(question.id) : ''
  form.subjectId = question.subjectId !== null && question.subjectId !== undefined ? String(question.subjectId) : ''
  form.knowledgePointIds = Array.isArray(question.knowledgePointIds)
    ? question.knowledgePointIds.map((id) => String(id))
    : []
  form.type = question.type || 'SINGLE'
  form.content = question.content || ''
  form.options = Array.isArray(question.options) && question.options.length >= 2
    ? question.options.map((opt) => (opt === null || opt === undefined ? '' : String(opt)))
    : ['', '', '', '']
  form.answerSingle = ''
  form.answerMultiple = []
  form.answerJudge = ''
  form.answerFill = ''
  const answer = question.answer === null || question.answer === undefined ? '' : String(question.answer)
  if (form.type === 'SINGLE') {
    form.answerSingle = answer.toUpperCase()
  } else if (form.type === 'MULTIPLE') {
    form.answerMultiple = answer.toUpperCase().replace(/[^A-Z]/g, '').split('').filter(Boolean)
  } else if (form.type === 'JUDGE') {
    form.answerJudge = answer
  } else {
    form.answerFill = answer
  }
  form.analysis = question.analysis || ''
  form.difficulty = question.difficulty === null || question.difficulty === undefined ? 2 : Number(question.difficulty)
  form.status = Number(question.status) === 0 ? 0 : 1
}

async function openEdit(row) {
  isEdit.value = true
  resetForm()
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const detail = await getAdminQuestion(row.id)
    if (detail) {
      fillFormFromQuestion(detail)
      await loadFormKpTree(form.subjectId)
    }
  } catch (e) {
    dialogVisible.value = false
  } finally {
    dialogLoading.value = false
  }
  nextTick(() => {
    if (formRef.value) formRef.value.clearValidate()
  })
}

/** 根据题型校验并构建答案与选项 */
function buildAnswerAndOptions() {
  if (form.type === 'SINGLE' || form.type === 'MULTIPLE') {
    const options = form.options.map((opt) => (opt === null || opt === undefined ? '' : String(opt).trim()))
    if (options.length < 2) {
      return { error: '选择题至少需要 2 个选项' }
    }
    if (options.some((opt) => !opt)) {
      return { error: '请填写完整的选项内容，或删除多余的空选项' }
    }
    const maxIndex = options.length - 1
    if (form.type === 'SINGLE') {
      if (!form.answerSingle) return { error: '请选择单选题的正确答案' }
      const idx = form.answerSingle.charCodeAt(0) - 65
      if (idx < 0 || idx > maxIndex) return { error: '正确答案超出选项范围，请重新选择' }
      return { answer: form.answerSingle, options }
    }
    if (!form.answerMultiple || form.answerMultiple.length === 0) {
      return { error: '请至少选择一个正确答案' }
    }
    const letters = form.answerMultiple.slice().sort()
    for (const letter of letters) {
      const idx = letter.charCodeAt(0) - 65
      if (idx < 0 || idx > maxIndex) return { error: '正确答案超出选项范围，请重新选择' }
    }
    return { answer: letters.join(''), options }
  }
  if (form.type === 'JUDGE') {
    if (!form.answerJudge) return { error: '请选择判断题答案（对 / 错）' }
    return { answer: form.answerJudge, options: [] }
  }
  if (form.type === 'FILL') {
    if (!form.answerFill || !form.answerFill.trim()) return { error: '请输入填空题答案' }
    return { answer: form.answerFill.trim(), options: [] }
  }
  return { error: '请选择题型' }
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  const built = buildAnswerAndOptions()
  if (built.error) {
    ElMessage.warning(built.error)
    return
  }
  submitting.value = true
  try {
    const payload = {
      subjectId: form.subjectId,
      knowledgePointIds: form.knowledgePointIds.map((id) => String(id)),
      type: form.type,
      content: form.content.trim(),
      options: built.options,
      answer: built.answer,
      analysis: form.analysis || '',
      difficulty: Number(form.difficulty),
      status: form.status
    }
    if (isEdit.value) {
      payload.id = form.id
      await updateAdminQuestion(payload)
      ElMessage.success('题目已更新')
    } else {
      await createAdminQuestion(payload)
      ElMessage.success('题目创建成功')
      query.pageNum = 1
    }
    dialogVisible.value = false
    loadList()
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('删除后不可恢复，确定删除该题目吗？', '删除题目', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  try {
    await deleteAdminQuestion(row.id)
    ElMessage.success('删除成功')
    if (list.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1
    }
    loadList()
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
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

.form-tip {
  width: 100%;
  font-size: 12px;
  color: #a8abb2;
  line-height: 1.6;
  margin-top: 4px;
}

.form-tip-inline {
  margin-left: 12px;
  font-size: 12px;
  color: #a8abb2;
}

.options-editor {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-edit-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.option-letter-badge {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: #e7f6ef;
  color: #10a35a;
  font-weight: 700;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
</style>
