<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">用户管理</h2>
        <div class="page-subtitle">管理平台账号，支持新增、编辑、启用/禁用、重置密码与删除</div>
      </div>
      <el-button type="primary" @click="openCreate">
        <el-icon class="mr-4"><Plus /></el-icon>新增用户
      </el-button>
    </div>

    <el-card>
      <el-form :inline="true" class="filter-form">
        <el-form-item label="关键字">
          <el-input
            v-model.trim="query.keyword"
            placeholder="用户名 / 昵称"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.role" placeholder="全部角色" clearable style="width: 150px" @change="handleSearch">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px" @change="handleSearch">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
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

      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip />
        <el-table-column prop="nickname" label="昵称" min-width="120" show-overflow-tooltip />
        <el-table-column label="邮箱" min-width="170" show-overflow-tooltip>
          <template #default="{ row }">{{ row.email || '-' }}</template>
        </el-table-column>
        <el-table-column label="角色" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'success'" size="small" effect="light">
              {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="Number(row.status) === 0 ? 'info' : 'success'" size="small" effect="light">
              {{ Number(row.status) === 0 ? '禁用' : '启用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" min-width="160" />
        <el-table-column label="操作" width="260" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link :type="Number(row.status) === 0 ? 'success' : 'warning'" @click="toggleStatus(row)">
              {{ Number(row.status) === 0 ? '启用' : '禁用' }}
            </el-button>
            <el-button link type="primary" @click="handleResetPassword(row)">重置密码</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无用户数据" :image-size="80" />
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

    <!-- 新增 / 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑用户' : '新增用户'"
      width="520px"
      :close-on-click-modal="false"
      destroy-on-close
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model.trim="form.username" :disabled="isEdit" placeholder="3~20 位字母、数字或下划线" maxlength="20" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="6~32 位密码" show-password maxlength="32" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model.trim="form.nickname" placeholder="请输入昵称" maxlength="30" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model.trim="form.email" placeholder="请输入邮箱（选填）" maxlength="100" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="form.role">
            <el-radio value="USER">普通用户</el-radio>
            <el-radio value="ADMIN">管理员</el-radio>
          </el-radio-group>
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
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAdminUsers,
  createAdminUser,
  updateAdminUser,
  updateAdminUserStatus,
  resetAdminUserPassword,
  deleteAdminUser
} from '@/api/admin'

const list = ref([])
const total = ref(0)
const loading = ref(false)

const query = reactive({
  keyword: '',
  role: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  id: '',
  username: '',
  password: '',
  nickname: '',
  email: '',
  role: 'USER',
  status: 1
})

const formRules = computed(() => ({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需在 3~20 位之间', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  password: isEdit.value
    ? []
    : [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 32, message: '密码长度需在 6~32 位之间', trigger: 'blur' }
      ],
  nickname: [{ max: 30, message: '昵称最多 30 个字符', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}))

function resetForm() {
  form.id = ''
  form.username = ''
  form.password = ''
  form.nickname = ''
  form.email = ''
  form.role = 'USER'
  form.status = 1
}

async function loadList() {
  loading.value = true
  try {
    const data = await getAdminUsers({
      keyword: query.keyword,
      role: query.role,
      status: query.status,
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
  query.keyword = ''
  query.role = ''
  query.status = ''
  query.pageNum = 1
  loadList()
}

function handleSizeChange() {
  query.pageNum = 1
  loadList()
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
  form.username = row.username || ''
  form.nickname = row.nickname || ''
  form.email = row.email || ''
  form.role = row.role || 'USER'
  form.status = Number(row.status) === 0 ? 0 : 1
  dialogVisible.value = true
  nextTick(() => {
    if (formRef.value) formRef.value.clearValidate()
  })
}

function handleDialogClosed() {
  if (formRef.value) formRef.value.resetFields()
  resetForm()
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
      nickname: form.nickname,
      email: form.email,
      role: form.role,
      status: form.status
    }
    if (isEdit.value) {
      payload.id = form.id
      payload.username = form.username
      await updateAdminUser(payload)
      ElMessage.success('用户信息已更新')
    } else {
      payload.username = form.username
      payload.password = form.password
      await createAdminUser(payload)
      ElMessage.success('用户创建成功')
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

async function toggleStatus(row) {
  const target = Number(row.status) === 1 ? 0 : 1
  const actionText = target === 1 ? '启用' : '禁用'
  try {
    await ElMessageBox.confirm(`确定要${actionText}用户「${row.username}」吗？`, '提示', {
      confirmButtonText: `确定${actionText}`,
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  try {
    await updateAdminUserStatus(row.id, target)
    ElMessage.success(`已${actionText}用户「${row.username}」`)
    loadList()
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  }
}

async function handleResetPassword(row) {
  let password = ''
  try {
    const res = await ElMessageBox.prompt(`请输入用户「${row.username}」的新密码（6~32 位）`, '重置密码', {
      confirmButtonText: '确定重置',
      cancelButtonText: '取消',
      inputType: 'password',
      inputPlaceholder: '请输入新密码',
      inputValidator: (value) => {
        if (!value) return '请输入新密码'
        if (value.length < 6 || value.length > 32) return '密码长度需在 6~32 位之间'
        return true
      }
    })
    password = res.value
  } catch (e) {
    return
  }
  try {
    await resetAdminUserPassword(row.id, password)
    ElMessage.success(`已重置用户「${row.username}」的密码`)
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`删除后不可恢复，确定删除用户「${row.username}」吗？`, '删除用户', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  try {
    await deleteAdminUser(row.id)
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
  loadList()
})
</script>

<style scoped>
.mr-4 {
  margin-right: 4px;
}
</style>
