<template>
  <CommonPage title="事件/审批管理">
    <template #search>
      <el-form :model="query" inline>
        <el-form-item label="类型">
          <el-select v-model="query.approvalType" placeholder="请选择" clearable style="width: 160px">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="请选择" clearable style="width: 160px">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </template>

    <template #action>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </template>

    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="approvalId" label="ID" min-width="80" show-overflow-tooltip />
      <el-table-column prop="approvalType" label="审批类型" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          {{ getDictLabel('approvalType', row.approvalType) }}
        </template>
      </el-table-column>
      <el-table-column prop="applicantId" label="申请人" min-width="120" show-overflow-tooltip />
      <el-table-column label="申请时间" min-width="120" show-overflow-tooltip >
            <template #default="{ row }">{{ $fmt(row.createdAt) }}</template>
          </el-table-column>
      <el-table-column prop="finalOpinion" label="审批意见" min-width="120" show-overflow-tooltip />

      <el-table-column prop="status" label="状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getDictLabel('approvalStatus', row.status) }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" fixed="right" min-width="200" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="approvalActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无审批记录" />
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑' : '新增'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="审批类型" prop="approvalType">
          <el-select v-model="form.approvalType" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请人" prop="applicantId">
          <el-input v-model="form.applicantId" />
        </el-form-item>
        <el-form-item label="申请时间" prop="createdAt">
          <el-input v-model="form.createdAt" />
        </el-form-item>
        <el-form-item label="审批意见" prop="finalOpinion">
          <el-input v-model="form.finalOpinion" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="statusVisible" title="状态变更" width="400px">
      <el-form :model="statusForm" label-width="80px">
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(statusForm.currentStatus)">{{ getDictLabel('approvalStatus', statusForm.currentStatus) }}</el-tag>
        </el-form-item>
        <el-form-item label="新状态">
          <el-select v-model="statusForm.newStatus" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in availableStatuses" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmStatus">确定</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, Delete, Refresh } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { listApprovals, saveApproval, updateApprovalStatus } from '@/api/institution'
import { useUserStore } from '@/store/user'
import { getDictLabel } from '@/utils/dict'

const statusOptions = [{"value":"PENDING","label":"待审批"},{"value":"APPROVED","label":"已通过"},{"value":"REJECTED","label":"已驳回"}]
const typeOptions = [{"value":"OUTING","label":"外出申请"},{"value":"BED_TRANSFER","label":"转床申请"},{"value":"REFUND","label":"退款申请"},{"value":"RECTIFICATION","label":"整改申请"}]

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({ orgId: userStore.orgId })

const query = reactive({
  orgId: userStore.orgId,
  pageNum: 1,
  pageSize: 10
})

const statusVisible = ref(false)
const statusForm = reactive({ recordId: null, currentStatus: '', newStatus: '' })
const availableStatuses = ref([])

const handleStatus = (row) => {
  statusForm.recordId = row.approvalId
  statusForm.currentStatus = row.status
  statusForm.newStatus = ''
  statusVisible.value = true
  if (statusOptions) {
    availableStatuses.value = statusOptions.filter(s => s.value !== row.status)
  }
}

const confirmStatus = async () => {
  if (!statusForm.newStatus) {
    ElMessage.warning('请选择新状态')
    return
  }
  try {
    await updateApprovalStatus(statusForm.recordId, statusForm.newStatus)
    ElMessage.success('状态更新成功')
    statusVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listApprovals(query)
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
  Object.keys(query).forEach(k => {
    if (!['orgId', 'pageNum', 'pageSize'].includes(k)) delete query[k]
  })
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
    if (isEdit.value) {
      await saveApproval(form)
      ElMessage.success('更新成功')
    } else {
      await saveApproval(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const getStatusType = (status) => {
  const map = { ACTIVE: 'success', DONE: 'success', COMPLETED: 'success', PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', OCCUPIED: 'danger', AVAILABLE: 'success', M: 'primary', F: 'danger' }
  return map[status] || 'info'
}

const approvalActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '状态', type: 'success', icon: Refresh, onClick: (row) => handleStatus(row) },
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
