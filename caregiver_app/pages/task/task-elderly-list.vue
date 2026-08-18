<template>
  <view class="page">
    <!-- 公共导航栏 -->
    <app-header title="任务列表" @back="goBack" />

    <!-- 老人信息卡片 -->
    <view class="elderly-info-card">
      <view class="info-left">
        <view class="avatar-circle">
          <text class="avatar-text">老人</text>
        </view>
      </view>
      <view class="info-right">
        <view class="info-row">
          <text class="label">老人姓名：</text>
          <text class="value">{{ elderlyName }}</text>
        </view>
        <view class="info-row">
          <text class="label">床位：</text>
          <text class="value">{{ bedNo || '--' }}</text>
        </view>
        <view class="info-row">
          <text class="label">护理等级：</text>
          <text class="value">{{ careLevelName || '--' }}</text>
        </view>
      </view>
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
      <view
        v-for="(item, index) in taskList"
        :key="index"
        class="task-item"
        @click="goDetail(item)"
      >
        <view class="task-main">
          <view class="task-name-row">
            <text class="task-name">{{ item.taskName }}</text>
            <view class="status-tag" :class="'tag-' + (item.status || '').toLowerCase()">
              {{ statusText(item.status) }}
            </view>
          </view>
          <view class="task-meta">
            <text class="meta-line">时间：{{ formatTime(item.scheduledDate, item.startTime) }}--{{ item.endTime }}</text>
            <text class="meta-line">负责人：{{ item.assigneeName || '--' }}</text>
            <text class="meta-line">老人：{{ item.elderlyInfo || elderlyName }}</text>
          </view>
        </view>
        <view class="task-avatar">
          <image
            v-if="item.assigneeAvatar"
            :src="resolveUrl(item.assigneeAvatar)"
            class="avatar-img"
            mode="aspectFill"
          />
          <view v-else class="avatar-placeholder">
            <text>{{ (item.assigneeName || '?')[0] }}</text>
          </view>
        </view>
      </view>

      <view v-if="taskList.length === 0" class="empty-tip">
        <text>暂无任务</text>
      </view>
    </scroll-view>

    <!-- 底部按钮 -->
    <view class="bottom-bar" v-if="hasIncompleteTasks">
      <view class="batch-btn" @click="batchComplete">批量确认完成</view>
    </view>
  </view>
</template>

<script>
import { getCaregiverTaskList, completeCaregiverTask } from '../../api/institution'

