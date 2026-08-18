<template>
  <view class="page">
    <app-header title="洗衣通知" @back="goBack" />

    <scroll-view
      class="list"
      scroll-y
      :style="{ height: scrollHeight + 'px' }"
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      refresher-default-style="black"
      @refresherrefresh="onRefresh"
    >
      <view class="msg-card" v-for="(item, index) in msgList" :key="index">
        <text class="msg-content">{{ item.content }}</text>
        <text class="msg-time">{{ formatTime(item.createdAt) }}</text>
      </view>

      <view v-if="msgList.length === 0 && !loading" class="empty-tip">
        <text>暂无洗衣通知</text>
      </view>
      <view v-else-if="loading" class="load-tip">
        <text>加载中…</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { getLaundryMessages } from '../../api/message'

export default {
  data() {
    return {
      loading: false,
      refreshing: false,
      scrollHeight: 0,
      msgList: []
    }
  },
  onLoad() {
    this.scrollHeight = uni.getSystemInfoSync().windowHeight - 140
    this.fetchData()
  },
  onReady() {
    this.measureScrollHeight()
  },
  methods: {
    measureScrollHeight() {
      const sysInfo = uni.getSystemInfoSync()
      uni.createSelectorQuery().in(this)
        .select('.app-header').boundingClientRect()
        .exec(res => {
          const header = (res[0] && res[0].height) || 0
          if (header > 0) {
            this.scrollHeight = sysInfo.windowHeight - header
          } else {
            setTimeout(() => this.measureScrollHeight(), 200)
          }
        })
    },
    async fetchData() {
      if (this.loading) return
      this.loading = true
      try {
        const res = await getLaundryMessages()
        const list = (res && res.list) || res || []
        this.msgList = list.map(item => {
          const name = item.elderlyName || '老人'
          let content = ''
          if (item.statusText === 'PENDING') {
            content = `请将「${name}」的衣物送到洗衣房！`
          } else if (item.statusText === 'WASHING') {
            content = `「${name}」的衣物正在洗涤中`
          } else if (item.statusText === 'RETURNED') {
            content = `请去洗衣房领取「${name}」的衣物！`
          } else {
            content = `【${name}】${item.itemTypes || ''}`
          }
          return { content, createdAt: item.createdAt }
        })
      } catch (e) {
        // 失败已 toast
      } finally {
        this.loading = false
      }
    },
    async onRefresh() {
      if (this.refreshing) return
      this.refreshing = true
      await this.fetchData()
      this.refreshing = false
    },
    formatTime(ts) {
      if (!ts) return ''
      const d = new Date(ts)
      const y = d.getFullYear()
      const m = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      const h = String(d.getHours()).padStart(2, '0')
      const min = String(d.getMinutes()).padStart(2, '0')
      return `${y}-${m}-${day} ${h}: ${min}`
    },
    goBack() {
      uni.reLaunch({ url: '/pages/message/message' })
    },
    onBackPress() {
      uni.reLaunch({ url: '/pages/message/message' })
      return true
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #F3F7F5;
  overflow: hidden;
}

.list {
  padding: 24rpx;
  box-sizing: border-box;
}

.msg-card {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 28rpx 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}

.msg-content {
  display: block;
  font-size: 30rpx;
  color: #1F2937;
  line-height: 1.6;
  margin-bottom: 16rpx;
}

.msg-time {
  display: block;
  font-size: 26rpx;
  color: #8A94A6;
}

.empty-tip {
  text-align: center;
  color: #A3ADBD;
  font-size: 28rpx;
  padding: 80rpx 0;
}

.load-tip {
  text-align: center;
  color: #A3ADBD;
  font-size: 26rpx;
  padding: 28rpx 0;
}
</style>
