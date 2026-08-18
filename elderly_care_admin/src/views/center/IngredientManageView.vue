<template>
  <div class="ingredient-manage">
    <!-- 新增按钮 -->
    <div class="page-header">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon> 新增
      </el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column type="index" label="序号" width="60" />
      <el-table-column prop="ingredientName" label="物料名称" min-width="120" />
      <el-table-column prop="unit" label="单位" width="80" />
      <el-table-column prop="supplierName" label="供应商" min-width="120" />
      <el-table-column prop="wholesalePrice" label="批发价" width="100">
        <template #default="{ row }">{{ row.wholesalePrice || '-' }}</template>
      </el-table-column>
      <el-table-column prop="retailPrice" label="零售价" width="100">
        <template #default="{ row }">{{ row.retailPrice || '-' }}</template>
      </el-table-column>
      <el-table-column prop="purchasePrice" label="采购价" width="100">
        <template #default="{ row }">{{ row.purchasePrice || '-' }}</template>
      </el-table-column>
      <el-table-column prop="priceUpdatedAt" label="价格更新日期" width="160">
        <template #default="{ row }">{{ row.priceUpdatedAt || '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          <el-button link type="primary" @click="handlePriceUpdate(row)">价格更新</el-button>
          <el-button link type="primary" @click="handlePriceAnalysis(row)">价格分析</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <span class="total-text">共 {{ total }} 条</span>
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="prev, pager, next, sizes, jumper"
        background
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑食材' : '新增食材'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="物料名称" prop="ingredientName">
          <el-input v-model="form.ingredientName" placeholder="请输入物料名称" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" placeholder="请输入单位（如：斤、个、袋）" />
        </el-form-item>
        <el-form-item label="供应商" prop="defaultSupplierId">
          <el-select v-model="form.defaultSupplierId" placeholder="请选择供应商" style="width: 100%">
            <el-option v-for="s in supplierList" :key="s.supplierId" :label="s.supplierName" :value="s.supplierId" />
          </el-select>
        </el-form-item>
        <el-form-item label="批发价" prop="wholesalePrice">
          <el-input-number v-model="form.wholesalePrice" :precision="2" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="零售价" prop="retailPrice">
          <el-input-number v-model="form.retailPrice" :precision="2" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="采购价" prop="purchasePrice">
          <el-input-number v-model="form.purchasePrice" :precision="2" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 价格更新弹窗 -->
    <el-dialog v-model="priceDialogVisible" title="价格更新" width="500px" destroy-on-close>
      <el-form ref="priceFormRef" :model="priceForm" :rules="priceRules" label-width="100px">
        <div style="margin-bottom: 16px; color: #606266;">
          物料名称：<strong>{{ currentRow?.ingredientName }}</strong>
        </div>
        <el-form-item label="批发价" prop="wholesalePrice">
          <el-input-number v-model="priceForm.wholesalePrice" :precision="2" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="零售价" prop="retailPrice">
          <el-input-number v-model="priceForm.retailPrice" :precision="2" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="采购价" prop="purchasePrice">
          <el-input-number v-model="priceForm.purchasePrice" :precision="2" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="priceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitPrice">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  listIngredients, saveIngredient, updateIngredient, deleteIngredient,
  listSuppliers, updateIngredientPrice
} from '@/api/center.js'
import { useRouter } from 'vue-router'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

// 新增/编辑
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  ingredientId: null,
  ingredientName: '',
  unit: '',
  defaultSupplierId: null,
  wholesalePrice: null,
  retailPrice: null,
  purchasePrice: null
})
const rules = {
  ingredientName: [{ required: true, message: '请输入物料名称', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }]
}

// 价格更新
const priceDialogVisible = ref(false)
const priceFormRef = ref()
const currentRow = ref(null)
const priceForm = reactive({
  wholesalePrice: null,
  retailPrice: null,
  purchasePrice: null
})
const priceRules = {}

// 供应商列表
const supplierList = ref([])

async function fetchSuppliers() {
  try {
    const res = await listSuppliers({ pageNum: 1, pageSize: 999 })
    supplierList.value = res.data?.records || []
  } catch (e) { console.error(e) }
}

async function fetchData() {
  loading.value = true
  try {
    const res = await listIngredients({ pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { ingredientId: null, ingredientName: '', unit: '', defaultSupplierId: null, wholesalePrice: null, retailPrice: null, purchasePrice: null })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    ingredientId: row.ingredientId,
    ingredientName: row.ingredientName,
    unit: row.unit,
    defaultSupplierId: row.defaultSupplierId,
    wholesalePrice: row.wholesalePrice,
    retailPrice: row.retailPrice,
    purchasePrice: row.purchasePrice
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  try {
    if (isEdit.value) {
      await updateIngredient(form.ingredientId, form)
      ElMessage.success('修改成功')
    } else {
      await saveIngredient(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(isEdit.value ? '修改失败' : '新增失败')
  }
}

function handleDelete(row) {
  ElMessageBox.confirm('是否确认删除该食材？删除后将不可恢复。', '提示', { type: 'warning' })
    .then(async () => {
      await deleteIngredient(row.ingredientId)
      ElMessage.success('删除成功')
      fetchData()
    }).catch(() => {})
}

function handlePriceUpdate(row) {
  currentRow.value = row
  Object.assign(priceForm, {
    wholesalePrice: row.wholesalePrice,
    retailPrice: row.retailPrice,
    purchasePrice: row.purchasePrice
  })
  priceDialogVisible.value = true
}

async function handleSubmitPrice() {
  try {
    await updateIngredientPrice(currentRow.value.ingredientId, priceForm)
    ElMessage.success('价格更新成功')
    priceDialogVisible.value = false
    fetchData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('价格更新失败')
  }
}

function handlePriceAnalysis(row) {
  router.push({ path: '/center/meal/price-analysis', query: { id: row.ingredientId, name: row.ingredientName } })
}

onMounted(() => {
  fetchData()
  fetchSuppliers()
})
</script>

<style scoped>
.ingredient-manage { padding: 20px; }
.page-header { margin-bottom: 16px; }
.pagination-wrap {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  margin-top: 16px;
}
.total-text { color: #909399; font-size: 14px; margin-right: auto; }
</style>
