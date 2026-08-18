<template>
  <view class="app-fab" @click="$emit('click')">
    <text class="fab-icon">{{ icon }}</text>
  </view>
</template>

<script>
export default {
  name: 'AppFab',
  props: {
    icon: { type: String, default: '+' }
  }
}
</script>

<style scoped>
.app-fab {
  position: fixed;
  right: 40rpx;
  bottom: 60rpx;
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #35CEA6 0%, #2BB673 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(43, 182, 115, 0.4);
  z-index: 50;
}
.fab-icon {
  color: #FFFFFF;
  font-size: 56rpx;
  line-height: 1;
  font-weight: 300;
}
</style>
