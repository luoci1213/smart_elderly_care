<template>
  <div class="health-detail-page">
    <!-- Tab导航 -->
    <el-tabs v-model="activeTab" class="detail-tabs">
      <el-tab-pane label="健康档案" name="archive">
        <ArchiveTab :elderlyId="elderlyId" :elderlyName="elderlyName" :elderlyInfo="elderlyInfo" :healthRecord="healthRecord" @saved="fetchData" />
      </el-tab-pane>
      <el-tab-pane label="入院记录" name="admission">
        <AdmissionTab :elderlyId="elderlyId" />
      </el-tab-pane>
      <el-tab-pane label="出院记录" name="discharge">
        <DischargeTab :elderlyId="elderlyId" />
      </el-tab-pane>
      <el-tab-pane label="体检报告" name="examination">
        <ExaminationTab :elderlyId="elderlyId" :elderlyName="elderlyName" :elderlyInfo="elderlyInfo" />
      </el-tab-pane>
    </el-tabs>

    <div class="back-bar">
      <el-button @click="$router.back()">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'
import ArchiveTab from './health/ArchiveTab.vue'
import AdmissionTab from './health/AdmissionTab.vue'
import DischargeTab from './health/DischargeTab.vue'
import ExaminationTab from './health/ExaminationTab.vue'

const route = useRoute()
const activeTab = ref('archive')
const elderlyId = ref(route.query.elderlyId ? parseInt(route.query.elderlyId) : null)
const elderlyName = ref(route.query.elderlyName || '')
const elderlyInfo = ref({})
const healthRecord = ref({})

async function fetchData() {
  if (elderlyId.value == null && !elderlyName.value) return
  try {
    const params = {}
    if (elderlyId.value != null) params.elderlyId = elderlyId.value
    else params.elderlyName = elderlyName.value
    const res = await request.get('/web/institution/health-archive/detail', { params })
    elderlyInfo.value = res.data?.elderlyInfo || {}
    healthRecord.value = res.data?.healthRecord || {}
    elderlyId.value = res.data?.elderlyInfo?.elderlyId
    elderlyName.value = res.data?.elderlyInfo?.elderlyName
  } catch (e) {
    console.error(e)
  }
}

onMounted(fetchData)
</script>

<style scoped>
.health-detail-page { padding: 16px; }
.detail-tabs { margin-bottom: 16px; }
.back-bar { text-align: center; padding: 20px 0; }
</style>
