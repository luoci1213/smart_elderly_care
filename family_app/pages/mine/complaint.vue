<template>
  <view class="page">
    <!-- 导航栏 + 新增按钮 -->
    <app-header title="投诉建议" @back="goBack">
      <template #extra>
        <text class="add-btn" @click="goAdd">新增</text>
      </template>
    </app-header>

    <!-- Tab 筛选 -->
    <view class="tab-bar">
      <view
        v-for="(tab, idx) in tabs"
        :key="idx"
        class="tab-item"
        :class="{ active: currentTab === tab.value }"
        @click="switchTab(tab.value)"
      >
        {{ tab.label }}
      </view>
    </view>

    <!-- 列表 -->
    <scroll-view class="list-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">
      <!-- 加载中 -->
      <view v-if="loading && list.length === 0" class="empty-wrap">
        <text class="empty-text">加载中...</text>
      </view>

      <!-- 空状态 -->
      <view v-else-if="!loading && list.length === 0" class="empty-wrap">
        <text class="empty-text">暂无{{ currentLabel }}记录</text>
      </view>

      <!-- 卡片列表 -->
      <view v-for="(item, idx) in list" :key="item.id || idx" class="card">
        <view class="card-header">
          <text class="card-title">{{ item.title || '无标题' }}</text>
          <view class="status-tag" :class="'status-' + (item.status || 'PENDING').toLowerCase()">
            {{ statusText(item.status) }}
          </view>
        </view>

        <view class="card-body">
          <view class="info-row">
            <text class="info-label">提交人：</text>
            <text class="info-value">{{ item.submitterName || '--' }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">提交时间：</text>
            <text class="info-value">{{ formatTime(item.createdAt) }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">处理人：</text>
            <text class="info-value">{{ item.handlerName || '--' }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">处理时间：</text>
            <text class="info-value">{{ formatTime(item.handledAt) }}</text>
          </view>
        </view>

        <view class="card-footer">
          <text class="action-btn edit-btn" @click="goEdit(item)">编辑</text>
          <text class="action-btn delete-btn" @click="onDelete(item)">删除</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { getComplaintList, deleteComplaint, getMyElderly } from '../../api/mine'
import { appStore } from '../../utils/store'

export default {
  data() {
    return {
      scrollHeight: 400,
      loading: false,
      currentTab: '',
      elderlyId: null,
      list: [],
      tabs: [
        { label: '全部', value: '' },
        { label: '待处理', value: 'PENDING' },
        { label: '已处理', value: 'RESOLVED' }
      ]
    }
  },
  computed: {
    currentLabel() {
      const found = this.tabs.find(t => t.value === this.currentTab)
      return found ? found.label : ''
    }
  },
  onShow() {
    this.calcHeight()
    this.loadElderlyAndData()
  },
  methods: {
    calcHeight() {
      // header(44) + tab(44) = 88
      this.scrollHeight = uni.getSystemInfoSync().windowHeight - 88
    },
    switchTab(val) {
      if (this.currentTab === val) return
      this.currentTab = val
      this.fetchData()
    },
    // 先取当前家属绑定的老人 ID，再按老人过滤投诉建议
    async loadElderlyAndData() {
      try {
        const user = appStore.currentUser || {}
        if (user.userId) {
          const fr = await getMyElderly(user.userId)
          if (fr && fr.elderlyInfo && fr.elderlyInfo.elderlyId != null) {
            this.elderlyId = fr.elderlyInfo.elderlyId
          }
        }
      } catch (e) {
        console.error('loadElderly error', e)
      }
      this.fetchData()
    },
    async fetchData() {
      this.loading = true
      try {
        const params = {
          pageNum: 1,
          pageSize: 50
        }
        if (this.currentTab) {
          params.status = this.currentTab
        }
        // 仅显示该家属绑定老人的投诉建议
        if (this.elderlyId != null) {
          params.elderlyId = this.elderlyId
        }
        const res = await getComplaintList(params)
        if (res && Array.isArray(res.list)) {
          this.list = res.list
        } else if (res && Array.isArray(res.records)) {
          this.list = res.records
        } else if (Array.isArray(res)) {
          this.list = res
        } else {
          this.list = []
        }
      } catch (e) {
        console.error('fetchComplaint error', e)
        this.list = []
      } finally {
        this.loading = false
      }
    },
    statusText(status) {
      const map = {
        'PENDING': '待处理',
        'PROCESSING': '处理中',
        'RESOLVED': '已处理',
        'REJECTED': '已拒绝'
      }
      return map[status] || '待处理'
    },
    formatTime(val) {
      if (!val) return '--'
      const s = String(val)
      return s.replace('T', ' ').substring(0, 16)
    },
    goBack() {
      const pages = getCurrentPages()
      if (pages && pages.length > 1) {
        uni.navigateBack({ delta: 1 })
      } else {
        uni.switchTab({ url: '/pages/mine/mine' })
      }
    },
    goAdd() {
      uni.navigateTo({ url: '/pages/mine/complaint-form' })
    },
    goEdit(item) {
      // 后端 images 是 JSON 字符串，需先解析
      let imgs = []
      try {
        const raw = item.images
        if (raw) {
          imgs = typeof raw === 'string' ? JSON.parse(raw) : (Array.isArray(raw) ? raw : [])
        }
      } catch (e) { imgs = [] }
      uni.navigateTo({
        url: `/pages/mine/complaint-form?id=${item.id}&title=${encodeURIComponent(item.title || '')}&content=${encodeURIComponent(item.content || '')}&images=${encodeURIComponent(imgs.join(','))}`
      })
    },
    onDelete(item) {
      uni.showModal({
        title: '确认删除',
        content: `确定要删除「${item.title}」吗？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              await deleteComplaint(item.id)
              uni.showToast({ title: '删除成功', icon: 'success' })
              this.fetchData()
            } catch (e) {
              uni.showToast({ title: '删除失败', icon: 'none' })
            }
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #F5F5F5;
}

/* 右上角新增按钮 */
.add-btn {
  font-size: 28rpx;
  color: #FFFFFF;
  background: rgba(255, 255, 255, 0.25);
  padding: 6rpx 20rpx;
  border-radius: 24rpx;
  border: 1rpx solid rgba(255, 255, 255, 0.4);
}

/* Tab 栏 */
.tab-bar {
  display: flex;
  background: #FFFFFF;
  border-bottom: 1rpx solid #EEE;
}
.tab-item {
  flex: 1;
  text-align: center;
  padding: 22rpx 0;
  font-size: 28rpx;
  color: #666666;
  position: relative;
}
.tab-item.active {
  color: #2BB673;
  font-weight: 600;
}
.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 30%;
  width: 40%;
  height: 4rpx;
  background: #2BB673;
  border-radius: 2rpx;
}

/* 列表 */
.list-scroll {
  padding: 16rpx 24rpx;
  box-sizing: border-box;
}

.empty-wrap {
  display: flex;
  justify-content: center;
  padding: 100rpx 0;
}
.empty-text {
  font-size: 28rpx;
  color: #999999;
}

/* 卡片 */
.card {
  background: #FFFFFF;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 24rpx 16rpx;
}
.card-title {
  font-size: 30rpx;
  color: #333333;
  font-weight: 500;
  flex: 1;
  margin-right: 16rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.status-tag {
  font-size: 24rpx;
  padding: 4rpx 16rpx;
  border-radius: 6rpx;
  border: 1rpx solid;
  flex-shrink: 0;
}
.status-pending {
  color: #E6A23C;
  border-color: #E6A23C;
  background: #FEF5E7;
}
.status-resolved {
  color: #67C23A;
  border-color: #67C23A;
  background: #F0F9EB;
}
.status-processing {
  color: #409EFF;
  border-color: #409EFF;
  background: #ECF5FF;
}
.status-rejected {
  color: #F56C6C;
  border-color: #F56C6C;
  background: #FEF0F0;
}

.card-body {
  padding: 8rpx 24rpx 16rpx;
}
.info-row {
  display: flex;
  padding: 6rpx 0;
}
.info-label {
  font-size: 26rpx;
  color: #999999;
  width: 140rpx;
  flex-shrink: 0;
}
.info-value {
  font-size: 26rpx;
  color: #666666;
  flex: 1;
}

.card-footer {
  display: flex;
  justify-content: center;
  gap: 80rpx;
  padding: 16rpx 0 24rpx;
  border-top: 1rpx solid #F5F5F5;
}
.action-btn {
  font-size: 28rpx;
  padding: 8rpx 32rpx;
  border-radius: 8rpx;
}
.edit-btn {
  color: #409EFF;
  background: #ECF5FF;
}
.delete-btn {
  color: #F56C6C;
  background: #FEF0F0;
}

.bottom-space { height: 40rpx; }
</style>
