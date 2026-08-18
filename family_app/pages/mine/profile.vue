<template>
  <view class="page">
    <app-header title="个人资料" @back="goBack" />

    <scroll-view class="profile-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">
      <view class="form-card">
        <!-- 头像 -->
        <view class="form-item">
          <text class="form-label">头像</text>
          <image
            v-if="form.avatar"
            class="form-avatar"
            :src="resolveUrl(form.avatar)"
            mode="aspectFill"
          />
          <view v-else class="avatar-box"></view>
        </view>

        <!-- 姓名 -->
        <view class="form-item">
          <text class="form-label">姓名</text>
          <text class="form-value">{{ form.realName || '--' }}</text>
        </view>

        <!-- 性别 -->
        <view class="form-item">
          <text class="form-label">性别</text>
          <text class="form-value">{{ genderText }}</text>
        </view>

        <!-- 联系方式 -->
        <view class="form-item">
          <text class="form-label">联系方式</text>
          <text class="form-value">{{ form.phone || '--' }}</text>
        </view>

        <!-- 身份证号码 -->
        <view class="form-item">
          <text class="form-label">身份证号码</text>
          <text class="form-value">{{ form.idCard || '--' }}</text>
        </view>

        <!-- 联系地址 -->
        <view class="form-item">
          <text class="form-label">联系地址</text>
          <text class="form-value">{{ form.address || '--' }}</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { appStore } from '../../utils/store'
import { get } from '../../utils/request'

export default {
  data() {
    return {
      scrollHeight: 500,
      form: {
        realName: '',
        gender: '',
        phone: '',
        idCard: '',
        address: '',
        avatar: ''
      }
    }
  },
  computed: {
    genderText() {
      const g = this.form.gender
      if (g === 'M' || g === '男') return '男'
      if (g === 'F' || g === '女') return '女'
      return '--'
    }
  },
  onShow() {
    this.calcHeight()
    this.loadUserInfo()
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
    loadUserInfo() {
      const user = appStore.currentUser || {}
      // 从登录信息读取（sys_user 表字段）
      this.form = {
        realName: user.realName || user.name || '',
        gender: user.gender || '',
        phone: user.phone || '',
        idCard: user.idCard || '',
        address: user.address || '',
        avatar: user.avatar || user.avatarUrl || ''
      }
      // 补充：从 /family-elderly 获取性别和地址（sys_user 登录不返回这些字段）
      this.loadContactInfo()
    },
    async loadContactInfo() {
      try {
        const userId = (appStore.currentUser && appStore.currentUser.userId) || ''
        if (!userId) return
        const res = await get('/web/institution/family-elderly', { userId })
        if (res && res.contactInfo) {
          const ci = res.contactInfo
          // 用 contactInfo 的数据覆盖空值
          if (!this.form.gender && ci.familyGender) {
            this.form.gender = ci.familyGender
          }
          if (!this.form.address && ci.familyAddress) {
            this.form.address = ci.familyAddress
          }
          if (!this.form.phone && ci.familyPhone) {
            this.form.phone = ci.familyPhone
          }
          if (!this.form.idCard && ci.idCard) {
            this.form.idCard = ci.idCard
          }
          if (!this.form.realName && ci.familyName) {
            this.form.realName = ci.familyName
          }
        }
      } catch (e) {
        // 静默失败，保留登录信息即可
      }
    },
    goBack() {
      const pages = getCurrentPages()
      if (pages && pages.length > 1) {
        uni.navigateBack({ delta: 1 })
      } else {
        // 页面栈为空（如浏览器直接刷新本页），回到 tabBar 我的页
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

.profile-scroll {
  padding: 16rpx 24rpx;
  box-sizing: border-box;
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
