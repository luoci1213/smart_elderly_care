<template>
  <div class="medication-view-page">
    <!-- 登记信息 -->
    <div class="info-section">
      <div class="info-row"><span class="label">登记日期：</span><span class="value">{{ registerInfo.registerDate || '--' }}</span></div>
      <div class="info-row"><span class="label">家属姓名：</span><span class="value">{{ registerInfo.familyName || '--' }}</span></div>
      <div class="info-row"><span class="label">经办人：</span><span class="value">{{ registerInfo.handlerName || '--' }}</span></div>
    </div>

    <!-- 药品表格 -->
    <div style="margin-top: 20px;">
      <span class="section-label">药品：</span>
      <el-table :data="drugList" border stripe v-loading="loading" style="width: 100%; margin-top: 8px">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="drugName" label="药品名称" min-width="120" />
        <el-table-column label="数量" min-width="80">
          <template #default="{ row }">{{ row.quantity }}{{ row.unit }}</template>
        </el-table-column>
        <el-table-column label="有效期" min-width="110" >
            <template #default="{ row }">{{ $fmt(row.expiryDate) }}</template>
          </el-table-column>
        <el-table-column label="剂量" min-width="80">
          <template #default="{ row }">{{ row.dosage }}{{ row.dosageUnit }}</template>
        </el-table-column>
        <el-table-column prop="usageMethod" label="服法" min-width="160" show-overflow-tooltip />
      </el-table>
    </div>

    <!-- 返回按钮 -->
    <div class="btn-group">
      <el-button @click="goBack">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const registerId = ref(parseInt(route.query.id) || 0)
const loading = ref(false)
const drugList = ref([])
const registerInfo = ref({})

async function fetchData() {
  if (!registerId.value) return
  loading.value = true
  try {
    // 获取药品明细
    const res = await request.get('/web/institution/medication-register/drugs', {
      params: { registerId: registerId.value }
    })
    drugList.value = res.data || []

    // 获取登记主表信息
    const elderlyId = route.query.elderlyId
    if (elderlyId) {
      const detailRes = await request.get('/web/institution/medication-register/detail-list', {
        params: { elderlyId, pageSize: 200 }
      })
      const record = (detailRes.data?.list || []).find(r => r.id === registerId.value)
      if (record) {
        registerInfo.value = record
      }
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.back()
}

onMounted(fetchData)
</script>

<style scoped>
.medication-view-page { padding: 16px; }
.info-section { background: #fff; padding: 20px 24px; border-radius: 4px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
.info-row { margin-bottom: 10px; font-size: 14px; }
.info-row .label { color: #909399; display: inline-block; width: 90px; }
.info-row .value { color: #303133; font-weight: 500; }
.section-label { font-size: 14px; color: #606266; }
.btn-group { margin-top: 30px; display: flex; justify-content: center; }
</style>
