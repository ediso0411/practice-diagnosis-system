<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">知识点管理</h2>
        <div class="page-subtitle">按学科维护知识点树结构，支持新增下级、编辑与删除</div>
      </div>
      <el-button type="primary" :disabled="!subjectId" @click="openCreateTop">
        <el-icon class="mr-4"><Plus /></el-icon>新增顶级知识点
      </el-button>
    </div>

    <el-card>
      <el-form :inline="true" class="filter-form">
        <el-form-item label="学科">
          <el-select v-model="subjectId" placeholder="请选择学科" style="width: 220px" @change="handleSubjectChange">
            <el-option v-for="subject in subjects" :key="subject.id" :label="subject.name" :value="String(subject.id)" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button :loading="loading" @click="loadTree">
            <el-icon class="mr-4"><Refresh /></el-icon>刷新
          </el-button>
        </el-form-item>
      </el-form>

      <div v-loading="loading" class="kp-tree-wrap">
        <el-tree
          v-if="tree.length"
          :data="tree"
          node-key="id"
          :props="treeProps"
          default-expand-all
          :expand-on-click-node="false"
          highlight-current
          class="kp-tree"
        >
          <template #default="{ data }">
            <div class="kp-node">
              <div class="kp-node-left">
                <span class="kp-name">{{ data.name }}</span>
                <span v-if="data.description" class="kp-desc">{{ data.description }}</span>
                <el-tag size="small" type="info" effect="plain">排序 {{ data.sort ?? 0 }}</el-tag>
              </div>
              <div class="kp-node-actions">
                <el-button link type="primary" size="small" @click.stop="openCreateChild(data)">
                  <el-icon><Plus /></el-icon>新增下级
                </el-button>
                <el-button link type="primary" size="small" @click.stop="openEdit(data)">
                  <el-icon><Edit /></el-icon>编辑
                </el-button>
                <el-button link type="danger" size="small" @click.stop="handleDelete(data)">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </div>
            </div>
          </template>
        </el-tree>
        <el-empty v-else-if="!loading" description="该学科暂无知识点，点击右上角「新增顶级知识点」开始创建" :image-size="90" />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="560px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="所属学科">
          <el-select v-model="form.subjectId" disabled style="width: 100%">
            <el-option v-for="subject in subjects" :key="subject.id" :label="subject.name" :value="String(subject.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="上级知识点" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            node-key="id"
            :props="treeProps"
            check-strictly
            :render-after-expand="false"
            placeholder="顶级（无上级）"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="知识点名称" prop="name">
          <el-input v-model.trim="form.name" placeholder="请输入知识点名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入知识点描述（选填）"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="9999" controls-position="right" />
          <span class="form-tip-inline">数值越小越靠前</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAdminSubjects,
  getAdminKpTree,
  createAdminKp,
  updateAdminKp,
  deleteAdminKp
} from '@/api/admin'
import { normalizeTree, collectSubtreeIds, excludeSubtree } from '@/utils/format'

const subjects = ref([])
const subjectId = ref('')
const tree = ref([])
const loading = ref(false)

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const treeProps = {
  label: 'name',
  children: 'children',
  value: 'id'
}

const form = reactive({
  id: '',
  subjectId: '',
  parentId: '0',
  name: '',
  description: '',
  sort: 0
})

const formRules = {
  name: [
    { required: true, message: '请输入知识点名称', trigger: 'blur' },
    { max: 50, message: '知识点名称最多 50 个字符', trigger: 'blur' }
  ],
  description: [{ max: 255, message: '描述最多 255 个字符', trigger: 'blur' }],
  sort: [{ required: true, message: '请输入排序值', trigger: 'change' }]
}

const dialogTitle = computed(() => {
  if (isEdit.value) return '编辑知识点'
  if (form.parentId && String(form.parentId) !== '0') return '新增子知识点'
  return '新增知识点'
})

const parentOptions = computed(() => {
  const excludeIds = isEdit.value && form.id ? collectSubtreeIds(tree.value, form.id) : []
  const rest = excludeSubtree(tree.value, excludeIds)
  const root = { id: '0', name: '顶级（无上级）' }
  if (rest.length > 0) {
    root.children = rest
  }
  return [root]
})

