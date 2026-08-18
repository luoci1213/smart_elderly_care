<template>
  <view class="page">
    <!-- 渐变头部 -->
    <app-header title="洗衣通知" @back="goBack" />

    <!-- Tab 栏 -->
    <segment-tabs :tabs="tabs" :value="currentTab" @change="currentTab = $event" />

    <!-- 洗衣通知列表 -->
    <scroll-view
      scroll-y
      class="laundry-list"
      :style="{ height: scrollHeight + 'px' }"
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      refresher-default-style="black"
      @refresherrefresh="onRefresh"
      @scrolltolower="onLoadMore"
    >
      <app-card
        v-for="(item, index) in filteredList"
        :key="index"
        :show-arrow="false"
      >
        <!-- 卡片头部：时间 + 状态标签 -->
        <view class="card-header">
          <view class="time-row">
            <text class="time-label">发起时间：</text>
            <text class="time-value">{{ fmtTime(item.publish_time) || '—' }}</text>
          </view>
          <view class="status-tag" :class="statusClass(item.status)">{{ statusText(item.status) }}</view>
        </view>

        <!-- 类型 + 内容 -->
        <view class="card-body">
          <view class="type-row">
            <text class="type-label">通知类型：</text>
            <text class="type-value">{{ typeText(item.type) }}</text>
          </view>
          <view class="content-row">
            <text class="content-label">消息内容：</text>
            <text class="content-value">{{ item.content || '—' }}</text>
          </view>
        </view>

        <!-- 操作按钮行 -->
        <view class="card-actions">
          <template v-if="item.status === 'DRAFT'">
            <button class="action-btn edit" @click="goEdit(item)">编辑</button>
            <button class="action-btn delete" @click="handleDelete(item)">删除</button>
            <button class="action-btn send" @click="handleSend(item)">发送</button>
          </template>
          <template v-else-if="item.status === 'SENT'">
            <button class="action-btn recall" @click="handleRecall(item)">撤回</button>
          </template>
          <template v-else-if="item.status === 'RECALLED'">
            <text class="recalled-hint">已撤回</text>
          </template>
        </view>
      </app-card>

      <view v-if="filteredList.length === 0" class="empty-tip">
        <text>暂无洗衣通知</text>
      </view>
      <view v-else-if="loadingMore" class="load-tip">
        <text>加载中…</text>
      </view>
      <view v-else-if="noMore" class="load-tip">
        <text>没有更多了</text>
      </view>
    </scroll-view>

    <!-- 右下角新增按钮 -->
    <app-fab @click="goCreate" />
  </view>
</template>

<script>
import { getLaundryList, deleteLaundry as apiDelete, sendLaundry as apiSend, recallLaundry as apiRecall } from '../../api/laundry'
import { formatDateTime } from '../../utils/format'

