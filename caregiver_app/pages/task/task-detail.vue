<template>
  <view class="page">
    <!-- 公共导航栏 -->
    <app-header title="任务详情" @back="goBack" />

    <!-- 内容区 -->
    <scroll-view scroll-y class="content-scroll" :style="{ height: scrollHeight + 'px' }">
      <!-- 任务基本信息 -->
      <view class="card" v-if="task">
        <view class="card-title-row">
          <text class="task-name">{{ task.taskName }}</text>
        </view>
        <view class="status-badge" :class="'status-' + (task.status || '').toLowerCase()">
          {{ statusText(task.status) }}
        </view>

        <view class="info-line">
          <text class="info-label">负责人：</text>
          <text class="info-val">{{ task.assigneeName || '--' }}</text>
          <text class="info-spacer"></text>
          <text class="info-label">创建人：</text>
          <text class="info-val">{{ task.creatorName || '--' }}</text>
        </view>
        <view class="info-line">
          <text class="info-label">创建时间：</text>
          <text class="info-val">{{ formatTime(task.createdAt) }}</text>
        </view>
        <view class="info-line">
          <text class="info-label">起止时间：</text>
          <text class="info-val">{{ task.scheduledDate || '--' }} {{ task.startTime || '' }}--{{ task.endTime || '' }}</text>
        </view>
        <view class="info-line">
          <text class="info-label">任务描述：</text>
          <text class="info-val">{{ task.description || '暂无描述' }}</text>
        </view>
      </view>

      <!-- 待办事项 -->
      <view class="card" v-if="items.length > 0">
        <view class="section-label">待办事项</view>
        <view
          v-for="(item, index) in items"
          :key="index"
          class="todo-row"
          @click="toggleItem(item)"
        >
          <view class="todo-check" :class="{ checked: item.isCompleted }">
            <text v-if="item.isCompleted" class="check-mark">&#10003;</text>
          </view>
          <text class="todo-text" :class="{ done: item.isCompleted }">{{ item.itemName }}</text>
        </view>
      </view>

      <!-- 任务日志 -->
      <view class="card" v-if="logs.length > 0">
        <view class="section-label">任务日志</view>
        <view
          v-for="(log, index) in logs"
          :key="index"
          class="log-row"
        >
          <view class="log-dot-wrap">
            <view class="log-dot"></view>
            <view v-if="index < logs.length - 1" class="log-line"></view>
          </view>
          <view class="log-body">
            <text class="log-msg">{{ log.content }}</text>
            <text class="log-date">{{ formatTime(log.createdAt) }}</text>
          </view>
        </view>
      </view>

      <!-- 底部占位 -->
      <view class="bottom-spacer"></view>
    </scroll-view>

    <!-- 底部确认按钮 -->
    <view class="footer-bar" v-if="task && task.status !== 'COMPLETED'">
      <view class="finish-btn" @click="onConfirmComplete">确认完成</view>
    </view>

    <!-- 积分奖励弹窗 -->
    <view v-if="showRewardPopup" class="popup-mask" @click="showRewardPopup = false">
      <view class="popup-box" @click.stop>
        <view class="popup-reward-area">
          <text class="reward-emoji">&#127881;</text>
        </view>
        <text class="reward-msg">恭喜您获得{{ rewardPoints }}个积分奖励！</text>
        <view class="popup-btn" @click="showRewardPopup = false">知道了</view>
      </view>
    </view>
  </view>
</template>

<script>
import { getCaregiverTaskDetail, completeCaregiverTask } from '../../api/institution'

