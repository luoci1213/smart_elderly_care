<template>
  <CommonPage title="巡检/查房管理">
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
      <el-table-column prop="roundId" label="ID" min-width="80" show-overflow-tooltip />
      <el-table-column prop="elderlyId" label="老人ID" min-width="120" show-overflow-tooltip />
      <el-table-column prop="roundType" label="查房类型" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatRoundType(row.roundType) }}
        </template>
      </el-table-column>
      <el-table-column label="日期" min-width="120" show-overflow-tooltip >
            <template #default="{ row }">{{ $fmt(row.roundDate) }}</template>
          </el-table-column>
      <el-table-column prop="findings" label="发现" min-width="120" show-overflow-tooltip />
      <el-table-column prop="nurseId" label="护士" min-width="120" show-overflow-tooltip />


      <el-table-column label="操作" fixed="right" min-width="170">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑' : '新增'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="ID" prop="roundId">
          <el-input v-model="form.roundId" />
        </el-form-item>
        <el-form-item label="老人ID" prop="elderlyId">
          <el-input v-model="form.elderlyId" />
        </el-form-item>
        <el-form-item label="查房类型" prop="roundType">
          <el-select v-model="form.roundType" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="roundDate">
          <el-input v-model="form.roundDate" />
        </el-form-item>
        <el-form-item label="发现" prop="findings">
          <el-input v-model="form.findings" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="护士" prop="nurseId">
          <el-input v-model="form.nurseId" />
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
import CommonPage from '@/components/common/CommonPage.vue'
import { listWardRounds, saveWardRound } from '@/api/institution'
import { useUserStore } from '@/store/user'

const typeOptions = [
  { value: 'ROUTINE', label: '常规查房' },
  { value: 'FOLLOW_UP', label: '随访查房' },
  { value: 'NIGHT', label: '夜间查房' },
  { value: 'SPECIAL', label: '特殊查房' }
]

const formatRoundType = (value) => {
  return typeOptions.find(item => item.value === value)?.label || value
}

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
    const res = await listWardRounds(query)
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
      await saveWardRound(form)
      ElMessage.success('更新成功')
    } else {
      await saveWardRound(form)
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
