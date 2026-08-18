<template>
  <view class="page">
    <!-- 公共导航栏 -->
    <app-header title="任务" :showBack="false">
      <!-- 分段标签放在 header 下方 -->
      <template #extra>
        <view class="tab-bar">
          <view
            class="tab-item"
            :class="{ active: subTab === 'task' }"
            @click="subTab = 'task'"
          >任务</view>
          <view
            class="tab-item"
            :class="{ active: subTab === 'handover' }"
            @click="onHandoverTab"
          >交接</view>
        </view>
      </template>
    </app-header>

    <!-- 列表区域 -->
    <scroll-view
      scroll-y
      class="list-scroll"
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      refresher-default-style="black"
      @refresherrefresh="onRefresh"
      @touchmove.stop
    >
      <!-- 老人任务卡片 -->
      <view
        v-for="(item, index) in elderlyList"
        :key="index"
        class="elderly-card"
        @click="goTaskList(item)"
      >
        <view class="card-top">
          <view class="avatar-box">
            <text class="avatar-letter">{{ (item.elderlyName || '老').charAt(0) }}</text>
          </view>
          <view class="card-info">
            <text class="elderly-name">{{ item.elderlyName }}</text>
            <view class="meta-row">
              <text class="meta-text" v-if="item.bedNo">{{ item.bedNo }}</text>
              <text class="meta-dot" v-if="item.bedNo && item.careLevelName">·</text>
              <text class="meta-text" v-if="item.careLevelName">{{ item.careLevelName }}</text>
            </view>
          </view>
          <view class="progress-area">
            <text class="progress-num">{{ item.completedTasks || 0 }}/{{ item.totalTasks || 0 }}</text>
            <view class="progress-track">
              <view
                class="progress-fill"
                :style="{ width: getProgressPercent(item) + '%' }"
              ></view>
            </view>
          </view>
        </view>
      </view>

      <view v-if="elderlyList.length === 0 && !refreshing" class="empty-wrap">
        <text class="empty-text">暂无任务数据</text>
      </view>
    </scroll-view>

    <!-- 交接确认弹窗 -->
    <view v-if="showHandoverDialog" class="dialog-mask" @click="showHandoverDialog = false">
      <view class="dialog-card" @click.stop>
        <text class="dialog-title">交接确认</text>
        <text class="dialog-desc">您当前交接的老人存在若干未完成的任务，是否继续接？</text>
        <view class="dialog-btns">
          <view class="d-btn d-cancel" @click="showHandoverDialog = false">取消</view>
          <view class="d-btn d-ok" @click="confirmHandover">确定</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getCaregiverElderlyTasks, checkHandover } from '../../api/institution'
import { appStore } from '../../utils/store'

export default {
  data() {
    return {
      subTab: 'task',
      elderlyList: [],
      refreshing: false,
      showHandoverDialog: false,
      handoverElderlyId: null
    }
  },
  onLoad() {
    this.fetchData()
  },
  onShow() {
    // 从子页面返回时自动刷新列表进度
    this.fetchData()
  },
  methods: {
    async fetchData() {
      try {
        // 获取当前登录护工姓名，按账号过滤只显示该护工负责的老人
        const caregiverName = (appStore.currentUser && appStore.currentUser.name) || ''
        const res = await getCaregiverElderlyTasks({ caregiverName })
        this.elderlyList = (res && res.list) || res || []
      } catch (e) {
        console.error('fetch error', e)
      }
    },
    async onRefresh() {
      this.refreshing = true
      await this.fetchData()
      this.refreshing = false
    },
    getProgressPercent(item) {
      const total = item.totalTasks || 1
      const done = item.completedTasks || 0
      return Math.round((done / total) * 100)
    },
    goTaskList(item) {
      if (this.subTab === 'handover') {
        this.handoverElderlyId = item.elderlyId
        this.checkHandover(item.elderlyId)
      } else {
        uni.navigateTo({
          url: `/pages/task/task-elderly-list?elderlyId=${item.elderlyId}&elderlyName=${encodeURIComponent(item.elderlyName || '')}&bedNo=${encodeURIComponent(item.bedNo || '')}&careLevelName=${encodeURIComponent(item.careLevelName || '')}`
        })
      }
    },
    onHandoverTab() {
      this.subTab = 'handover'
    },
    async checkHandover(elderlyId) {
      try {
        const res = await checkHandover(elderlyId)
        const data = res || {}
        if (data.incompleteTasks > 0) {
          this.showHandoverDialog = true
        } else {
          uni.showToast({ title: '交接成功', icon: 'success' })
        }
      } catch (e) {
        this.showHandoverDialog = true
      }
    },
    confirmHandover() {
      this.showHandoverDialog = false
      uni.showToast({ title: '已确认交接', icon: 'success' })
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 50px);
  background: #F5F7FA;
  box-sizing: border-box;
}

/* ===== 分段标签（在 app-header 内） ===== */
.tab-bar {
  display: flex;
  justify-content: center;
  gap: 80rpx;
  padding-top: 8rpx;
  padding-bottom: 4rpx;
}

.tab-item {
  font-size: 28rpx;
  color: rgba(255,255,255,0.7);
  padding: 8rpx 16rpx;
  position: relative;
}

.tab-item.active {
  color: #FFFFFF;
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
  background: #FFFFFF;
  border-radius: 2rpx;
}

/* ===== 滚动列表 ===== */
.list-scroll {
  flex: 1;
  height: 0;
  padding: 20rpx 24rpx;
  box-sizing: border-box;
}

/* ===== 老人卡片 ===== */
.elderly-card {
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx 28rpx;
  margin-bottom: 20rpx;
  box-sizing: border-box;
}

.card-top {
  display: flex;
  align-items: center;
}

.avatar-box {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #2BB673, #35CEA6);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  flex-shrink: 0;
}

.avatar-letter {
  font-size: 30rpx;
  color: #fff;
  font-weight: 600;
}

.card-info {
  flex: 1;
  min-width: 0;
}

.elderly-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 8rpx;
}

.meta-row {
  display: flex;
  align-items: center;
}

.meta-text {
  font-size: 24rpx;
  color: #999;
}

.meta-dot {
  font-size: 24rpx;
  color: #CCC;
  margin: 0 10rpx;
}

.progress-area {
  margin-left: 16rpx;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8rpx;
}

.progress-num {
  font-size: 22rpx;
  color: #666;
}

.progress-track {
  width: 100rpx;
  height: 10rpx;
  background: #EEE;
  border-radius: 5rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #2BB673, #35CEA6);
  border-radius: 5rpx;
  transition: width 0.3s;
}

/* ===== 空状态 ===== */
.empty-wrap {
  text-align: center;
  padding: 120rpx 0;
}

.empty-text {
  font-size: 28rpx;
  color: #BBB;
}

/* ===== 弹窗 ===== */
.dialog-mask {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5);
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.dialog-card {
  width: 560rpx;
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
}

.dialog-title {
  text-align: center;
  font-size: 32rpx;
  font-weight: 600;
  padding: 36rpx 30rpx 16rpx;
  color: #333;
}

.dialog-desc {
  display: block;
  padding: 10rpx 30rpx 36rpx;
  font-size: 28rpx;
  color: #666;
  line-height: 1.6;
  text-align: center;
}

.dialog-btns {
  display: flex;
  border-top: 1rpx solid #EEE;
}

.d-btn {
  flex: 1;
  text-align: center;
  padding: 28rpx 0;
  font-size: 30rpx;
}

.d-cancel {
  color: #666;
  border-right: 1rpx solid #EEE;
}

.d-ok {
  color: #2BB673;
  font-weight: 600;
}
</style>
