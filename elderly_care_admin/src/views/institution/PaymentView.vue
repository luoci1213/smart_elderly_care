<template>
  <CommonPage title="缴费记录">
    <template #search>
      <el-form :model="query" inline>
        <el-form-item label="支付方式">
          <el-select v-model="query.paymentMethod" placeholder="请选择" clearable style="width: 160px">
            <el-option v-for="item in paymentOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </template>

    <template #action>
      <el-button type="primary" @click="handleAdd">新增缴费</el-button>
    </template>

    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="transactionId" label="ID" min-width="80" show-overflow-tooltip />
      <el-table-column prop="elderlyId" label="老人ID" min-width="100" show-overflow-tooltip />
      <el-table-column prop="transactionType" label="缴费项目" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          {{ getDictLabel('transactionTypeInst', row.transactionType) }}
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="缴费金额" min-width="120" align="right">
        <template #default="{ row }">
          <AmountText :value="row.amount" />
        </template>
      </el-table-column>
      <el-table-column label="缴费日期" min-width="120" show-overflow-tooltip >
            <template #default="{ row }">{{ $fmt(row.transactionDate) }}</template>
          </el-table-column>
      <el-table-column prop="paymentMethod" label="支付方式" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          {{ getDictLabel('paymentMethod', row.paymentMethod) }}
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />

      <el-table-column label="操作" fixed="right" min-width="120" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="paymentActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无缴费记录" />
      </template>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑' : '新增缴费'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="老人ID" prop="elderlyId">
          <el-input v-model="form.elderlyId" />
        </el-form-item>
        <el-form-item label="缴费项目" prop="transactionType">
          <el-select v-model="form.transactionType" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in projectOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="缴费金额" prop="amount">
          <el-input v-model="form.amount" />
        </el-form-item>
        <el-form-item label="缴费日期" prop="transactionDate">
          <el-input v-model="form.transactionDate" />
        </el-form-item>
        <el-form-item label="支付方式" prop="paymentMethod">
          <el-select v-model="form.paymentMethod" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in paymentOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, Delete } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import AmountText from '@/components/common/AmountText.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { listTransactions, saveTransaction } from '@/api/institution'
import { useUserStore } from '@/store/user'
import { getDictLabel } from '@/utils/dict'

const paymentOptions = [
  { value: 'CASH', label: '现金' },
  { value: 'WECHAT', label: '微信' },
  { value: 'ALIPAY', label: '支付宝' },
  { value: 'BANK_TRANSFER', label: '银行转账' }
]

const projectOptions = [
  { value: 'BED_FEE', label: '床位费' },
  { value: 'CARE_FEE', label: '护理费' },
  { value: 'MEAL_FEE', label: '餐费' },
  { value: 'MEDICAL_FEE', label: '医疗费' },
  { value: 'DEPOSIT', label: '押金' }
]

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({ orgId: userStore.orgId })

const query = reactive({
  orgId: userStore.orgId,
  transactionType: '',
  pageNum: 1,
  pageSize: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await listTransactions(query)
    tableData.value = res.data?.records || res.data || []
    total.value = res.data?.total || tableData.value.length
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.pageNum = 1
  loadData()
}

const resetQuery = () => {
  query.pageNum = 1
  query.pageSize = 10
  query.transactionType = ''
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.keys(form).forEach(k => delete form[k])
  form.orgId = userStore.orgId
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }).then(() => {
    ElMessage.success('删除成功')
    loadData()
  })
}

const handleSubmit = async () => {
  try {
    await saveTransaction(form)
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const paymentActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '删除', type: 'danger', icon: Delete, onClick: (row) => handleDelete(row) }
]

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
