<template>
  <view class="page">
    <app-header :title="pageTitle" @back="goBack" />

    <scroll-view class="form-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">
      <view class="form-card">
        <!-- 标题 -->
        <view class="form-section">
          <text class="section-label">标题</text>
          <input
            class="form-input"
            v-model="form.title"
            placeholder="请输入标题"
            placeholder-class="input-ph"
            :maxlength="100"
          />
        </view>

        <!-- 描述 -->
        <view class="form-section">
          <text class="section-label">描述</text>
          <textarea
            class="form-textarea"
            v-model="form.content"
            placeholder="请输入详细描述"
            placeholder-class="input-ph"
            :maxlength="1000"
            auto-height
          />
        </view>

        <!-- 图片上传 -->
        <view class="form-section">
          <view class="img-list">
            <view
              v-for="(img, idx) in imageList"
              :key="idx"
              class="img-item"
            >
              <image class="img-preview" :src="resolveUrl(img)" mode="aspectFill" @click="previewImage(idx)" />
              <view class="img-del" @click="removeImage(idx)">×</view>
            </view>
            <view v-if="imageList.length < 3" class="img-add" @click="chooseImage">
              <text class="add-icon">+</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 提交按钮 -->
      <button class="submit-btn" @click="onSubmit" :disabled="submitting">
        {{ submitting ? '提交中...' : '提 交' }}
      </button>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { appStore } from '../../utils/store'
import { BASE_URL } from '../../utils/config'
import { createComplaint, updateComplaint, getMyElderly } from '../../api/mine'

