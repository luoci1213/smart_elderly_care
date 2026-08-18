<template>
  <div class="procurement-create-page">
    <!-- 选择食材按钮 -->
    <div class="page-header">
      <el-button type="primary" @click="showIngredientDialog = true">
        选择食材<span v-if="form.items.length" class="badge">{{ form.items.length }}</span>
      </el-button>
    </div>

    <!-- 物料明细表 -->
    <el-table :data="form.items" border stripe style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="itemName" label="物料名称" min-width="100" align="center" />
      <el-table-column prop="unit" label="单位" min-width="70" align="center" />
      <el-table-column prop="supplierName" label="供应商" min-width="120" align="center" />
      <el-table-column prop="wholesalePrice" label="批发价" min-width="80" align="center">
        <template #default="{ row }">{{ Number(row.wholesalePrice || 0).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="retailPrice" label="零售价" min-width="80" align="center">
        <template #default="{ row }">{{ Number(row.retailPrice || 0).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="purchasePrice" label="采购价" min-width="80" align="center">
        <template #default="{ row }">{{ Number(row.purchasePrice || 0).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="采购数量" min-width="120" align="center">
        <template #default="{ row }">
          <el-input-number v-model="row.purchaseQuantity" :min="0" :precision="2" size="small" controls-position="right" style="width:110px" @change="calcTotal" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="70" align="center">
        <template #default="{ $index }">
          <el-button link type="danger" @click="removeItem($index)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 合计 -->
    <div class="summary-row">合计：采购品种数{{ form.items.length }}，采购总成本：{{ totalCost.toFixed(2) }}</div>

    <!-- 期望到货日期 -->
    <div class="form-row">
      <span class="label">期望到货日期</span>
      <el-select v-model="form.expectedDate" placeholder="请选择" style="width: 200px">
        <el-option v-for="d in dateOptions" :key="d.value" :label="d.label" :value="d.value" />
      </el-select>
    </div>

    <!-- 底部按钮 -->
    <div class="footer-btns">
      <el-button @click="$router.back()">返回</el-button>
      <el-button type="primary" @click="handleSave">保存</el-button>
      <el-button type="primary" @click="handleSaveAndSubmit">保存并提交</el-button>
    </div>

    <!-- 选择食材弹窗 -->
    <el-dialog v-model="showIngredientDialog" title="选择食材" width="800px">
      <el-table ref="ingTable" :data="ingredientList" border stripe max-height="400"
                @selection-change="handleSelectionChange" row-key="ingredientId">
        <el-table-column type="selection" width="45" reserve-selection />
        <el-table-column type="index" label="序号" width="55" align="center" />
        <el-table-column prop="itemName" label="物料名称" min-width="100" />
        <el-table-column prop="unit" label="单位" width="60" align="center" />
        <el-table-column prop="supplierName" label="供应商" min-width="120" />
        <el-table-column prop="wholesalePrice" label="批发价" width="80" align="center">
          <template #default="{ row }">{{ Number(row.wholesalePrice || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="retailPrice" label="零售价" width="80" align="center">
          <template #default="{ row }">{{ Number(row.retailPrice || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="purchasePrice" label="采购价" width="80" align="center">
          <template #default="{ row }">{{ Number(row.purchasePrice || 0).toFixed(2) }}</template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="showIngredientDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmSelectIngredients">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createProcurement, updateProcurement, getProcurementDetail, ingredientOptions } from '@/api/institution'

const route = useRoute()
const router = useRouter()
const isEdit = !!route.params.id
const editId = route.params.id

const showIngredientDialog = ref(false)
const ingredientList = ref([])
const selectedIngredients = ref([])

const form = reactive({
  orgId: 1,
  applicantName: '张三',
  expectedDate: '',
  remark: '',
  items: []
})

const totalCost = computed(() => {
  return form.items.reduce((sum, item) => sum + (Number(item.purchasePrice || 0) * Number(item.purchaseQuantity || 0)), 0)
})

