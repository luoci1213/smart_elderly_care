<template>
  <div class="outing-register-page">
    <!-- 搜索栏 -->
    <SearchToolbar>
      <template #left>
        <span class="search-label">老人姓名：</span>
        <el-input v-model="queryParams.elderlyName" placeholder="请输入" clearable style="width: 160px" />
        <span class="search-label">登记时间：</span>
        <el-date-picker
          v-model="queryParams.dateRange"
          type="daterange"
          range-separator="-"
          start-placeholder="请选择"
          end-placeholder="请选择"
          value-format="YYYY-MM-DD"
          style="width: 240px"
        />
        <span class="search-label">登记人：</span>
        <el-select v-model="queryParams.registrarId" placeholder="请选择" clearable style="width: 140px">
          <el-option v-for="r in registrarOptions" :key="r.userId" :label="r.realName" :value="r.userId" />
        </el-select>
        <span class="search-label">状态：</span>
        <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
          <el-option label="等待外出" value="APPROVED" />
          <el-option label="未返回" value="OUT" />
          <el-option label="逾期未返回" value="OVERDUE" />
          <el-option label="已返回" value="RETURNED" />
        </el-select>
      </template>
      <template #right>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </template>
    </SearchToolbar>

    <!-- 表格 -->
    <div class="table-card-box">
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column label="老人姓名" min-width="130">
        <template #default="{ row }">
          <AvatarCell :name="row.elderlyName" :src="getAvatar(row.elderlyName)" :size="32" />
        </template>
      </el-table-column>
      <el-table-column prop="bedNo" label="床位号" width="80" />
      <el-table-column label="外出授权日期" min-width="160">
        <template #default="{ row }">
          {{ $fmt(row.outingDate) }}~{{ $fmt(row.endDate) || '--' }}
        </template>
      </el-table-column>
      <el-table-column prop="registrarName" label="登记人" width="80" />
      <el-table-column label="登记时间" min-width="150">
        <template #default="{ row }">
          {{ formatDateTime(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="预计返回日期" min-width="120">
        <template #default="{ row }">
          {{ formatDate(row.expectedReturn) || (row.extensionDate || '--') }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="110" align="center">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="180" align="center" fixed="right">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="registerActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无外出登记" />
      </template>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>
    </div>

    <!-- 延期弹窗 -->
    <el-dialog v-model="extendVisible" title="延期" width="440px" destroy-on-close>
      <el-form ref="extendFormRef" :model="extendForm" :rules="extendRules" label-width="90px">
        <el-form-item label="延长时间：" prop="extensionDate">
          <el-date-picker
            v-model="extendForm.extensionDate"
            type="date"
            placeholder="请选择"
            value-format="YYYY-MM-DD"
            style="width: 280px"
          />
        </el-form-item>
        <el-form-item label="延长期因：" prop="extensionReason">
          <el-input
            v-model="extendForm.extensionReason"
            type="textarea"
            :rows="4"
            placeholder="请输入延长期因"
            maxlength="200"
            show-word-limit
            style="width: 280px"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="extendVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitExtend" :loading="extending">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Edit } from '@element-plus/icons-vue'
import axios from '@/utils/request'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import AvatarCell from '@/components/common/AvatarCell.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getAvatar } from '@/utils/avatar'

const router = useRouter()
const loading = ref(false)
const extending = ref(false)
const tableData = ref([])
const total = ref(0)
const registrarOptions = ref([])

const queryParams = reactive({
  elderlyName: '',
  dateRange: [],
  registrarId: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

// 延期弹窗
const extendVisible = ref(false)
const extendFormRef = ref(null)
const extendForm = reactive({
  outingId: null,
  extensionDate: '',
  extensionReason: ''
})
const extendRules = {
  extensionDate: [{ required: true, message: '请选择延长时间', trigger: 'change' }],
  extensionReason: [{ required: true, message: '请输入延长期因', trigger: 'blur' }]
}

// 状态映射
const statusMap = {
  APPROVED: { label: '等待外出', type: 'warning' },
  OUT: { label: '未返回', type: '' },
  OVERDUE: { label: '逾期未返回', type: 'danger' },
  RETURNED: { label: '已返回', type: 'success' },
  PENDING: { label: '待审批', type: 'info' }
}

function statusLabel(status) {
  return statusMap[status]?.label || status
}

function statusTagType(status) {
  return statusMap[status]?.type || 'info'
}

const registerActions = [
  { label: '查看详情', icon: View, onClick: (row) => handleDetail(row) },
  {
    label: '延期',
    type: 'warning',
    icon: Edit,
    disabled: (row) => !(row.status === 'OUT' || row.status === 'OVERDUE'),
    onClick: (row) => handleExtend(row)
  }
]

function formatDateTime(val) {
  if (!val) return '--'
  const d = new Date(val)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}`
}

function formatDate(val) {
  if (!val) return ''
  const d = new Date(val)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

// 加载登记人下拉
async function loadRegistrarOptions() {
  try {
    const res = await axios.get('/web/institution/outing-register/registrar-options')
    registrarOptions.value = res.data || []
  } catch (e) {
    console.error('加载登记人失败:', e)
  }
}

// 查询列表
async function fetchData() {
  loading.value = true
  try {
    const params = {
      elderlyName: queryParams.elderlyName || undefined,
      startDate: queryParams.dateRange?.[0] || undefined,
      endDate: queryParams.dateRange?.[1] || undefined,
      registrarId: queryParams.registrarId || undefined,
      status: queryParams.status || undefined,
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    const res = await axios.get('/web/institution/outing-register/list', { params })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('查询失败:', e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  fetchData()
}

function handleReset() {
  queryParams.elderlyName = ''
  queryParams.dateRange = []
  queryParams.registrarId = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchData()
}

// 查看详情 - 跳转到独立详情页
function handleDetail(row) {
  router.push(`/institution/outing-register/${row.outingId || row.id}`)
}

// 延期
function handleExtend(row) {
  extendForm.outingId = row.outingId
  extendForm.extensionDate = ''
  extendForm.extensionReason = ''
  extendVisible.value = true
}

async function handleSubmitExtend() {
  if (!extendFormRef.value) return
  await extendFormRef.value.validate(async (valid) => {
    if (!valid) return
    extending.value = true
    try {
      await axios.put(`/web/institution/outing-register/${extendForm.outingId}/extend`, {
        extensionDate: extendForm.extensionDate,
        extensionReason: extendForm.extensionReason
      })
      ElMessage.success('延期成功')
      extendVisible.value = false
      fetchData()
    } catch (e) {
      ElMessage.error('延期失败: ' + (e.response?.data?.message || e.message))
    } finally {
      extending.value = false
    }
  })
}

onMounted(() => {
  loadRegistrarOptions()
  fetchData()
})
</script>

<style scoped lang="scss">
.outing-register-page {
  padding: 20px;
}
.search-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
  .search-label {
    font-size: 14px;
    color: #606266;
  }
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
