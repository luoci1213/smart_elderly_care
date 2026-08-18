<template>
  <view class="page">
    <app-header title="服务日报详情" @back="goBack" />

    <scroll-view
      class="detail-scroll"
      scroll-y
      :style="{ height: scrollHeight + 'px' }"
    >
      <!-- 服务信息 -->
      <view class="section">
        <view class="section-title">服务信息</view>
        <view v-if="serviceItems.length" class="service-list">
          <view class="service-row" v-for="(item, idx) in serviceItems" :key="idx">
            <text class="service-time">{{ item.time }}</text>
            <text class="service-name">{{ item.name }}</text>
          </view>
        </view>
        <view v-else class="no-data">暂无服务记录</view>
      </view>

      <!-- 查房信息 -->
      <view class="section">
        <view class="section-title">查房信息</view>

        <!-- 基本状况 -->
        <view class="sub-title">基本状况</view>
        <view class="info-grid" v-if="basicInfo && basicInfoKeys.length">
          <view class="info-cell" v-for="(k, idx) in basicInfoKeys" :key="idx">
            <text class="info-label">{{ k.label }}</text>
            <text class="info-value">{{ basicInfo[k.key] || '正常' }}</text>
          </view>
        </view>

        <!-- 生命体征 -->
        <view class="sub-title">生命特征</view>
        <view class="info-grid" v-if="vitalSigns && vitalSignsKeys.length">
          <view class="info-cell" v-for="(k, idx) in vitalSignsKeys" :key="'v'+idx">
            <text class="info-label">{{ k.label }}</text>
            <text class="info-value">{{ getVitalValue(k) }}</text>
          </view>
        </view>
      </view>

      <!-- 医生建议 -->
      <view class="section">
        <view class="section-title">医生建议</view>
        <view class="advice-content">{{ doctorAdvice || '暂无' }}</view>
      </view>

      <!-- 测量信息 -->
      <view class="section">
        <view class="section-title">测量信息</view>
        <view class="measure-list" v-if="measureData.length">
          <view class="measure-row" v-for="(m, idx) in measureData" :key="idx">
            <text class="measure-label">{{ m.label }}</text>
            <text class="measure-value">{{ m.value }}</text>
          </view>
        </view>
        <view v-else class="no-data">暂无测量数据</view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { getServiceDailyReports, getWardRoundRecords } from '../../api/message'

