<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">学科管理</h2>
        <div class="page-subtitle">维护平台学科信息，学科启用后可供学生选择练习</div>
      </div>
      <el-button type="primary" @click="openCreate">
        <el-icon class="mr-4"><Plus /></el-icon>新增学科
      </el-button>
    </div>

    <el-card>
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="name" label="学科名称" min-width="140" show-overflow-tooltip />
        <el-table-column label="描述" min-width="240" show-overflow-tooltip>
          <template #default="{ row }">{{ row.description || '-' }}</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="90" align="center">
          <template #default="{ row }">{{ row.sort ?? 0 }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="Number(row.status) === 0 ? 'info' : 'success'" size="small" effect="light">
              {{ Number(row.status) === 0 ? '禁用' : '启用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无学科数据" :image-size="80" />
        </template>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑学科' : '新增学科'"
      width="520px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="学科名称" prop="name">
          <el-input v-model.trim="form.name" placeholder="请输入学科名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入学科描述（选填）"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="9999" controls-position="right" />
          <span class="form-tip-inline">数值越小越靠前</span>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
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
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAdminSubjects,
  createAdminSubject,
  updateAdminSubject,
  deleteAdminSubject
} from '@/api/admin'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  id: '',
  name: '',
  description: '',
  sort: 0,
  status: 1
})

const formRules = {
  name: [
    { required: true, message: '请输入学科名称', trigger: 'blur' },
    { max: 50, message: '学科名称最多 50 个字符', trigger: 'blur' }
  ],
  description: [{ max: 255, message: '描述最多 255 个字符', trigger: 'blur' }],
  sort: [{ required: true, message: '请输入排序值', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

function resetForm() {
  form.id = ''
  form.name = ''
  form.description = ''
  form.sort = 0
  form.status = 1
}

async function loadList() {
  loading.value = true
  try {
    const data = await getAdminSubjects()
    list.value = Array.isArray(data) ? data : []
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
  nextTick(() => {
    if (formRef.value) formRef.value.clearValidate()
  })
}

function openEdit(row) {
  isEdit.value = true
  resetForm()
  form.id = row.id
  form.name = row.name || ''
  form.description = row.description || ''
  form.sort = row.sort === null || row.sort === undefined ? 0 : Number(row.sort)
  form.status = Number(row.status) === 0 ? 0 : 1
  dialogVisible.value = true
  nextTick(() => {
    if (formRef.value) formRef.value.clearValidate()
  })
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  submitting.value = true
  try {
    const payload = {
      name: form.name,
      description: form.description,
      sort: Number(form.sort) || 0,
      status: form.status
    }
    if (isEdit.value) {
      payload.id = form.id
      await updateAdminSubject(payload)
      ElMessage.success('学科已更新')
    } else {
      await createAdminSubject(payload)
      ElMessage.success('学科创建成功')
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
    await ElMessageBox.confirm(`删除后不可恢复，确定删除学科「${row.name}」吗？`, '删除学科', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  try {
    await deleteAdminSubject(row.id)
    ElMessage.success('删除成功')
    loadList()
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  }
}

onMounted(() => {
  loadList()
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
</style>
