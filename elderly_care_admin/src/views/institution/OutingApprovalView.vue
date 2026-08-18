<template>
  <div class="outing-approval-page">
    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="老人姓名">
          <el-input v-model="query.elderlyName" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="审批状态">
          <el-select v-model="query.status" placeholder="请选择" clearable style="width: 140px">
            <el-option label="待审批" value="PENDING" />
            <el-option label="审批通过" value="APPROVED" />
            <el-option label="审批拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间">
          <el-date-picker v-model="query.dateRange" type="daterange" range-separator="-"
            start-placeholder="请选择" end-placeholder="请选择" style="width: 260px"
            value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-wrap">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="elderlyName" label="老人姓名" min-width="100" />
        <el-table-column prop="bedNo" label="床位号" width="80" align="center" />
        <el-table-column prop="accompanyName" label="陪同人员姓名" min-width="110" />
        <el-table-column prop="accompanyPhone" label="陪同人员手机号" min-width="130" />
        <el-table-column label="外出时间" min-width="160">
          <template #default="{ row }">{{ row.dateRange || '-' }}</template>
        </el-table-column>
        <el-table-column prop="registrarName" label="创建人" min-width="90" />
        <el-table-column label="创建时间" min-width="160">
          <template #default="{ row }">{{ row.createdAt || '-' }}</template>
        </el-table-column>
        <el-table-column label="审批状态" min-width="100" align="center">
          <template #default="{ row }">
            <span :class="'status-' + (row.status || '').toLowerCase()">{{ getStatusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" min-width="130" align="center">
          <template #default="{ row }">
            <div class="op-btns">
              <el-button v-if="row.status === 'PENDING'" link type="primary" size="small" @click="handleApprove(row)">审批</el-button>
              <el-button link type="primary" size="small" @click="handleDetail(row)">详情</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, prev, pager, next, sizes, jumper"
          @change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listOutingApprovals, approveOuting, rejectOuting } from '@/api/institution'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const query = reactive({
  elderlyName: '',
  status: '',
  dateRange: null,
  pageNum: 1,
  pageSize: 10
})

const statusMap = {
  PENDING: '待审批',
  APPROVED: '审批通过',
  REJECTED: '审批拒绝'
}

function getStatusText(s) { return statusMap[s] || s || '-' }

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      elderlyName: query.elderlyName || undefined,
      status: query.status || undefined,
      startDate: query.dateRange?.[0] || undefined,
      endDate: query.dateRange?.[1] || undefined,
      pageNum: query.pageNum,
      pageSize: query.pageSize
    }
    const res = await listOutingApprovals(params)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const handleSearch = () => { query.pageNum = 1; loadData() }

const resetQuery = () => {
  query.elderlyName = ''
  query.status = ''
  query.dateRange = null
  query.pageNum = 1
  loadData()
}

const handleApprove = (row) => {
  router.push('/institution/outing-apply-approval/' + row.outingId)
}

const handleDetail = (row) => {
  router.push('/institution/outing-apply-approval/' + row.outingId)
}

onMounted(() => { loadData() })
</script>

<style scoped lang="scss">
.outing-approval-page { padding: 20px; background: #f5f7fa; min-height: calc(100vh - 120px); }

.search-bar {
  background: #fff;
  padding: 18px 22px;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
  border-bottom: 1px solid #ebeef5;
}

.table-wrap {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);

  :deep(.el-table) {
    th.el-table__cell { background: #fafafa; color: #333; font-weight: 600; }
    td.el-table__cell { border-right: 1px solid #ebeef5; &:last-child { border-right: none; } }
  }
}

.op-btns { display: flex; gap: 4px; justify-content: center; flex-wrap: wrap; }

.status-pending { color: #e6a23c; font-weight: 500; }
.status-approved { color: #67c23a; font-weight: 500; }
.status-rejected { color: #f56c6c; font-weight: 500; }

.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
