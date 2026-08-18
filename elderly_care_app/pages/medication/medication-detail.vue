<template>
  <view class="page">
		<app-header title="用药详情" @back="goBack" />

		<!-- 老人药品列表（含护工信息卡，下拉刷新时整体联动） -->
    <scroll-view scroll-y class="content" :style="{ height: scrollHeight + 'px' }"
      :refresher-enabled="true" :refresher-triggered="refreshing" @refresherrefresh="onRefresh">

      <!-- 护工信息卡 -->
      <view class="caregiver-header" v-if="caregiverInfo">
        <view class="avatar-circle">
          <text class="avatar-text">护工</text>
        </view>
        <view class="cg-info">
          <view class="cg-row">
            <text class="cg-label">护工名称：</text>
            <text class="cg-value">{{ caregiverInfo.caregiverName }}</text>
          </view>
          <view class="cg-row">
            <text class="cg-label">所管老人：</text>
            <text class="cg-value">{{ caregiverInfo.elderlyCount }}</text>
          </view>
        </view>
      </view>

      <view
        class="elderly-card"
        v-for="(elderly, eIdx) in elderlyList"
        :key="eIdx"
      >
        <!-- 老人信息 -->
        <view class="elderly-header">
          <text class="elderly-name">老人姓名：{{ elderly.elderlyName }}</text>
        </view>
        <view class="elderly-bed">
          <text class="bed-text">老人床位：{{ elderly.bedNo || '—' }}</text>
        </view>

        <!-- 药品网格表 -->
        <view class="drug-table" v-if="elderly.drugs && elderly.drugs.length > 0">
          <!-- 表头 -->
          <view class="table-header">
            <view class="th drug-col"><text class="th-text">药品名称</text></view>
            <view class="th time-col"><text class="th-text">8点</text></view>
            <view class="th time-col"><text class="th-text">12点</text></view>
            <view class="th time-col"><text class="th-text">16点</text></view>
            <view class="th time-col"><text class="th-text">20点</text></view>
          </view>
          <!-- 药品行 -->
          <view class="table-row" v-for="(drug, dIdx) in elderly.drugs" :key="dIdx">
            <view class="td drug-col"><text class="td-text drug-name">{{ drug.drugName }}</text></view>
            <view class="td time-col"><text class="td-text">{{ parseDosage(drug.dosagePlan, '8') }}</text></view>
            <view class="td time-col"><text class="td-text">{{ parseDosage(drug.dosagePlan, '12') }}</text></view>
            <view class="td time-col"><text class="td-text">{{ parseDosage(drug.dosagePlan, '16') }}</text></view>
            <view class="td time-col"><text class="td-text">{{ parseDosage(drug.dosagePlan, '20') }}</text></view>
          </view>
        </view>
        <view v-else class="no-drug">
          <text>暂无用药计划</text>
        </view>
      </view>

      <view v-if="elderlyList.length === 0 && !loading" class="empty-tip">
        <text>该护工暂无管有用药计划的老人</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { getMedicationCaregiverElderly } from '../../api/medication'

