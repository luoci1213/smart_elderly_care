<template>
  <view class="login-page">
    <!-- 背景图 + 遮罩 -->
    <image class="bg-img" src="/static/login-bg.png" mode="aspectFill"/>
    <view class="bg-mask"></view>

    <!-- 内容区 -->
    <view class="content">
      <!-- 品牌区 -->
      <view class="brand">
        <view class="logo-wrap">
          <image class="logo" src="/static/logo.png" mode="aspectFit"/>
        </view>
        <text class="brand-title">智慧养老服务平台</text>
        <text class="brand-sub">温情守护 · 智慧养老</text>
      </view>

      <!-- 登录卡片 -->
      <view class="card">
        <!-- 手机号输入 -->
        <view class="input-row">
          <text class="input-label">手机号</text>
          <input
            class="input"
            type="tel"
            v-model="account"
            placeholder="请输入手机号"
            placeholder-class="input-ph"
          />
        </view>

        <!-- 密码输入 -->
        <view class="input-row">
          <text class="input-label">密码</text>
          <input
            class="input"
            :type="showPwd ? 'text' : 'password'"
            v-model="password"
            placeholder="请输入密码"
            placeholder-class="input-ph"
          />
          <text class="pwd-toggle" @click="showPwd = !showPwd">{{ showPwd ? '隐藏' : '显示' }}</text>
        </view>

        <!-- 记住密码 / 忘记密码 -->
        <view class="row-actions">
          <view class="remember" @click="remember = !remember">
            <view class="checkbox" :class="{ checked: remember }">
              <text v-if="remember" class="check-mark">✓</text>
            </view>
            <text class="remember-text">记住密码</text>
          </view>
          <text class="forget" @click="onForget">忘记密码？</text>
        </view>

        <!-- 登录按钮 -->
        <button class="login-btn" @click="onLogin">登 录</button>
      </view>

      <!-- 协议 -->
      <view class="agreement">
        <view class="checkbox small" :class="{ checked: agreed }" @click="agreed = !agreed">
          <text v-if="agreed" class="check-mark">✓</text>
        </view>
        <text class="agreement-text">登录即代表同意《用户服务协议》和《隐私政策》</text>
      </view>
    </view>
  </view>
</template>

<script>
import { appStore } from '../../utils/store'
import { login } from '../../api/login'

export default {
  data() {
    return {
      currentRole: 'caregiver',
      account: '',
      password: '',
      showPwd: false,
      remember: true,
      agreed: true,
      logging: false
    }
  },
  onLoad() {
    if (appStore.loginAccount && this.remember) {
      this.account = appStore.loginAccount
    }
  },
  methods: {
    onLogin() {
      if (this.logging) return
      if (!this.agreed) {
        return uni.showToast({ title: '请先同意用户协议', icon: 'none' })
      }
      if (!this.account) {
        return uni.showToast({ title: '请输入手机号', icon: 'none' })
      }
      if (!this.password) {
        return uni.showToast({ title: '请输入密码', icon: 'none' })
      }
      if (this.password.length < 6) {
        return uni.showToast({ title: '密码至少6位', icon: 'none' })
      }

      this.logging = true
      uni.showLoading({ title: '登录中...' })
      login({
        username: this.account,
        password: this.password,
        role: this.currentRole
      }).then((res) => {
        uni.hideLoading()
        // 用后端返回的真实用户信息覆盖 currentUser
        appStore.currentUser = {
          userId: res.userId,
          username: res.username,
          name: res.realName || res.username,
          userType: res.userType,
          role: this.roleLabel(this.currentRole),
          phone: res.phone || '',
          idCard: res.idCard || '',
          avatar: res.avatarUrl || '',
          department: res.orgId != null ? ('机构' + res.orgId) : '',
          position: res.postTitle || '',
          loginRole: this.currentRole
        }
        // 记录角色与账号，存到 store 与本地
        appStore.loginRole = this.currentRole
        appStore.loginAccount = this.account
        appStore.loggedIn = true
        try {
          uni.setStorageSync('loginRole', this.currentRole)
          if (this.remember) uni.setStorageSync('loginAccount', this.account)
          uni.setStorageSync('currentUser', appStore.currentUser)
        } catch (e) {}

        uni.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => {
          uni.reLaunch({ url: '/pages/workspace/workbench' })
        }, 800)
      }).catch(() => {
        // request.js 已 toast 错误信息（账号不存在 / 密码错误 / 端不匹配等）
        uni.hideLoading()
      }).finally(() => {
        this.logging = false
      })
    },
    roleLabel(key) {
      const map = { institution: '机构管理员', caregiver: '护工', family: '家属' }
      return map[key] || key
    },
    onForget() {
      uni.showToast({ title: '请联系管理员重置密码', icon: 'none' })
    }
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}
.bg-img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}
.bg-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(180deg, rgba(31, 41, 55, 0.35) 0%, rgba(43, 182, 115, 0.45) 60%, rgba(34, 168, 100, 0.55) 100%);
}

