<template>
  <div class="collection-detail">
    <!-- 顶部信息 + 状态 -->
    <div class="detail-header">
      <div class="info-section">
        <div class="info-row"><span class="info-label">老人：</span><span class="info-value">{{ data.elderlyName }}</span></div>
        <div class="info-row"><span class="info-label">床位</span><span class="info-value">{{ data.bedNo }}</span></div>
        <div class="info-row"><span class="info-label">入住时间：</span><span class="info-value">{{ data.checkInDate }}</span></div>
        <div class="info-row"><span class="info-label">结算月份：</span><span class="info-value">{{ data.billingMonth }}</span></div>
        <div class="info-row"><span class="info-label">结算天数：</span><span class="info-value">{{ data.days || 30 }}</span></div>
        <div class="info-row"><span class="info-label">费用合计：</span><span class="info-value bold">{{ fmtMoney(data.totalAmount) }}</span></div>
      </div>
      <div class="status-area">
        <el-tag :type="data.status === 'PAID' ? 'success' : 'warning'" size="large" effect="dark">
          {{ data.status === 'PAID' ? '已缴费' : '待缴费' }}
        </el-tag>
      </div>
    </div>

    <!-- 收费项目明细 -->
    <div class="fee-table-wrap">
      <table class="fee-table">
        <thead>
          <tr>
            <th>收费项目</th>
            <th>金额</th>
          </tr>
        </thead>
        <tbody>
          <tr><td>床位费</td><td>{{ fmtMoney(data.bedFee) }}</td></tr>
          <tr><td>护理费</td><td>{{ fmtMoney(data.nursingFee) }}</td></tr>
          <tr><td>膳食费</td><td>{{ fmtMoney(data.mealFee) }}</td></tr>
          <tr><td>金额抵扣</td><td>{{ fmtMoney(data.longCareDeduction) || '0.00' }}</td></tr>
          <tr><td>长护险抵扣</td><td>{{ fmtMoney(data.deductionInput) || '0.00' }}</td></tr>
        </tbody>
      </table>
    </div>

    <!-- 应收金额 -->
    <div class="total-row">
      <span class="total-label">应收金额：</span>
      <span class="total-value">{{ fmtMoney(data.paidAmount || data.totalAmount) }}</span>
    </div>

    <!-- 返回 -->
    <div class="page-footer">
      <el-button @click="goBack">返回</el-button>
    </div>

    <div v-if="loading" v-loading="true" style="min-height:200px"></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCollectionDetail, listCollections } from '@/api/institution'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const data = ref({})

function fmtMoney(val) {
  if (val == null) return '0.00'
  return Number(val).toFixed(2)
}
function goBack() {
  router.push('/institution/collection')
}

async function loadData() {
  loading.value = true
  try {
    const id = Number(route.query.id)
    // 优先用详情接口，失败则从列表中找
    try {
      const res = await getCollectionDetail(id)
      data.value = res.data || {}
    } catch (e) {
      const res = await listCollections({ pageNum: 1, pageSize: 999 })
      const records = res.data.records || []
      data.value = records.find(r => r.id === id) || {}
    }
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.collection-detail { padding: 20px; }

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  background: #fff;
  border-radius: 8px;
  padding: 24px 28px;
  margin-bottom: 20px;
}
.info-section { flex: 1; }
.info-row {
  display: flex;
  align-items: center;
  padding: 8px 0;
  font-size: 14px;
}
.info-label {
  color: #909399;
  min-width: 90px;
  flex-shrink: 0;
}
.info-value {
  color: #303133;
}
.info-value.bold { font-weight: 600; font-size: 15px; }
.status-area { padding-top: 8px; }

/* 收费项目表格 */
.fee-table-wrap {
  background: #fff;
  border-radius: 8px;
  padding: 20px 28px;
  margin-bottom: 16px;
}
.fee-table {
  width: 100%;
  max-width: 400px;
  border-collapse: collapse;
  font-size: 14px;
}
.fee-table th {
  text-align: left;
  padding: 10px 16px;
  background: #f5f7fa;
  border: 1px solid #ebeef5;
  color: #606266;
  font-weight: 500;
}
.fee-table td {
  padding: 10px 16px;
  border: 1px solid #ebeef5;
  color: #303133;
}

/* 应收金额 */
.total-row {
  background: #fff;
  border-radius: 8px;
  padding: 18px 28px;
  margin-bottom: 16px;
  font-size: 15px;
}
.total-label { color: #606266; }
.total-value { color: #303133; font-weight: 600; }

/* 底部返回 */
.page-footer { text-align: center; padding: 12px 0 8px; }
</style>