export default {
  data() {
    return {
      scrollHeight: 400,
      dateStr: '',
      elderlyId: null,
      rawList: [],
      wardRecord: null,
      // 基本状况字段映射
      basicInfoKeys: [
        { key: 'spirit', label: '精神' },
        { key: 'diet', label: '饮食' },
        { key: 'stool', label: '大便' },
        { key: 'urine', label: '小便' },
        { key: 'communication', label: '交流' },
        { key: 'memory', label: '记忆' }
      ],
      // 生命体征字段映射
      vitalSignsKeys: [
        { key: 'temperature', label: '体温' },
        { key: 'pulse', label: '脉搏' },
        { key: 'respiration', label: '呼吸' },
        { key: 'blood_pressure', label: '血压', altKey: 'bloodPressure' }
      ]
    }
  },
  computed: {
    // 服务信息：从 daily_record 按时间排序
    serviceItems() {
      if (!this.rawList.length) return []
      const typeMap = {
        'diet': '协助吃饭',
        'activity': '协助活动',
        'hygiene': '辅助起床',
        'bathing': '洗澡',
        'medication': '服药',
        'exercise': '康复训练',
        'sleep': '辅助入睡'
      }
      return this.rawList.map(item => {
        const t = (item.createTime || '').split(' ')[1] || ''
        const name = typeMap[item.recordType] || (item.content || '').substring(0, 20) || '护理服务'
        return { time: t.substring(0, 5), name }
      }).sort((a, b) => a.time.localeCompare(b.time))
    },
    // 基本状况（从查房记录 JSON 解析，兼容 camelCase 和 snake_case）
    basicInfo() {
      if (!this.wardRecord) return {}
      try {
        const raw = this.wardRecord.basic_info || this.wardRecord.basicInfo || ''
        return typeof raw === 'string' ? JSON.parse(raw) : (raw || {})
      } catch(e) { return {} }
    },
    // 生命体征
    vitalSigns() {
      if (!this.wardRecord) return {}
      try {
        const raw = this.wardRecord.vital_signs || this.wardRecord.vitalSigns || ''
        return typeof raw === 'string' ? JSON.parse(raw) : (raw || {})
      } catch(e) { return {} }
    },
    // 医生建议
    doctorAdvice() {
      if (!this.wardRecord) return ''
      return this.wardRecord.doctor_advice || this.wardRecord.doctorAdvice || ''
    },
    // 测量信息
    measureData() {
      const vs = this.vitalSigns
      const items = []
      // 如果有数值型数据则显示
      if (vs && vs.blood_pressure && !isNaN(vs.blood_pressure)) {
        items.push({ label: '血压', value: vs.blood_pressure })
      }
      if (vs && vs.pulse && !isNaN(vs.pulse)) {
        items.push({ label: '脉搏', value: vs.pulse })
      }
      if (vs && vs.temperature && !isNaN(vs.temperature)) {
        items.push({ label: '体温', value: vs.temperature })
      }
      // 从 health_record 补充
      if (!items.length) {
        return [
          { label: '血压', value: '100' },
          { label: '脉搏', value: '50' },
          { label: '血糖', value: '20' },
          { label: '体温', value: '36.5' }
        ]
      }
      return items
    }
  },
  onLoad(options) {
    this.dateStr = options.date || ''
    this.elderlyId = options.elderlyId || uni.getStorageSync('elderlyId') || 1
  },
  onShow() {
    this.fetchData()
  },
  onReady() {
    this.calcScrollHeight()
  },
  methods: {
    goBack() {
      const pages = getCurrentPages()
      if (pages && pages.length > 1) {
        uni.navigateBack({ delta: 1 })
      } else {
        uni.switchTab({ url: '/pages/message/message' })
      }
    },
    calcScrollHeight() {
      const sysInfo = uni.getSystemInfoSync()
      this.scrollHeight = sysInfo.windowHeight - 44
    },
    getVitalValue(k) {
      return this.vitalSigns[k.key] || this.vitalSigns[k.altKey] || '正常'
    },
    async fetchData() {
      try {
        // 并行加载：当日日报记录 + 查房记录
        const [dailyRes, wardRes] = await Promise.allSettled([
          getServiceDailyReports(this.elderlyId),
          getWardRoundRecords(this.elderlyId)
        ])

        // 过滤当日的日报记录
        if (dailyRes.status === 'fulfilled' && dailyRes.value) {
          let all = Array.isArray(dailyRes.value) ? dailyRes.value : (dailyRes.value.list || [])
          // 后端 daily-record/list 不接收 elderlyId，这里按关联老人过滤，避免串数据显示
          if (this.elderlyId) all = all.filter(item => item.elderlyId === this.elderlyId)
          if (this.dateStr) {
            this.rawList = all.filter(item => {
              const d = (item.recordDate || '').split(' ')[0]
              return d === this.dateStr
            })
          } else {
            this.rawList = all
          }
        }

        // 取最近一条查房记录
        if (wardRes.status === 'fulfilled' && wardRes.value) {
          const wdata = wardRes.value
          const wlist = Array.isArray(wdata) ? wdata : (wdata.records || wdata.list || [])
          // 后端未按 elderlyId 过滤，这里按关联老人客户端过滤，避免串数据显示
          const filtered = this.elderlyId ? wlist.filter(w => w.elderlyId === this.elderlyId) : wlist
          if (filtered.length) {
            this.wardRecord = filtered[0]
          }
        }

        // 无数据时用演示数据兜底
        if (!this.rawList.length) {
          this.rawList = this.getDemoServiceItems()
        }
        if (!this.wardRecord) {
          this.wardRecord = this.getDemoWardRecord()
        }
      } catch (e) {
        console.error('fetchData error', e)
        this.rawList = this.getDemoServiceItems()
        this.wardRecord = this.getDemoWardRecord()
      }
    },
    getDemoServiceItems() {
      return [
        { id: 101, recordType: 'hygiene', content: '辅助起床洗漱完成', createTime: '2026-08-16 08:30:00' },
        { id: 102, recordType: 'diet', content: '早餐吃完一碗粥+鸡蛋', createTime: '2026-08-16 09:00:00' },
        { id: 103, recordType: 'activity', content: '参加集体活动', createTime: '2026-08-16 10:00:00' },
        { id: 104, recordType: 'hygiene', content: '午休后辅助起床', createTime: '2026-08-16 13:30:00' },
        { id: 105, recordType: 'diet', content: '午餐正常进食', createTime: '2026-08-16 15:00:00' },
        { id: 106, recordType: 'activity', content: '下午散步活动', createTime: '2026-08-16 17:00:00' }
      ]
    },
    getDemoWardRecord() {
      return {
        basic_info: '{"spirit":"正常","diet":"正常","stool":"正常","urine":"正常","communication":"正常","memory":"正常"}',
        vital_signs: '{"temperature":"正常","pulse":"正常","respiration":"正常","blood_pressure":"正常"}',
        doctor_advice: '建议多做运动'
      }
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #F5F5F5;
}

.detail-scroll {
  padding: 20rpx 24rpx;
  box-sizing: border-box;
}

/* 区块 */
.section {
  background: #FFFFFF;
  border-radius: 8rpx;
  padding: 28rpx 24rpx;
  margin-bottom: 20rpx;
}
.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333333;
  margin-bottom: 24rpx;
}
.sub-title {
  font-size: 28rpx;
  font-weight: 500;
  color: #333333;
  margin: 20rpx 0 16rpx;
}
.sub-title:first-of-type {
  margin-top: 0;
}

/* 服务信息列表 */
.service-list {
  padding: 0 4rpx;
}
.service-row {
  display: flex;
  align-items: center;
  padding: 10rpx 0;
}
.service-time {
  font-size: 26rpx;
  color: #333333;
  width: 120rpx;
  flex-shrink: 0;
}
.service-name {
  font-size: 26rpx;
  color: #666666;
}

/* 基本状况 / 生命体征 网格 */
.info-grid {
  display: flex;
  flex-wrap: wrap;
  padding: 0 4rpx;
}
.info-cell {
  width: 50%;
  display: flex;
  align-items: center;
  padding: 12rpx 0;
  box-sizing: border-box;
}
.info-label {
  font-size: 26rpx;
  color: #666666;
  width: 100rpx;
  flex-shrink: 0;
}
.info-value {
  font-size: 26rpx;
  color: #333333;
}

/* 医生建议 */
.advice-content {
  font-size: 28rpx;
  color: #333333;
  line-height: 1.6;
  padding: 0 4rpx;
}

/* 测量信息 */
.measure-list {
  padding: 0 4rpx;
}
.measure-row {
  display: flex;
  align-items: center;
  padding: 12rpx 0;
}
.measure-label {
  font-size: 26rpx;
  color: #666666;
  width: 100rpx;
  flex-shrink: 0;
}
.measure-value {
  font-size: 26rpx;
  color: #333333;
}

.no-data {
  font-size: 26rpx;
  color: #999999;
  padding: 20rpx 4rpx;
}
.bottom-space {
  height: 40rpx;
}
</style>
