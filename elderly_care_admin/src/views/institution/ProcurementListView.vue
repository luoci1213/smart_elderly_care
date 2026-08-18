<template>
  <div class="procurement-page">
    <!-- 工具栏 -->
    <SearchToolbar title="采购申请">
      <template #right>
        <el-button type="primary" :icon="Plus" @click="handleCreate">创建采购申请</el-button>
      </template>
    </SearchToolbar>

    <!-- 表格 -->
    <el-table v-loading="loading" :data="tableData" border stripe style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column label="创建时间" min-width="160" align="center">
        <template #default="{ row }">{{ $fmt(row.createTime) }}</template>
      </el-table-column>
      <el-table-column prop="applicantName" label="申请人" min-width="100" align="center" />
      <el-table-column prop="itemCount" label="品种数" min-width="80" align="center" />
      <el-table-column prop="totalCost" label="实际采购成本" min-width="120" align="center">
        <template #default="{ row }"><AmountText :value="row.totalCost" /></template>
      </el-table-column>
      <el-table-column prop="status" label="状态" min-width="100" align="center">
        <template #default="{ row }"><el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" min-width="240" fixed="right" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="procActions(row)" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无采购申请" />
      </template>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="query.pageNum"
      v-model:page-size="query.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
      @current-change="loadData"
      @size-change="loadData"
      style="margin-top: 16px; justify-content: flex-end"
    />

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteVisible" title="删除确认" width="420px">
      <p style="font-size:15px;margin-bottom:8px;font-weight:500">是否确认删除该采购申请</p>
      <p style="color:#909399;font-size:13px">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import AmountText from '@/components/common/AmountText.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { listProcurement, deleteProcurement, submitProcurement, withdrawProcurement, shipProcurement } from '@/api/institution'
import { PROCUREMENT_STATUS, PROCUREMENT_ACTIONS } from './procurementConfig'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const deleteVisible = ref(false)
const deleteTarget = ref(null)

const query = reactive({ orgId: 1, status: '', pageNum: 1, pageSize: 10 })

// 反向映射：全局拦截器可能把 status 翻译成中文（如 PENDING→'待执行'），这里强制还原为英文原始值
const STATUS_REVERSE_MAP = { '待执行': 'PENDING', '待提交': 'DRAFT', '待收货': 'PENDING', '已收货': 'RECEIVED' }
function fixStatus(records) {
  return records.map(r => {
    if (STATUS_REVERSE_MAP[r.status]) r.status = STATUS_REVERSE_MAP[r.status]
    return r
  })
}

// 状态显示名（统一引用共享配置）
function statusLabel(status) {
  return PROCUREMENT_STATUS[status]?.label || status
}
function statusTagType(status) {
  return { DRAFT: 'info', PENDING: 'warning', RECEIVED: 'success', REJECTED: 'danger' }[status] || 'info'
}
// 某状态对应的操作按钮列表
function actionList(status) {
  return PROCUREMENT_ACTIONS[status] || []
}
// 按行状态映射为 OpButtons 配置（onClick 仍走原 handleAction 分发，逻辑不变）
function procActions(row) {
  return actionList(row.status).map(act => ({
    key: act.key,
    label: act.label,
    type: act.type,
    onClick: (r) => handleAction(act, r)
  }))
}

async function loadData() {
  loading.value = true
  try {
    const res = await listProcurement(query)
    let records = res.data?.records || []
    records = fixStatus(records)
    tableData.value = records
    total.value = res.data?.total || 0
    console.log('[采购申请列表] 数据加载完成：', JSON.parse(JSON.stringify(tableData.value)), `共 ${total.value} 条`)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function handleCreate() {
  router.push('/institution/procurement/create')
}

function handleEdit(row) {
  router.push(`/institution/procurement/edit/${row.id}`)
}

function handleDetail(row, mode) {
  router.push(`/institution/procurement/detail/${row.id}?mode=${mode}`)
}

// 操作按钮统一分发
function handleAction(act, row) {
  switch (act.key) {
    case 'edit':    return handleEdit(row)
    case 'delete':  return handleDelete(row)
    case 'submit':  return handleSubmit(row)
    case 'withdraw':return handleWithdraw(row)
    case 'ship':    return handleShip(row)
    case 'view':    return handleDetail(row, 'view')
    case 'receive': return handleDetail(row, 'receive')
  }
}

async function handleShip(row) {
  try {
    await ElMessageBox.confirm('确认该采购单已发货？', '提示', { type: 'warning' })
    await shipProcurement(row.id)
    ElMessage.success('已确认发货')
    loadData()
  } catch (e) { if (e !== 'cancel') console.error(e) }
}

function handleDelete(row) {
  deleteTarget.value = row
  deleteVisible.value = true
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  try {
    await deleteProcurement(deleteTarget.value.id)
    ElMessage.success('删除成功')
    deleteVisible.value = false
    loadData()
  } catch (e) { console.error(e) }
}

async function handleSubmit(row) {
  try {
    await ElMessageBox.confirm('确认提交该采购申请？', '提示', { type: 'info' })
    await submitProcurement(row.id)
    ElMessage.success('提交成功')
    loadData()
  } catch (e) { if (e !== 'cancel') console.error(e) }
}

async function handleWithdraw(row) {
  try {
    await ElMessageBox.confirm('确认撤回该采购申请？', '提示', { type: 'warning' })
    await withdrawProcurement(row.id)
    ElMessage.success('撤回成功')
    loadData()
  } catch (e) { if (e !== 'cancel') console.error(e) }
}

onMounted(() => loadData())
</script>

<style scoped>
.procurement-page { padding: 16px; }
.pagination { display: flex; }
</style>
