<template>
  <view class="page">
    <app-header title="修改密码" @back="goBack" />

    <!-- 内容区 -->
    <scroll-view scroll-y class="content" :style="{ height: contentHeight + 'px' }">
      <view class="form-section">
        <!-- 新密码 -->
        <view class="form-item">
          <text class="form-label">新密码</text>
          <input
            class="form-input"
            type="password"
            placeholder="请输入新密码"
            placeholder-class="input-placeholder"
            v-model="newPassword"
          />
        </view>

        <!-- 再次输入新密码 -->
        <view class="form-item">
          <text class="form-label">再次输入新密码</text>
          <input
            class="form-input"
            type="password"
            placeholder="请再次输入新密码"
            placeholder-class="input-placeholder"
            v-model="confirmPassword"
          />
        </view>
      </view>

      <!-- 保存按钮 -->
      <view class="btn-wrap">
        <button class="save-btn" @click="onSave">保存修改</button>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { changePassword } from '../../api/login'
import { appStore } from '../../utils/store'

export default {
  data() {
    return {
      contentHeight: 500,
      newPassword: '',
      confirmPassword: ''
    }
  },
  onLoad() {
    this.contentHeight = uni.getSystemInfoSync().windowHeight - 140
  },
  methods: {
    async onSave() {
      if (!this.newPassword) {
        return uni.showToast({ title: '请输入新密码', icon: 'none' })
      }
      if (!this.confirmPassword) {
        return uni.showToast({ title: '请确认新密码', icon: 'none' })
      }
      if (this.newPassword !== this.confirmPassword) {
        return uni.showToast({ title: '两次密码不一致', icon: 'none' })
      }
      if (this.newPassword.length < 6) {
        return uni.showToast({ title: '密码至少6位', icon: 'none' })
      }

      const userId = appStore.currentUser?.userId
      if (!userId) {
        return uni.showToast({ title: '未登录，无法修改', icon: 'none' })
      }

      uni.showLoading({ title: '提交中...' })
      try {
        await changePassword({ userId, newPassword: this.newPassword })
        uni.hideLoading()
        uni.showToast({ title: '密码修改成功', icon: 'success' })
        setTimeout(() => {
          this.goBack()
        }, 1500)
      } catch (e) {
        uni.hideLoading()
        // request.js 已 toast 错误信息
      }
    },
    goBack() {
      uni.reLaunch({ url: '/pages/mine/mine' })
    },
    onBackPress() {
      this.goBack()
      return true
    }
  }
}
</script>

<style scoped>
.page {
  background: #F3F7F5;
  min-height: 100vh;
}

/* ===== 内容 ===== */
.content {
  margin-top: 16rpx;
}

/* ===== 表单区域 ===== */
.form-section {
  background: #FFFFFF;
}
.form-item {
  display: flex;
  align-items: center;
  padding: 28rpx 30rpx;
  border-bottom: 1rpx solid #F0F4F1;
}
.form-item:last-child {
  border-bottom: none;
}
.form-label {
  font-size: 30rpx;
  color: #5A6675;
  flex-shrink: 0;
  width: 240rpx;
}
.form-input {
  flex: 1;
  font-size: 30rpx;
  color: #1F2937;
  text-align: left;
  height: 60rpx;
}
.input-placeholder {
  color: #CCCCCC;
  font-size: 30rpx;
}

/* ===== 按钮 ===== */
.btn-wrap {
  padding: 60rpx 30rpx 0;
}
.save-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  background: linear-gradient(135deg, #35CEA6, #22A864);
  border: none;
  border-radius: 44rpx;
  font-size: 30rpx;
  color: #FFFFFF;
  font-weight: 600;
  text-align: center;
}
.save-btn::after {
  border: none;
}
</style>
