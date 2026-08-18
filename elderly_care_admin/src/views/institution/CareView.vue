<template>
  <CommonPage title="护理管理">
    <template #search>
      <el-form :model="query" inline>
        <el-form-item label="状态">
          <el-select v-model="query.taskStatus" placeholder="请选择" clearable style="width: 160px">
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
      <el-table-column prop="taskId" label="ID" min-width="80" show-overflow-tooltip />
      <el-table-column prop="taskType" label="任务类型" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          {{ getDictLabel('careTaskType', row.taskType) }}
        </template>
      </el-table-column>
      <el-table-column prop="taskTitle" label="任务标题" min-width="120" show-overflow-tooltip />
      <el-table-column prop="elderlyId" label="老人ID" min-width="120" show-overflow-tooltip />
      <el-table-column prop="assigneeId" label="护工ID" min-width="120" show-overflow-tooltip />
      <el-table-column label="计划时间" min-width="120" show-overflow-tooltip >
            <template #default="{ row }">{{ $fmt(row.scheduledTime) }}</template>
          </el-table-column>

      <el-table-column prop="taskStatus" label="状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.taskStatus)">{{ getDictLabel('careTaskStatus', row.taskStatus) }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" fixed="right" min-width="180" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="careActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无护理任务" />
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
        <el-form-item label="任务类型" prop="taskType">
          <el-select v-model="form.taskType" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务标题" prop="taskTitle">
          <el-input v-model="form.taskTitle" />
        </el-form-item>
        <el-form-item label="老人ID" prop="elderlyId">
          <el-input v-model="form.elderlyId" />
        </el-form-item>
        <el-form-item label="护工ID" prop="assigneeId">
          <el-input v-model="form.assigneeId" />
        </el-form-item>
        <el-form-item label="计划时间" prop="scheduledTime">
          <el-input v-model="form.scheduledTime" />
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
          <el-tag :type="getStatusType(statusForm.currentStatus)">{{ getDictLabel('careTaskStatus', statusForm.currentStatus) }}</el-tag>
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
import { listCareTasks, saveCareTask, updateCareTaskStatus } from '@/api/institution'
import { useUserStore } from '@/store/user'
import { getDictLabel } from '@/utils/dict'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const statusOptions = [{"value":"PENDING","label":"待执行"},{"value":"DONE","label":"已完成"},{"value":"CANCELLED","label":"已取消"}]
const typeOptions = [{"value":"BATHING","label":"洗浴"},{"value":"FEEDING","label":"进食"},{"value":"MEDICATION","label":"用药"},{"value":"TURNING","label":"翻身"}]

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
  statusForm.recordId = row.taskId
  statusForm.currentStatus = row.taskStatus
  statusForm.newStatus = ''
  statusVisible.value = true
  if (statusOptions) {
    availableStatuses.value = statusOptions.filter(s => s.value !== row.taskStatus)
  }
}

const confirmStatus = async () => {
  if (!statusForm.newStatus) {
    ElMessage.warning('请选择新状态')
    return
  }
  try {
    await updateCareTaskStatus(statusForm.recordId, statusForm.newStatus)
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
    const res = await listCareTasks(query)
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
      await saveCareTask(form)
      ElMessage.success('更新成功')
    } else {
      await saveCareTask(form)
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

const careActions = [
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
