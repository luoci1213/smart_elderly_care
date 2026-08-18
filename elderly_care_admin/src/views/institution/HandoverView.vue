<template>
  <div class="handover-page">
    <!-- 搜索栏 -->
    <SearchToolbar>
      <template #left>
        <div class="search-item">
          <label>任务名称：</label>
          <el-input v-model="searchForm.handoverName" placeholder="请输入" clearable style="width: 180px" />
        </div>
        <div class="search-item">
          <label>提交人姓名：</label>
          <el-input v-model="searchForm.submitterName" placeholder="请输入" clearable style="width: 150px" />
        </div>
        <div class="search-item">
          <label>接收人姓名：</label>
          <el-input v-model="searchForm.receiverName" placeholder="请输入" clearable style="width: 150px" />
        </div>
        <div class="search-item">
          <label>联系方式：</label>
          <el-input v-model="searchForm.receiverPhone" placeholder="请输入" clearable style="width: 150px" />
        </div>
        <div class="search-item">
          <label>接收状态：</label>
          <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 130px">
            <el-option label="待接收" :value="0" />
            <el-option label="已接收" :value="1" />
          </el-select>
        </div>
        <div class="search-item">
          <label>提交时间：</label>
          <el-select v-model="searchForm.timeRange" placeholder="请选择" clearable style="width: 130px">
            <el-option label="今天" value="today" />
            <el-option label="近三天" value="3days" />
            <el-option label="近一周" value="week" />
            <el-option label="近一月" value="month" />
          </el-select>
        </div>
      </template>
      <template #right>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </template>
    </SearchToolbar>

    <!-- 表格：移除列的固定宽度，让表格自动撑满容器 -->
    <div class="table-card-box">
      <el-table :data="list" v-loading="loading" border stripe style="width: 100%; table-layout: fixed;">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="submitTime" label="提交时间" align="center">
          <template #default="{ row }">{{ formatTime(row.submitTime) }}</template>
        </el-table-column>
        <el-table-column prop="submitterName" label="提交人" align="center" />
        <el-table-column prop="receiverName" label="接收人" align="center" />
        <el-table-column prop="receiverPhone" label="接收人联系方式" align="center" />
        <el-table-column prop="taskCount" label="任务数量" align="center" />
        <el-table-column label="操作" width="110" align="center">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="handoverActions" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无交接记录" />
        </template>
      </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { View } from '@element-plus/icons-vue'
import { listHandovers } from '@/api/institution'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import SearchToolbar from '@/components/common/SearchToolbar.vue'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  handoverName: '',
  submitterName: '',
  receiverName: '',
  receiverPhone: '',
  status: null,
  timeRange: ''
})

function formatTime(time) {
  if (!time) return '-'
  const d = new Date(time)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}.${m}.${day} ${h}:${min}`
}

async function fetchData() {
  loading.value = true
  try {
    const params = {
      orgId: 1,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (searchForm.handoverName) params.handoverName = searchForm.handoverName
    if (searchForm.submitterName) params.submitterName = searchForm.submitterName
    if (searchForm.receiverName) params.receiverName = searchForm.receiverName
    if (searchForm.receiverPhone) params.receiverPhone = searchForm.receiverPhone
    if (searchForm.status !== null && searchForm.status !== '') params.status = searchForm.status

    const res = await listHandovers(params)
    if (res.code === 200) {
      list.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('获取交接记录失败', e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  fetchData()
}

function handleReset() {
  searchForm.handoverName = ''
  searchForm.submitterName = ''
  searchForm.receiverName = ''
  searchForm.receiverPhone = ''
  searchForm.status = null
  searchForm.timeRange = ''
  pageNum.value = 1
  fetchData()
}

function viewDetail(row) {
  router.push({
    path: '/institution/handover-detail',
    query: { handoverId: row.handoverId, handoverName: row.handoverName }
  })
}

const handoverActions = [
  { label: '查看明细', icon: View, onClick: (row) => viewDetail(row) }
]

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
/* 强制撑满：不依赖父级布局，自身即满宽 */
.handover-page {
  width: 100%;
  min-width: 0;
  max-width: none;
  box-sizing: border-box;
  padding: 20px;
}
.search-item {
  display: flex;
  align-items: center;
  gap: 6px;
}
.search-item label {
  font-size: 14px;
  color: #333;
  white-space: nowrap;
}
.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
  width: 100%;
}

/* 让 el-table 内部列自动均分剩余空间 */
:deep(.el-table) {
  width: 100% !important;
}
:deep(.el-table__header-wrapper),
:deep(.el-table__body-wrapper) {
  width: 100% !important;
}
:deep(.el-table__header colgroup col),
:deep(.el-table__body colgroup col) {
  /* 不设固定宽度的列会自动分配剩余空间 */
}
</style>
