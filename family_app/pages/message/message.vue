<template>
  <view class="page">
    <!-- 公共导航栏 -->
    <app-header title="消息" :show-back="false" />

    <!-- 消息列表 -->
    <scroll-view
      class="msg-list"
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      refresher-default-style="black"
      @refresherrefresh="onRefresh"
    >
      <!-- 服务提醒卡片 -->
      <view class="msg-item" @click="goServiceReminder">
        <view class="msg-content">
          <text class="msg-title">服务提醒</text>
          <text class="msg-desc">{{ reminderDesc }}</text>
        </view>
      </view>

      <!-- 服务日报卡片 --> 
      <view class="msg-item" @click="goDailyReport">
        <view class="msg-content">
          <text class="msg-title">服务日报</text>
          <text class="msg-desc">{{ reportDesc }}</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { getServiceReminders, getServiceDailyReports } from '../../api/message'
import { getFamilyElderly } from '../../api/health'
import { appStore } from '../../utils/store'

export default {
  data() {
    return {
      refreshing: false,
      reminderDesc: '暂无服务提醒',
      reportDesc: '暂无服务日报',
      reminderCount: 0,
      reportCount: 0
    }
  },
  onShow() {
    this.fetchSummary()
  },
  methods: {
    async fetchSummary() {
      try {
        // 先取关联老人，避免消息页串显示其他老人的数据
        let elderlyId = ''
        const user = appStore.currentUser || {}
        const userId = user.userId || user.id || ''
        if (userId) {
          try {
            const fr = await getFamilyElderly(userId)
            if (fr && fr.elderlyInfo) elderlyId = fr.elderlyInfo.elderlyId
          } catch (e) {}
        }

        const [reminders, reports] = await Promise.all([
          getServiceReminders({ pageSize: 200 }).catch(() => null),
          getServiceDailyReports({ pageSize: 200 }).catch(() => null)
        ])
        // 兼容数组格式和 {records} 格式
        let rList = Array.isArray(reminders) ? reminders : (reminders && reminders.records) || []
        let rpList = Array.isArray(reports) ? reports : (reports && reports.records) || []
        // 按关联老人过滤（后端 daily-record/list 不接收 elderlyId 参数）
        if (elderlyId) {
          rList = rList.filter(i => i.elderlyId === elderlyId)
          rpList = rpList.filter(i => i.elderlyId === elderlyId)
        }
        // 服务提醒：显示未读条数/最新提醒概要
        if (rList.length > 0) {
          this.reminderDesc = `您有 ${rList.length} 条新的服务记录`
        } else {
          this.reminderDesc = '暂无服务提醒'
        }
        // 服务日报：显示最新一条活动详情
        if (rpList.length > 0) {
          const sorted = [...rpList].sort((a, b) => (b.createTime || '').localeCompare(a.createTime || ''))
          const latest = sorted[0]
          const name = latest.elderlyName || '老人'
          const content = (latest.content || '').length > 22 ? latest.content.slice(0, 22) + '...' : (latest.content || '照护')
          const dateLabel = latest.recordDate ? latest.recordDate.replace(/-/g, '/') : ''
          this.reportDesc = `${dateLabel} ${name}${content}`
        } else {
          this.reportDesc = '暂无服务日报'
        }
      } catch (e) {}
    },
    async onRefresh() {
      if (this.refreshing) return
      this.refreshing = true
      await this.fetchSummary()
      setTimeout(() => { this.refreshing = false }, 600)
    },
    goServiceReminder() {
      uni.navigateTo({ url: '/pages/message/service-reminder' })
    },
    goDailyReport() {
      uni.navigateTo({ url: '/pages/message/service-daily-report' })
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 50px);
  background: #F5F5F5;
}

.msg-list {
  flex: 1;
  height: 0;
  padding: 16rpx 24rpx;
  box-sizing: border-box;
  width: 100%;
}

.bottom-space { height: 40rpx; }

.msg-item {
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 32rpx 28rpx;
  margin-bottom: 20rpx;
  box-sizing: border-box;
  width: 100%;
}

.msg-content {
  display: flex;
  flex-direction: column;
}

.msg-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333333;
  margin-bottom: 12rpx;
}

.msg-desc {
  font-size: 26rpx;
  color: #888888;
  line-height: 1.5;
}
</style>
