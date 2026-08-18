<template>
  <view class="page">
    <!-- 公共导航栏 -->
    <app-header title="修改密码" @back="goBack" />

    <scroll-view class="pwd-scroll" scroll-y>
      <!-- 表单卡片 -->
      <view class="form-card">
        <view class="form-item">
          <text class="form-label">原密码</text>
          <input
            class="form-input"
            :type="showOld ? 'text' : 'password'"
            v-model="oldPassword"
            placeholder="请输入原密码"
            placeholder-class="form-ph"
          />
          <text class="pwd-toggle" @click="showOld = !showOld">{{ showOld ? '隐藏' : '显示' }}</text>
        </view>

        <view class="form-divider"></view>

        <view class="form-item">
          <text class="form-label">新密码</text>
          <input
            class="form-input"
            :type="showNew ? 'text' : 'password'"
            v-model="newPassword"
            placeholder="请输入新密码（至少6位）"
            placeholder-class="form-ph"
          />
          <text class="pwd-toggle" @click="showNew = !showNew">{{ showNew ? '隐藏' : '显示' }}</text>
        </view>

        <view class="form-divider"></view>

        <view class="form-item">
          <text class="form-label">确认密码</text>
          <input
            class="form-input"
            :type="showConfirm ? 'text' : 'password'"
            v-model="confirmPassword"
            placeholder="请再次输入新密码"
            placeholder-class="form-ph"
          />
        </view>
      </view>

      <!-- 提示 -->
      <view class="tips">
        <text class="tips-text">· 密码长度不少于6位</text>
        <text class="tips-text">· 建议使用字母+数字组合</text>
      </view>

      <!-- 确认按钮 -->
      <button class="submit-btn" @click="onSubmit" :disabled="submitting">
        {{ submitting ? '提交中...' : '确认修改' }}
      </button>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { changePassword } from '../../api/login'

export default {
  data() {
    return {
      oldPassword: '',
      newPassword: '',
      confirmPassword: '',
      showOld: false,
      showNew: false,
      showConfirm: false,
      submitting: false
    }
  },
  methods: {
    onSubmit() {
      if (this.submitting) return

      if (!this.oldPassword) {
        return uni.showToast({ title: '请输入原密码', icon: 'none' })
      }
      if (!this.newPassword) {
        return uni.showToast({ title: '请输入新密码', icon: 'none' })
      }
      if (this.newPassword.length < 6) {
        return uni.showToast({ title: '新密码至少6位', icon: 'none' })
      }
      if (this.newPassword !== this.confirmPassword) {
        return uni.showToast({ title: '两次密码不一致', icon: 'none' })
      }

      this.submitting = true
      uni.showLoading({ title: '提交中...' })

      changePassword({
        oldPassword: this.oldPassword,
        newPassword: this.newPassword
      }).then(() => {
        uni.hideLoading()
        uni.showToast({ title: '修改成功，请重新登录', icon: 'success' })
        setTimeout(() => {
          uni.reLaunch({ url: '/pages/login/login' })
        }, 1500)
      }).catch(() => {
        uni.hideLoading()
      }).finally(() => {
        this.submitting = false
      })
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

.pwd-scroll {
  flex: 1;
  height: 0;
  padding: 16rpx 24rpx;
  box-sizing: border-box;
}

/* 表单 */
.form-card {
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 8rpx 28rpx;
}
.form-item {
  display: flex;
  align-items: center;
  padding: 26rpx 0;
}
.form-label {
  width: 140rpx;
  font-size: 28rpx;
  color: #333333;
  flex-shrink: 0;
}
.form-input {
  flex: 1;
  font-size: 28rpx;
  color: #333333;
}
.form-ph { color: #C0C4CC; font-size: 28rpx; }
.pwd-toggle {
  font-size: 24rpx;
  color: #2BB673;
  padding-left: 16rpx;
  flex-shrink: 0;
}

.form-divider {
  height: 1rpx;
  background: #F0F0F0;
}

/* 提示 */
.tips {
  padding: 24rpx 8rpx;
}
.tips-text {
  display: block;
  font-size: 24rpx;
  color: #999999;
  line-height: 2;
}

/* 按钮 */
.submit-btn {
  margin-top: 32rpx;
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  background: linear-gradient(135deg, #35CEA6, #2BB673);
  border-radius: 44rpx;
  font-size: 30rpx;
  font-weight: 600;
  color: #FFFFFF;
  letter-spacing: 4rpx;
  box-shadow: 0 8rpx 20rpx rgba(43, 182, 115, 0.3);
}
.submit-btn::after { border: none; }
.submit-btn[disabled] { opacity: 0.7; }

.bottom-space { height: 40rpx; }
</style>
