<template>
  <view class="page">
    <app-header :title="isEdit ? '编辑洗衣通知' : '创建洗衣通知'" @back="goBack" />

    <!-- 表单内容 -->
    <scroll-view scroll-y class="form-scroll" :style="{ height: scrollHeight + 'px' }">
      <view class="form-section">
        <!-- 通知类型 -->
        <view class="form-item">
          <text class="form-label">通知类型：</text>
          <picker :range="typeOptions" range-key="label" :value="typeIndex" @change="onTypeChange">
            <view class="form-input picker-value">
              {{ formData.type ? typeText(formData.type) : '请选择' }}
            </view>
          </picker>
        </view>

        <!-- 消息内容 -->
        <view class="form-item form-item-block">
          <text class="form-label">消息内容：</text>
          <textarea
            class="form-textarea"
            v-model="formData.content"
            placeholder="请输入消息内容..."
            maxlength="500"
          />
        </view>
      </view>

      <!-- 操作按钮 -->
      <view class="submit-area">
        <button class="btn-save" :disabled="submitting" @click="handleSave">保存</button>
        <button class="btn-send" :disabled="submitting || !formData.content" @click="handleSaveAndSend">保存并发送</button>
      </view>

      <view style="height: 40rpx"></view>
    </scroll-view>
  </view>
</template>

<script>
import { createLaundry, updateLaundry, sendLaundry, getLaundryDetail } from '../../api/laundry'

export default {
  data() {
    return {
      isEdit: false,
      editId: null,
      scrollHeight: 0,
      submitting: false,
      formData: {
        type: '',
        content: ''
      },
      typeIndex: -1,
      typeOptions: [
        { value: 'SEND_CLOTHES', label: '送衣通知' },
        { value: 'PICKUP', label: '取衣通知' },
        { value: 'WASH', label: '送洗通知' }
      ]
    }
  },
  onLoad(options) {
    this.scrollHeight = uni.getSystemInfoSync().windowHeight - 140
    if (options.id) {
      this.isEdit = true
      this.editId = options.id
      this.loadDetail(options.id)
    }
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
    async loadDetail(id) {
      try {
        const res = await getLaundryDetail(id)
        if (res) {
          this.formData.type = res.type || ''
          this.formData.content = res.content || ''
          // 回填 picker 索引
          const idx = this.typeOptions.findIndex(o => o.value === res.type)
          if (idx >= 0) this.typeIndex = idx
        }
      } catch (e) {
        console.error('[laundry-create] loadDetail error:', e)
      }
    },
    onTypeChange(e) {
      this.typeIndex = e.detail.value
      this.formData.type = this.typeOptions[e.detail.value].value
    },
    typeText(t) {
      const map = { SEND_CLOTHES: '送衣通知', PICKUP: '取衣通知', WASH: '送洗通知' }
      return map[t] || t || ''
    },
    validate() {
      if (!this.formData.type) {
        uni.showToast({ title: '请选择通知类型', icon: 'none' })
        return false
      }
      if (!this.formData.content.trim()) {
        uni.showToast({ title: '请输入消息内容', icon: 'none' })
        return false
      }
      return true
    },
    async handleSave() {
      if (!this.validate()) return
      this.submitting = true
      try {
        if (this.isEdit && this.editId) {
          await updateLaundry(this.editId, this.formData)
        } else {
          await createLaundry(this.formData)
        }
        uni.showToast({ title: '已保存', icon: 'success' })
        setTimeout(() => {
          uni.reLaunch({ url: '/pages/laundry/laundry-list' })
        }, 1200)
      } catch (e) {
        // 失败已 toast
      } finally {
        this.submitting = false
      }
    },
    async handleSaveAndSend() {
      if (!this.validate()) return
      this.submitting = true
      try {
        let id
        if (this.isEdit && this.editId) {
          await updateLaundry(this.editId, this.formData)
          id = this.editId
        } else {
          const res = await createLaundry(this.formData)
          id = res
        }
        await sendLaundry(id)
        uni.showToast({ title: '发送成功', icon: 'success' })
        setTimeout(() => {
          uni.reLaunch({ url: '/pages/laundry/laundry-list' })
        }, 1200)
      } catch (e) {
        // 失败已 toast
      } finally {
        this.submitting = false
      }
    },
    goBack() {
      // 固定返回洗衣列表，不依赖返回栈
      uni.reLaunch({ url: '/pages/laundry/laundry-list' })
    },
    onBackPress() {
      uni.reLaunch({ url: '/pages/laundry/laundry-list' })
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

/* ===== 表单滚动区 ===== */
.form-scroll {
  padding: 24rpx;
  box-sizing: border-box;
}

.form-section {
  background: #FFFFFF;
  border-radius: 20rpx;
  padding: 32rpx 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(34, 128, 89, 0.05);
}
.form-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 28rpx;
}
.form-item:last-child {
  margin-bottom: 0;
}
.form-item-block {
  flex-direction: column;
}
.form-label {
  font-size: 28rpx;
  color: #5A6675;
  flex-shrink: 0;
  line-height: 72rpx;
}
.form-input {
  flex: 1;
  height: 72rpx;
  border: 1rpx solid #E0E4E8;
  border-radius: 12rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
  color: #1F2937;
  box-sizing: border-box;
}
.picker-value {
  line-height: 72rpx;
  color: #8A94A6;
}
.form-textarea {
  width: 100%;
  min-height: 240rpx;
  border: 1rpx solid #E0E4E8;
  border-radius: 12rpx;
  padding: 16rpx 20rpx;
  font-size: 28rpx;
  color: #1F2937;
  box-sizing: border-box;
  margin-top: 8rpx;
}

/* ===== 提交按钮 ===== */
.submit-area {
  padding: 40rpx 0 20rpx;
  display: flex;
  gap: 20rpx;
}
.btn-save, .btn-send {
  flex: 1;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  font-size: 30rpx;
  font-weight: 600;
  border-radius: 44rpx;
  border: none;
}
.btn-save::after, .btn-send::after { border: none; }
.btn-save {
  background: #FFFFFF;
  color: #2BB673;
  border: 2rpx solid #2BB673;
}
.btn-send {
  background: linear-gradient(135deg, #35CEA6, #22A864);
  color: #FFFFFF;
}
.btn-save[disabled], .btn-send[disabled] {
  opacity: 0.5;
}
</style>
