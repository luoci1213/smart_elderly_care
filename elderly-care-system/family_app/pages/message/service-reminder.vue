<template>
  <view class="page">
    <!-- 公共导航栏 -->
    <app-header title="服务提醒" @back="goBack" />

    <!-- 筛选标签 -->
    <view class="filter-bar">
      <view
        class="filter-tab"
        :class="{ active: currentTab === 'all' }"
        @click="switchTab('all')"
      >全部</view>
      <view
        class="filter-tab"
        :class="{ active: currentTab === 'unread' }"
        @click="switchTab('unread')"
      >未读</view>
      <view
        class="filter-tab"
        :class="{ active: currentTab === 'read' }"
        @click="switchTab('read')"
      >已读</view>
    </view>

    <!-- 列表 -->
    <scroll-view
      class="list-scroll"
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      refresher-default-style="black"
      @refresherrefresh="onRefresh"
    >
      <view v-if="filteredList.length === 0" class="empty">
        <text class="empty-text">暂无数据</text>
      </view>

      <view
        class="reminder-card"
        v-for="(item, index) in filteredList"
        :key="item.id || index"
        @click="onItemClick(item)"
      >
        <view class="card-header">
          <text class="card-title">{{ item.content || item.taskName || '服务记录' }}</text>
          <text class="card-status" :class="item.isRead ? 'status-read' : 'status-unread'">
            {{ item.isRead ? '已读' : '未读' }}
          </text>
        </view>
        <view class="card-row">
          <text class="card-label">老人：</text>
          <text class="card-value">{{ item.elderlyName || '-' }}</text>
        </view>
        <view class="card-row">
          <text class="card-label">负责人：</text>
          <text class="card-value">{{ item.operatorName || item.caregiverName || '-' }}</text>
        </view>
        <view class="card-row">
          <text class="card-label">时间：</text>
          <text class="card-value">{{ item.recordDate || item.createTime || '-' }}</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { getServiceReminders } from '../../api/message'
import { getMyElderly } from '../../api/mine'
import { formatDateTime } from '../../utils/format'

export default {
  data() {
    return {
      refreshing: false,
      currentTab: 'all',
      list: [],
      elderlyId: null
    }
  },
  computed: {
    filteredList() {
      let arr = this.list
      if (this.currentTab === 'unread') arr = arr.filter(item => !item.isRead)
      if (this.currentTab === 'read') arr = arr.filter(item => item.isRead)
      return arr
    }
  },
  onShow() {
    this.loadElderlyAndData()
  },
  methods: {
    async loadElderlyAndData() {
      try {
        const user = uni.getStorageSync('currentUser') || {}
        if (user.userId) {
          const fr = await getMyElderly(user.userId)
          if (fr && fr.elderlyInfo && fr.elderlyInfo.elderlyId) {
            this.elderlyId = fr.elderlyInfo.elderlyId
          }
        }
      } catch (e) { /* ignore */ }
      this.fetchData()
    },
    async fetchData() {
      try {
        const res = await getServiceReminders()
        // 兼容多种返回结构：数组 / {records} / {list}
        let arr = []
        if (Array.isArray(res)) arr = res
        else if (res && Array.isArray(res.records)) arr = res.records
        else if (res && Array.isArray(res.list)) arr = res.list
        // 按绑定老人过滤
        if (this.elderlyId) {
          arr = arr.filter(item => Number(item.elderlyId) === Number(this.elderlyId))
        }
        this.list = arr
      } catch (e) {
        this.list = []
      }
      this.applyReadStatus()
    },
    // 从本地存储恢复已读状态
    applyReadStatus() {
      const readIds = uni.getStorageSync('family_reminder_read_ids') || []
      this.list.forEach(item => {
        item.isRead = item.id && readIds.indexOf(item.id) !== -1
      })
    },
    getDemoList() {
      return [
        { id: 'demo-0', taskName: '辅助洗澡的服务完成', elderlyName: '张三丰', caregiverName: '李四', completeTime: '2020-08-08 16:00', isRead: true },
        { id: 'demo-1', taskName: '辅助洗脸的服务完成', elderlyName: '张三丰', caregiverName: '李四', completeTime: '2020-08-08 16:00', isRead: false },
        { id: 'demo-2', taskName: '辅助洗澡的服务完成', elderlyName: '张三丰', caregiverName: '李四', completeTime: '2020-08-08 16:00', isRead: false },
        { id: 'demo-3', taskName: '辅助洗脸的服务完成', elderlyName: '张三丰', caregiverName: '李四', completeTime: '2020-08-08 16:00', isRead: true }
      ]
    },
    async onRefresh() {
      if (this.refreshing) return
      this.refreshing = true
      await this.fetchData()
      setTimeout(() => { this.refreshing = false }, 600)
    },
    switchTab(tab) {
      this.currentTab = tab
    },
    onItemClick(item) {
      // 标记已读并持久化到本地存储
      if (item.id && !item.isRead) {
        item.isRead = true
        const readIds = uni.getStorageSync('family_reminder_read_ids') || []
        if (readIds.indexOf(item.id) === -1) {
          readIds.push(item.id)
          uni.setStorageSync('family_reminder_read_ids', readIds)
        }
      }
    },
    formatTime(val) {
      if (!val) return '2020-08-08 16:00'
      return formatDateTime(val)
    },
    goBack() {
      const pages = getCurrentPages()
      if (pages && pages.length > 1) {
        uni.navigateBack({ delta: 1 })
      } else {
        uni.switchTab({ url: '/pages/message/message' })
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

/* 筛选标签栏 */
.filter-bar {
  display: flex;
  background: #FFFFFF;
  padding: 20rpx 24rpx;
  border-bottom: 1rpx solid #EEEEEE;
}
.filter-tab {
  flex: 1;
  text-align: center;
  font-size: 28rpx;
  color: #666666;
  padding: 12rpx 0;
  position: relative;
}
.filter-tab.active {
  color: #2BB673;
  font-weight: 600;
}
.filter-tab.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 40rpx;
  height: 4rpx;
  background: #2BB673;
  border-radius: 2rpx;
}

/* 列表 */
.list-scroll {
  flex: 1;
  height: 0;
  padding: 16rpx 24rpx;
  box-sizing: border-box;
}

.empty {
  display: flex; align-items: center; justify-content: center;
  padding: 120rpx 0;
}
.empty-text { font-size: 28rpx; color: #999999; }

.bottom-space { height: 40rpx; }

/* 卡片 */
.reminder-card {
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 28rpx 24rpx;
  margin-bottom: 16rpx;
  border: 1rpx solid #EEEEEE;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}
.card-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333333;
  flex: 1;
  margin-right: 16rpx;
}
.card-status {
  font-size: 24rpx;
  padding: 4rpx 14rpx;
  border-radius: 6rpx;
  flex-shrink: 0;
}
.status-unread {
  color: #E6A23C;
  background: #FAECDC;
}
.status-read {
  color: #909399;
  background: #F4F4F5;
}

.card-row {
  display: flex;
  align-items: center;
  margin-top: 10rpx;
}
.card-label {
  font-size: 26rpx;
  color: #888888;
  width: 120rpx;
  flex-shrink: 0;
}
.card-value {
  font-size: 26rpx;
  color: #333333;
}
</style>
