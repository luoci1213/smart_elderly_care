<template>
  <div class="medication-add-page">
    <!-- 表单区域 -->
    <div class="form-section">
      <div class="form-row">
        <span class="form-label">登记日期：</span>
        <el-date-picker
          v-model="formData.registerDate"
          type="date"
          placeholder="请选择"
          value-format="YYYY-MM-DD"
          style="width: 200px"
        />
      </div>
      <div class="form-row">
        <span class="form-label">家属姓名：</span>
        <el-input v-model="formData.familyName" placeholder="" style="width: 200px" />
      </div>

      <!-- 药品区域 -->
      <div class="drugs-section">
        <span class="form-label" style="align-self: flex-start; margin-top: 8px;">药品：</span>
        <div style="flex: 1">
          <el-button type="primary" @click="openDrugDialog(null)" style="margin-bottom: 12px">新增</el-button>

          <el-table :data="drugList" border stripe style="width: 100%">
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="drugName" label="药品名称" min-width="120" />
            <el-table-column label="数量" min-width="100">
              <template #default="{ row }">{{ row.quantity }}{{ row.unit }}</template>
            </el-table-column>
            <el-table-column label="有效期" min-width="110" >
            <template #default="{ row }">{{ $fmt(row.expiryDate) }}</template>
          </el-table-column>
            <el-table-column label="剂量" min-width="80">
              <template #default="{ row }">{{ row.dosage }}{{ row.dosageUnit }}</template>
            </el-table-column>
            <el-table-column prop="usageMethod" label="服法" min-width="140" show-overflow-tooltip />
            <el-table-column label="操作" width="120" align="center">
              <template #default="{ row, $index }">
                <el-button type="primary" link size="small" @click="openDrugDialog(row, $index)">编辑</el-button>
                <el-button type="danger" link size="small" @click="removeDrug($index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>

    <!-- 按钮 -->
    <div class="btn-group">
      <el-button type="primary" @click="handleSave">保存</el-button>
      <el-button @click="goBack">取消</el-button>
    </div>

    <!-- 新增/编辑药品弹窗 -->
    <el-dialog
      v-model="drugDialogVisible"
      :title="drugEditIndex !== null ? '编辑药品' : '新增药品'"
      width="500px"
      @close="resetDrugForm"
    >
      <el-form :model="drugForm" label-width="80px">
        <el-form-item label="*药品名称：">
          <el-select
            v-model="drugForm.drugName"
            filterable
            clearable
            placeholder="从药品库选择，或输入后新增"
            style="width: 100%"
            @change="onDrugSelect"
          >
            <el-option
              v-for="d in drugMasterList"
              :key="d.drugId"
              :label="d.drugName + (d.spec ? '（' + d.spec + '）' : '')"
              :value="d.drugName"
            />
          </el-select>
          <el-button link type="primary" style="margin-top: 4px" @click="showAddMaster = true">
            药品库里没有？点此新增到药品库
          </el-button>
        </el-form-item>
        <el-form-item label="*数量：">
          <div style="display: flex; gap: 8px;">
            <el-input-number v-model="drugForm.quantity" :min="1" controls-position="right" style="width: 120px" />
            <el-select v-model="drugForm.unit" style="width: 100px">
              <el-option label="盒" value="盒" />
              <el-option label="瓶" value="瓶" />
              <el-option label="粒" value="粒" />
              <el-option label="包" value="包" />
              <el-option label="片" value="片" />
              <el-option label="支" value="支" />
              <el-option label="ML" value="ML" />
              <el-option label="袋" value="袋" />
            </el-select>
          </div>
        </el-form-item>
        <el-form-item label="有效期：">
          <el-date-picker
            v-model="drugForm.expiryDate"
            type="date"
            placeholder="请选择"
            value-format="YYYY-MM-DD"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="剂量：">
          <div style="display: flex; gap: 8px;">
            <el-input v-model="drugForm.dosage" placeholder="" style="width: 100px" />
            <el-select v-model="drugForm.dosageUnit" style="width: 100px">
              <el-option label="粒" value="粒" />
              <el-option label="ML" value="ML" />
              <el-option label="mg" value="mg" />
              <el-option label="g" value="g" />
              <el-option label="片" value="片" />
              <el-option label="IU" value="IU" />
              <el-option label="mcg" value="mcg" />
            </el-select>
          </div>
        </el-form-item>
        <el-form-item label="服法：">
          <el-input v-model="drugForm.usageMethod" type="textarea" :rows="3" placeholder="" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="drugDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDrug">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新增药品到药品库弹窗 -->
    <el-dialog
      v-model="showAddMaster"
      title="新增药品到药品库"
      width="440px"
      append-to-body
      @close="resetMasterForm"
    >
      <el-form :model="masterForm" label-width="100px">
        <el-form-item label="*药品名称：">
          <el-input v-model="masterForm.drugName" placeholder="如 硝苯地平缓释片" />
        </el-form-item>
        <el-form-item label="规格：">
          <el-input v-model="masterForm.spec" placeholder="如 10mg*30片" />
        </el-form-item>
        <el-form-item label="默认包装单位：">
          <el-select v-model="masterForm.defaultUnit" style="width: 140px">
            <el-option label="盒" value="盒" />
            <el-option label="瓶" value="瓶" />
            <el-option label="粒" value="粒" />
            <el-option label="包" value="包" />
            <el-option label="片" value="片" />
            <el-option label="支" value="支" />
            <el-option label="ML" value="ML" />
            <el-option label="袋" value="袋" />
          </el-select>
        </el-form-item>
        <el-form-item label="默认剂量单位：">
          <el-select v-model="masterForm.defaultDosageUnit" style="width: 140px">
            <el-option label="粒" value="粒" />
            <el-option label="ML" value="ML" />
            <el-option label="mg" value="mg" />
            <el-option label="g" value="g" />
            <el-option label="片" value="片" />
            <el-option label="IU" value="IU" />
            <el-option label="mcg" value="mcg" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类：">
          <el-input v-model="masterForm.category" placeholder="如 降压药" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddMaster = false">取消</el-button>
        <el-button type="primary" @click="saveMasterDrug">确定新增</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const mode = ref(route.query.mode || 'add')