// 生成未来7天日期选项
const dateOptions = computed(() => {
  const opts = []
  for (let i = 1; i <= 7; i++) {
    const d = new Date()
    d.setDate(d.getDate() + i)
    const y = d.getFullYear(), m = String(d.getMonth() + 1).padStart(2, '0'), day = String(d.getDate()).padStart(2, '0')
    opts.push({ value: `${y}-${m}-${day}`, label: `${m}月${day}日` })
  }
  return opts
})

function calcTotal() { /* 触发 computed 重算 */ }

function removeItem(index) {
  form.items.splice(index, 1)
}

async function loadIngredients() {
  try {
    const res = await ingredientOptions({ orgId: 1 })
    ingredientList.value = res.data || []
  } catch (e) { console.error(e) }
}

function handleSelectionChange(rows) {
  selectedIngredients.value = rows
}

function confirmSelectIngredients() {
  const existingIds = new Set(form.items.map(i => i.itemName))
  for (const ing of selectedIngredients.value) {
    if (!existingIds.has(ing.itemName)) {
      form.items.push({
        itemName: ing.itemName,
        unit: ing.unit,
        supplierName: ing.supplierName || '',
        wholesalePrice: ing.wholesalePrice,
        retailPrice: ing.retailPrice,
        purchasePrice: ing.purchasePrice,
        purchaseQuantity: 0
      })
    }
  }
  showIngredientDialog.value = false
  ElMessage.success(`已添加 ${selectedIngredients.value.length} 种食材`)
}

async function handleSave() {
  try {
    const data = {
      ...form,
      expectedDate: form.expectedDate || null,
      itemCount: form.items.length,
      totalCost: totalCost.value,
      status: isEdit ? (route.query.status || 'DRAFT') : 'DRAFT'
    }
    if (isEdit) {
      await updateProcurement(editId, data)
      ElMessage.success('保存成功')
    } else {
      await createProcurement(data)
      ElMessage.success('创建成功')
    }
    console.log('[采购申请] 保存数据：', JSON.parse(JSON.stringify(data)))
    router.push('/institution/procurement')
  } catch (e) { console.error(e) }
}

async function handleSaveAndSubmit() {
  try {
    const data = {
      ...form,
      expectedDate: form.expectedDate || null,
      itemCount: form.items.length,
      totalCost: totalCost.value,
      status: 'PENDING'
    }
    if (isEdit) {
      await updateProcurement(editId, data)
    } else {
      await createProcurement(data)
    }
    console.log('[采购申请] 保存并提交：', JSON.parse(JSON.stringify(data)))
    ElMessage.success('提交成功')
    router.push('/institution/procurement')
  } catch (e) { console.error(e) }
}

onMounted(async () => {
  loadIngredients()
  if (isEdit) {
    try {
      const res = await getProcurementDetail(editId)
      const d = res.data
      form.applicantName = d.applicantName || ''
      form.expectedDate = d.expectedDate || ''
      form.remark = d.remark || ''
      form.items = (d.items || []).map(i => ({ ...i }))
      console.log('[采购申请-编辑] 加载数据：', JSON.parse(JSON.stringify(d)))
    } catch (e) { console.error(e) }
  }
})
</script>

<style scoped>
.procurement-create-page { padding: 16px; }
.page-header { margin-bottom: 16px; }
.badge {
  display: inline-block;
  background: #f56c6c;
  color: #fff;
  font-size: 12px;
  padding: 0 6px;
  border-radius: 10px;
  margin-left: 4px;
  vertical-align: top;
  line-height: 18px;
}
.summary-row {
  margin-top: 12px;
  font-size: 14px;
  color: #303133;
}
.form-row {
  margin-top: 20px;
  display: flex;
  align-items: center;
}
.form-row .label {
  width: 100px;
  text-align: right;
  margin-right: 12px;
  color: #606266;
}
.footer-btns {
  margin-top: 30px;
  text-align: center;
}
.footer-btns .el-button { min-width: 90px; }
</style>
