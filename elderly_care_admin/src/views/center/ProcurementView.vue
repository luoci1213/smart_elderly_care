<template>
  <div class="purchase-page">
    <!-- 搜索区域 -->
    <el-form :model="query" inline class="search-form">
      <el-form-item label="机构名称：">
        <el-select v-model="query.orgId" placeholder="请选择" clearable style="width: 200px">
          <el-option v-for="item in orgOptions" :key="item.orgId" :label="item.orgName" :value="item.orgId" />
        </el-select>
      </el-form-item>
      <el-form-item label="期望到货日期：">
        <el-date-picker
          v-model="query.expectedDate"
          type="date"
          placeholder="请选择"
          value-format="YYYY-MM-DD"
          style="width: 180px"
        />
      </el-form-item>
      <el-form-item label="状态：">
        <el-select v-model="query.status" placeholder="请选择" clearable style="width: 160px">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table v-loading="loading" :data="tableData" border stripe class="data-table">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column label="创建时间" min-width="160" show-overflow-tooltip >
            <template #default="{ row }">{{ $fmt(row.createTime) }}</template>
          </el-table-column>
      <el-table-column prop="applicantName" label="申请人" min-width="100" show-overflow-tooltip />
      <el-table-column prop="orgName" label="机构名称" min-width="140" show-overflow-tooltip />
      <el-table-column prop="itemCount" label="品种数" min-width="80" align="center" />
      <el-table-column label="期望到货日期" min-width="130" show-overflow-tooltip >
            <template #default="{ row }">{{ $fmt(row.expectedDate) }}</template>
          </el-table-column>
      <el-table-column prop="status" label="状态" min-width="100" align="center">
        <template #default="{ row }">
          {{ getStatusLabel(row.status) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="160" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 'ORDERED'" link type="primary" @click="handleShip(row)">发货</el-button>
          <el-button link type="primary" @click="handleDetail(row)">查看详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="query.pageNum"
      v-model:page-size="query.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, prev, pager, next, sizes, jumper"
      class="pagination"
      @change="loadData"
    />

    <!-- 查看详情弹窗 -->
    <el-dialog v-model="detailVisible" title="采购申请详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请单号">{{ detailForm.purchaseCode }}</el-descriptions-item>
        <el-descriptions-item label="机构名称">{{ detailForm.orgName }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detailForm.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ $fmt(detailForm.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="期望到货日期">{{ $fmt(detailForm.expectedDate) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusLabel(detailForm.status) }}</el-descriptions-item>
        <el-descriptions-item label="品种数">{{ detailForm.itemCount }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detailForm.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">采购明细</el-divider>
      <el-table :data="detailForm.items || []" border size="small" max-height="300">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="itemName" label="物品名称" min-width="120" />
        <el-table-column prop="specification" label="规格" min-width="100" />
        <el-table-column prop="quantity" label="数量" min-width="80" align="center" />
        <el-table-column prop="unit" label="单位" min-width="80" align="center" />
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      </el-table>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listProcurements, getPurchaseDetail, shipPurchase, listOrgs } from '@/api/center'

const statusOptions = [
  { value: 'ORDERED', label: '待发货' },
  { value: 'SHIPPED', label: '待收货' },
  { value: 'RECEIVED', label: '已收货' }
]

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const orgOptions = ref([])
const detailVisible = ref(false)

const query = reactive({
  orgId: '',
  expectedDate: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

const detailForm = reactive({
  purchaseCode: '',
  orgName: '',
  applicantName: '',
  createTime: '',
  expectedDate: '',
  status: '',
  itemCount: 0,
  remark: '',
  items: []
})

// 加载机构下拉列表
const loadOrgs = async () => {
  try {
    const res = await listOrgs({ pageNum: 1, pageSize: 999 })
    orgOptions.value = res.data?.records || res.data || []
  } catch (e) {
    console.error(e)
  }
}

// 加载表格数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await listProcurements(query)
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
  query.orgId = ''
  query.expectedDate = ''
  query.status = ''
  query.pageNum = 1
  query.pageSize = 10
  loadData()
}

const getStatusLabel = (status) => {
  const item = statusOptions.find(s => s.value === status)
  return item ? item.label : status || '-'
}

// 发货
const handleShip = (row) => {
  ElMessageBox.confirm('确认发货？', '提示', { type: 'info' }).then(async () => {
    try {
      await shipPurchase(row.purchaseId)
      ElMessage.success('发货成功')
      loadData()
    } catch (e) {
      console.error(e)
    }
  }).catch(() => {})
}

// 查看详情
const handleDetail = async (row) => {
  try {
    const res = await getPurchaseDetail(row.purchaseId)
    Object.assign(detailForm, res.data || row)
    if (!detailForm.items) detailForm.items = []
    detailVisible.value = true
  } catch (e) {
    // 接口不存在时用行数据显示
    Object.assign(detailForm, row)
    detailForm.items = row.items || []
    detailVisible.value = true
  }
}

onMounted(() => {
  loadOrgs()
  loadData()
})
</script>

<style scoped lang="scss">
.purchase-page {
  padding: 20px;
  background: #fff;
  border-radius: 4px;
}

.search-form {
  margin-bottom: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #ebeef5;

  :deep(.el-form-item__label) {
    font-weight: normal;
    color: #333;
  }
}

.data-table {
  width: 100%;
}

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
