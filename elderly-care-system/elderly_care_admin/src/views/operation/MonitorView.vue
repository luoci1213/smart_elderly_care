<template>
  <CommonPage title="数据监控">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="monitor-item">
            <div class="monitor-title">待审批事项</div>
            <div class="monitor-value">{{ pendingCount }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="monitor-item">
            <div class="monitor-title">护理任务总数</div>
            <div class="monitor-value">{{ taskTotal }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="monitor-item">
            <div class="monitor-title">质量评估数</div>
            <div class="monitor-value">{{ evaluationCount }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span>护理任务状态分布</span></template>
          <v-chart class="chart" :option="taskStatusOption" autoresize />
        </el-card>
      </el-col>
    </el-row>
  </CommonPage>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart } from 'echarts/charts'
import { TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import CommonPage from '@/components/common/CommonPage.vue'
import { getPendingApprovalCount, getTaskStats } from '@/api/operation'
import { getDictLabel } from '@/utils/dict'

use([CanvasRenderer, PieChart, TooltipComponent, LegendComponent])

const pendingCount = ref(0)
const taskTotal = ref(0)
const evaluationCount = ref(0)

const taskStatusOption = ref({
  tooltip: { trigger: 'item' },
  legend: { bottom: '0%' },
  series: [{
    type: 'pie',
    radius: '60%',
    data: []
  }]
})

const loadData = async () => {
  try {
    const pendingRes = await getPendingApprovalCount()
    pendingCount.value = pendingRes.data || 0

    const statsRes = await getTaskStats()
    const stats = statsRes.data || {}
    evaluationCount.value = stats.evaluationCount || 0
    const careTaskStatus = stats.careTaskStatus || []
    taskStatusOption.value.series[0].data = careTaskStatus.map(i => ({ name: getDictLabel('careTaskStatus', i.task_status), value: i.cnt }))
    taskTotal.value = careTaskStatus.reduce((sum, i) => sum + Number(i.cnt), 0)
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.monitor-item {
  text-align: center;
  .monitor-title {
    color: #909399;
    font-size: 14px;
  }
  .monitor-value {
    font-size: 36px;
    font-weight: bold;
    color: #409EFF;
    margin-top: 8px;
  }
}
.chart {
  height: 300px;
}
</style>
