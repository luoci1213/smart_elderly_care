<template>
  <view class="seg-tabs">
    <scroll-view scroll-x class="seg-scroll" show-scrollbar="false" enable-flex>
      <view class="seg-inner">
        <view
          class="seg-item"
          v-for="(tab, i) in tabs"
          :key="i"
          :class="{ active: tab.value === value }"
          @click="onChange(tab.value)"
        >
          <text class="seg-text">{{ tab.label }}</text>
          <view v-if="tab.value === value" class="seg-line"></view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  name: 'SegmentTabs',
  props: {
    tabs: { type: Array, default: () => [] },
    value: { type: [String, Number], default: '' }
  },
  methods: {
    onChange(v) {
      this.$emit('input', v)
      this.$emit('update:modelValue', v)
      this.$emit('change', v)
    }
  }
}
</script>

<style scoped>
.seg-tabs {
  background: #FFFFFF;
  border-bottom: 1rpx solid #E8EDE9;
  flex-shrink: 0;
}
.seg-scroll { width: 100%; }
.seg-inner {
  display: flex;
  flex-direction: row;
  flex-wrap: nowrap;
}
.seg-item {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx 36rpx 16rpx;
  position: relative;
}
.seg-text {
  font-size: 28rpx;
  color: #8A94A6;
  font-weight: 500;
}
.seg-item.active .seg-text {
  color: #2BB673;
  font-weight: 600;
}
.seg-line {
  position: absolute;
  bottom: 0;
  width: 48rpx;
  height: 4rpx;
  background: #2BB673;
  border-radius: 2rpx;
}
</style>
