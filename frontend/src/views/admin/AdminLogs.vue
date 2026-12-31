<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">操作日志</h2>
        <div class="page-subtitle">记录平台登录、注册及写操作请求，便于审计与排查问题</div>
      </div>
      <el-button :loading="loading" @click="loadList">
        <el-icon class="mr-4"><Refresh /></el-icon>刷新
      </el-button>
    </div>

    <el-card>
      <el-form :inline="true" class="filter-form">
        <el-form-item label="关键字">
          <el-input
            v-model.trim="query.keyword"
            placeholder="操作内容关键字，如 /api/practice"
            clearable
            style="width: 260px"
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
        <el-table-column prop="id" label="ID" width="90" align="center" />
        <el-table-column label="用户ID" width="100" align="center">
          <template #default="{ row }">{{ row.userId || '-' }}</template>
        </el-table-column>
        <el-table-column prop="operation" label="操作" min-width="200" show-overflow-tooltip />
        <el-table-column prop="method" label="方法" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.method || '-' }}</template>
        </el-table-column>
        <el-table-column prop="params" label="参数" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.params || '-' }}</template>
        </el-table-column>
        <el-table-column prop="ip" label="IP" width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ row.ip || '-' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="180" />
        <template #empty>
          <el-empty description="暂无操作日志" :image-size="80" />
        </template>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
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
import { getAdminLogs } from '@/api/admin'

const list = ref([])
const total = ref(0)
const loading = ref(false)

const query = reactive({
  keyword: '',
  pageNum: 1,
  pageSize: 10
})

async function loadList() {
  loading.value = true
  try {
    const data = await getAdminLogs({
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
  query.keyword = ''
  query.pageNum = 1
  loadList()
}

function handleSizeChange() {
  query.pageNum = 1
  loadList()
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
