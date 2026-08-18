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
        <text class="user-dept">{{ currentUser.department || '' }}{{ currentUser.position ? '  ' + currentUser.position : '' }}</text>
      </view>
    </view>

    <!-- 收入统计卡片 -->
    <view class="income-card" @click="goIncomeDetail">
      <view class="income-item">
        <text class="income-value">{{ income.totalIncome || '0.00' }}</text>
        <text class="income-label">累计收入</text>
      </view>
      <view class="income-divider"></view>
      <view class="income-item">
        <text class="income-value">{{ income.withdrawable || '0.00' }}</text>
        <text class="income-label">可提现收入</text>
      </view>
      <view class="income-divider"></view>
      <view class="income-item">
        <text class="income-value">{{ income.todayIncome || '0.00' }}</text>
        <text class="income-label">本日收入</text>
      </view>
    </view>

    <!-- 菜单列表 -->
    <view class="menu-list">
      <view class="menu-item" @click="goMyTasks">
        <text class="menu-label">我的任务</text>
        <text class="menu-arrow">›</text>
      </view>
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
import { getCaregiverIncomeSummary } from '../../api/institution'

export default {
  data() {
    return {
      currentUser: {},
      income: {
        totalIncome: '0.00',
        withdrawable: '0.00',
        todayIncome: '0.00'
      }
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
      position: stored.postTitle || stored.position || '',
      department: stored.orgId ? ('机构' + stored.orgId) : ''
    }
    // 加载收入统计
    this.loadIncome()
  },
  onShow() {
    // 每次进入页面（含从任务页返回）刷新收入统计，使本日收入实时更新
    this.loadIncome()
  },
  methods: {
    resolveUrl(path) {
      if (!path) return ''
      if (path.startsWith('http://') || path.startsWith('https://')) return path
      return 'http://localhost:8080/api' + path
    },
    async loadIncome() {
      try {
        const res = await getCaregiverIncomeSummary(this.currentUser.userId, this.currentUser.name)
        if (res) {
          this.income = {
            totalIncome: res.totalIncome || res.totalSalary || '0.00',
            withdrawable: res.withdrawable || res.pendingSalary || '0.00',
            todayIncome: res.todayIncome || res.todaySalary || '0.00'
          }
        }
      } catch (e) {
        // 接口不可用时显示默认值，不报错
      }
    },
    goIncomeDetail() {
      uni.navigateTo({ url: '/pages/mine/income-detail' })
    },
    goMyTasks() {
      uni.navigateTo({ url: '/pages/mine/my-tasks' })
    },
    goProfile() {
      uni.reLaunch({ url: '/pages/mine/profile' })
    },
    goChangePassword() {
      uni.reLaunch({ url: '/pages/mine/change-password' })
    },
    onLogout() {
      uni.showModal({
        title: '提示',
        content: '确定退出登录？',
        success: (res) => {
          if (res.confirm) {
            if (typeof appStore !== 'undefined') appStore.loggedIn = false
            try { uni.removeStorageSync('currentUser') } catch(e) {}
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

/* ===== 收入统计卡片 ===== */
.income-card {
  display: flex;
  align-items: center;
  background: #FFFFFF;
  margin-top: 16rpx;
  padding: 30rpx 20rpx;
}
.income-item {
  flex: 1;
  text-align: center;
}
.income-value {
  font-size: 32rpx;
  font-weight: 600;
  color: #333333;
  display: block;
  margin-bottom: 8rpx;
}
.income-label {
  font-size: 24rpx;
  color: #999999;
}
.income-divider {
  width: 1rpx;
  height: 56rpx;
  background: #EEEEEE;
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
