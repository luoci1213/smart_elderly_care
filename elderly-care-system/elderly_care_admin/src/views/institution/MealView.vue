<template>
  <CommonPage title="膳食管理">
    <template #search>
      <el-form :model="query" inline>
        <el-form-item label="餐别">
          <el-select v-model="query.mealType" placeholder="请选择" clearable style="width: 160px">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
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
      <el-table-column prop="recordId" label="ID" min-width="80" show-overflow-tooltip />
      <el-table-column prop="elderlyId" label="老人ID" min-width="120" show-overflow-tooltip />
      <el-table-column prop="mealType" label="餐别" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          {{ getDictLabel('mealType', row.mealType) }}
        </template>
      </el-table-column>
      <el-table-column label="日期" min-width="120" show-overflow-tooltip >
            <template #default="{ row }">{{ $fmt(row.mealDate) }}</template>
          </el-table-column>
      <el-table-column prop="calories" label="热量" min-width="120" show-overflow-tooltip />
      <el-table-column prop="satisfaction" label="满意度" min-width="120" show-overflow-tooltip />


      <el-table-column label="操作" fixed="right" min-width="120" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="mealActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无膳食记录" />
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
        <el-form-item label="餐别" prop="mealType">
          <el-select v-model="form.mealType" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="mealDate">
          <el-input v-model="form.mealDate" />
        </el-form-item>
        <el-form-item label="热量" prop="calories">
          <el-input v-model="form.calories" />
        </el-form-item>
        <el-form-item label="满意度" prop="satisfaction">
          <el-input v-model="form.satisfaction" />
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
import EmptyState from '@/components/common/EmptyState.vue'
import { listMeals, saveMeal } from '@/api/institution'
import { useUserStore } from '@/store/user'
import { getDictLabel } from '@/utils/dict'

const typeOptions = [{"value":"BREAKFAST","label":"早餐"},{"value":"LUNCH","label":"午餐"},{"value":"DINNER","label":"晚餐"},{"value":"SNACK","label":"加餐"}]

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
    const res = await listMeals(query)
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
      await saveMeal(form)
      ElMessage.success('更新成功')
    } else {
      await saveMeal(form)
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

const mealActions = [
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
