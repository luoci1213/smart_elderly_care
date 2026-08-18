<template>
	<view class="page">
		<app-header title="巡查上报" @back="goBack" />

		<scroll-view class="form-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">
			<!-- 当前巡查地点 -->
			<view class="field">
				<text class="field-label">当前巡查地点</text>
				<picker class="picker" :range="locationOptions" @change="onLocationChange">
					<view class="picker-inner">
						<text :class="form.location ? 'picker-value' : 'picker-ph'">{{ form.location || '请选择巡查地点' }}</text>
						<text class="picker-arrow">&#8250;</text>
					</view>
				</picker>
			</view>

			<!-- 巡查结果 -->
			<view class="field">
				<text class="field-label">巡查结果</text>
				<picker class="picker" :range="resultOptions" range-key="label" @change="onResultChange">
					<view class="picker-inner">
						<text :class="form.statusLabel ? 'picker-value' : 'picker-ph'">{{ form.statusLabel || '请选择巡查结果' }}</text>
						<text class="picker-arrow">&#8250;</text>
					</view>
				</picker>
			</view>

			<!-- 结果记录 -->
			<view class="field">
				<text class="field-label">结果记录</text>
				<textarea
					class="textarea"
					v-model="form.remark"
					placeholder="请输入巡查结果记录"
					placeholder-class="ta-ph"
					maxlength="500"
				/>
			</view>

			<!-- 图片上传 -->
			<view class="field">
				<text class="field-label">图片</text>
				<view class="img-grid">
					<view class="img-item" v-for="(img, i) in form.images" :key="i">
						<image class="img" :src="resolveUrl(img)" mode="aspectFill" @click="previewImage(i)" />
						<view class="img-del" @click="removeImage(i)">×</view>
					</view>
					<view class="img-add" @click="chooseImage" v-if="form.images.length < 6">
						<text class="img-add-plus">+</text>
						<text class="img-add-text">上传</text>
					</view>
				</view>
			</view>
		</scroll-view>

		<!-- 底部提交 -->
		<view class="bottom-bar">
			<view class="submit-btn" @click="onSubmit">上报</view>
		</view>
	</view>
</template>

<script>
import { getNightPatrolList, createNightPatrol } from '../../api/workspace'
import { appStore } from '../../utils/store'
import { BASE_URL } from '../../utils/config'

export default {
	data() {
		return {
			scrollHeight: 400,
			locationOptions: [],
			resultOptions: [
				{ label: '正常', value: 'NORMAL' },
				{ label: '异常', value: 'ABNORMAL' }
			],
			form: {
				location: '',
				status: '',
				statusLabel: '',
				remark: '',
				images: []
			},
			uploading: false
		}
	},
	onLoad(options) {
		if (options.location) {
			this.form.location = decodeURIComponent(options.location)
		}
		this.loadLocations()
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		async loadLocations() {
			try {
				const res = await getNightPatrolList({})
				const arr = Array.isArray(res) ? res : []
				const set = new Set(arr.map(i => i.patrolLocation).filter(Boolean))
				if (this.form.location) set.add(this.form.location)
				this.locationOptions = [...set]
			} catch (e) {
				if (this.form.location) this.locationOptions = [this.form.location]
			}
		},
		onLocationChange(e) {
			this.form.location = this.locationOptions[e.detail.value]
		},
		onResultChange(e) {
			const opt = this.resultOptions[e.detail.value]
			this.form.status = opt.value
			this.form.statusLabel = opt.label
		},
		chooseImage() {
			uni.chooseImage({
				count: 6 - this.form.images.length,
				sizeType: ['compressed'],
				sourceType: ['album', 'camera'],
				success: (res) => {
					const files = res.tempFilePaths || []
					files.forEach(p => this.uploadImage(p))
				}
			})
		},
		uploadImage(path) {
			this.uploading = true
			uni.showLoading({ title: '上传中...' })
			uni.uploadFile({
				url: BASE_URL + '/web/operation/upload',
				filePath: path,
				name: 'file',
				success: (res) => {
					try {
						const body = JSON.parse(res.data)
						if (body && body.code === 200) {
							this.form.images.push(body.data)
						} else {
							uni.showToast({ title: (body && body.message) || '上传失败', icon: 'none' })
						}
					} catch (e) {
						uni.showToast({ title: '上传解析失败', icon: 'none' })
					}
				},
				fail: () => {
					uni.showToast({ title: '网络异常', icon: 'none' })
				},
				complete: () => {
					this.uploading = false
					uni.hideLoading()
				}
			})
		},
		removeImage(i) {
			this.form.images.splice(i, 1)
		},
		previewImage(i) {
			const urls = this.form.images.map(p => this.resolveUrl(p))
			uni.previewImage({ current: urls[i], urls })
		},
		resolveUrl(url) {
			if (!url) return ''
			if (url.startsWith('http')) return url
			return BASE_URL + url
		},
		async onSubmit() {
			if (!this.form.location) return uni.showToast({ title: '请选择巡查地点', icon: 'none' })
			if (!this.form.status) return uni.showToast({ title: '请选择巡查结果', icon: 'none' })
			const user = appStore.currentUser || {}
			uni.showLoading({ title: '提交中...' })
			try {
				await createNightPatrol({
					patrolLocation: this.form.location,
					status: this.form.status,
					remark: this.form.remark,
					images: JSON.stringify(this.form.images),
					reporterId: user.userId || 0,
					reporterName: user.name || '护工',
					orgId: 2
				})
				uni.hideLoading()
				uni.showToast({ title: '上报成功', icon: 'success' })
				setTimeout(() => {
					uni.redirectTo({ url: '/pages/workspace/night-patrol' })
				}, 900)
			} catch (e) {
				uni.hideLoading()
			}
		},
		goBack() {
			uni.reLaunch({ url: '/pages/workspace/night-patrol' })
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			const q = uni.createSelectorQuery().in(this)
			q.select('.app-header').boundingClientRect()
			q.exec(res => {
				const h = res[0] ? res[0].height : 100
				this.scrollHeight = sysInfo.windowHeight - h - 100
			})
		}
	},
	onBackPress() {
		this.goBack()
		return true
	}
}
</script>

