<template>
  <view class="page">
    <app-header title="个人资料" @back="goBack" />

    <!-- 内容区 -->
    <scroll-view scroll-y class="content" :style="{ height: contentHeight + 'px' }">
      <view class="form-section">
        <!-- 头像 -->
        <view class="form-item">
          <text class="form-label">头像</text>
          <view class="avatar-box" @click="chooseAvatar">
            <image v-if="form.avatar" class="avatar-img" :src="form.avatar" mode="aspectFill"/>
            <text v-else class="avatar-placeholder-icon">✕</text>
          </view>
        </view>

        <!-- 姓名 -->
        <view class="form-item">
          <text class="form-label">姓名</text>
          <text class="form-value">{{ form.name }}</text>
        </view>

        <!-- 联系方式 -->
        <view class="form-item">
          <text class="form-label">联系方式</text>
          <text class="form-value">{{ form.phone }}</text>
        </view>

        <!-- 身份证号 -->
        <view class="form-item">
          <text class="form-label">身份证号</text>
          <text class="form-value">{{ form.idCard }}</text>
        </view>

        <!-- 所属部门 -->
        <view class="form-item">
          <text class="form-label">所属部门</text>
          <text class="form-value">{{ form.department }}</text>
        </view>

        <!-- 所属岗位 -->
        <view class="form-item">
          <text class="form-label">所属岗位</text>
          <text class="form-value">{{ form.position }}</text>
        </view>

        <!-- 账号 -->
        <view class="form-item">
          <text class="form-label">账号</text>
          <text class="form-value">{{ form.username }}</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { appStore } from '../../utils/store'

export default {
  data() {
    return {
      contentHeight: 500,
      form: {
        avatar: '',
        name: '',
        phone: '',
        idCard: '',
        department: '',
        position: '',
        username: ''
      }
    }
  },
  onLoad() {
    this.contentHeight = uni.getSystemInfoSync().windowHeight - 140
    this.loadProfile()
  },
  methods: {
    loadProfile() {
      // 从 store 获取登录后的真实用户信息
      const user = appStore.currentUser || {}
      this.form = {
        avatar: this.resolveUrl(user.avatar || ''),
        name: user.name || '',
        phone: user.phone || '',
        idCard: user.idCard || '',
        department: user.orgId != null ? ('机构' + user.orgId) : '',
        position: user.position || '',
        username: user.username || ''
      }
    },
    resolveUrl(path) {
      if (!path) return ''
      if (path.startsWith('http://') || path.startsWith('https://')) return path
      return 'http://localhost:8080/api' + path
    },
    chooseAvatar() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.form.avatar = res.tempFilePaths[0]
          // TODO: 上传到服务器
          uni.showToast({ title: '头像已选择', icon: 'none' })
        }
      })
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
  justify-content: space-between;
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
  width: 160rpx;
}
.form-value {
  font-size: 30rpx;
  color: #1F2937;
  text-align: right;
  flex: 1;
}

/* ===== 头像框 ===== */
.avatar-box {
  width: 80rpx;
  height: 80rpx;
  border: 2rpx solid #E0E0E0;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.avatar-img {
  width: 100%;
  height: 100%;
}
.avatar-placeholder-icon {
  font-size: 40rpx;
  color: #CCCCCC;
}
</style>
