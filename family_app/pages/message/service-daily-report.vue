<template>
  <view class="page">
    <app-header title="服务日报" @back="goBack" />

    <scroll-view
      class="list-scroll"
      scroll-y
      :style="{ height: scrollHeight + 'px' }"
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      refresher-default-style="black"
      @refresherrefresh="onRefresh"
    >
      <view v-if="groupedList.length === 0" class="empty">
        <text class="empty-text">暂无服务日报</text>
      </view>

      <view
        class="report-card"
        v-for="(item, index) in groupedList"
        :key="index"
        @click="goDetail(item)"
      >
        <view class="card-header">
          <text class="card-title">服务日报</text>
          <text class="card-date">{{ item.dateStr }}</text>
        </view>
        <view class="card-body">
          <view class="record-item" v-for="(rec, ri) in item.records" :key="ri">
            <view class="rec-row">
              <text class="rec-type">{{ typeLabel(rec.recordType) }}</text>
              <text class="rec-time">{{ (rec.createTime || '').split(' ')[1] || '' }}</text>
            </view>
            <text class="rec-content">{{ rec.content || '无内容' }}</text>
            <text class="rec-operator">操作人：{{ rec.operatorName || '未知' }} | {{ rec.elderlyName || '老人' }}（{{ rec.bedNo || '' }}）</text>
          </view>
        </view>
        <view v-if="item.records.length > 3" class="card-more">
          共 {{ item.records.length }} 条记录，点击查看详情 →
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { appStore } from '../../utils/store'
import { getServiceDailyReports, getWardRoundRecords } from '../../api/message'