export default {
  data() {
    return {
      scrollHeight: 500,
      submitting: false,
      editId: null,
      elderlyId: null,
      form: {
        title: '',
        content: ''
      },
      imageList: []
    }
  },
  computed: {
    pageTitle() {
      return this.editId ? '编辑投诉建议' : '新增投诉建议'
    }
  },
  onLoad(options) {
    this.calcHeight()
    // 取当前家属绑定的老人 ID，新增时随数据提交用于数据隔离
    const user = appStore.currentUser || {}
    if (user.userId) {
      getMyElderly(user.userId).then(fr => {
        if (fr && fr.elderlyInfo && fr.elderlyInfo.elderlyId != null) {
          this.elderlyId = fr.elderlyInfo.elderlyId
        }
      }).catch(e => console.error('loadElderly error', e))
    }
    // 编辑模式：从 URL 参数回填
    if (options.id) {
      this.editId = options.id
      this.form.title = decodeURIComponent(options.title || '')
      this.form.content = decodeURIComponent(options.content || '')
      // 回填图片（逗号分隔的路径）
      if (options.images) {
        const imgs = decodeURIComponent(options.images)
        this.imageList = imgs ? imgs.split(',').filter(Boolean) : []
      }
    }
  },
  methods: {
    calcHeight() {
      this.scrollHeight = uni.getSystemInfoSync().windowHeight - 44
    },
    resolveUrl(path) {
      if (!path) return ''
      if (path.startsWith('http')) return path
      // 本地临时文件直接返回
      if (path.startsWith('file://') || path.startsWith('blob:')) return path
      return 'http://localhost:8080/api' + path
    },
    chooseImage() {
      uni.chooseImage({
        count: 3 - this.imageList.length,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          const tempPaths = res.tempFilePaths || []
          for (const p of tempPaths) {
            this.imageList.push(p)
          }
        }
      })
    },
    removeImage(idx) {
      this.imageList.splice(idx, 1)
    },
    // 上传单张图片：本地临时文件上传到后端，服务器路径原样返回
    uploadImage(filePath) {
      // 已是服务器路径（编辑回显）则直接返回，无需重复上传
      if (filePath.startsWith('/uploads/') || filePath.startsWith('http')) {
        return Promise.resolve(filePath)
      }
      return new Promise((resolve, reject) => {
        uni.uploadFile({
          url: BASE_URL + '/web/operation/upload',
          filePath: filePath,
          name: 'file',
          success: (res) => {
            if (res.statusCode === 200) {
              try {
                const body = JSON.parse(res.data)
                if (body.code === 200 && body.data) {
                  resolve(body.data) // 形如 /uploads/xxx.png
                } else {
                  reject(new Error((body && (body.message || body.msg)) || '上传失败'))
                }
              } catch (e) {
                reject(e)
              }
            } else {
              reject(new Error('上传失败 (' + res.statusCode + ')'))
            }
          },
          fail: (err) => reject(err)
        })
      })
    },
    previewImage(idx) {
      const urls = this.imageList.map(img => this.resolveUrl(img))
      uni.previewImage({ current: idx, urls })
    },
    async onSubmit() {
      if (!this.form.title.trim()) {
        return uni.showToast({ title: '请输入标题', icon: 'none' })
      }
      if (!this.form.content.trim()) {
        return uni.showToast({ title: '请输入描述内容', icon: 'none' })
      }

      this.submitting = true
      try {
        const user = appStore.currentUser || {}
        // 先上传图片，收集服务器路径
        const serverImages = []
        if (this.imageList.length > 0) {
          uni.showLoading({ title: '上传图片中...', mask: true })
          for (let i = 0; i < this.imageList.length; i++) {
            const img = this.imageList[i]
            try {
              const p = await this.uploadImage(img)
              if (p) serverImages.push(p)
            } catch (uploadErr) {
              uni.hideLoading()
              console.error('图片上传失败', img, uploadErr)
              uni.showToast({ title: '第' + (i + 1) + '张图片上传失败', icon: 'none', duration: 2000 })
              return
            }
          }
          uni.hideLoading()
        }
        const data = {
          title: this.form.title.trim(),
          content: this.form.content.trim(),
          type: 'COMPLAINT',
          phone: user.phone || '',
          submitterName: user.realName || user.name || '',
          elderlyId: this.elderlyId,
          images: serverImages.length ? JSON.stringify(serverImages) : '[]'
        }

        if (this.editId) {
          // 编辑模式
          await updateComplaint(this.editId, { title: data.title, content: data.content, images: data.images })
          uni.showToast({ title: '修改成功', icon: 'success' })
        } else {
          // 新增模式
          await createComplaint(data)
          uni.showToast({ title: '提交成功', icon: 'success' })
        }

        setTimeout(() => {
          uni.navigateBack({ delta: 1 })
        }, 1500)
      } catch (e) {
        console.error('submitComplaint error', e)
        uni.showToast({ title: this.editId ? '修改失败' : '提交失败', icon: 'none' })
      } finally {
        this.submitting = false
      }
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

.form-scroll {
  padding: 16rpx 24rpx;
  box-sizing: border-box;
}

/* 表单卡片 */
.form-card {
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 8rpx 24rpx;
  margin-bottom: 30rpx;
}
.form-section {
  padding: 20rpx 0;
  border-bottom: 1rpx solid #F0F0F0;
}
.form-section:last-child {
  border-bottom: none;
}
.section-label {
  display: block;
  font-size: 28rpx;
  color: #333333;
  margin-bottom: 16rpx;
}
.form-input {
  width: 100%;
  height: 72rpx;
  font-size: 28rpx;
  color: #333333;
  background: #FAFAFA;
  border-radius: 8rpx;
  padding: 0 20rpx;
  box-sizing: border-box;
}
.form-textarea {
  width: 100%;
  min-height: 240rpx;
  font-size: 28rpx;
  color: #333333;
  background: #FAFAFA;
  border-radius: 8rpx;
  padding: 20rpx;
  box-sizing: border-box;
  line-height: 1.6;
}
.input-ph { color: #C0C4CC; font-size: 28rpx; }

/* 图片上传 */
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
.img-preview {
  width: 160rpx;
  height: 160rpx;
  border-radius: 8rpx;
  border: 1rpx solid #EEE;
}
.img-del {
  position: absolute;
  top: -12rpx;
  right: -12rpx;
  width: 40rpx;
  height: 40rpx;
  background: rgba(245, 108, 108, 0.9);
  color: #FFFFFF;
  font-size: 26rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.img-add {
  width: 160rpx;
  height: 160rpx;
  border-radius: 8rpx;
  border: 2rpx dashed #DDD;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #FAFAFA;
}
.add-icon {
  font-size: 56rpx;
  color: #CCCCCC;
  line-height: 1;
}

/* 提交按钮 */
.submit-btn {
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
