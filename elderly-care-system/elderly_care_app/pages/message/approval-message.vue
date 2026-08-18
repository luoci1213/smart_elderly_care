<template>
  <view class="page">
    <app-header title="审批消息" @back="goBack" />

    <!-- 审批消息列表 -->
    <scroll-view
      class="msg-list"
      scroll-y
      :style="{ height: scrollHeight + 'px' }"
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      refresher-default-style="black"
      @refresherrefresh="onRefresh"
      @scrolltolower="onLoadMore"
    >
      <view class="msg-item" v-for="(item, index) in msgList" :key="index">
        <view class="msg-content">
          <text class="msg-text">{{ item.text }}</text>
          <text class="msg-time">{{ item.time }}</text>
        </view>
      </view>

      <view v-if="msgList.length === 0 && !loadingMore" class="empty-tip">
        <text>暂无审批消息</text>
      </view>
      <view v-else-if="loadingMore" class="load-tip">
        <text>加载中…</text>
      </view>
      <view v-else-if="noMore" class="load-tip">
        <text>没有更多了</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { getApprovalList } from '../../api/institution'
import { formatDateTime } from '../../utils/format'

export default {
  data() {
    return {
      loading: false,
      refreshing: false,
      loadingMore: false,
      pageNum: 1,
      pageSize: 20,
      noMore: false,
      scrollHeight: 0,
      msgList: []
    }
  },
  onLoad() {
    // 兜底：头部(含状态栏 padding)≈140；onReady 精确测量会覆盖
    this.scrollHeight = uni.getSystemInfoSync().windowHeight - 140
    this.fetchApprovals(true)
  },
  onReady() {
    this.measureScrollHeight()
  },
  methods: {
    // 精确测量头部高度，给滚动区设定占满整屏的像素高度（消除底部灰底）
    measureScrollHeight() {
      const sysInfo = uni.getSystemInfoSync()
      uni.createSelectorQuery().in(this)
        .select('.app-header').boundingClientRect()
        .exec(res => {
          const header = (res[0] && res[0].height) || 0
          if (header > 0) {
            this.scrollHeight = sysInfo.windowHeight - header
          } else {
            // 布局未稳，200ms 后重试一次
            setTimeout(() => this.measureScrollHeight(), 200)
          }
        })
    },
    typeText(t) {
      const map = {
        PROCUREMENT: '采购',
        BED_CHANGE: '床位更换',
        OUTING: '外出',
        CARE_LEVEL: '护理等级变更',
        MEDICATION: '用药'
      }
      return map[t] || t || '审批'
    },
    statusText(s) {
      const map = { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回' }
      return map[s] || s
    },
    // 审批消息：从数据库拉取审批列表，按类型 + 状态展示
    // reset=true 下拉刷新/首次（替换）；false 上拉加载（追加）
    async fetchApprovals(reset = false) {
      if (reset) {
        this.pageNum = 1
        this.noMore = false
      }
      if (this.loading) return
      this.loading = true
      try {
        const res = await getApprovalList({ pageNum: this.pageNum, pageSize: this.pageSize })
        const records = (res && res.records) || []
        const mapped = records.map(a => ({
          text: (a.title || '审批申请') + '（' + this.typeText(a.approvalType) + '）· 状态：' + this.statusText(a.status),
          time: formatDateTime(a.createdAt) || formatDateTime(a.applyDate)
        }))
        const total = (res && res.total) || 0
        this.msgList = reset ? mapped : this.msgList.concat(mapped)
        this.noMore = this.msgList.length >= total
      } catch (e) {
        // 失败已 toast
      } finally {
        this.loading = false
      }
    },
    // 下拉刷新
    async onRefresh() {
      if (this.refreshing || this.loading) return
      this.refreshing = true
      await this.fetchApprovals(true)
      this.refreshing = false
    },
    // 上拉加载更多
    async onLoadMore() {
      if (this.refreshing || this.loadingMore || this.noMore || this.loading) return
      this.loadingMore = true
      this.pageNum += 1
      await this.fetchApprovals(false)
      this.loadingMore = false
    },
    goBack() {
      // 固定返回消息页（tabBar），不依赖返回栈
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

/* ===== 消息列表 ===== */
.msg-list {
  padding: 24rpx;
  box-sizing: border-box;
}
.msg-item {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 28rpx 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}
.msg-content {
  display: flex;
  flex-direction: column;
}
.msg-text {
  font-size: 30rpx;
  color: #1F2937;
  font-weight: 500;
  line-height: 1.5;
  margin-bottom: 12rpx;
}
.msg-time {
  font-size: 24rpx;
  color: #A3ADBD;
}
/* 空状态 / 加载提示 */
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
