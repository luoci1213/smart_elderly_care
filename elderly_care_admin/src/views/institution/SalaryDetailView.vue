<template>
  <div class="salary-detail-view">
    <!-- 护工信息 -->
    <div class="info-section">
      <div class="info-row"><span class="info-lbl">护工姓名：</span><span class="info-val">{{ detail.caregiverName }}</span></div>
      <div class="info-row"><span class="info-lbl">联系方式：</span><span class="info-val">{{ detail.phone }}</span></div>
      <div class="info-row"><span class="info-lbl">身份证号：</span><span class="info-val">{{ detail.idCard }}</span></div>
      <div class="info-row"><span class="info-lbl">统计月份：</span><span class="info-val">{{ detail.settlementMonth }}</span></div>
    </div>

    <!-- 每日明细表 -->
    <div class="table-wrap">
      <el-table :data="detail.details || []" stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="workDate" label="日期" min-width="110" />
        <el-table-column prop="points" label="获得积分" min-width="100" />
        <el-table-column prop="dailySalary" label="获得薪资" min-width="100">
          <template #default="{ row }">{{ fmtMoney(row.dailySalary) }}</template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 返回按钮 -->
    <div class="btn-bar">
      <el-button @click="$router.back()">返回</el-button>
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
  } catch (e) { /* handled */ }
}

function fmtMoney(val) {
  if (val == null) return '0.00'
  return Number(val).toFixed(2)
}

onMounted(loadDetail)
</script>

<style scoped>
.salary-detail-view { padding: 20px; background: #fff; border-radius: 4px; }

.info-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}
.info-row { font-size: 14px; display: flex; align-items: center; }
.info-lbl { color: #909399; white-space: nowrap; min-width: 80px; }
.info-val { color: #303133; }

.table-wrap {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #ebeef5;
}
.table-wrap :deep(.el-table th.el-table__cell),
.table-wrap :deep(.el-table td.el-table__cell) {
  border-right: 1px solid #ebeef5;
}
.table-wrap :deep(.el-table .el-table__cell:last-child) {
  border-right: none;
}

.btn-bar { text-align: center; margin-top: 28px; }
</style>
