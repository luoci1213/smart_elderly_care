<template>
  <view class="page">
    <!-- 公共导航栏 -->
    <app-header title="服务" :show-back="false" />

    <scroll-view class="service-list" scroll-y>
      <view class="section-title">常用服务</view>

      <view class="service-grid">
        <view
          class="service-item"
          v-for="(item, index) in serviceList"
          :key="index"
          @click="onServiceClick(item)"
        >
          <view class="icon-wrap" :style="{ background: item.bg }">
            <text class="icon-text">{{ item.icon }}</text>
          </view>
          <text class="service-name">{{ item.name }}</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      serviceList: [
        { name: '健康档案', icon: '档', bg: 'linear-gradient(135deg, #E6A23C, #F5A623)', action: 'health' },
        { name: '服务日报', icon: '报', bg: 'linear-gradient(135deg, #409EFF, #337EFA)', action: 'report' }
      ]
    }
  },
  methods: {
    onServiceClick(item) {
      if (item.action === 'report') {
        uni.navigateTo({ url: '/pages/message/service-daily-report' })
      } else if (item.action === 'health') {
        uni.navigateTo({ url: '/pages/health/health-archive' })
      }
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

.service-list {
  flex: 1;
  height: 0;
  padding: 16rpx 24rpx;
  box-sizing: border-box;
}

.section-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333333;
  padding: 20rpx 0 16rpx;
}

.service-grid {
  display: flex;
  flex-wrap: wrap;
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 32rpx 16rpx;
}

.service-item {
  width: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 32rpx;
}
.service-item:nth-last-child(-n+2) {
  margin-bottom: 0;
}

.icon-wrap {
  width: 96rpx;
  height: 96rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12rpx;
}
.icon-text {
  font-size: 36rpx;
  color: #FFFFFF;
  font-weight: 600;
}

.service-name {
  font-size: 26rpx;
  color: #333333;
}

.bottom-space { height: 40rpx; }
</style>
