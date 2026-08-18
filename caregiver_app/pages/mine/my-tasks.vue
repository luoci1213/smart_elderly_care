<template>
  <view class="page">
    <!-- 公共导航栏 -->
    <app-header title="我的任务" @back="goBack" />

    <!-- 状态标签栏 -->
    <view class="tab-bar">
      <view
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-item"
        :class="{ active: currentTab === tab.key }"
        @click="currentTab = tab.key; loadData()"
      >{{ tab.label }}</view>
    </view>

    <!-- 任务列表 -->
    <scroll-view
      scroll-y
      class="task-list"
      :style="{ height: scrollHeight + 'px' }"
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view v-if="list.length > 0" class="task-card" v-for="(item, index) in list" :key="index" @click="goDetail(item)">
        <view class="card-header">
          <text class="task-name">{{ item.taskName || item.name || '--' }}</text>
          <view class="status-badge" :class="'status-' + (item.status || '').toLowerCase()">
            {{ statusText(item.status) }}
          </view>
        </view>
        <view class="card-body">
          <view class="info-row">
            <text class="info-label">时间：</text>
            <text class="info-value">{{ formatTime(item.scheduledTime || item.createdAt || item.created_at) }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">负责人：</text>
            <text class="info-value">{{ item.caregiverName || item.assignee || '--' }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">老人：</text>
            <text class="info-value">{{ item.elderlyName || '--' }}{{ item.bedNo ? '/' + item.bedNo : '' }}</text>
          </view>
        </view>
        <view class="card-avatar" v-if="item.avatar || item.elderlyAvatar">
          <image class="avatar-img" :src="resolveUrl(item.avatar || item.elderlyAvatar)" mode="aspectFill" />
        </view>
      </view>

      <view v-else-if="!loading" class="empty-state">
        <text class="empty-text">暂无任务</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { getCaregiverMyTasks } from '../../api/institution'

export default {
  data() {
    return {
      currentTab: 'ALL',
      tabs: [
        { key: 'ALL', label: '全部' },
        { key: 'IN_PROGRESS', label: '进行中' },
        { key: 'COMPLETED', label: '已完成' },
        { key: 'OVERDUE', label: '逾期未完成' },
        { key: 'HANDOVER_ABNORMAL', label: '交接异常' }
      ],
      list: [],
      loading: false,
      refreshing: false,
      scrollHeight: 400
    }
  },
  onLoad() {
    this.loadData()
  },
  onReady() {
    this.calcScrollHeight()
  },
  methods: {
    goBack() {
      uni.reLaunch({ url: '/pages/mine/mine' })
    },
    calcScrollHeight() {
      const sysInfo = uni.getSystemInfoSync()
      // header(44) + tab bar(~70) ≈ 114
      this.scrollHeight = sysInfo.windowHeight - 130
    },
    async loadData() {
      this.loading = true
      try {
        const res = await getCaregiverMyTasks(this.currentTab)
        this.list = Array.isArray(res) ? res : (res && res.list ? res.list : [])
      } catch (e) {
        console.error('loadData error', e)
        this.list = []
      } finally {
        this.loading = false
      }
    },
    onRefresh() {
      this.refreshing = true
      this.loadData().finally(() => {
        this.refreshing = false
      })
    },
    statusText(status) {
      const map = {
        'IN_PROGRESS': '进行中',
        'COMPLETED': '已完成',
        'PENDING': '待处理',
        'OVERDUE': '逾期未完成',
        'HANDOVER_ABNORMAL': '交接异常',
        'CANCELLED': '已取消'
      }
      return map[status] || status || '--'
    },
    formatTime(t) {
      if (!t) return '--'
      return String(t).replace('T', ' ').slice(0, 16)
    },
    resolveUrl(path) {
      if (!path) return ''
      if (path.startsWith('http://') || path.startsWith('https://')) return path
      return 'http://localhost:8080/api' + path
    },
    goDetail(item) {
      // 跳转到任务详情（在 task 模块）
      if (item.taskId || item.id) {
        uni.navigateTo({
          url: `/pages/task/task-detail?taskId=${item.taskId || item.id}&elderlyName=${encodeURIComponent(item.elderlyName || '')}`
        })
      }
    }
  }
}
</script>

<style scoped>
.page {
  background: #F5F5F5;
  min-height: 100vh;
  box-sizing: border-box;
}

/* ===== 状态标签栏 ===== */
.tab-bar {
  display: flex;
  align-items: center;
  justify-content: space-around;
  background: #FFFFFF;
  padding: 20rpx 10rpx;
  border-bottom: 1rpx solid #F0F0F0;
}
.tab-item {
  font-size: 26rpx;
  color: #666666;
  padding: 10rpx 16rpx;
  position: relative;
}
.tab-item.active {
  color: #2BB673;
  font-weight: 600;
}
.tab-item.active::after {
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

/* ===== 任务列表 ===== */
.task-list {
  margin-top: 12rpx;
}

.task-card {
  display: flex;
  align-items: center;
  background: #FFFFFF;
  margin-bottom: 16rpx;
  padding: 28rpx 30rpx;
  position: relative;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
  flex: 1;
}
.task-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333333;
}
.status-badge {
  font-size: 22rpx;
  padding: 4rpx 14rpx;
  border-radius: 6rpx;
  border: 1rpx solid;
  flex-shrink: 0;
  margin-left: 16rpx;
}
.status-in_progress {
  color: #2BB673;
  border-color: #2BB673;
  background: rgba(43,182,115,0.06);
}
.status-completed {
  color: #999999;
  border-color: #CCCCCC;
  background: #F8F8F8;
}
.status-overdue {
  color: #E6A23C;
  border-color: #E6A23C;
  background: rgba(230,162,60,0.06);
}
.status-handover_abnormal {
  color: #F56C6C;
  border-color: #F56C6C;
  background: rgba(245,108,108,0.06);
}
.card-body {
  flex: 1;
}
.info-row {
  display: flex;
  margin-bottom: 8rpx;
}
.info-label {
  font-size: 26rpx;
  color: #999999;
  flex-shrink: 0;
}
.info-value {
  font-size: 26rpx;
  color: #666666;
}
.card-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  overflow: hidden;
  margin-left: 20rpx;
  flex-shrink: 0;
  background: #F0F0F0;
}
.avatar-img {
  width: 100%;
  height: 100%;
}

/* ===== 空状态 ===== */
.empty-state {
  padding: 120rpx 0;
  text-align: center;
}
.empty-text {
  font-size: 28rpx;
  color: #999999;
}
</style>
