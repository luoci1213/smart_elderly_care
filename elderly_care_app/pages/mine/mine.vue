<template>
  <view class="page">
    <!-- 公共导航栏 -->
    <app-header title="我的" :showBack="false" />

    <!-- 用户信息卡片 -->
    <view class="user-section">
      <view class="avatar-circle">
        <image v-if="currentUser.avatar" class="avatar-img" :src="resolveUrl(currentUser.avatar)" mode="aspectFill" />
        <text v-else class="avatar-text">{{ avatarText }}</text>
      </view>
      <view class="user-info">
        <text class="user-name">{{ currentUser.name || '未登录' }}</text>
        <text class="user-dept">{{ currentUser.role || '' }}{{ currentUser.position ? ' · ' + currentUser.position : '' }}</text>
      </view>
    </view>

    <!-- 菜单列表 -->
    <view class="menu-list">
      <view class="menu-item" @click="goProfile">
        <text class="menu-label">个人资料</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @click="goChangePassword">
        <text class="menu-label">修改密码</text>
        <text class="menu-arrow">›</text>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-wrap">
      <button class="logout-btn" @click="onLogout">退出登录</button>
    </view>
  </view>
</template>

<script>
import { appStore } from '../../utils/store'

export default {
  data() {
    return {
      currentUser: {}
    }
  },
  computed: {
    avatarText() {
      const name = this.currentUser.name || ''
      return name.length > 0 ? name.charAt(0) : '未'
    }
  },
  onLoad() {
    // 从 store 取登录后的真实用户信息（登录页 onLogin 已写入）
    const stored = appStore.currentUser || {}
    this.currentUser = {
      userId: stored.userId || '',
      username: stored.username || '',
      name: stored.name || stored.realName || '未登录',
      role: stored.role || '',
      phone: stored.phone || '',
      avatar: stored.avatar || stored.avatarUrl || '',
      position: stored.position || ''
    }
  },
  methods: {
    resolveUrl(path) {
      if (!path) return ''
      // 已是完整 URL 则直接返回
      if (path.startsWith('http://') || path.startsWith('https://')) return path
      // 相对路径拼接后端地址
      return 'http://localhost:8080/api' + path
    },
    goProfile() {
      uni.navigateTo({ url: '/pages/mine/profile' })
    },
    goChangePassword() {
      uni.navigateTo({ url: '/pages/mine/change-password' })
    },
    onLogout() {
      uni.showModal({
        title: '提示',
        content: '确定退出登录？',
        success: (res) => {
          if (res.confirm) {
            if (typeof appStore !== 'undefined') appStore.loggedIn = false
            uni.reLaunch({ url: '/pages/login/login' })
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.page {
  background: #F5F5F5;
  min-height: 100vh;
  padding-bottom: calc(50px + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

/* ===== 用户信息 ===== */
.user-section {
  display: flex;
  align-items: center;
  background: #FFFFFF;
  padding: 32rpx 30rpx;
  margin-top: 16rpx;
}
.avatar-circle {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  border: 2rpx solid #E0E0E0;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 28rpx;
  flex-shrink: 0;
  overflow: hidden;
  background: #F0F0F0;
}
.avatar-img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}
.avatar-text {
  font-size: 32rpx;
  color: #2BB673;
  font-weight: 600;
}
.user-info {
  flex: 1;
}
.user-name {
  font-size: 34rpx;
  font-weight: 600;
  color: #333333;
  display: block;
  margin-bottom: 10rpx;
}
.user-dept {
  font-size: 28rpx;
  color: #666666;
}

/* ===== 菜单 ===== */
.menu-list {
  background: #FFFFFF;
  margin-top: 16rpx;
}
.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32rpx 30rpx;
  border-bottom: 1rpx solid #F0F0F0;
}
.menu-item:last-child {
  border-bottom: none;
}
.menu-label {
  font-size: 30rpx;
  color: #333333;
}
.menu-arrow {
  font-size: 36rpx;
  color: #CCCCCC;
}

/* ===== 退出登录 ===== */
.logout-wrap {
  padding: 48rpx 30rpx 0;
}
.logout-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  background: #FFFFFF;
  border: 2rpx solid #E0E0E0;
  border-radius: 12rpx;
  font-size: 30rpx;
  color: #333333;
  text-align: center;
}
.logout-btn::after {
  border: none;
}
</style>
