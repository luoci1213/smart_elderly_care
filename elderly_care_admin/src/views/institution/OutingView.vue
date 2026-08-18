<template>
  <div class="outing-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="老人姓名">
          <el-input v-model="queryParams.elderlyName" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="审批状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 160px">
            <el-option label="待审批" value="PENDING" />
            <el-option label="审批通过" value="APPROVED" />
            <el-option label="审批拒绝" value="REJECTED" />
            <el-option label="外出中" value="OUT" />
            <el-option label="已返回" value="RETURNED" />
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="-"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 + 表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <el-button type="primary" @click="handleAdd">新增外出</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="index" label="序号" width="60" :index="(idx) => (queryParams.pageNum - 1) * queryParams.pageSize + idx + 1" />
        <el-table-column label="老人姓名" min-width="130">
          <template #default="{ row }">
            <AvatarCell :name="row.elderlyName" :src="getAvatar(row.elderlyName)" :size="32" />
          </template>
        </el-table-column>
        <el-table-column prop="bedNo" label="床位号" min-width="80" show-overflow-tooltip />
        <el-table-column prop="accompanyName" label="陪同人员姓名" min-width="110" show-overflow-tooltip />
        <el-table-column prop="accompanyPhone" label="陪同人员手机号" min-width="130" show-overflow-tooltip />
        <el-table-column prop="dateRange" label="外出时间" min-width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="审批状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" min-width="110" align="center">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="outingActions" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无外出申请" />
        </template>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @change="fetchData"
      />
    </el-card>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { View } from '@element-plus/icons-vue'
import axios from '@/utils/request'
import AvatarCell from '@/components/common/AvatarCell.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getAvatar } from '@/utils/avatar'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

// 搜索参数
const queryParams = reactive({
  elderlyName: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})
const dateRange = ref([])

// 详情弹窗已移除，改为路由跳转

// 状态映射
const statusMap = {
  PENDING: { label: '待审批', type: 'warning' },
  APPROVED: { label: '审批通过', type: 'success' },
  REJECTED: { label: '审批拒绝', type: 'danger' },
  OUT: { label: '外出中', type: '' },
  RETURNED: { label: '已返回', type: 'info' }
}
const accompanyTypeMap = {
  FAMILY: '家属',
  STAFF: '护工',
  OTHER: '其他'
}

function getStatusLabel(status) {
  return statusMap[status]?.label || status || '-'
}

function getStatusType(status) {
  return statusMap[status]?.type || 'info'
}

function getAccompanyTypeLabel(type) {
  return accompanyTypeMap[type] || type || '-'
}

const outingActions = [
  { label: '查看详情', icon: View, onClick: (row) => handleViewDetail(row) }
]

// 加载表格数据
async function fetchData() {
  loading.value = true
  try {
    const params = {
      orgId: 1,
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    if (queryParams.elderlyName) params.elderlyName = queryParams.elderlyName
    if (queryParams.status) params.status = queryParams.status
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }

    const res = await axios.get('/web/institution/outing/list', { params })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  fetchData()
}

function resetQuery() {
  queryParams.elderlyName = ''
  queryParams.status = ''
  dateRange.value = []
  queryParams.pageNum = 1
  fetchData()
}

// 跳转到新增页面
function handleAdd() {
  router.push('/institution/outing-add')
}

// 查看详情 - 跳转到独立详情页
function handleViewDetail(row) {
  router.push(`/institution/outing-apply/${row.outingId || row.id}`)
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.outing-container {
  padding: 16px;
}
.search-card {
  margin-bottom: 16px;
}
.table-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