export default {
  data() {
    return {
      statusBarHeight: 20,
      currentTab: 'all',
      tabs: [
        { label: '全部', value: 'all' },
        { label: '待发送', value: 'DRAFT' },
        { label: '已发送', value: 'SENT' },
        { label: '已撤回', value: 'RECALLED' }
      ],
      laundryList: [],
      refreshing: false,
      loadingMore: false,
      loading: false,
      pageNum: 1,
      pageSize: 20,
      noMore: false,
      scrollHeight: 0
    }
  },
  computed: {
    filteredList() {
      if (this.currentTab === 'all') return this.laundryList
      return this.laundryList.filter(item => item.status === this.currentTab)
    }
  },
  onLoad() {
    const sysInfo = uni.getSystemInfoSync()
    this.statusBarHeight = sysInfo.statusBarHeight || 20
    this.scrollHeight = sysInfo.windowHeight - 136
    this.fetchList(true)
  },
  onReady() {
    this.measureScrollHeight()
  },
  methods: {
    async fetchList(reset = false) {
      if (reset) {
        this.pageNum = 1
        this.noMore = false
      }
      if (this.loading) return
      this.loading = true
      try {
        const res = await getLaundryList({ pageNum: this.pageNum, pageSize: this.pageSize })
        const list = (res && res.list) || []
        this.laundryList = reset ? list : this.laundryList.concat(list)
        const total = (res && res.total) || 0
        this.noMore = this.laundryList.length >= total
      } catch (e) {
        // 失败已 toast
      } finally {
        this.loading = false
      }
    },
    async onRefresh() {
      if (this.refreshing || this.loading) return
      this.refreshing = true
      await this.fetchList(true)
      this.refreshing = false
    },
    async onLoadMore() {
      if (this.refreshing || this.loadingMore || this.noMore || this.loading) return
      this.loadingMore = true
      this.pageNum += 1
      await this.fetchList(false)
      this.loadingMore = false
    },
    measureScrollHeight() {
      const sysInfo = uni.getSystemInfoSync()
      uni.createSelectorQuery().in(this)
        .select('.app-header').boundingClientRect()
        .select('.seg-tabs').boundingClientRect()
        .exec(res => {
          const header = (res[0] && res[0].height) || 0
          const tabs = (res[1] && res[1].height) || 0
          if (header > 0) {
            this.scrollHeight = sysInfo.windowHeight - header - tabs
          } else {
            setTimeout(() => this.measureScrollHeight(), 200)
          }
        })
    },
    statusText(s) {
      const map = { DRAFT: '待发送', SENT: '已发送', RECALLED: '已撤回' }
      return map[s] || s || '未知'
    },
    fmtTime(v) {
      return formatDateTime(v)
    },
    statusClass(s) {
      const map = { DRAFT: 'draft', SENT: 'sent', RECALLED: 'recalled' }
      return map[s] || ''
    },
    typeText(t) {
      const map = { SEND_CLOTHES: '送衣通知', PICKUP: '取衣通知', WASH: '送洗通知' }
      return map[t] || t || '送衣通知'
    },
    goBack() {
      // 固定返回工作台（tabBar），不依赖返回栈
      uni.$goHome()
    },
    onBackPress() {
      uni.$goHome()
      return true
    },
    goCreate() {
      uni.navigateTo({ url: '/pages/laundry/laundry-create' })
    },
    goEdit(item) {
      uni.navigateTo({ url: '/pages/laundry/laundry-create?id=' + item.id })
    },
    handleDelete(item) {
      uni.showModal({
        title: '确认删除',
        content: '确定要删除这条洗衣通知吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await apiDelete(item.id)
              uni.showToast({ title: '已删除', icon: 'success' })
              this.fetchList(true)
            } catch (e) { /* toast */ }
          }
        }
      })
    },
    async handleSend(item) {
      try {
        await apiSend(item.id)
        uni.showToast({ title: '已发送', icon: 'success' })
        this.fetchList(true)
      } catch (e) { /* toast */ }
    },
    async handleRecall(item) {
      try {
        await apiRecall(item.id)
        uni.showToast({ title: '已撤回', icon: 'success' })
        this.fetchList(true)
      } catch (e) { /* toast */ }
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
  box-sizing: border-box;
}

/* ===== 列表 ===== */
.laundry-list {
  padding: 20rpx;
  box-sizing: border-box;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
}
.time-row {
  display: flex;
  align-items: baseline;
}
.time-label {
  font-size: 26rpx;
  color: #8A94A6;
}
.time-value {
  font-size: 26rpx;
  color: #5A6675;
}
.status-tag {
  font-size: 22rpx;
  padding: 4rpx 16rpx;
  border-radius: 8rpx;
  border: 1rpx solid;
  font-weight: 500;
  white-space: nowrap;
}
.status-tag.draft { color: #FF9F43; border-color: #FF9F43; background: #FFF6EB; }
.status-tag.sent { color: #2BB673; border-color: #2BB673; background: #EAF8F0; }
.status-tag.recalled { color: #8A94A6; border-color: #C8D0DB; background: #F3F7F5; }

.card-body {
  margin-bottom: 16rpx;
}
.type-row, .content-row {
  display: flex;
  margin-bottom: 8rpx;
}
.type-label, .content-label {
  font-size: 26rpx;
  color: #8A94A6;
  flex-shrink: 0;
  width: 140rpx;
}
.type-value {
  font-size: 26rpx;
  color: #1F2937;
  font-weight: 500;
}
.content-value {
  font-size: 26rpx;
  color: #5A6675;
  line-height: 1.5;
}

/* ===== 操作按钮 ===== */
.card-actions {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #F0F2F5;
}
.action-btn {
  flex: 1;
  height: 64rpx;
  line-height: 64rpx;
  text-align: center;
  font-size: 26rpx;
  border-radius: 12rpx;
  border: none;
  font-weight: 500;
}
.action-btn::after { border: none; }
.action-btn.edit { background: #EAF1FE; color: #3B82F6; }
.action-btn.delete { background: #FFF0F0; color: #FF5A5A; }
.action-btn.send { background: linear-gradient(135deg, #35CEA6, #22A864); color: #FFFFFF; }
.action-btn.recall { background: #F3F7F5; color: #8A94A6; flex: 0 0 auto; padding: 0 32rpx; }
.recalled-hint {
  font-size: 26rpx;
  color: #C0C7CD;
  margin-left: auto;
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