async function loadSubjects() {
  try {
    const data = await getAdminSubjects()
    subjects.value = Array.isArray(data) ? data : []
    if (subjects.value.length > 0) {
      subjectId.value = String(subjects.value[0].id)
    } else {
      subjectId.value = ''
    }
  } catch (e) {
    subjects.value = []
    subjectId.value = ''
  }
}

async function loadTree() {
  if (!subjectId.value) {
    tree.value = []
    return
  }
  loading.value = true
  try {
    const data = await getAdminKpTree(subjectId.value)
    tree.value = normalizeTree(Array.isArray(data) ? data : [])
  } catch (e) {
    tree.value = []
  } finally {
    loading.value = false
  }
}

function handleSubjectChange() {
  loadTree()
}

function resetForm() {
  form.id = ''
  form.subjectId = subjectId.value
  form.parentId = '0'
  form.name = ''
  form.description = ''
  form.sort = 0
}

function openDialog() {
  dialogVisible.value = true
  nextTick(() => {
    if (formRef.value) formRef.value.clearValidate()
  })
}

function openCreateTop() {
  if (!subjectId.value) {
    ElMessage.warning('请先选择学科')
    return
  }
  isEdit.value = false
  resetForm()
  form.parentId = '0'
  openDialog()
}

function openCreateChild(data) {
  isEdit.value = false
  resetForm()
  form.parentId = String(data.id)
  openDialog()
}

function openEdit(data) {
  isEdit.value = true
  resetForm()
  form.id = String(data.id)
  form.subjectId = data.subjectId !== null && data.subjectId !== undefined ? String(data.subjectId) : subjectId.value
  form.parentId = data.parentId !== null && data.parentId !== undefined ? String(data.parentId) : '0'
  form.name = data.name || ''
  form.description = data.description || ''
  form.sort = data.sort === null || data.sort === undefined ? 0 : Number(data.sort)
  openDialog()
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  if (!form.subjectId) {
    ElMessage.warning('请选择所属学科')
    return
  }
  submitting.value = true
  try {
    const payload = {
      subjectId: form.subjectId,
      parentId: form.parentId ? String(form.parentId) : '0',
      name: form.name,
      description: form.description,
      sort: Number(form.sort) || 0
    }
    if (isEdit.value) {
      payload.id = form.id
      await updateAdminKp(payload)
      ElMessage.success('知识点已更新')
    } else {
      await createAdminKp(payload)
      ElMessage.success('知识点创建成功')
    }
    dialogVisible.value = false
    loadTree()
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  } finally {
    submitting.value = false
  }
}

async function handleDelete(data) {
  try {
    await ElMessageBox.confirm(`删除后不可恢复，确定删除知识点「${data.name}」吗？`, '删除知识点', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  try {
    await deleteAdminKp(data.id)
    ElMessage.success('删除成功')
    loadTree()
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  }
}

onMounted(async () => {
  await loadSubjects()
  if (subjectId.value) {
    loadTree()
  }
})
</script>

<style scoped>
.mr-4 {
  margin-right: 4px;
}

.form-tip-inline {
  margin-left: 12px;
  font-size: 12px;
  color: #a8abb2;
}

.kp-tree-wrap {
  min-height: 200px;
  padding: 4px 0;
}

.kp-tree :deep(.el-tree-node__content) {
  height: auto;
  min-height: 40px;
  padding: 4px 0;
  border-radius: 6px;
}

.kp-tree :deep(.el-tree-node__content:hover) {
  background-color: #f5f9ff;
}

.kp-node {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex: 1;
  min-width: 0;
  padding-right: 8px;
}

.kp-node-left {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  flex-wrap: wrap;
}

.kp-name {
  font-size: 14px;
  font-weight: 500;
  color: #1f2d3d;
}

.kp-desc {
  font-size: 12px;
  color: #909399;
  max-width: 320px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.kp-node-actions {
  display: flex;
  align-items: center;
  gap: 2px;
  flex-shrink: 0;
}
</style>
