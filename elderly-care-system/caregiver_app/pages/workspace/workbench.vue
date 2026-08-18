<template>
  <view class="page">
    <!-- 顶部导航 -->
    <app-header title="工作台" :show-back="false" />

    <scroll-view scroll-y class="content">
      <!-- 功能入口（3个） -->
      <view class="entry-grid">
        <view
          class="entry-item"
          v-for="(m, i) in modules"
          :key="i"
          @click="onNav(m.key)"
        >
          <view class="entry-icon-wrap">
            <image class="entry-icon" :src="m.icon" mode="aspectFit" />
          </view>
          <text class="entry-label">{{ m.title }}</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { appStore } from '../../utils/store'

export default {
  data() {
    return {
      modules: [
        { key: 'nightPatrol', icon: '/static/icons/night-patrol.svg', title: '夜巡管理' },
        { key: 'laundryReg', icon: '/static/icons/laundry-reg.svg', title: '错衣登记' },
        { key: 'handover', icon: '/static/icons/handover.svg', title: '任务交接' }
      ]
    }
  },
  computed: {
    userName() {
      return (appStore.currentUser && appStore.currentUser.name) || '护工'
    }
  },
  methods: {
    onNav(key) {
      const map = {
        nightPatrol: '/pages/workspace/night-patrol',
        laundryReg: '/pages/workspace/laundry-reg-list',
        handover: '/pages/workspace/handover-list'
      }
      if (map[key]) uni.navigateTo({ url: map[key] })
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 50px);
  background: #F5F7F5;
  overflow: hidden;
}

.content {
  flex: 1;
  height: 0;
  box-sizing: border-box;
}

.greeting {
  padding: 32rpx 36rpx 12rpx;
  display: flex;
  flex-direction: column;
}
.greet-name {
  font-size: 38rpx;
  font-weight: 700;
  color: #1F2937;
}
.greet-sub {
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #8A94A6;
}

.entry-grid {
  display: flex;
  background: #FFFFFF;
  margin: 24rpx;
  border-radius: 20rpx;
  padding: 40rpx 20rpx;
  box-shadow: 0 6rpx 20rpx rgba(43, 182, 115, 0.06);
}
.entry-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.entry-icon-wrap {
  width: 120rpx;
  height: 120rpx;
  border-radius: 24rpx;
  background: #EAF8F0;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 18rpx;
}
.entry-icon {
  width: 72rpx;
  height: 72rpx;
}
.entry-label {
  font-size: 28rpx;
  color: #333333;
  font-weight: 500;
}

.bottom-space {
  height: calc(120rpx + env(safe-area-inset-bottom));
}
</style>
