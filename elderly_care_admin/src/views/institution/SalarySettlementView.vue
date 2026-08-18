<template>
  <div class="salary-settlement-view">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <div class="search-item"><span class="search-label">护工姓名：</span><el-input v-model="searchForm.caregiverName" placeholder="请输入" clearable style="width:160px" /></div>
      <div class="search-item"><span class="search-label">联系方式：</span><el-input v-model="searchForm.phone" placeholder="请输入" clearable style="width:160px" /></div>
      <div class="search-item"><span class="search-label">身份证号：</span><el-input v-model="searchForm.idCard" placeholder="请输入" clearable style="width:180px" /></div>
      <div class="search-item"><span class="search-label">统计月份：</span>
        <el-select v-model="searchForm.settlementMonth" placeholder="请选择" clearable style="width:130px">
          <el-option label="2020-03" value="2020-03" />
          <el-option label="2020-04" value="2020-04" />
          <el-option label="2020-05" value="2020-05" />
          <el-option label="2020-06" value="2020-06" />
          <el-option label="2020-07" value="2020-07" />
          <el-option label="2020-08" value="2020-08" />
        </el-select>
      </div>
      <div class="search-item"><span class="search-label">结算状态：</span>
        <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width:110px">
          <el-option label="待结算" value="PENDING" />
          <el-option label="已结算" value="SETTLED" />
        </el-select>
      </div>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 操作栏 -->
    <div class="toolbar">
      <el-button type="primary" :disabled="selectedIds.length === 0" @click="handleBatchSettle">标记已结算</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" @selection-change="onSelectionChange" stripe>
        <el-table-column type="selection" width="45" align="center" />
        <el-table-column label="头像" width="65" align="center">
          <template #default="{ row }">
            <el-avatar :size="36" :src="resolveUrl(row.avatar)" />
          </template>
        </el-table-column>
        <el-table-column prop="caregiverName" label="姓名" min-width="90" align="center" />
        <el-table-column prop="phone" label="联系方式" min-width="120" align="center" />
        <el-table-column prop="idCard" label="身份证号" min-width="160" align="center" />
        <el-table-column prop="totalSalary" label="薪资合计" min-width="95" align="right">
          <template #default="{ row }">{{ fmtMoney(row.totalSalary) }}</template>
        </el-table-column>
        <el-table-column prop="pendingSalary" label="待结算薪资" min-width="100" align="right">
          <template #default="{ row }">{{ fmtMoney(row.pendingSalary) }}</template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right" min-width="150">
          <template #default="{ row }">
            <div class="op-btns">
              <router-link :to="'/institution/salary-detail?id=' + row.id" class="link-btn">薪资明细</router-link>
              <el-button v-if="row.status === 'PENDING'" link type="primary" @click="handleSingleSettle(row)">标记已结算</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :total="total"
        layout="total, sizes, prev, pager, next, jumper" :page-sizes="[10,20,50]" @change="loadData" />
    </div>

    <!-- 批量确认弹窗 -->
    <el-dialog v-model="settleConfirmVisible" title="标记已确认" width="420px" destroy-on-close>
      <p style="color:#606266;margin-bottom:8px;font-weight:bold">是否确认标记当前用户当前月份的薪资为已结算</p>
      <p style="color:#909399;font-size:13px">标记后当月月的积分将清零</p>
      <template #footer>
        <el-button @click="settleConfirmVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmBatchSettle">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listSalarySettlements, batchSettleSalary } from '@/api/institution'

function resolveUrl(url) {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return 'http://localhost:8080/api' + url
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({ caregiverName: '', phone: '', idCard: '', settlementMonth: '', status: '' })
const selectedIds = ref([])
const settleConfirmVisible = ref(false)

function onSelectionChange(rows) {
  selectedIds.value = rows.filter(r => r.status === 'PENDING').map(r => r.id)
}

async function loadData() {
  loading.value = true
  try {
    const res = await listSalarySettlements({
      ...searchForm,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) { /* handled */ }
  loading.value = false
}

function handleSearch() { pageNum.value = 1; loadData() }
function handleReset() {
  searchForm.caregiverName = ''; searchForm.phone = ''; searchForm.idCard = ''
  searchForm.settlementMonth = ''; searchForm.status = ''
  pageNum.value = 1; loadData()
}

function handleBatchSettle() {
  if (selectedIds.value.length === 0) { ElMessage.warning('请选择待结算的记录'); return }
  settleConfirmVisible.value = true
}

function handleSingleSettle(row) {
  selectedIds.value = [row.id]
  settleConfirmVisible.value = true
}

async function confirmBatchSettle() {
  try {
    await batchSettleSalary({ ids: selectedIds.value })
    ElMessage.success('结算成功')
    settleConfirmVisible.value = false
    loadData()
  } catch (e) { /* handled */ }
}

function fmtMoney(val) {
  if (val == null) return '0.00'
  return Number(val).toFixed(2)
}

onMounted(loadData)
</script>

<style scoped>
.salary-settlement-view { padding: 16px; background: #fff; border-radius: 4px; }

.search-bar { display: flex; flex-wrap: wrap; gap: 12px 16px; align-items: center; padding-bottom: 16px; border-bottom: 1px solid #ebeef5; margin-bottom: 16px; }
.search-item { display: flex; align-items: center; }
.search-label { font-size: 14px; color: #606266; white-space: nowrap; }

.toolbar { margin-bottom: 12px; }

.table-wrap { border-radius: 8px; overflow: hidden; border: 1px solid #ebeef5; }
.table-wrap :deep(.el-table) { --el-table-border-color: #ebeef5; }
.table-wrap :deep(.el-table th.el-table__cell),
.table-wrap :deep(.el-table td.el-table__cell) {
  border-right: 1px solid #ebeef5;
}
.table-wrap :deep(.el-table .el-table__cell:last-child) {
  border-right: none;
}
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

.op-btns { display: flex; flex-direction: row; align-items: center; justify-content: center; gap: 16px; }
.link-btn { color: #409eff; text-decoration: none; font-size: 13px; }
.link-btn:hover { color: #66b1ff; text-decoration: underline; }
</style>
