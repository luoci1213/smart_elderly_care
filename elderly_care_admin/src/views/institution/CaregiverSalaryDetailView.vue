<template>
  <div class="caregiver-salary-detail">
    <!-- 信息区 -->
    <div class="info-section">
      <div class="info-row"><span class="info-label">护工姓名：</span><span class="info-value">{{ detail.caregiverName || '-' }}</span></div>
      <div class="info-row"><span class="info-label">联系方式：</span><span class="info-value">{{ detail.phone || '-' }}</span></div>
      <div class="info-row"><span class="info-label">身份证号：</span><span class="info-value">{{ detail.idCard || '-' }}</span></div>
      <div class="info-row"><span class="info-label">统计月份：</span><span class="info-value">{{ detail.settlementMonth || '-' }}</span></div>
    </div>

    <!-- 明细表格 -->
    <div class="table-wrap">
      <el-table :data="detail.details || []" stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="workDate" label="日期" min-width="120" />
        <el-table-column prop="points" label="获得积分" min-width="100" align="right" />
        <el-table-column prop="dailySalary" label="获得薪资" min-width="100" align="right">
          <template #default="{ row }">{{ fmtMoney(row.dailySalary) }}</template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 返回按钮 -->
    <div class="btn-wrap">
      <el-button @click="goBack">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getSalarySettlementDetail } from '@/api/institution'

const route = useRoute()
const detail = ref({})

async function loadDetail() {
  const id = route.query.id
  if (!id) return
  try {
    const res = await getSalarySettlementDetail(id)
    detail.value = res.data || {}
  } catch (e) {
    console.error(e)
  }
}

function goBack() {
  window.history.back()
}

function fmtMoney(val) {
  if (val == null) return '0.00'
  return Number(val).toFixed(2)
}

onMounted(loadDetail)
</script>

<style scoped>
.caregiver-salary-detail { padding: 16px; background: #fff; border-radius: 4px; }

.info-section {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
  padding: 16px 20px;
  margin-bottom: 20px;
  background: #fafafa;
  border-radius: 4px;
}
.info-row { font-size: 14px; }
.info-label { color: #909399; margin-right: 8px; }
.info-value { color: #303133; font-weight: 500; }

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

.btn-wrap { display: flex; justify-content: center; margin-top: 24px; }
</style>
