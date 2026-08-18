<template>
  <div class="caregiver-salary-view">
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
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column label="头像" width="70" align="center">
          <template #default="{ row }">
            <el-avatar :size="36" :src="resolveUrl(row.avatar)" />
          </template>
        </el-table-column>
        <el-table-column prop="caregiverName" label="姓名" min-width="100" />
        <el-table-column prop="phone" label="联系方式" min-width="130" />
        <el-table-column prop="idCard" label="身份证号" min-width="170" />
        <el-table-column prop="totalSalary" label="薪资统计" min-width="100" align="right">
          <template #default="{ row }">{{ fmtMoney(row.totalSalary) }}</template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right" width="100">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleDetail(row)">薪资明细</el-button>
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
        layout="total, prev, pager, next, jumper, sizes"
        :page-sizes="[10,20,50]"
        @change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listSalarySettlements } from '@/api/institution'

const router = useRouter()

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

const searchForm = reactive({ caregiverName: '', phone: '', idCard: '', settlementMonth: '' })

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
  } catch (e) {
    console.error(e)
  }
  loading.value = false
}

function handleSearch() { pageNum.value = 1; loadData() }
function handleReset() {
  searchForm.caregiverName = ''
  searchForm.phone = ''
  searchForm.idCard = ''
  searchForm.settlementMonth = ''
  pageNum.value = 1
  loadData()
}

function handleDetail(row) {
  router.push('/institution/caregiver-salary-detail?id=' + row.id)
}

function fmtMoney(val) {
  if (val == null) return '0.00'
  return Number(val).toFixed(2)
}

onMounted(loadData)
</script>

<style scoped>
.caregiver-salary-view { padding: 16px; background: #fff; border-radius: 4px; }

.search-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 16px;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 16px;
}
.search-item { display: flex; align-items: center; }
.search-label { font-size: 14px; color: #606266; white-space: nowrap; }

.table-wrap {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #ebeef5;
}
.table-wrap :deep(.el-table) { --el-table-border-color: #ebeef5; }
.table-wrap :deep(.el-table th.el-table__cell),
.table-wrap :deep(.el-table td.el-table__cell) {
  border-right: 1px solid #ebeef5;
}
.table-wrap :deep(.el-table .el-table__cell:last-child) {
  border-right: none;
}

.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