<style scoped>
.page {
	display: flex;
	flex-direction: column;
	height: 100vh;
	background: #F3F7F5;
	box-sizing: border-box;
}
.form-scroll { width: 100%; padding: 24rpx; box-sizing: border-box; }
.field {
	background: #fff;
	border-radius: 24rpx;
	padding: 28rpx 28rpx;
	margin-bottom: 20rpx;
}
.field-label {
	display: block;
	font-size: 28rpx;
	font-weight: 600;
	color: #1F2937;
	margin-bottom: 20rpx;
}
.picker { width: 100%; }
.picker-inner {
	display: flex;
	align-items: center;
	justify-content: space-between;
	height: 64rpx;
}
.picker-value { font-size: 28rpx; color: #333; }
.picker-ph { font-size: 28rpx; color: #BBB; }
.picker-arrow { font-size: 36rpx; color: #C8D0DB; }
.textarea {
	width: 100%;
	height: 200rpx;
	background: #F6F8F7;
	border-radius: 16rpx;
	padding: 20rpx;
	font-size: 28rpx;
	color: #333;
	box-sizing: border-box;
}
.ta-ph { color: #BBB; }
.img-grid { display: flex; flex-wrap: wrap; gap: 16rpx; }
.img-item {
	position: relative;
	width: 150rpx;
	height: 150rpx;
	border-radius: 16rpx;
	overflow: hidden;
}
.img { width: 100%; height: 100%; }
.img-del {
	position: absolute;
	top: 4rpx;
	right: 4rpx;
	width: 36rpx;
	height: 36rpx;
	border-radius: 50%;
	background: rgba(0,0,0,0.5);
	color: #fff;
	font-size: 28rpx;
	text-align: center;
	line-height: 36rpx;
}
.img-add {
	width: 150rpx;
	height: 150rpx;
	border-radius: 16rpx;
	border: 2rpx dashed #C8D0DB;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	background: #FAFBFA;
}
.img-add-plus { font-size: 48rpx; color: #B8C0CC; line-height: 1; }
.img-add-text { font-size: 22rpx; color: #B8C0CC; margin-top: 6rpx; }

.bottom-bar {
	position: fixed;
	left: 0; right: 0; bottom: 0;
	padding: 16rpx 32rpx;
	background: #fff;
	border-top: 1rpx solid #EEE;
	z-index: 99;
}
.submit-btn {
	height: 88rpx;
	line-height: 88rpx;
	text-align: center;
	background: linear-gradient(135deg, #35cea6, #22a864);
	color: #fff;
	font-size: 32rpx;
	font-weight: 600;
	border-radius: 44rpx;
}
</style>
