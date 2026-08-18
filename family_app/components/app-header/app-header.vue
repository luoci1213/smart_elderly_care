<template>
  <view class="app-header" :style="{ paddingTop: statusBarHeight + 'px' }">
    <view class="deco-circle c1"></view>
    <view class="deco-circle c2"></view>
    <view class="header-row">
      <view v-if="showBack" class="back-btn" @click="onBack">
        <text class="back-icon">&#8249;</text>
      </view>
      <text class="header-title">{{ title }}</text>
      <view class="header-extra">
        <slot name="extra"></slot>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'AppHeader',
  props: {
    title: { type: String, default: '' },
    showBack: { type: Boolean, default: true }
  },
  data() {
    return { statusBarHeight: 20 }
  },
  created() {
    try {
      const sysInfo = uni.getSystemInfoSync()
      this.statusBarHeight = sysInfo.statusBarHeight || 20
    } catch (e) {}
  },
  methods: {
    onBack() {
      this.$emit('back')
    }
  }
}
</script>

<style scoped>
.app-header {
  position: relative;
  background: linear-gradient(135deg, #35CEA6 0%, #2BB673 55%, #22A864 100%);
  padding: 24rpx 30rpx 30rpx;
  overflow: hidden;
  flex-shrink: 0;
}
.deco-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.10);
}
.c1 { width: 300rpx; height: 300rpx; top: -120rpx; right: -60rpx; }
.c2 { width: 160rpx; height: 160rpx; bottom: -80rpx; left: -50rpx; }
.header-row {
  display: flex;
  align-items: center;
  position: relative;
}
.back-btn {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.back-icon {
  font-size: 52rpx;
  color: #FFFFFF;
  font-weight: 300;
  line-height: 1;
}
.header-title {
  flex: 1;
  text-align: center;
  font-size: 44rpx;
  font-weight: 700;
  color: #FFFFFF;
  letter-spacing: 2rpx;
}
.header-extra {
  flex-shrink: 0;
  min-width: 60rpx;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}
</style>
