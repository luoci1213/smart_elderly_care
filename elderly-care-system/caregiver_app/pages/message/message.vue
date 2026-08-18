<template>
  <view class="page">
    <!-- 导航栏（项目已封装的 app-header 组件） -->
    <app-header title="消息" :show-back="false" />

    <!-- 消息列表 -->
    <scroll-view
      class="msg-list"
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      refresher-default-style="black"
      @refresherrefresh="onRefresh"
    >
      <view
        class="msg-item"
        v-for="(item, index) in msgList"
        :key="index"
        @click="goDetail(item.type)"
      >
        <view class="msg-content">
          <text class="msg-title">{{ item.title }}</text>
          <text class="msg-desc">{{ item.desc }}</text>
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
      refreshing: false,
      // 护工端消息（洗衣通知 / 交接通知）
      msgList: [
        {
          type: 'laundry',
          title: '洗衣通知',
          desc: '请将老人的衣物送到洗衣房！'
        },
        {
          type: 'handover',
          title: '交接通知',
          desc: '张三提交了任务交接申请，请尽快确认处理！'
        }
      ]
    }
  },
  methods: {
    async onRefresh() {
      if (this.refreshing) return
      this.refreshing = true
      setTimeout(() => { this.refreshing = false }, 600)
    },
    goDetail(type) {
      if (type === 'laundry') {
        uni.navigateTo({ url: '/pages/message/laundry-message' })
      } else if (type === 'handover') {
        uni.navigateTo({ url: '/pages/message/handover-message' })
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

.msg-list {
  flex: 1;
  height: 0;
  padding: 16rpx 24rpx;
  box-sizing: border-box;
  width: 100%;
}

.bottom-space {
  height: 40rpx;
}

.msg-item {
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 32rpx 28rpx;
  margin-bottom: 20rpx;
  box-sizing: border-box;
  width: 100%;
}

.msg-content {
  display: flex;
  flex-direction: column;
}

.msg-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333333;
  margin-bottom: 12rpx;
}

.msg-desc {
  font-size: 26rpx;
  color: #888888;
  line-height: 1.5;
}
</style>
