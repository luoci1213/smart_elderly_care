<template>
  <view class="app-card" @click="onClick">
    <view v-if="icon || avatarText" class="icon-box" :style="{ background: iconBg }">
      <image v-if="icon" :src="icon" class="icon-img" mode="aspectFit" />
      <text v-else class="icon-text">{{ avatarText }}</text>
    </view>
    <view class="card-info">
      <slot>
        <view class="card-title-row">
          <text class="card-title">{{ title }}</text>
          <view v-if="badge" class="card-badge">{{ badge }}</view>
          <view v-if="tag" class="card-tag" :class="'tag-' + tagType">{{ tag }}</view>
        </view>
        <text v-if="desc" class="card-desc">{{ desc }}</text>
        <view v-if="rows && rows.length" class="card-rows">
          <view class="card-row" v-for="(r, i) in rows" :key="i">
            <text class="card-label">{{ r.label }}</text>
            <text class="card-value">{{ r.value }}</text>
          </view>
        </view>
      </slot>
    </view>
    <text v-if="showArrow" class="card-arrow">&#8250;</text>
  </view>
</template>

<script>
export default {
  name: 'AppCard',
  props: {
    icon: { type: String, default: '' },
    avatarText: { type: String, default: '' },
    iconBg: { type: String, default: '#2BB673' },
    title: { type: String, default: '' },
    desc: { type: String, default: '' },
    badge: { type: [Number, String], default: 0 },
    tag: { type: String, default: '' },
    tagType: { type: String, default: 'info' }, // success | primary | warning | danger | info | normal | abnormal
    showArrow: { type: Boolean, default: true },
    rows: { type: Array, default: () => [] }
  },
  methods: {
    onClick() {
      this.$emit('click')
    }
  }
}
</script>

<style scoped>
.app-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 28rpx 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}
.icon-box {
  width: 84rpx;
  height: 84rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  flex-shrink: 0;
}
.icon-img { width: 46rpx; height: 46rpx; }
.icon-text { font-size: 30rpx; color: #FFFFFF; font-weight: 600; }
.card-info { flex: 1; min-width: 0; }
.card-title-row {
  display: flex;
  align-items: center;
  margin-bottom: 8rpx;
}
.card-title {
  font-size: 30rpx;
  color: #1F2937;
  font-weight: 600;
}
.card-badge {
  margin-left: 12rpx;
  background: #FF5A5A;
  color: #fff;
  font-size: 22rpx;
  min-width: 36rpx;
  height: 36rpx;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 8rpx;
}
.card-tag {
  margin-left: 12rpx;
  font-size: 22rpx;
  padding: 4rpx 14rpx;
  border-radius: 8rpx;
  border: 1rpx solid;
  font-weight: 500;
  flex-shrink: 0;
}
.tag-success, .tag-normal { color: #2BB673; border-color: #2BB673; background: #EAF8F0; }
.tag-primary { color: #3B82F6; border-color: #3B82F6; background: #EAF1FE; }
.tag-warning, .tag-abnormal { color: #FF9F43; border-color: #FF9F43; background: #FFF6EB; }
.tag-danger { color: #FF5A5A; border-color: #FF5A5A; background: #FFF0F0; }
.tag-info { color: #8A94A6; border-color: #C8D0DB; background: #F3F7F5; }
.card-desc {
  font-size: 26rpx;
  color: #8A94A6;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.card-rows { margin-top: 4rpx; }
.card-row {
  display: flex;
  align-items: baseline;
  font-size: 26rpx;
  margin-top: 6rpx;
}
.card-label { color: #8A94A6; flex-shrink: 0; }
.card-value { color: #5A6675; flex: 1; }
.card-arrow {
  font-size: 36rpx;
  color: #C8D0DB;
  margin-left: 16rpx;
}
</style>
