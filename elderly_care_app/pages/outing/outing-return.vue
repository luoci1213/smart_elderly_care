<template>
  <view class="page">
    <app-header title="外出登记" @back="goBack" />

    <!-- 内容区 -->
    <scroll-view scroll-y class="content-scroll" :style="{ height: scrollHeight + 'px' }">
      <!-- 老人信息卡片 -->
      <view class="info-card">
        <view class="info-row">
          <text class="info-label">老人：</text>
          <text class="info-value">{{ detail.elderlyName || '—' }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">床位：</text>
          <text class="info-value">{{ detail.bedNo || '—' }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">外出日期：</text>
          <text class="info-value">{{ dateRangeText }}</text>
        </view>
      </view>

      <!-- 表单 -->
      <view class="form-card">
        <!-- 描述 -->
        <view class="form-item">
          <text class="form-label">描述：</text>
          <textarea
            class="form-textarea"
            v-model="formData.description"
            placeholder="请输入描述..."
            maxlength="500"
          />
        </view>

        <!-- 图片上传 -->
        <view class="form-item">
          <view class="img-list">
            <view class="img-item" v-for="(img, idx) in formData.images" :key="idx">
              <image class="preview-img" :src="img" mode="aspectFill" @click="previewImage(img)" />
              <view class="img-delete" @click="removeImage(idx)">×</view>
            </view>
            <view class="img-add" v-if="formData.images.length < 9" @click="chooseImage">
              <text class="add-icon">+</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 提交按钮 -->
      <view class="submit-area">
        <button class="btn-submit" :disabled="submitting" @click="handleSubmit">
          {{ submitting ? '提交中…' : '提交' }}
        </button>
      </view>

      <view style="height: 40rpx"></view>
    </scroll-view>
  </view>
</template>

<script>
import { getOutingDetail, registerReturn } from '../../api/outing'
import { formatDateTime } from '../../utils/format'
import { BASE_URL } from '../../utils/config'

export default {
  data() {
    return {
      outingId: null,
      scrollHeight: 0,
      submitting: false,
      detail: {},
      formData: {
        description: '',
        images: []
      }
    }
  },
  computed: {
    dateRangeText() {
      const start = this.detail.outingDate ? formatDateTime(this.detail.outingDate).slice(0, 10) : ''
      const end = this.detail.endDate ? formatDateTime(this.detail.endDate).slice(0, 10) : ''
      if (start && end) return start + ' 至 ' + end
      return start || '—'
    }
  },
  onLoad(options) {
    this.scrollHeight = uni.getSystemInfoSync().windowHeight - 140
    this.outingId = options.id
    this.loadDetail()
  },
  onReady() {
    this.measureScrollHeight()
  },
  methods: {
    measureScrollHeight() {
      const sysInfo = uni.getSystemInfoSync()
      uni.createSelectorQuery().in(this)
        .select('.app-header').boundingClientRect()
        .exec(res => {
          const header = (res[0] && res[0].height) || 0
          if (header > 0) {
            this.scrollHeight = sysInfo.windowHeight - header
          } else {
            setTimeout(() => this.measureScrollHeight(), 200)
          }
        })
    },
    async loadDetail() {
      if (!this.outingId) return
      try {
        const res = await getOutingDetail(this.outingId)
        this.detail = res || {}
      } catch (e) {
        console.error('[outing-return] loadDetail error:', e)
      }
    },
    chooseImage() {
      uni.chooseImage({
        count: 9 - this.formData.images.length,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          res.tempFilePaths.forEach(path => {
            this.formData.images.push(path)
          })
        }
      })
    },
    removeImage(idx) {
      this.formData.images.splice(idx, 1)
    },
    previewImage(current) {
      uni.previewImage({ current, urls: this.formData.images })
    },
    async handleSubmit() {
      if (!this.outingId) {
        return uni.showToast({ title: '缺少外出记录ID', icon: 'none' })
      }

      this.submitting = true
      try {
        await registerReturn(this.outingId, {
          description: this.formData.description || '',
          images: this.formData.images.join(',')
        })
        uni.showToast({ title: '提交成功', icon: 'success' })
        setTimeout(() => {
          this.backToList()
        }, 1500)
      } catch (e) {
        console.error('[outing-return] submit error:', e)
      } finally {
        this.submitting = false
      }
    },
    goBack() {
      this.backToList()
    },
    // 固定跳回列表页：reLaunch 关闭所有页面重建列表，彻底清空返回栈，
    // 无论之前是「列表→详情→登记」还是「列表→登记」进来的，都只回列表，杜绝详情↔登记来回跳
    backToList() {
      uni.reLaunch({ url: '/pages/outing/outing-list' })
    },
    onBackPress() {
      this.backToList()
      return true
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #F3F7F5;
  overflow: hidden;
}

/* ===== 滚动内容 ===== */
.content-scroll {
  padding: 24rpx;
  box-sizing: border-box;
}

/* ===== 信息卡片 ===== */
.info-card {
  background: #FFFFFF;
  border-radius: 16rpx;
  padding: 32rpx 28rpx;
  margin-bottom: 24rpx;
}
.info-row {
  display: flex;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #F0F0F0;
}
.info-row:last-child {
  border-bottom: none;
}
.info-label {
  font-size: 28rpx;
  color: #666;
  width: 140rpx;
  flex-shrink: 0;
}
.info-value {
  font-size: 28rpx;
  color: #1F2937;
  font-weight: 500;
}

/* ===== 表单卡片 ===== */
.form-card {
  background: #FFFFFF;
  border-radius: 16rpx;
  padding: 28rpx 24rpx;
}
.form-item {
  margin-bottom: 24rpx;
}
.form-item:last-child {
  margin-bottom: 0;
}
.form-label {
  font-size: 28rpx;
  color: #333;
  margin-bottom: 12rpx;
  display: block;
}
.form-textarea {
  width: 100%;
  min-height: 200rpx;
  border: 1rpx solid #E0E0E0;
  border-radius: 12rpx;
  padding: 16rpx 20rpx;
  font-size: 28rpx;
  color: #1F2937;
  box-sizing: border-box;
}

/* ===== 图片上传 ===== */
.img-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}
.img-item {
  position: relative;
  width: 160rpx;
  height: 160rpx;
}
.preview-img {
  width: 160rpx;
  height: 160rpx;
  border-radius: 12rpx;
  background: #E8EDF2;
}
.img-delete {
  position: absolute;
  top: -12rpx;
  right: -12rpx;
  width: 36rpx;
  height: 36rpx;
  background: #FF5A5A;
  color: #FFFFFF;
  border-radius: 50%;
  font-size: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.img-add {
  width: 160rpx;
  height: 160rpx;
  border: 2rpx dashed #CCC;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #FAFAFA;
}
.add-icon {
  font-size: 60rpx;
  color: #999;
  line-height: 1;
}

/* ===== 提交按钮 ===== */
.submit-area {
  padding: 40rpx 0 20rpx;
}
.btn-submit {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  background: linear-gradient(135deg, #35CEA6, #22A864);
  color: #FFFFFF;
  font-size: 32rpx;
  font-weight: 600;
  border-radius: 44rpx;
  border: none;
}
.btn-submit::after {
  border: none;
}
.btn-submit[disabled] {
  opacity: 0.6;
}
</style>
