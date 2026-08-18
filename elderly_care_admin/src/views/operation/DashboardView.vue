<template>
  <div class="dashboard">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="(item, index) in statCards" :key="index">
        <div class="stat-card">
          <div class="stat-label">{{ item.label }}</div>
          <div class="stat-value">{{ item.value.toLocaleString() }}</div>
          <div class="stat-footer">
            <span class="stat-sub">{{ item.subLabel }}</span>
            <span class="stat-extra">
              {{ item.extra }}
              <el-icon v-if="item.trend === 'up'" style="color:#67C23A;vertical-align:middle"><Top /></el-icon>
              <el-icon v-else-if="item.trend === 'down'" style="color:#F56C6C;vertical-align:middle"><Bottom /></el-icon>
            </span>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 底部区域：图表 + 进度条 -->
    <el-row :gutter="16" class="content-row">
      <!-- 左侧：折线图 -->
      <el-col :span="16">
        <div class="chart-card">
          <div class="chart-title">访问量</div>
          <v-chart class="chart" :option="lineOption" autoresize />
        </div>
      </el-col>
      <!-- 右侧：进度条 -->
      <el-col :span="8">
        <div class="progress-card">
          <div
            v-for="(item, index) in progressItems"
            :key="index"
            class="progress-item"
          >
            <div class="progress-header">
              <span class="progress-label">{{ item.label }}</span>
            </div>
            <div class="progress-sub">同上期增长</div>
            <el-progress
              :percentage="item.percentage"
              :color="'#67C23A'"
              :stroke-width="18"
              :show-text="true"
            >
              <template #default="{ percentage }">
                <span class="progress-text">{{ percentage }}%</span>
              </template>
            </el-progress>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import VChart from 'vue-echarts'
import { Top, Bottom } from '@element-plus/icons-vue'

use([
  CanvasRenderer,
  LineChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
])

// ====== 顶部统计卡片数据 ======
const statCards = ref([
  { label: '访问量', value: 9999666, subLabel: '总计访问量', extra: '88万', trend: 'up' },
  { label: '下载', value: 33555, subLabel: '新下载', extra: '10%', trend: null },
  { label: '收入', value: 999666, subLabel: '总收入', extra: '10000', trend: null },
  { label: '活跃用户', value: 66666, subLabel: '最近一个月', extra: '1000', trend: null }
])

// ====== 折线图配置 ======
const months = ['2019-01', '2019-02', '2019-03', '2019-04', '2019-05', '2019-06']

const lineOption = ref({
  tooltip: { trigger: 'axis' },
  legend: {
    data: ['访问量', '下载量', '平均下载量'],
    top: 0,
    textStyle: { fontSize: 12, color: '#606266' }
  },
  grid: {
    top: 40,
    left: 50,
    right: 20,
    bottom: 30
  },
  xAxis: {
    type: 'category',
    data: months,
    axisLine: { lineStyle: { color: '#DCDFE6' } },
    axisLabel: { color: '#909399', fontSize: 12 }
  },
  yAxis: {
    type: 'value',
    min: 0,
    max: 1000,
    interval: 250,
    axisLine: { show: false },
    axisTick: { show: false },
    splitLine: { lineStyle: { color: '#EBEEF5', type: 'dashed' } },
    axisLabel: { color: '#909399', fontSize: 12 }
  },
  series: [
    {
      name: '访问量',
      type: 'line',
      smooth: true,
      symbol: 'none',
      lineStyle: { width: 2, color: '#409EFF' },
      itemStyle: { color: '#409EFF' },
      data: [150, 280, 350, 900, 50, 280]
    },
    {
      name: '下载量',
      type: 'line',
      smooth: true,
      symbol: 'none',
      lineStyle: { width: 2, color: '#67C23A' },
      itemStyle: { color: '#67C23A' },
      data: [650, 750, 700, 380, 400, 530]
    },
    {
      name: '平均下载量',
      type: 'line',
      smooth: true,
      symbol: 'none',
      lineStyle: { width: 2, color: '#909399' },
      itemStyle: { color: '#909399' },
      data: [50, 400, 370, 420, 390, 230]
    }
  ]
})

// ====== 右侧进度条数据 ======
const progressItems = ref([
  { label: '月访问数', percentage: 30 },
  { label: '月下载数', percentage: 80 },
  { label: '月收入', percentage: 20 }
])
</script>

<style scoped lang="scss">
.dashboard {
  padding: 0;
}

/* ====== 顶部统计卡片 ====== */
.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  background: #fff;
  padding: 20px 24px;
  border-radius: 4px;
  // 无边框或极浅边框，与截图一致
  border: 1px solid #ebeef5;

  .stat-label {
    font-size: 14px;
    color: #606266;
    margin-bottom: 12px;
  }

  .stat-value {
    font-size: 32px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 16px;
    font-family: DIN, 'Helvetica Neue', Arial, sans-serif;
    letter-spacing: 0.5px;
  }

  .stat-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 13px;

    .stat-sub {
      color: #606266;
    }

    .stat-extra {
      color: #909399;
      display: flex;
      align-items: center;
      gap: 2px;
    }
  }
}

/* ====== 底部内容区 ====== */
.content-row {
  .chart-card {
    background: #fff;
    padding: 20px 24px;
    border-radius: 4px;
    border: 1px solid #ebeef5;

    .chart-title {
      font-size: 14px;
      color: #303133;
      font-weight: 500;
      margin-bottom: 8px;
    }

    .chart {
      height: 360px;
      width: 100%;
    }
  }

  .progress-card {
    background: #fff;
    padding: 20px 24px;
    border-radius: 4px;
    border: 1px solid #ebeef5;
    height: 100%;
    box-sizing: border-box;

    .progress-item {
      margin-bottom: 32px;

      &:last-child {
        margin-bottom: 0;
      }

      .progress-header {
        margin-bottom: 4px;
      }

      .progress-label {
        font-size: 14px;
        color: #303133;
        font-weight: 500;
      }

      .progress-sub {
        font-size: 13px;
        color: #606266;
        margin-bottom: 10px;
      }

      .progress-text {
        font-size: 12px;
        color: #fff;
        font-weight: 500;
      }
    }
  }
}
</style>
