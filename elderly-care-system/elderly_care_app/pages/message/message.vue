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
      // 机构端消息（审批 / 告警 / 任务提醒）
      msgList: [
        {
          type: 'approval',
          title: '审批消息',
          desc: '您收到一条审批消息，请尽快完成审批！'
        },
        {
          type: 'alert',
          title: '告警消息',
          desc: '您收到一条告警消息，请尽快协调处理！'
        },
        {
          type: 'task',
          title: '任务提醒',
          desc: '您收到一条待办任务，请尽快处理！'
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
      if (type === 'approval') {
        uni.navigateTo({ url: '/pages/message/approval-message' })
      } else if (type === 'alert') {
        uni.navigateTo({ url: '/pages/message/alert-message' })
      } else if (type === 'task') {
        uni.navigateTo({ url: '/pages/message/task-reminder' })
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