.content {
  position: relative;
  z-index: 2;
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 0 56rpx;
}

/* ===== 品牌 ===== */
.brand {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 140rpx;
}
.logo-wrap {
  width: 132rpx;
  height: 132rpx;
  border-radius: 50%;
  background: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10rpx 30rpx rgba(0, 0, 0, 0.2);
}
.logo { width: 88rpx; height: 88rpx; }
.brand-title {
  margin-top: 28rpx;
  font-size: 44rpx;
  font-weight: 700;
  color: #FFFFFF;
  letter-spacing: 4rpx;
}
.brand-sub {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 2rpx;
}

/* ===== 卡片 ===== */
.card {
  margin-top: 70rpx;
  background: #FFFFFF;
  border-radius: 28rpx;
  padding: 44rpx 40rpx 48rpx;
  box-shadow: 0 16rpx 40rpx rgba(0, 0, 0, 0.18);
}

/* 三端切换 */
.role-tabs {
  display: flex;
  background: #F2F5F4;
  border-radius: 16rpx;
  padding: 8rpx;
  margin-bottom: 40rpx;
}
.role-tab {
  flex: 1;
  text-align: center;
  padding: 18rpx 0;
  border-radius: 12rpx;
  transition: all 0.2s;
}
.role-tab.active {
  background: #2BB673;
  box-shadow: 0 6rpx 16rpx rgba(43, 182, 115, 0.35);
}
.role-text {
  font-size: 28rpx;
  color: #666666;
  font-weight: 500;
}
.role-tab.active .role-text {
  color: #FFFFFF;
  font-weight: 600;
}

/* 输入行 */
.input-row {
  display: flex;
  align-items: center;
  border-bottom: 2rpx solid #EEF1F0;
  padding: 26rpx 0;
}
.input-label {
  width: 90rpx;
  font-size: 30rpx;
  color: #333333;
  flex-shrink: 0;
}
.input {
  flex: 1;
  font-size: 30rpx;
  color: #333333;
}
.input-ph {
  color: #B8C0CC;
  font-size: 30rpx;
}
.pwd-toggle {
  font-size: 26rpx;
  color: #2BB673;
  padding-left: 16rpx;
  flex-shrink: 0;
}

/* 记住 / 忘记 */
.row-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 24rpx;
}
.remember {
  display: flex;
  align-items: center;
}
.checkbox {
  width: 32rpx;
  height: 32rpx;
  border: 2rpx solid #C5CDD8;
  border-radius: 6rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12rpx;
}
.checkbox.small {
  width: 28rpx;
  height: 28rpx;
}
.checkbox.checked {
  background: #2BB673;
  border-color: #2BB673;
}
.check-mark {
  color: #FFFFFF;
  font-size: 22rpx;
  line-height: 1;
}
.remember-text {
  font-size: 26rpx;
  color: #666666;
}
.forget {
  font-size: 26rpx;
  color: #2BB673;
}

/* 登录按钮 */
.login-btn {
  margin-top: 44rpx;
  width: 100%;
  height: 92rpx;
  line-height: 92rpx;
  background: linear-gradient(135deg, #35CEA6 0%, #2BB673 60%, #22A864 100%);
  border-radius: 46rpx;
  font-size: 32rpx;
  font-weight: 600;
  color: #FFFFFF;
  letter-spacing: 6rpx;
  box-shadow: 0 10rpx 24rpx rgba(43, 182, 115, 0.35);
}
.login-btn::after {
  border: none;
}

/* 协议 */
.agreement {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 36rpx;
}
.agreement-text {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.9);
}
</style>
