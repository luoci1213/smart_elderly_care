<template>
  <div class="plan-setting-page">
    <!-- 老人信息 -->
    <div class="elderly-info">
      <div>老人：{{ elderlyName }}</div>
      <div>床位：{{ elderlyInfo.bedNo || '--' }}</div>
    </div>

    <!-- 药品表格 -->
    <el-table :data="drugList" border stripe v-loading="loading" style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="drugName" label="药品名称" min-width="120" />
      <el-table-column label="数量" min-width="80" align="center">
        <template #default="{ row }">{{ row.quantity }}{{ row.unit }}</template>
      </el-table-column>
      <el-table-column label="有效期" min-width="110" >
            <template #default="{ row }">{{ $fmt(row.expiryDate) }}</template>
          </el-table-column>
      <el-table-column label="剂量" min-width="80" align="center">
        <template #default="{ row }">{{ row.dosage }}{{ row.dosageUnit }}</template>
      </el-table-column>
      <el-table-column prop="usageMethod" label="服法" min-width="140" show-overflow-tooltip />
      <el-table-column label="服药计划" min-width="180">
        <template #default="{ row }">
          <template v-if="row.dosagePlan">
            <div v-for="(item, idx) in parseDosagePlan(row.dosagePlan)" :key="idx" style="font-size: 12px; line-height: 1.6;">
              {{ item.time }}：{{ item.method }}
            </div>
          </template>
          <span v-else>--</span>
        </template>
      </el-table-column>
      <el-table-column label="开始时间" min-width="110" >
            <template #default="{ row }">{{ $fmt(row.startDate) }}</template>
          </el-table-column>
      <el-table-column label="结束时间" min-width="110" >
            <template #default="{ row }">{{ $fmt(row.endDate) }}</template>
          </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openPlanDialog(row)">设置</el-button>
          <el-button type="danger" link size="small" @click="openStopDialog(row)">停止用药</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 按钮 -->
    <div class="btn-group">
      <el-button type="primary" @click="handleSave">保存</el-button>
      <el-button @click="goBack">取消</el-button>
    </div>

    <!-- 设置服药计划弹窗 -->
    <el-dialog v-model="planDialogVisible" title="设置服药计划" width="480px" @close="resetPlanForm">
      <el-form :model="planForm" label-width="60px">
        <el-form-item label="8点：">
          <el-input v-model="planForm.slot8" placeholder="" />
        </el-form-item>
        <el-form-item label="12点：">
          <el-input v-model="planForm.slot12" placeholder="" />
        </el-form-item>
        <el-form-item label="16点：">
          <el-input v-model="planForm.slot16" placeholder="" />
        </el-form-item>
        <el-form-item label="20点：">
          <el-input v-model="planForm.slot20" placeholder="" />
        </el-form-item>
        <el-form-item label="开始时间：">
          <el-date-picker
            v-model="planForm.startDate"
            type="date"
            placeholder=""
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="planDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPlan">确定</el-button>
      </template>
    </el-dialog>

    <!-- 停止用药弹窗 -->
    <el-dialog v-model="stopDialogVisible" title="停止用药" width="400px">
      <el-form :model="stopForm" label-width="100px">
        <el-form-item label="停止用药日期">
          <el-date-picker
            v-model="stopForm.stopDate"
            type="date"
            placeholder=""
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stopDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmStop">确定</el-button>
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

const elderlyId = ref(route.query.elderlyId ? parseInt(route.query.elderlyId) : null)
const elderlyName = ref(route.query.elderlyName || '')
const loading = ref(false)
const drugList = ref([])
const elderlyInfo = ref({})

// 服药计划弹窗
const planDialogVisible = ref(false)
const currentDrug = ref(null)
const planForm = reactive({
  slot8: '', slot12: '', slot16: '', slot20: '',
  startDate: ''
})

// 停止用药弹窗
const stopDialogVisible = ref(false)
const stopTarget = ref(null)
const stopForm = reactive({
  stopDate: ''
})

