<template>
  <view class="page">
    <app-header title="我的" :show-back="false" />

    <scroll-view class="mine-list" scroll-y :style="{ height: scrollHeight + 'px' }">
      <!-- 用户信息卡片 -->
      <view class="user-card" @click="goProfile">
        <view class="avatar-wrap">
          <image
            v-if="currentUser.avatar"
            class="avatar-img"
            :src="resolveUrl(currentUser.avatar)"
            mode="aspectFill"
          />
          <view v-else class="avatar-placeholder">
            <text class="avatar-text">{{ nameChar }}</text>
          </view>
        </view>
        <text class="user-name">{{ currentUser.realName || currentUser.name || '家属用户' }}</text>
      </view>

      <!-- 菜单列表 -->
      <view class="menu-list">
        <view class="menu-item" @click="goProfile">
          <text class="menu-text">个人资料</text>
        </view>
        <view class="menu-item" @click="goMyElderly">
          <text class="menu-text">我的老人</text>
        </view>
        <view class="menu-item" @click="goComplaint">
          <text class="menu-text">投诉建议</text>
        </view>
      </view>

      <!-- 退出登录 -->
      <button class="logout-btn" @click="onLogout">退出登录</button>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { appStore } from '../../utils/store'

export default {
  data() {
    return {
      scrollHeight: 500
    }
  },
  computed: {
    currentUser() {
      return appStore.currentUser || {}
    },
    nameChar() {
      const name = this.currentUser.realName || this.currentUser.name || '家'
      return name.charAt(0)
    }
  },
  onShow() {
    this.calcHeight()
  },
  methods: {
    calcHeight() {
      const sysInfo = uni.getSystemInfoSync()
      // tabBar 50 + margin
      this.scrollHeight = sysInfo.windowHeight - 50
    },
    resolveUrl(path) {
      if (!path) return ''
      if (path.startsWith('http')) return path
      return 'http://localhost:8080/api' + path
    },
    goProfile() {
      uni.navigateTo({ url: '/pages/mine/profile' })
    },
    goMyElderly() {
      uni.navigateTo({ url: '/pages/mine/my-elderly' })
    },
    goComplaint() {
      uni.navigateTo({ url: '/pages/mine/complaint' })
    },
    onLogout() {
      uni.showModal({
        title: '提示',
        content: '确定要退出登录吗？',
        success: (res) => {
          if (res.confirm) {
            appStore.currentUser = {}
            appStore.loggedIn = false
            try { uni.removeStorageSync('currentUser') } catch(e) {}
            try { uni.removeStorageSync('loginRole') } catch(e) {}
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
  display: flex;
  flex-direction: column;
  height: calc(100vh - 50px);
  background: #F5F5F5;
}

.mine-list {
  padding: 20rpx 28rpx;
  box-sizing: border-box;
}

/* 用户卡片 */
.user-card {
  display: flex;
  align-items: center;
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 28rpx 28rpx;
  margin-bottom: 20rpx;
}
.avatar-wrap {
  margin-right: 24rpx;
  flex-shrink: 0;
}
.avatar-img {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50rpx;
  border: 2rpx solid #EEE;
}
.avatar-placeholder {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50rpx;
  background: #E8E8E8;
  display: flex;
  align-items: center;
  justify-content: center;
}
.avatar-text {
  font-size: 36rpx;
  color: #999;
  font-weight: 600;
}
.user-name {
  font-size: 32rpx;
  color: #333333;
  font-weight: 500;
}

/* 菜单列表 */
.menu-list {
  background: #FFFFFF;
  border-radius: 12rpx;
  overflow: hidden;
  margin-bottom: 30rpx;
}
.menu-item {
  display: flex;
  align-items: center;
  padding: 32rpx 28rpx;
  border-bottom: 1rpx solid #F5F5F5;
}
.menu-item:last-child {
  border-bottom: none;
}
.menu-text {
  font-size: 30rpx;
  color: #333333;
}

/* 退出按钮 */
.logout-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  background: #FFFFFF;
  border-radius: 12rpx;
  font-size: 30rpx;
  color: #666666;
  border: 1rpx solid #E4E4E4;
}
.logout-btn::after { border: none; }

.bottom-space { height: 40rpx; }
</style>