export default {
  data() {
    return {
      taskId: null,
      elderlyName: '',
      task: null,
      items: [],
      logs: [],
      showRewardPopup: false,
      rewardPoints: 0,
      scrollHeight: 400
    }
  },
  onLoad(options) {
    this.taskId = options.taskId
    this.elderlyName = decodeURIComponent(options.elderlyName || '')
    this.fetchDetail()
  },
  onReady() {
    this.calcScrollHeight()
  },
  methods: {
    calcScrollHeight() {
      const sysInfo = uni.getSystemInfoSync()
      const winH = sysInfo.windowHeight
      // app-header 导航栏 ≈ 60px；底部确认按钮栏(可见时) ≈ 70px
      const fixed = 60 + (this.task && this.task.status !== 'COMPLETED' ? 70 : 0)
      this.scrollHeight = Math.max(300, winH - fixed)
    },
    async fetchDetail() {
      if (!this.taskId) return
      try {
        const res = await getCaregiverTaskDetail(this.taskId)
        if (res && res.task) {
          this.task = res.task
          this.items = res.items || []
          this.logs = res.logs || []
          this.$nextTick(() => this.calcScrollHeight())
        }
      } catch (e) {
        console.error('fetch detail error', e)
      }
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
    formatTime(time) {
      if (!time) return ''
      return String(time).replace(/\.\d+$/, '').replace('T', ' ')
    },
    toggleItem(item) {
      if (this.task && this.task.status === 'COMPLETED') return
      item.isCompleted = item.isCompleted ? 0 : 1
    },
    async onConfirmComplete() {
      uni.showLoading({ title: '提交中...' })
      try {
        const res = await completeCaregiverTask(this.taskId)
        uni.hideLoading()
        const data = res || {}
        this.rewardPoints = data.rewardPoints || 100
        this.showRewardPopup = true
        setTimeout(() => { this.fetchDetail() }, 500)
      } catch (e) {
        uni.hideLoading()
        uni.showToast({ title: '操作失败', icon: 'none' })
      }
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
  background: #F5F7FA;
}

/* ===== 滚动区 ===== */
.content-scroll {
  flex-shrink: 0;
}

/* ===== 卡片 ===== */
.card {
  margin: 20rpx 24rpx;
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 28rpx 30rpx;
  box-sizing: border-box;
}

.card-title-row {
  margin-bottom: 16rpx;
}

.task-name {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
}

/* 状态标签 */
.status-badge {
  display: inline-block;
  font-size: 24rpx;
  padding: 6rpx 22rpx;
  border-radius: 6rpx;
  border: 2rpx solid;
  margin-bottom: 24rpx;
  line-height: 1.4;
}

.status-in_progress { color: #2BB673; border-color: #2BB673; }
.status-completed { color: #999; border-color: #DDD; }
.status-overdue { color: #FF9F43; border-color: #FF9F43; }
.status-abnormal { color: #EF5DA8; border-color: #EF5DA8; }

/* 信息行 */
.info-line {
  display: flex;
  align-items: baseline;
  font-size: 26rpx;
  line-height: 2.2;
}

.info-label {
  color: #999;
  white-space: nowrap;
  flex-shrink: 0;
}

.info-val {
  color: #333;
}

.info-spacer {
  width: 60rpx;
  flex-shrink: 0;
}

/* ===== 分区标题 ===== */
.section-label {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 20rpx;
}

/* ===== 待办事项 ===== */
.todo-row {
  display: flex;
  align-items: center;
  padding: 18rpx 0;
  border-bottom: 1rpx solid #F5F5F5;
}

.todo-row:last-child {
  border-bottom: none;
}

.todo-check {
  width: 36rpx;
  height: 36rpx;
  border: 2rpx solid #CCC;
  border-radius: 6rpx;
  margin-right: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.todo-check.checked {
  background: #2BB673;
  border-color: #2BB673;
}

.check-mark {
  color: #fff;
  font-size: 22rpx;
}

.todo-text {
  font-size: 28rpx;
  color: #333;
}

.todo-text.done {
  color: #BBB;
  text-decoration: line-through;
}

/* ===== 日志 ===== */
.log-row {
  display: flex;
  padding: 16rpx 0;
}

.log-dot-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 18rpx;
  flex-shrink: 0;
  padding-top: 6rpx;
}

.log-dot {
  width: 20rpx;
  height: 20rpx;
  border-radius: 50%;
  border: 2rpx solid #CCC;
  background: #fff;
  flex-shrink: 0;
}

.log-line {
  width: 2rpx;
  flex: 1;
  background: #EEE;
  margin-top: 4rpx;
}

.log-body {
  flex: 1;
}

.log-msg {
  font-size: 27rpx;
  color: #666;
  line-height: 1.5;
  display: block;
}

.log-date {
  font-size: 23rpx;
  color: #BBB;
  display: block;
  margin-top: 6rpx;
}

/* ===== 底部占位 ===== */
.bottom-spacer {
  height: 140rpx;
}

/* ===== 底部按钮栏 ===== */
.footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16rpx 40rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  background: #FFFFFF;
  border-top: 1rpx solid #F0F0F0;
}

.finish-btn {
  text-align: center;
  padding: 24rpx 0;
  border: 2rpx solid #2BB673;
  border-radius: 10rpx;
  color: #2BB673;
  font-size: 32rpx;
  font-weight: 500;
}

/* ===== 积分弹窗 ===== */
.popup-mask {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.55);
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.popup-box {
  width: 560rpx;
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
  padding: 50rpx 36rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.popup-reward-area {
  margin-bottom: 28rpx;
}

.reward-emoji {
  font-size: 80rpx;
}

.reward-msg {
  font-size: 30rpx;
  color: #333;
  font-weight: 500;
  margin-bottom: 36rpx;
  text-align: center;
}

.popup-btn {
  padding: 20rpx 90rpx;
  background: #2BB673;
  border-radius: 40rpx;
  color: #fff;
  font-size: 28rpx;
}
</style>
