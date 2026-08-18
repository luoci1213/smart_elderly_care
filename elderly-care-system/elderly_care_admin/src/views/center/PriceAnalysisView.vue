<template>
  <div class="price-analysis">
    <!-- 面包屑 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item>食材管理</el-breadcrumb-item>
        <el-breadcrumb-item>价格分析</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 食材信息卡片 -->
    <el-card shadow="never" class="info-card" v-loading="loading">
      <el-row :gutter="40">
        <el-col :span="8">
          <div class="info-row"><span class="label">食材名称：</span><span class="value">{{ info.ingredientName }}</span></div>
        </el-col>
        <el-col :span="8">
          <div class="info-row"><span class="label">供应商：</span><span class="value">{{ info.supplierName || '-' }}</span></div>
        </el-col>
        <el-col :span="8">
          <div class="info-row"><span class="label">价格更新于：</span><span class="value">{{ info.priceUpdatedAt || '-' }}</span></div>
        </el-col>
      </el-row>
      <el-row :gutter="40" style="margin-top: 12px;">
        <el-col :span="8">
          <div class="info-row"><span class="label">当前批发价：</span><span class="value price">{{ info.wholesalePrice || '-' }}</span></div>
        </el-col>
        <el-col :span="8">
          <div class="info-row"><span class="label">当前零售价：</span><span class="value price">{{ info.retailPrice || '-' }}</span></div>
        </el-col>
        <el-col :span="8">
          <div class="info-row"><span class="label">当前采购价：</span><span class="value price">{{ info.purchasePrice || '-' }}</span></div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 价格趋势图 -->
    <el-card shadow="never" class="chart-card">
      <template #header><span class="card-title">价格趋势：</span></template>
      <div ref="chartRef" style="width: 100%; height: 350px;"></div>
    </el-card>

    <!-- 价格更新记录 -->
    <el-card shadow="none" class="record-card">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span class="card-title">价格更新记录</span>
          <el-select v-model="filterType" placeholder="请选择" clearable size="small" style="width: 120px;" @change="fetchHistory">
            <el-option label="全部" value="" />
            <el-option label="批发价" value="wholesale" />
            <el-option label="零售价" value="retail" />
            <el-option label="采购价" value="purchase" />
          </el-select>
        </div>
      </template>
      <el-table :data="historyData" stripe border size="small">
        <el-table-column label="价格更新日期" min-width="160" >
            <template #default="{ row }">{{ $fmt(row.updatedAt) }}</template>
          </el-table-column>
        <el-table-column prop="wholesalePrice" label="批发价" width="120">
          <template #default="{ row }">{{ row.wholesalePrice || '-' }}</template>
        </el-table-column>
        <el-table-column prop="retailPrice" label="零售价" width="120">
          <template #default="{ row }">{{ row.retailPrice || '-' }}</template>
        </el-table-column>
        <el-table-column prop="purchasePrice" label="采购价" width="120">
          <template #default="{ row }">{{ row.purchasePrice || '-' }}</template>
        </el-table-column>
        <el-table-column prop="updatedBy" label="更新人" width="100" />
      </el-table>
    </el-card>

    <!-- 返回按钮 -->
    <div style="text-align: center; margin-top: 24px; margin-bottom: 16px;">
      <el-button @click="$router.back()">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { getIngredientDetail, getIngredientPriceHistory } from '@/api/center.js'
import * as echarts from 'echarts'

const route = useRoute()
const loading = ref(false)
const chartRef = ref(null)
let chartInstance = null

const info = reactive({
  ingredientName: '',
  supplierName: '',
  wholesalePrice: null,
  retailPrice: null,
  purchasePrice: null,
  priceUpdatedAt: ''
})

const historyData = ref([])
const filterType = ref('')

async function fetchInfo() {
  loading.value = true
  try {
    const res = await getIngredientDetail(route.query.id)
    const d = res.data || {}
    Object.assign(info, d)
  } finally {
    loading.value = false
  }
}

async function fetchHistory() {
  try {
    const res = await getIngredientPriceHistory(route.query.id)
    historyData.value = res.data || []
    nextTick(() => renderChart())
  } catch (e) { console.error(e) }
}

function renderChart() {
  if (!chartRef.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  const dates = historyData.value.map(h => h.updatedAt ? h.updatedAt.substring(0, 10) : '')
  const wholesale = historyData.value.map(h => h.wholesalePrice || 0)
  const retail = historyData.value.map(h => h.retailPrice || 0)
  const purchase = historyData.value.map(h => h.purchasePrice || 0)

  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['批发价', '零售价', '采购价'], bottom: 0 },
    grid: { left: 50, right: 30, top: 20, bottom: 50 },
    xAxis: { type: 'category', data: dates, axisLabel: { rotate: 0 } },
    yAxis: { type: 'value', name: '' },
    series: [
      { name: '批发价', type: 'line', data: wholesale, smooth: true, lineStyle: { color: '#fa8c16' }, itemStyle: { color: '#fa8c16' } },
      { name: '零售价', type: 'line', data: retail, smooth: true, lineStyle: { color: '#1890ff' }, itemStyle: { color: '#1890ff' } },
      { name: '采购价', type: 'line', data: purchase, smooth: true, lineStyle: { color: '#8c8c8c' }, itemStyle: { color: '#8c8c8c' } }
    ]
  })
}

function handleResize() {
  chartInstance?.resize()
}

onMounted(() => {
  fetchInfo()
  fetchHistory()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style scoped>
.price-analysis { padding: 20px; }
.breadcrumb { margin-bottom: 16px; }
.info-card { margin-bottom: 20px; background: #fafafa; }
.info-row { font-size: 14px; line-height: 28px; }
.info-row .label { color: #606266; }
.info-row .value { color: #303133; font-weight: 500; }
.info-row .value.price { color: #e6a23c; }
.chart-card { margin-bottom: 20px; }
.record-card { margin-bottom: 10px; }
.card-title { font-weight: 600; font-size: 15px; }
</style>