export default {
  data() {
    return {
      elderlyId: null,
      elderlyName: '',
      bedNo: '',
      careLevelName: '',
      taskList: [],
      refreshing: false,
      scrollHeight: 400
    }
  },
  computed: {
    hasIncompleteTasks() {
      return this.taskList.some(t => t.status !== 'COMPLETED')
    }
  },
  watch: {
    // 底部栏显示/隐藏时重新计算滚动区高度
    hasIncompleteTasks() {
      this.$nextTick(() => this.calcScrollHeight())
    }
  },
  onLoad(options) {
    this.elderlyId = options.elderlyId
    this.elderlyName = decodeURIComponent(options.elderlyName || '')
    // 从任务列表页传过来的老人档案信息
    this.bedNo = decodeURIComponent(options.bedNo || '')
    this.careLevelName = decodeURIComponent(options.careLevelName || '')
    this.fetchData()
  },
  onReady() {
    this.calcScrollHeight()
  },
  methods: {
    calcScrollHeight() {
      const sysInfo = uni.getSystemInfoSync()
      const winH = sysInfo.windowHeight
      // 固定区域高度（H5 下保守估算）：
      // app-header 导航栏 + padding ≈ 50px
      // 老人信息卡片(含margin) ≈ 100px
      // 底部按钮栏(如有) ≈ 60px
      const fixed = 150 + (this.hasIncompleteTasks ? 60 : 0)
      this.scrollHeight = Math.max(300, winH - fixed)
    },
    async fetchData() {
      if (!this.elderlyId) return
      try {
        const res = await getCaregiverTaskList(this.elderlyId)
        const list = (res && res.list) || res || []
        this.taskList = list
        // 数据加载后重新计算滚动高度（底部栏显隐可能变化）
        this.$nextTick(() => this.calcScrollHeight())
      } catch (e) {
        console.error('fetch error', e)
      }
    },
    async onRefresh() {
      this.refreshing = true
      await this.fetchData()
      this.refreshing = false
    },
    statusText(status) {
      const map = {
        'IN_PROGRESS': '进行中',
        'COMPLETED': '已完成',
        'OVERDUE': '逾期未完成',
        'ABNORMAL': '交接异常'
      }
      return map[status] || status || '未知'
    },
    formatTime(date, time) {
      if (!date) return time || '--'
      const d = String(date)
      const t = time || ''
      return d + ' ' + t
    },
    resolveUrl(url) {
      if (!url) return ''
      if (url.startsWith('http')) return url
      return 'http://localhost:8080/api' + url
    },
    goDetail(item) {
      uni.navigateTo({
        url: `/pages/task/task-detail?taskId=${item.taskId}&elderlyName=${encodeURIComponent(this.elderlyName)}`
      })
    },
    async batchComplete() {
      uni.showModal({
        title: '批量确认',
        content: `确认完成所有未完成任务？共${this.taskList.filter(t=>t.status!=='COMPLETED').length}项`,
        success: async (res) => {
          if (res.confirm) {
            uni.showLoading({ title: '提交中...' })
            let successCount = 0
            for (const t of this.taskList) {
              if (t.status !== 'COMPLETED') {
                try {
                  await completeCaregiverTask(t.taskId)
                  successCount++
                } catch (e) {}
              }
            }
            uni.hideLoading()
            uni.showToast({ title: `已确认${successCount}项`, icon: 'success' })
            this.fetchData()
          }
        }
      })
    },
    goBack() {
      uni.reLaunch({ url: '/pages/task/task-list' })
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

/* 老人信息卡片 */
.elderly-info-card {
  display: flex;
  background: #fff;
  padding: 24rpx;
  margin: 20rpx;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.04);
}

.info-left {
  margin-right: 20rpx;
}

.avatar-circle {
  width: 90rpx;
  height: 90rpx;
  border-radius: 50%;
  border: 2rpx solid #E5E5E5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-text {
  font-size: 22rpx;
  color: #999;
}

.info-right {
  flex: 1;
}

.info-row {
  line-height: 2;
  font-size: 26rpx;
}

.label { color: #999; }
.value { color: #333; font-weight: 500; }

/* 任务列表 */
.task-list {
  flex: 1;
  padding: 0 20rpx;
}

.task-item {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 1rpx 4rpx rgba(0,0,0,0.03);
}

.task-main {
  flex: 1;
  min-width: 0;
}

.task-name-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 12rpx;
}

.task-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.status-tag {
  font-size: 22rpx;
  padding: 4rpx 14rpx;
  border-radius: 6rpx;
  border: 1rpx solid;
  white-space: nowrap;
}

.tag-in_progress {
  color: #2BB673;
  border-color: #2BB673;
  background: rgba(43,182,115,0.06);
}

.tag-completed {
  color: #999;
  border-color: #DDD;
  background: #FAFAFA;
}

.tag-overdue {
  color: #FF9F43;
  border-color: #FF9F43;
  background: rgba(255,159,67,0.06);
}

.tag-abnormal {
  color: #EF5DA8;
  border-color: #EF5DA8;
  background: rgba(239,93,168,0.06);
}

.task-meta {
  font-size: 24rpx;
  color: #999;
  line-height: 1.7;
}

.meta-line {
  display: block;
}

.task-avatar {
  margin-left: 16rpx;
  flex-shrink: 0;
}

.avatar-img {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
}

.avatar-placeholder {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: #EEE;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 26rpx;
}

.empty-tip {
  text-align: center;
  color: #AAA;
  font-size: 28rpx;
  padding: 80rpx 0;
}

/* 底部栏 */
.bottom-bar {
  padding: 16rpx 30rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -2rpx 8rpx rgba(0,0,0,0.05);
  flex-shrink: 0;
}

.batch-btn {
  text-align: center;
  padding: 22rpx 0;
  background: #FFF;
  border: 2rpx solid #2BB673;
  border-radius: 12rpx;
  color: #2BB673;
  font-size: 30rpx;
  font-weight: 500;
}
</style>
