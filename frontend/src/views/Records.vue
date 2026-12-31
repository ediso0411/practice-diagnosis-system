<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">练习记录</h2>
        <div class="page-subtitle">查看历史练习记录，继续未完成的练习或回顾结果与解析</div>
      </div>
      <el-button type="primary" @click="router.push('/practice')">
        <el-icon class="mr-4"><EditPen /></el-icon>开始新练习
      </el-button>
    </div>

    <el-card>
      <el-form :inline="true" class="filter-form">
        <el-form-item label="学科">
          <el-select
            v-model="query.subjectId"
            placeholder="全部学科"
            clearable
            style="width: 200px"
            @change="handleSearch"
          >
            <el-option v-for="subject in subjects" :key="subject.id" :label="subject.name" :value="subject.id" />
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

      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="subjectName" label="学科" min-width="110" />
        <el-table-column label="模式" width="130">
          <template #default="{ row }">
            <el-tag :type="MODE_TAG_TYPES[row.mode] || 'info'" size="small" effect="light">
              {{ modeLabel(row.mode) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalCount" label="题数" width="80" align="center" />
        <el-table-column label="正确数" width="90" align="center">
          <template #default="{ row }">
            <span v-if="row.status === 'SUBMITTED'">{{ row.correctCount ?? 0 }}</span>
            <span v-else class="text-muted">--</span>
          </template>
        </el-table-column>
        <el-table-column label="得分 / 满分" width="130" align="center">
          <template #default="{ row }">
            <span v-if="row.status === 'SUBMITTED'" class="score-text">
              {{ formatScore(row.score) }} / {{ formatScore(row.totalScore) }}
            </span>
            <span v-else class="text-muted">--</span>
          </template>
        </el-table-column>
        <el-table-column label="用时" width="100" align="center">
          <template #default="{ row }">{{ formatDuration(row.duration) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SUBMITTED' ? 'success' : 'warning'" size="small" effect="light">
              {{ row.status === 'SUBMITTED' ? '已提交' : '进行中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" min-width="160" />
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'SUBMITTED'"
              link
              type="primary"
              @click="router.push(`/practice/result/${row.id}`)"
            >
              查看结果
            </el-button>
            <el-button v-else link type="warning" @click="router.push(`/practice/do/${row.id}`)">
              继续答题
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无练习记录" :image-size="80" />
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
          @current-change="loadRecords"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getSubjects } from '@/api/basic'
import { getPracticeRecords } from '@/api/practice'
import { MODE_TAG_TYPES, modeLabel, formatDuration, formatScore } from '@/utils/format'

const router = useRouter()

const subjects = ref([])
const records = ref([])
const total = ref(0)
const loading = ref(false)

const query = reactive({
  subjectId: '',
  pageNum: 1,
  pageSize: 10
})

async function loadSubjects() {
  try {
    const data = await getSubjects()
    subjects.value = Array.isArray(data) ? data : []
  } catch (e) {
    subjects.value = []
  }
}

async function loadRecords() {
  loading.value = true
  try {
    const data = await getPracticeRecords({
      subjectId: query.subjectId,
      pageNum: query.pageNum,
      pageSize: query.pageSize
    })
    records.value = data && Array.isArray(data.records) ? data.records : []
    total.value = Number(data && data.total) || 0
  } catch (e) {
    records.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadRecords()
}

function handleReset() {
  query.subjectId = ''
  query.pageNum = 1
  loadRecords()
}

function handleSizeChange() {
  query.pageNum = 1
  loadRecords()
}

onMounted(() => {
  loadSubjects()
  loadRecords()
})
</script>

<style scoped>
.mr-4 {
  margin-right: 4px;
}

.score-text {
  font-weight: 600;
  color: var(--el-color-primary);
}
</style>
