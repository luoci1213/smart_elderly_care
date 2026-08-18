<template>
  <CommonPage title="护理服务">
    <template #action>
      <el-button type="primary" @click="handleAdd">新增服务</el-button>
    </template>

    <template #search>
      <el-form :model="query" inline @submit.prevent="handleSearch">
        <el-form-item label="关键词：">
          <el-input v-model="query.keyword" placeholder="服务名称/描述" clearable style="width: 220px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </template>

    <!-- 表格 -->
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column type="index" label="序号" width="60" :index="(index) => (query.pageNum - 1) * query.pageSize + index + 1" />
      <el-table-column prop="service_name" label="服务名称" min-width="120" />
      <el-table-column prop="description" label="服务描述" min-width="300" show-overflow-tooltip />
      <el-table-column label="操作" width="140" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="careServiceActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无护理服务" />
      </template>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑护理服务' : '新增护理服务'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="服务名称" prop="serviceName">
          <el-input v-model="form.serviceName" placeholder="请输入服务名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="关联表单">
          <el-select v-model="form.relatedForm" placeholder="请选择" clearable style="width: 100%">
            <el-option label="护理记录" value="care_record" />
            <el-option label="健康监测" value="health_monitor" />
            <el-option label="用药管理" value="medication" />
            <el-option label="膳食管理" value="meal" />
            <el-option label="外出登记" value="outing" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入服务描述" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认 -->
    <el-dialog v-model="deleteVisible" title="删除确认" width="400px">
      <p>是否确认删除该服务</p>
      <p style="color: #999; font-size: 13px;">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit, Delete } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import { listCareServices, saveCareService, updateCareService, deleteCareService } from '@/api/institution'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await listCareServices(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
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

const handleReset = () => {
  query.keyword = ''
  query.pageNum = 1
  loadData()
}

// ---- 新增/编辑 ----
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  serviceName: '',
  relatedForm: '',
  description: ''
})
const currentId = ref(null)

const rules = {
  serviceName: [{ required: true, message: '请输入服务名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入服务描述', trigger: 'blur' }]
}

const resetForm = () => {
  form.serviceName = ''
  form.relatedForm = ''
  form.description = ''
  currentId.value = null
  isEdit.value = false
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  currentId.value = row.serviceId
  form.serviceName = row.service_name || ''
  form.relatedForm = row.related_form || ''
  form.description = row.description || ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch { return }

  try {
    if (isEdit.value) {
      await updateCareService(currentId.value, form)
      ElMessage.success('更新成功')
    } else {
      await saveCareService({ ...form, creatorName: '管理员' })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

// ---- 删除 ----
const deleteVisible = ref(false)
const deleteTarget = ref(null)

const handleDelete = (row) => {
  deleteTarget.value = row
  deleteVisible.value = true
}

const confirmDelete = async () => {
  try {
    await deleteCareService(deleteTarget.value.serviceId)
    ElMessage.success('删除成功')
    deleteVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const careServiceActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '删除', type: 'danger', icon: Delete, onClick: (row) => handleDelete(row) }
]

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
