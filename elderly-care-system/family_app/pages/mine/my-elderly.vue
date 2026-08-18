<template>
  <view class="page">
    <app-header title="我的老人" @back="goBack" />

    <scroll-view class="elderly-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">
      <!-- 加载中 -->
      <view v-if="loading && !elderlyInfo.elderlyName" class="empty-wrap">
        <text class="empty-text">加载中...</text>
      </view>

      <!-- 无数据 -->
      <view v-else-if="!elderlyInfo.elderlyName" class="empty-wrap">
        <text class="empty-text">暂无关联老人信息</text>
      </view>

      <!-- 老人信息卡片 -->
      <view v-else class="form-card">
        <!-- 老人头像 -->
        <view class="form-item">
          <text class="form-label">老人头像</text>
          <image
            v-if="elderlyInfo.profilePhoto"
            class="form-avatar"
            :src="resolveUrl(elderlyInfo.profilePhoto)"
            mode="aspectFill"
          />
          <view v-else class="avatar-box"></view>
        </view>

        <!-- 姓名 -->
        <view class="form-item">
          <text class="form-label">姓名</text>
          <text class="form-value">{{ elderlyInfo.elderlyName || '--' }}</text>
        </view>

        <!-- 性别 -->
        <view class="form-item">
          <text class="form-label">性别</text>
          <text class="form-value">{{ elderlyGender }}</text>
        </view>

        <!-- 身份证号码 -->
        <view class="form-item">
          <text class="form-label">身份证号码</text>
          <text class="form-value">{{ contactInfo.idCard || '--' }}</text>
        </view>

        <!-- 出生日期 -->
        <view class="form-item">
          <text class="form-label">出生日期</text>
          <text class="form-value">{{ birthdayText }}</text>
        </view>

        <!-- 与老人关系 -->
        <view class="form-item">
          <text class="form-label">与老人关系</text>
          <text class="form-value">{{ relationText }}</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { appStore } from '../../utils/store'
import { getMyElderly } from '../../api/mine'

export default {
  data() {
    return {
      scrollHeight: 500,
      loading: false,
      elderlyInfo: {},       // res_elderly 信息
      contactInfo: {}        // res_family_contact 信息
    }
  },
  computed: {
    elderlyGender() {
      const g = this.elderlyInfo.gender
      if (g === 'M' || g === '男') return '男'
      if (g === 'F' || g === '女') return '女'
      return '--'
    },
    birthdayText() {
      const d = this.elderlyInfo.birthday
      if (!d) return '--'
      // 处理 Date 对象或字符串
      if (typeof d === 'object' && d.getFullYear) {
        const y = d.getFullYear()
        const m = String(d.getMonth() + 1).padStart(2, '0')
        const day = String(d.getDate()).padStart(2, '0')
        return `${y}-${m}-${day}`
      }
      return String(d).substring(0, 10)
    },
    relationText() {
      const r = (this.contactInfo.relationship || '').toUpperCase()
      const map = {
        'SON': '父子',
        'DAUGHTER': '父女',
        'SPOUSE': '夫妻',
        'SIBLING': '兄弟姐妹',
        'OTHER': '其他'
      }
      return map[r] || this.contactInfo.relationship || '--'
    }
  },
  onShow() {
    this.calcHeight()
    this.loadData()
  },
  methods: {
    calcHeight() {
      this.scrollHeight = uni.getSystemInfoSync().windowHeight - 44
    },
    resolveUrl(path) {
      if (!path) return ''
      if (path.startsWith('http')) return path
      return 'http://localhost:8080/api' + path
    },
    async loadData() {
      this.loading = true
      try {
        // 多重获取 userId：优先 store → 其次 storage → 最后重读 storage
        let user = appStore.currentUser || {}
        let userId = user.userId || user.id || ''

        // 防御：store 里的对象可能缺 userId（旧版本存储），尝试从 storage 重读
        if (!userId) {
          try {
            const saved = uni.getStorageSync('currentUser')
            if (saved && (saved.userId || saved.id)) {
              userId = saved.userId || saved.id
              // 同步回 store
              appStore.currentUser = { ...user, ...saved }
            }
          } catch (e) {}
        }

        console.log('[my-elderly] userId:', userId, 'currentUser:', JSON.stringify(appStore.currentUser))

        if (!userId) {
          this.elderlyInfo = {}
          this.contactInfo = {}
          return
        }

        const res = await getMyElderly(userId)
        if (res) {
          this.elderlyInfo = res.elderlyInfo || {}
          this.contactInfo = res.contactInfo || {}
        }
      } catch (e) {
        console.error('loadMyElderly error', e)
      } finally {
        this.loading = false
      }
    },
    goBack() {
      const pages = getCurrentPages()
      if (pages && pages.length > 1) {
        uni.navigateBack({ delta: 1 })
      } else {
        uni.switchTab({ url: '/pages/mine/mine' })
      }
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

.elderly-scroll {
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

/* 表单卡片 */
.form-card {
  background: #FFFFFF;
  border-radius: 12rpx;
  overflow: hidden;
}
.form-item {
  display: flex;
  align-items: center;
  padding: 28rpx 24rpx;
  border-bottom: 1rpx solid #F0F0F0;
}
.form-item:last-child {
  border-bottom: none;
}
.form-label {
  width: 180rpx;
  font-size: 28rpx;
  color: #333333;
  flex-shrink: 0;
}
.form-value {
  flex: 1;
  font-size: 28rpx;
  color: #333333;
  text-align: right;
}
.form-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 8rpx;
  border: 1rpx solid #EEE;
  background: #F5F5F5;
}
.avatar-box {
  width: 80rpx;
  height: 80rpx;
  border-radius: 8rpx;
  border: 1rpx solid #EEE;
  background: #FAFAFA;
}

.bottom-space { height: 40rpx; }
</style>