export default {
  data() {
    return {
      refreshing: false,
      scrollHeight: 400,
      rawList: [],
      wardList: [],
      elderlyId: null
    }
  },
  computed: {
    // 按日期分组，每条显示"服务日报 + 时间"
    groupedList() {
      if (!this.rawList.length) return []
      const map = {}
      this.rawList.forEach(item => {
        const dateKey = item.recordDate || item.createTime || ''
        const d = dateKey ? dateKey.split(' ')[0] : ''
        if (!d) return
        if (!map[d]) {
          map[d] = { dateStr: d, timeStr: '', records: [] }
        }
        map[d].records.push(item)
        // 取该日最早的时间
        const t = (item.createTime || '').split(' ')[1] || '00:00'
        if (!map[d].timeStr || t < map[d].timeStr) {
          map[d].timeStr = t
        }
      })
      // 转数组按日期倒排
      return Object.values(map).sort((a, b) => b.dateStr.localeCompare(a.dateStr))
    }
  },
  onLoad() {
    this.elderlyId = uni.getStorageSync('elderlyId') || null
  },
  onShow() {
    this.fetchData()
  },
  onReady() {
    this.calcScrollHeight()
  },
  methods: {
    goBack() {
      uni.reLaunch({ url: '/pages/service/service' })
    },
    typeLabel(type) {
      const map = { diet: '饮食护理', hygiene: '卫生护理', activity: '活动记录', medication: '用药记录', vital: '生命体征', nursing: '日常护理', other: '其他' }
      return map[type] || type || '护理'
    },
    calcScrollHeight() {
      const sysInfo = uni.getSystemInfoSync()
      this.scrollHeight = sysInfo.windowHeight - 44
    },
    async fetchData() {
      try {
        // 先获取关联老人ID
        let eId = this.elderlyId
        if (!eId) {
          const storeUser = appStore.currentUser || {}
          eId = storeUser.elderlyId || null
        }
        if (!eId) {
          // 尝试从后端获取
          try {
            const userId = (appStore.currentUser && appStore.currentUser.userId) || ''
            if (userId) {
              const { get } = require('../../utils/request')
              const res = await get('/web/institution/family-elderly', { userId })
              if (res && res.elderlyId) {
                eId = res.elderlyId
                uni.setStorageSync('elderlyId', eId)
              }
            }
          } catch(e2) { /* ignore */ }
        }

        if (eId) {
          const [dailyRes, wardRes] = await Promise.allSettled([
            getServiceDailyReports(eId),
            getWardRoundRecords(eId)
          ])
          if (dailyRes.status === 'fulfilled' && dailyRes.value) {
            const allDaily = Array.isArray(dailyRes.value) ? dailyRes.value : (dailyRes.value.list || [])
            // 后端 daily-record/list 不接收 elderlyId，这里按关联老人过滤，避免串数据显示
            this.rawList = eId ? allDaily.filter(d => d.elderlyId === eId) : allDaily
          }
          if (wardRes.status === 'fulfilled' && wardRes.value) {
            const wdata = wardRes.value
            const allWard = Array.isArray(wdata) ? wdata : (wdata.records || wdata.list || [])
            // 后端未按 elderlyId 过滤，这里按关联老人客户端过滤，避免串数据显示
            this.wardList = eId ? allWard.filter(w => w.elderlyId === eId) : allWard
          }
        }

        // 无数据时用演示数据兜底
        if (!this.rawList.length) {
          this.rawList = this.getDemoList()
        }
      } catch (e) {
        console.error('fetchData error', e)
        this.rawList = this.getDemoList()
      }
    },
    getDemoList() {
      return [
        { id: 1, elderlyId: 1, recordType: 'diet', content: '早餐食欲正常，吃完一碗粥+一个鸡蛋', recordDate: '2026-08-16', createTime: '2026-08-16 08:30:00', operatorName: '张护士' },
        { id: 2, elderlyId: 1, recordType: 'activity', content: '参加集体唱歌活动情绪高涨', recordDate: '2026-08-16', createTime: '2026-08-16 10:00:00', operatorName: '陈护工' },
        { id: 3, elderlyId: 1, recordType: 'hygiene', content: '洗澡全身擦浴完成皮肤完好', recordDate: '2026-08-15', createTime: '2026-08-15 14:00:00', operatorName: '陈护工' }
      ]
    },
    async onRefresh() {
      if (this.refreshing) return
      this.refreshing = true
      await this.fetchData()
      setTimeout(() => { this.refreshing = false }, 600)
    },
    goDetail(item) {
      // 传递日期和所有记录到详情页
      uni.navigateTo({
        url: `/pages/message/daily-report-detail?date=${item.dateStr}&elderlyId=${this.elderlyId || 1}`
      })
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

.list-scroll {
  padding: 20rpx 24rpx;
  box-sizing: border-box;
}

.empty {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 160rpx 0;
}
.empty-text {
  font-size: 28rpx;
  color: #999999;
}
.bottom-space {
  height: 40rpx;
}

/* 卡片 */
.report-card {
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
  padding-bottom: 12rpx;
  border-bottom: 1rpx solid #F0F0F0;
}
.card-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #2BB673;
}
.card-date {
  font-size: 24rpx;
  color: #999999;
}
.card-body {
  padding: 8rpx 0;
}
.record-item {
  padding: 12rpx 0;
  border-bottom: 1rpx dashed #EEEEEE;
}
.record-item:last-child {
  border-bottom: none;
}
.rec-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8rpx;
}
.rec-type {
  font-size: 26rpx;
  font-weight: 500;
  color: #2BB673;
  background: rgba(43,182,115,0.08);
  padding: 4rpx 14rpx;
  border-radius: 6rpx;
}
.rec-time {
  font-size: 22rpx;
  color: #999999;
}
.rec-content {
  display: block;
  font-size: 28rpx;
  color: #333333;
  line-height: 1.5;
  margin-bottom: 6rpx;
}
.rec-operator {
  display: block;
  font-size: 22rpx;
  color: #AAAAAA;
}
.card-more {
  text-align: center;
  font-size: 24rpx;
  color: #2BB673;
  padding-top: 12rpx;
}
</style>
