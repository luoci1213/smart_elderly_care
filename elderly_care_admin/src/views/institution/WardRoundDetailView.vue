<template>
  <div class="ward-round-detail" v-loading="loading">
    <!-- 头部信息卡片 -->
    <div class="info-card" v-if="data.id">
      <el-avatar :size="56" :src="data.avatar || getAvatar(data.elderlyName)" class="info-avatar">
        {{ data.elderlyName?.charAt(0) }}
      </el-avatar>
      <div class="info-grid">
        <div class="info-row"><span class="label">老人：</span>{{ data.elderlyName }}</div>
        <div class="info-row"><span class="label">记录人</span>{{ data.operatorName }}</div>
        <div class="info-row"><span class="label">身份证/户口号码：</span>{{ data.idCard || '--' }}</div>
        <div class="info-row"><span class="label">记录时间</span>{{ formatDate(data.recordTime) }}</div>
        <div class="info-row"><span class="label">床位：</span>{{ data.bedNo || '--' }}</div>
      </div>
    </div>

    <!-- 查房记录内容 -->
    <div class="section" v-if="data.id">
      <div class="section-title">查房记录内容</div>

      <!-- 基本情况 -->
      <div class="sub-section">
        <div class="sub-title">| 基本情况</div>
        <div class="info-table" v-if="basicInfo">
          <div class="info-row" v-for="(label, key) in basicLabels" :key="key">
            <span class="field-name">{{ label }}</span>
            <span class="field-value">{{ basicInfo[key] || '正常' }}</span>
          </div>
        </div>
      </div>

      <!-- 生命体征 -->
      <div class="sub-section">
        <div class="sub-title">| 生命体征</div>
        <div class="info-table" v-if="vitalSigns">
          <div class="info-row" v-for="(label, key) in vitalLabels" :key="key">
            <span class="field-name">{{ label }}</span>
            <span class="field-value">{{ vitalSigns[key] || '正常' }}</span>
          </div>
        </div>
      </div>

      <!-- 医生建议 -->
      <div class="sub-section">
        <div class="sub-title">| 医生建议</div>
        <div class="advice-content">{{ data.doctorAdvice || '' }}</div>
      </div>

      <!-- 返回按钮 -->
      <div class="btn-center">
        <el-button @click="goBack">返回</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import request from '@/utils/request'
import { getAvatar } from '@/utils/avatar'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const data = ref({})
const basicInfo = ref(null)
const vitalSigns = ref(null)

const basicLabels = {
  spirit: '精神',
  diet: '饮食',
  sleep: '睡眠',
  stool: '大便',
  urine: '小便',
  communication: '交流',
  memory: '记忆'
}

const vitalLabels = {
  temperature: '体温',
  pulse: '脉搏',
  respiration: '呼吸',
  blood_pressure: '血压'
}

function formatDate(dt) {
  if (!dt) return '--'
  return dt.substring(0, 10)
}

async function fetchData() {
  const id = route.query.id
  if (!id) return
  loading.value = true
  try {
    const res = await request.get('/web/institution/ward-round-record/detail', { params: { id } })
    data.value = res.data || {}
    if (data.value.basicInfo) {
      basicInfo.value = typeof data.value.basicInfo === 'string'
        ? JSON.parse(data.value.basicInfo) : data.value.basicInfo
    }
    if (data.value.vitalSigns) {
      vitalSigns.value = typeof data.value.vitalSigns === 'string'
        ? JSON.parse(data.value.vitalSigns) : data.value.vitalSigns
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.push('/institution/ward-round')
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.ward-round-detail { padding: 16px; }

.info-card {
  display: flex; gap: 20px;
  background: #f5f7fa; padding: 20px 24px; border-radius: 4px;
  margin-bottom: 24px; align-items: flex-start;
}
.info-avatar { flex-shrink: 0; }
.info-grid { flex: 1; display: grid; grid-template-columns: 1fr 1fr; gap: 8px 40px; }
.info-grid .info-row { font-size: 14px; line-height: 2; }
.info-grid .label { color: #909399; display: inline-block; width: 120px; }

.section { }
.section-title {
  font-size: 15px; font-weight: bold; color: #303133;
  margin-bottom: 16px; padding-bottom: 8px;
}
.sub-section { margin-bottom: 24px; }
.sub-title {
  font-size: 14px; color: #606266; font-weight: 500;
  margin-bottom: 12px; padding-left: 4px;
}
.info-table { border-top: 1px solid #ebeef5; }
.info-table .info-row {
  display: flex; align-items: center;
  padding: 10px 0; border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
}
.field-name { width: 100px; color: #606266; flex-shrink: 0; }
.field-value { color: #303133; }

.advice-content {
  font-size: 14px; color: #303133; line-height: 1.8;
  min-height: 48px; padding: 8px 4px;
}

.btn-center { text-align: center; margin-top: 32px; }
</style>
