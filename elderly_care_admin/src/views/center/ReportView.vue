<template>
  <CommonPage title="集团报表">
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span>各机构入住率</span></template>
          <v-chart class="chart" :option="occupancyOption" autoresize />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span>质量评分对比</span></template>
          <v-chart class="chart" :option="qualityOption" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top: 16px">
      <template #header><span>入住率明细</span></template>
      <el-table :data="occupancyList" border stripe v-loading="loading">
        <el-table-column prop="orgName" label="机构名称" />
        <el-table-column prop="totalBeds" label="总床位" />
        <el-table-column prop="occupiedBeds" label="已入住" />
        <el-table-column prop="elderlyCount" label="老人数" />
        <el-table-column prop="totalAmount" label="营收总额" />
      </el-table>
    </el-card>
  </CommonPage>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart } from 'echarts/charts'
import { TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import CommonPage from '@/components/common/CommonPage.vue'
import { getOrgOccupancyReport, getQualityCompare } from '@/api/center'

use([CanvasRenderer, BarChart, TooltipComponent, LegendComponent, GridComponent])

const loading = ref(false)
const occupancyList = ref([])

const occupancyOption = ref({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: [] },
  yAxis: { type: 'value' },
  series: [{ data: [], type: 'bar', name: '入住率%' }]
})

const qualityOption = ref({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: [] },
  yAxis: { type: 'value', min: 0, max: 5 },
  series: [{ data: [], type: 'bar', name: '平均评分' }]
})

const loadData = async () => {
  loading.value = true
  try {
    const occRes = await getOrgOccupancyReport()
    occupancyList.value = occRes.data || []
    occupancyOption.value.xAxis.data = occupancyList.value.map(i => i.orgName)
    occupancyOption.value.series[0].data = occupancyList.value.map(i => {
      return i.totalBeds ? Math.round((i.occupiedBeds / i.totalBeds) * 100) : 0
    })

    const qlyRes = await getQualityCompare()
    const qlyData = qlyRes.data?.evaluationAvg || []
    qualityOption.value.xAxis.data = qlyData.map(i => '机构' + i.org_id)
    qualityOption.value.series[0].data = qlyData.map(i => Number(i.avg_score).toFixed(2))
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.chart {
  height: 320px;
}
</style>
