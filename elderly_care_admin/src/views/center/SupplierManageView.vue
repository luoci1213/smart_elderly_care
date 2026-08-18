<template>
  <div class="supplier-page">
    <!-- 新增按钮 -->
    <div class="page-header">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>

    <!-- 表格 -->
    <el-table v-loading="loading" :data="tableData" border stripe class="data-table">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="supplierName" label="供应商名称" min-width="160" show-overflow-tooltip />
      <el-table-column prop="ingredientCount" label="供给食材数" min-width="110" align="center">
        <template #default="{ row }">
          <span style="color: #409EFF; font-weight: 500;">{{ row.ingredientCount || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="contactPerson" label="联系人" min-width="100" show-overflow-tooltip />
      <el-table-column prop="contactPhone" label="联系电话" min-width="140" show-overflow-tooltip />
      <el-table-column label="操作" width="140" fixed="right" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="primary" @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑供应商' : '新增供应商'" width="500px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="供应商名称" prop="supplierName">
          <el-input v-model="form.supplierName" placeholder="请输入供应商名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="form.contactPerson" placeholder="请输入联系人" maxlength="20" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" maxlength="20" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗（普通） -->
    <el-dialog v-model="deleteVisible" title="删除确认" width="400px">
      <p style="margin: 0 0 8px; color: #303133;">是否确认删除该供应商</p>
      <p style="margin: 0; color: #909399; font-size: 13px;">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗（有关联食材） -->
    <el-dialog v-model="deleteAssocVisible" title="删除确认" width="400px">
      <p style="margin: 0 0 8px; color: #303133;">该供应商关联了若干食材</p>
      <p style="margin: 0; color: #909399; font-size: 13px;">暂不支持删除操作</p>
      <template #footer>
        <el-button @click="deleteAssocVisible = false">取消</el-button>
        <el-button type="primary" @click="deleteAssocVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listSuppliers, saveSupplier, updateSupplier, deleteSupplier } from '@/api/center'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const deleteVisible = ref(false)
const deleteAssocVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentRow = ref(null)

const query = reactive({
  pageNum: 1,
  pageSize: 10
})

const form = reactive({
  supplierId: null,
  supplierName: '',
  contactPerson: '',
  contactPhone: ''
})

const formRules = {
  supplierName: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }],
  contactPerson: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await listSuppliers(query)
    tableData.value = res.data?.records || res.data || []
    total.value = res.data?.total || tableData.value.length
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  form.supplierId = null
  form.supplierName = ''
  form.contactPerson = ''
  form.contactPhone = ''
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  form.supplierId = row.supplierId
  form.supplierName = row.supplierName || ''
  form.contactPerson = row.contactPerson || ''
  form.contactPhone = row.contactPhone || ''
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  currentRow.value = row
  if (row.ingredientCount > 0) {
    deleteAssocVisible.value = true
  } else {
    deleteVisible.value = true
  }
}

// 确认删除
const confirmDelete = async () => {
  try {
    await deleteSupplier(currentRow.value.supplierId)
    ElMessage.success('删除成功')
    deleteVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  try {
    if (isEdit.value) {
      await updateSupplier(form.supplierId, form)
      ElMessage.success('修改成功')
    } else {
      await saveSupplier(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.supplier-page {
  padding: 20px;
  background: #fff;
  border-radius: 4px;
}

.page-header {
  margin-bottom: 16px;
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