const registerId = ref(parseInt(route.query.id) || null)
const elderlyId = ref(parseInt(route.query.elderlyId) || 0)

const formData = reactive({
  registerDate: '',
  familyName: ''
})

const drugList = ref([])
const drugDialogVisible = ref(false)
const drugEditIndex = ref(null)
const drugMasterList = ref([])
const showAddMaster = ref(false)

const drugForm = reactive({
  drugName: '',
  quantity: 1,
  unit: '盒',
  expiryDate: '',
  dosage: '',
  dosageUnit: '粒',
  usageMethod: ''
})

const masterForm = reactive({
  drugName: '',
  spec: '',
  defaultUnit: '盒',
  defaultDosageUnit: '粒',
  category: ''
})

function resetDrugForm() {
  Object.assign(drugForm, {
    drugName: '', quantity: 1, unit: '盒', expiryDate: '', dosage: '', dosageUnit: '粒', usageMethod: ''
  })
  drugEditIndex.value = null
}

function openDrugDialog(row, index) {
  loadDrugMaster()
  if (row != null && index !== undefined) {
    drugEditIndex.value = index
    Object.assign(drugForm, { ...row })
  } else {
    resetDrugForm()
  }
  drugDialogVisible.value = true
}

// 加载药品字典（库）
async function loadDrugMaster() {
  try {
    const res = await request.get('/web/institution/drug-master/list')
    drugMasterList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

// 选中药品后，带入默认单位/剂量单位
function onDrugSelect(name) {
  const picked = drugMasterList.value.find(d => d.drugName === name)
  if (picked) {
    if (picked.defaultUnit) drugForm.unit = picked.defaultUnit
    if (picked.defaultDosageUnit) drugForm.dosageUnit = picked.defaultDosageUnit
  }
}

function resetMasterForm() {
  Object.assign(masterForm, {
    drugName: '', spec: '', defaultUnit: '盒', defaultDosageUnit: '粒', category: ''
  })
}

// 新增药品到药品库
async function saveMasterDrug() {
  if (!masterForm.drugName.trim()) {
    ElMessage.warning('请输入药品名称')
    return
  }
  try {
    const res = await request.post('/web/institution/drug-master', { ...masterForm })
    const saved = res.data || {}
    await loadDrugMaster()
    // 自动选中刚新增的药品，并带入默认单位
    drugForm.drugName = saved.drugName || masterForm.drugName.trim()
    if (saved.defaultUnit) drugForm.unit = saved.defaultUnit
    if (saved.defaultDosageUnit) drugForm.dosageUnit = saved.defaultDosageUnit
    showAddMaster.value = false
    ElMessage.success('已加入药品库')
  } catch (e) {
    console.error(e)
    ElMessage.error('新增失败')
  }
}

function confirmDrug() {
  if (!drugForm.drugName.trim()) {
    ElMessage.warning('请输入药品名称')
    return
  }
  const item = { ...drugForm }
  if (drugEditIndex.value !== null) {
    drugList.value[drugEditIndex.value] = item
  } else {
    drugList.value.push(item)
  }
  drugDialogVisible.value = false
}

function removeDrug(index) {
  drugList.value.splice(index, 1)
}

async function handleSave() {
  if (!formData.registerDate) {
    ElMessage.warning('请选择登记日期')
    return
  }
  if (drugList.value.length === 0) {
    ElMessage.warning('请至少添加一种药品')
    return
  }
  try {
    const body = {
      elderlyId: elderlyId.value,
      registrarId: 3, // 当前登录用户ID（实际应从store取）
      handlerId: 4,
      familyName: formData.familyName,
      registerDate: formData.registerDate,
      drugs: drugList.value
    }

    if (mode.value === 'edit' && registerId.value) {
      await request.put(`/web/institution/medication-register/${registerId.value}`, body)
      ElMessage.success('更新成功')
    } else {
      await request.post('/web/institution/medication-register', body)
      ElMessage.success('保存成功')
    }
    router.back()
  } catch (e) {
    console.error(e)
    ElMessage.error(mode.value === 'edit' ? '更新失败' : '保存失败')
  }
}

function goBack() {
  router.back()
}

// 加载页面数据
onMounted(async () => {
  // 先加载药品字典（新增/编辑弹窗里都要用）
  await loadDrugMaster()

  if (mode.value === 'edit' && registerId.value != null) {
    // 编辑模式：加载该登记已有的药品
    try {
      const res = await request.get('/web/institution/medication-register/drugs', {
        params: { registerId: registerId.value }
      })
      drugList.value = res.data || []
      // 加载主表信息
      const detailRes = await request.get('/web/institution/medication-register/detail-list', {
        params: { elderlyId: elderlyId.value, pageSize: 100 }
      })
      const record = (detailRes.data?.list || []).find(r => r.id === registerId.value)
      if (record) {
        formData.registerDate = record.registerDate
        formData.familyName = record.familyName || ''
      }
    } catch (e) {
      console.error(e)
    }
  }
  // 新增模式：表格留空，药品由用户自己点"新增"从药品库选择添加
})
</script>

<style scoped>
.medication-add-page { padding: 16px; }
.form-section { background: #fff; padding: 24px; border-radius: 4px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
.form-row { display: flex; align-items: center; margin-bottom: 16px; }
.form-label { font-size: 14px; color: #606266; width: 90px; text-align: right; margin-right: 12px; white-space: nowrap; }
.drugs-section { display: flex; gap: 12px; }
.btn-group { margin-top: 20px; display: flex; justify-content: center; gap: 12px; }
</style>
