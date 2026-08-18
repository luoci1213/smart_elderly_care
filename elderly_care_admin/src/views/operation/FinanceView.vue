<template>
  <CommonPage title="财务管理">
    <template #action>
      <el-button type="primary" @click="showReconciliation = true">对账汇总</el-button>
    </template>

    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="transactionId" label="ID" width="80" />
      <el-table-column prop="orgId" label="机构ID" width="80" />
      <el-table-column prop="elderlyId" label="老人ID" width="80" />
      <el-table-column prop="transactionType" label="交易类型" min-width="120">
        <template #default="{ row }">
          {{ getDictLabel('transactionTypeOp', row.transactionType) }}
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" min-width="100" />
      <el-table-column label="日期" min-width="120" >
            <template #default="{ row }">{{ $fmt(row.transactionDate) }}</template>
          </el-table-column>
      <el-table-column prop="paymentMethod" label="支付方式" min-width="100">
        <template #default="{ row }">
          {{ getDictLabel('paymentMethod', row.paymentMethod) }}
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="query.pageNum"
      v-model:page-size="query.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next"
      class="pagination"
      @change="loadData"
    />

    <el-dialog v-model="showReconciliation" title="对账汇总" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="总收入">{{ reconciliation.income }}</el-descriptions-item>
        <el-descriptions-item label="总支出">{{ reconciliation.expense }}</el-descriptions-item>
        <el-descriptions-item label="押金总额">{{ reconciliation.deposit }}</el-descriptions-item>
        <el-descriptions-item label="退款总额">{{ reconciliation.refund }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="showReconciliation = false">关闭</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import CommonPage from '@/components/common/CommonPage.vue'
import { listOpTransactions, getReconciliation } from '@/api/operation'
import { useUserStore } from '@/store/user'
import { getDictLabel } from '@/utils/dict'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const showReconciliation = ref(false)
const reconciliation = reactive({ income: 0, expense: 0, deposit: 0, refund: 0 })

const query = reactive({
  orgId: userStore.orgId,
  pageNum: 1,
  pageSize: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await listOpTransactions(query)
    tableData.value = res.data?.records || res.data || []
    total.value = res.data?.total || tableData.value.length
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadReconciliation = async () => {
  try {
    const res = await getReconciliation()
    const data = res.data || {}
    reconciliation.income = data.totalIncome || 0
    reconciliation.expense = data.totalExpense || 0
    reconciliation.deposit = data.totalDeposit || 0
    reconciliation.refund = data.totalRefund || 0
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