export default {
  data() {
		return {
			caregiverName: '',
      caregiverInfo: null,
      elderlyList: [],
      loading: false,
      refreshing: false,
      scrollHeight: 0
    }
  },
	onLoad(options) {
		const sysInfo = uni.getSystemInfoSync()
		this.caregiverName = decodeURIComponent(options.caregiverName || '')
    // 兜底高度：头部(~88) ≈ 88
    this.scrollHeight = sysInfo.windowHeight - 88
    if (this.caregiverName) {
      this.fetchData()
    }
  },
  onReady() {
    this.measureScrollHeight()
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const res = await getMedicationCaregiverElderly(this.caregiverName)
        if (res) {
          this.caregiverInfo = res.caregiverInfo || null
          this.elderlyList = (res.elderlyList && Array.isArray(res.elderlyList)) ? res.elderlyList : []
        }
      } catch (e) {
        // 失败已 toast
      } finally {
        this.loading = false
      }
    },
    async onRefresh() {
      if (this.refreshing) return
      this.refreshing = true
      await this.fetchData()
      this.refreshing = false
    },
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.exec(res => {
					const h = (res[0] && res[0].height) || 100
					this.scrollHeight = sysInfo.windowHeight - h
				})
		},
    /**
     * 解析 dosage_plan，取指定时间点的剂量
     * 实际数据格式: JSON字符串 → 数组 [{"time":"08:00","method":"8IU"}, ...]
     * 注意：DB中部分JSON有语法错误(如 {"time":"16:00":"4IU"} 缺method键)，
     *       需要逐条正则提取容错
     */
    parseDosage(dosagePlan, timeKey) {
      if (!dosagePlan) return '—'
      try {
        const raw = typeof dosagePlan === 'string' ? dosagePlan : JSON.stringify(dosagePlan)
        // 目标时段匹配模式：8→08:00/8:00/8，12→12:00/12，16→16:00/16，20→20:00/20
        const targetTimes = [
          timeKey,
          timeKey + ':00',
          timeKey.length === 1 ? '0' + timeKey : timeKey,
          (timeKey.length === 1 ? '0' + timeKey : timeKey) + ':00'
        ]

        // 策略1：尝试标准 JSON 解析（处理格式正确的数据）
        try {
          const plan = JSON.parse(raw)
          if (Array.isArray(plan)) {
            for (const item of plan) {
              const t = String(item.time || '')
              if (targetTimes.some(pt => t === pt || t.startsWith(timeKey))) {
                if (item.method) return String(item.method)
              }
            }
          }
        } catch (e) {
          // JSON 整体解析失败，走策略2
        }

        // 策略2：按 }{ 分割，逐条用宽松正则提取 time+method
        // 支持正确格式 {"time":"08:00","method":"8IU"}
        // 和畸形格式 {"time":"16:00":"4IU"} （缺method键，值直接跟在冒号后）
        const entries = raw.split(/}\s*,\s*\{/)
        for (const entry of entries) {
          // 检查是否包含目标时段
          const hasTime = targetTimes.some(pt =>
            entry.includes('"time":"' + pt + '"') || entry.includes('"time": "' + pt + '"')
          )
          if (!hasTime) continue

          // 先试标准 method 提取
          const methodMatch = entry.match(/"method"\s*:\s*"([^"]*)"/i)
          if (methodMatch && methodMatch[1]) return methodMatch[1]

          // 再试畸形格式：{"time":"XX:XX":"值"} — time冒号后的值
          const brokenMatch = entry.match(/"time"\s*:\s*"[^"]*"\s*:\s*"([^"]*)"/)
          if (brokenMatch && brokenMatch[1]) return brokenMatch[1]
        }

        return '—'
      } catch (e) {
        return '—'
      }
    },
    goBack() {
      uni.reLaunch({ url: '/pages/medication/medication-list' })
    },
    onBackPress() {
      uni.reLaunch({ url: '/pages/medication/medication-list' })
      return true
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #F3F7F5;
  overflow: hidden;
  box-sizing: border-box;
}

	/* ===== 护工信息卡 ===== */
.caregiver-header {
  display: flex;
  align-items: center;
  background: #FFFFFF;
  padding: 24rpx 30rpx;
  border-bottom: 1rpx solid #E8EDE9;
}
.avatar-circle {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: #F0F2F5;
  border: 3rpx solid #E8EDE9;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-right: 20rpx;
}
.avatar-text {
  font-size: 22rpx;
  color: #8A94A6;
}
.cg-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}
.cg-row {
  display: flex;
  align-items: center;
}
.cg-label {
	font-size: 26rpx;
	color: #5a6675;
	flex-shrink: 0;
}
.cg-value {
  font-size: 26rpx;
  color: #1F2937;
  font-weight: 500;
}

/* ===== 内容区 ===== */
.content {
  width: 100%;
  padding: 16rpx 16rpx 30rpx;
  box-sizing: border-box;
}

/* ===== 老人卡片 ===== */
.elderly-card {
	background: #FFFFFF;
	border-radius: 24rpx;
	padding: 20rpx 20rpx 16rpx;
	margin-bottom: 16rpx;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}
.elderly-header {
  margin-bottom: 4rpx;
}
.elderly-name {
  font-size: 28rpx;
  color: #1F2937;
  font-weight: 600;
}
.elderly-bed {
  margin-bottom: 14rpx;
}
.bed-text {
  font-size: 24rpx;
  color: #8A94A6;
}

/* ===== 药品网格表 ===== */
.drug-table {
  border: 1rpx solid #E8EDE9;
  border-radius: 10rpx;
  overflow: hidden;
}
.table-header {
  display: flex;
  background: #F7F9F8;
  border-bottom: 1rpx solid #E8EDE9;
}
.table-row {
  display: flex;
  border-bottom: 1rpx solid #F0F2F5;
}
.table-row:last-child {
  border-bottom: none;
}
.th, .td {
  padding: 12rpx 6rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.th { background: #F7F9F8; }
.drug-col {
  width: 28%;
  justify-content: flex-start;
  padding-left: 14rpx;
}
.time-col {
  width: 18%;
}
.th-text {
  font-size: 22rpx;
  color: #5C6470;
  font-weight: 600;
}
.td-text {
  font-size: 22rpx;
  color: #1F2937;
}
.drug-name {
  font-weight: 500;
  color: #2BB673;
}

.no-drug {
  text-align: center;
  padding: 20rpx 0;
}
.no-drug text {
  font-size: 24rpx;
  color: #C0C8D4;
}

/* 空状态 */
.empty-tip {
  text-align: center;
  color: #A3ADBD;
  font-size: 28rpx;
  padding: 120rpx 0;
}
</style>
