<template>
  <div class="collection-view">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <span class="search-label">老人姓名：</span>
      <el-input v-model="searchForm.elderlyName" placeholder="请输入" clearable style="width: 180px" />
      <span class="search-label">统计年月：</span>
      <el-select v-model="searchForm.billingMonth" placeholder="请选择" clearable style="width: 140px">
        <el-option label="2020-11" value="2020-11" />
        <el-option label="2020-12" value="2020-12" />
        <el-option label="2021-01" value="2021-01" />
        <el-option label="2021-02" value="2021-02" />
        <el-option label="2021-03" value="2021-03" />
      </el-select>
      <span class="search-label">状态：</span>
      <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 120px">
        <el-option label="待缴费" value="PENDING" />
        <el-option label="已缴费" value="PAID" />
      </el-select>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="billingMonth" label="统计年月" min-width="90" align="center" />
        <el-table-column prop="elderlyName" label="老人" min-width="80" align="center" />
        <el-table-column prop="bedNo" label="床位" min-width="110" align="center" />
        <el-table-column prop="checkInDate" label="入住时间" min-width="110" align="center" />
        <el-table-column prop="bedFee" label="床位费" min-width="90" align="right">
          <template #default="{ row }">{{ fmtMoney(row.bedFee) }}</template>
        </el-table-column>
        <el-table-column prop="nursingFee" label="护理费" min-width="90" align="right">
          <template #default="{ row }">{{ fmtMoney(row.nursingFee) }}</template>
        </el-table-column>
        <el-table-column prop="mealFee" label="膳食费" min-width="90" align="right">
          <template #default="{ row }">{{ fmtMoney(row.mealFee) }}</template>
        </el-table-column>
        <el-table-column prop="longCareDeduction" label="长护险抵扣" min-width="100" align="right">
          <template #default="{ row }">{{ fmtMoney(row.longCareDeduction) }}</template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="应收金额" min-width="100" align="right">
          <template #default="{ row }">{{ fmtMoney(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="实收金额" min-width="100" align="right">
          <template #default="{ row }">{{ fmtMoney(row.paidAmount) || '-' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            {{ row.status === 'PAID' ? '已缴费' : '待缴费' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" link type="primary" @click="handleSettle(row)">缴费结算</el-button>
            <el-button link type="primary" @click="handleDetail(row)">查看明细</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 缴费结算弹窗 -->
    <el-dialog v-model="settleVisible" title="缴费结算" width="450px" destroy-on-close>
      <div class="settle-form">
        <div class="settle-row">
          <span class="settle-label">费用合计：</span>
          <span class="settle-value">{{ fmtMoney(settleRow.totalAmount) }}</span>
        </div>
        <div class="settle-row">
          <span class="settle-label">长护险抵扣：</span>
          <el-input v-model="deductionInput" placeholder="请输入金额" style="width: 160px" />
        </div>
        <div class="settle-row">
          <span class="settle-label">应收金额：</span>
          <span class="settle-value highlight">{{ settleAmount }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="settleVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSettle">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listCollections, settleCollection } from '@/api/institution'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  elderlyName: '',
  billingMonth: '',
  status: ''
})

// 缴费结算
const settleVisible = ref(false)
const settleRow = ref({})
const deductionInput = ref('')

const settleAmount = computed(() => {
  const totalVal = parseFloat(settleRow.value.totalAmount) || 0
  const ded = parseFloat(deductionInput.value) || 0
  return (totalVal - ded).toFixed(2)
})

function fmtMoney(val) {
  if (val == null) return '-'
  return Number(val).toFixed(2)
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}
function handleReset() {
  searchForm.elderlyName = ''
  searchForm.billingMonth = ''
  searchForm.status = ''
  pageNum.value = 1
  loadData()
}

async function loadData() {
  loading.value = true
  try {
    const res = await listCollections({ pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSettle(row) {
  settleRow.value = row
  deductionInput.value = String(row.deductionInput || '')
  settleVisible.value = true
}

async function confirmSettle() {
  try {
    await settleCollection({ id: settleRow.value.id, deductionInput: deductionInput.value })
    ElMessage.success('缴费成功')
    settleVisible.value = false
    loadData()
  } catch (e) {
    // error handled by interceptor
  }
}

function handleDetail(row) {
  router.push('/institution/collection/detail?id=' + row.id)
}

onMounted(loadData)
</script>

<style scoped>
.collection-view { padding: 16px; background: #fff; border-radius: 4px; }
.search-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.search-label { font-size: 14px; color: #606266; white-space: nowrap; }
.table-wrap { border-radius: 8px; overflow: hidden; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

/* 缴费结算弹窗 */
.settle-form { padding: 8px 0; }
.settle-row {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}
.settle-row:last-child { border-bottom: none; }
.settle-label {
  font-size: 14px;
  color: #606266;
  min-width: 100px;
}
.settle-value {
  font-size: 15px;
  color: #303133;
  font-weight: 500;
}
.settle-value.highlight { color: #409eff; font-size: 17px; }
</style>