function parseDosagePlan(planStr) {
  if (!planStr) return []
  try {
    return JSON.parse(planStr).filter(item => item.method)
  } catch (e) {
    return []
  }
}

async function fetchData() {
  if (elderlyId.value == null && !elderlyName.value) return
  loading.value = true
  try {
    console.log('=== 用药计划设置页 fetchData ===')
    console.log('elderlyId:', elderlyId.value, 'elderlyName:', elderlyName.value)
    const params = {}
    if (elderlyId.value != null) params.elderlyId = elderlyId.value
    else params.elderlyName = elderlyName.value
    const res = await request.get('/web/institution/medication-plan/detail', { params })
    console.log('接口完整返回:', JSON.stringify(res, null, 2))
    console.log('res.data?.drugs:', res.data?.drugs)
    drugList.value = res.data?.drugs || []
    elderlyInfo.value = res.data?.elderlyInfo || {}
    console.log('最终 drugList 长度:', drugList.value.length)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function openPlanDialog(row) {
  currentDrug.value = row
  resetPlanForm()
  // 回填已有数据
  if (row.dosagePlan) {
    try {
      const plan = JSON.parse(row.dosagePlan)
      plan.forEach(item => {
        if (item.time === '08:00') planForm.slot8 = item.method || ''
        if (item.time === '12:00') planForm.slot12 = item.method || ''
        if (item.time === '16:00') planForm.slot16 = item.method || ''
        if (item.time === '20:00') planForm.slot20 = item.method || ''
      })
    } catch (e) { /* ignore */ }
  }
  if (row.startDate) planForm.startDate = row.startDate
  planDialogVisible.value = true
}

function resetPlanForm() {
  Object.assign(planForm, { slot8: '', slot12: '', slot16: '', slot20: '', startDate: '' })
}

async function confirmPlan() {
  if (!currentDrug.value) return
  const dosagePlan = JSON.stringify([
    { time: '08:00', method: planForm.slot8 },
    { time: '12:00', method: planForm.slot12 },
    { time: '16:00', method: planForm.slot16 },
    { time: '20:00', method: planForm.slot20 }
  ])
  try {
    await request.post('/web/institution/medication-plan/plan', {
      id: currentDrug.value.id,
      dosagePlan,
      startDate: planForm.startDate
    })
    ElMessage.success('设置成功')
    planDialogVisible.value = false
    fetchData()
  } catch (e) {
    console.error(e)
    ElMessage.error('设置失败')
  }
}

function openStopDialog(row) {
  stopTarget.value = row
  stopForm.stopDate = ''
  stopDialogVisible.value = true
}

async function confirmStop() {
  if (!stopTarget.value) return
  if (!stopForm.stopDate) {
    ElMessage.warning('请选择停止日期')
    return
  }
  try {
    await request.post('/web/institution/medication-plan/stop', {
      id: stopTarget.value.id,
      stopDate: stopForm.stopDate
    })
    ElMessage.success('已停止用药')
    stopDialogVisible.value = false
    fetchData()
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
}

function handleSave() {
  goBack()
}

function goBack() {
  router.back()
}

onMounted(() => {
  console.log('=== MedicationPlanSetting mounted ===')
  console.log('route.query:', JSON.stringify(route.query))
  console.log('elderlyId.value:', elderlyId.value, 'elderlyName.value:', elderlyName.value)
  if (elderlyId.value != null || elderlyName.value) {
    fetchData()
  } else {
    console.warn('elderlyId 和 elderlyName 均为空，跳过 fetchData')
  }
})
</script>

<style scoped>
.plan-setting-page { padding: 16px; }
.elderly-info {
  background: #fff; padding: 16px 24px; border-radius: 4px;
  margin-bottom: 16px; box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  font-size: 14px; line-height: 2;
}
.elderly-info div { color: #303133; font-weight: 500; }
.btn-group { margin-top: 20px; display: flex; justify-content: center; gap: 12px; }
</style>
