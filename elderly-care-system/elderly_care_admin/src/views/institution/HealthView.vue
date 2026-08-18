<template>
  <CommonPage title="健康监测">
    <template #search>
      <el-form :model="query" inline>
        <el-form-item label="老人ID">
          <el-input v-model="query.elderlyId" placeholder="请输入" clearable style="width: 180px" />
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
      <el-table-column prop="recordId" label="ID" min-width="80" show-overflow-tooltip />
      <el-table-column prop="elderlyId" label="老人ID" min-width="120" show-overflow-tooltip />
      <el-table-column prop="recordType" label="记录类型" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          {{ getDictLabel('vitalSignType', row.recordType) }}
        </template>
      </el-table-column>
      <el-table-column prop="recordValue" label="记录值" min-width="120" show-overflow-tooltip />
      <el-table-column label="记录时间" min-width="120" show-overflow-tooltip >
            <template #default="{ row }">{{ $fmt(row.recordTime) }}</template>
          </el-table-column>
      <el-table-column prop="operatorId" label="操作人" min-width="120" show-overflow-tooltip />


      <el-table-column label="操作" fixed="right" min-width="150" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="healthActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无健康监测记录" />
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
        <el-form-item label="ID" prop="recordId">
          <el-input v-model="form.recordId" />
        </el-form-item>
        <el-form-item label="老人ID" prop="elderlyId">
          <el-input v-model="form.elderlyId" />
        </el-form-item>
        <el-form-item label="记录类型" prop="recordType">
          <el-select v-model="form.recordType" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="记录值" prop="recordValue">
          <el-input v-model="form.recordValue" />
        </el-form-item>
        <el-form-item label="记录时间" prop="recordTime">
          <el-input v-model="form.recordTime" />
        </el-form-item>
        <el-form-item label="操作人" prop="operatorId">
          <el-input v-model="form.operatorId" />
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
import { listVitalSigns, saveVitalSign } from '@/api/institution'
import { useUserStore } from '@/store/user'
import { getDictLabel } from '@/utils/dict'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const typeOptions = [{"value":"BLOOD_PRESSURE","label":"血压"},{"value":"BLOOD_SUGAR","label":"血糖"},{"value":"HEART_RATE","label":"心率"},{"value":"TEMPERATURE","label":"体温"}]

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


const loadData = async () => {
  loading.value = true
  try {
    const res = await listVitalSigns(query)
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
      await saveVitalSign(form)
      ElMessage.success('更新成功')
    } else {
      await saveVitalSign(form)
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

const healthActions = [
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
