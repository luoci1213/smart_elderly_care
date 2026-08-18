<template>
  <view class="page">
    <!-- 渐变头部 -->
    <app-header title="用药计划" @back="goBack" />

    <!-- 当前日期 -->
    <view class="date-bar">
      <text class="date-text">当前日期：{{ currentDate }}</text>
    </view>

    <!-- 护工列表 -->
    <scroll-view scroll-y class="content" :style="{ height: scrollHeight + 'px' }"
      :refresher-enabled="true" :refresher-triggered="refreshing" @refresherrefresh="onRefresh">
      <app-card
        v-for="(item, index) in caregiverList"
        :key="index"
        :avatar-text="item.caregiverName.charAt(0)"
        :title="item.caregiverName"
        :desc="'所管老人：' + item.elderlyCount + ' 位'"
        @click="goDetail(item)"
      />

      <view v-if="caregiverList.length === 0 && !loading" class="empty-tip">
        <text>暂无用药计划数据</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { getMedicationCaregiverList } from '../../api/medication'

export default {
  data() {
    return {
      statusBarHeight: 20,
      currentDate: '',
      caregiverList: [],
      loading: false,
      refreshing: false,
      scrollHeight: 0
    }
  },
  onLoad() {
    const sysInfo = uni.getSystemInfoSync()
    this.statusBarHeight = sysInfo.statusBarHeight || 20
    // 当前日期 YYYY-MM-DD
    const d = new Date()
    this.currentDate = d.getFullYear() + '-' +
      String(d.getMonth() + 1).padStart(2, '0') + '-' +
      String(d.getDate()).padStart(2, '0')
    // 兜底高度：头部(~88) + 日期栏(~50) ≈ 138
    this.scrollHeight = sysInfo.windowHeight - 138
    this.fetchData()
  },
  onReady() {
    this.measureScrollHeight()
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const res = await getMedicationCaregiverList()
        this.caregiverList = (res && Array.isArray(res)) ? res : []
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
    measureScrollHeight() {
      const sysInfo = uni.getSystemInfoSync()
      uni.createSelectorQuery().in(this)
        .select('.app-header').boundingClientRect()
        .select('.date-bar').boundingClientRect()
        .exec(res => {
          const header = (res[0] && res[0].height) || 0
          const dateBar = (res[1] && res[1].height) || 0
          if (header > 0) {
            this.scrollHeight = sysInfo.windowHeight - header - dateBar
          } else {
            setTimeout(() => this.measureScrollHeight(), 200)
          }
        })
    },
    goDetail(item) {
      uni.navigateTo({
        url: '/pages/medication/medication-detail?caregiverName=' + encodeURIComponent(item.caregiverName)
      })
    },
    goBack() {
      uni.$goHome()
    },
    resolveUrl(path) {
      if (!path) return ''
      if (path.startsWith('http')) return path
      return 'http://localhost:8080/api' + path
    },
    onBackPress() {
      uni.$goHome()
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
  box-sizing: border-box;
}

/* ===== 日期栏 ===== */
.date-bar {
  background: #FFFFFF;
  padding: 18rpx 30rpx;
  border-bottom: 1rpx solid #E8EDE9;
  flex-shrink: 0;
}
.date-text {
  font-size: 26rpx;
  color: #8A94A6;
}

/* ===== 内容区 ===== */
.content {
  width: 100%;
  padding: 24rpx;
  box-sizing: border-box;
}

/* 空状态 */
.empty-tip {
  text-align: center;
  color: #A3ADBD;
  font-size: 28rpx;
  padding: 120rpx 0;
}
</style>
