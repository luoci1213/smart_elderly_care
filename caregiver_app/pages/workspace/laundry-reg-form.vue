<template>
	<view class="page">
		<app-header :title="isDetail ? '登记详情' : '错衣/缺衣登记'" @back="goBack" />

		<scroll-view class="form-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">
			<!-- 标题 -->
			<view class="field">
				<text class="field-label">标题</text>
				<input
					v-if="!isDetail"
					class="input"
					v-model="form.title"
					placeholder="请输入标题"
					placeholder-class="input-ph"
					maxlength="100"
				/>
				<text v-else class="text-view">{{ form.title || '--' }}</text>
			</view>

			<!-- 类型 -->
			<view class="field">
				<text class="field-label">类型</text>
				<picker v-if="!isDetail" class="picker" :range="typeOptions" range-key="label" @change="onTypeChange">
					<view class="picker-inner">
						<text :class="form.typeLabel ? 'picker-value' : 'picker-ph'">{{ form.typeLabel || '请选择类型' }}</text>
						<text class="picker-arrow">&#8250;</text>
					</view>
				</picker>
				<text v-else class="text-view">{{ form.typeLabel }}</text>
			</view>

			<!-- 描述 -->
			<view class="field">
				<text class="field-label">描述</text>
				<textarea
					v-if="!isDetail"
					class="textarea"
					v-model="form.description"
					placeholder="请输入描述"
					placeholder-class="ta-ph"
					maxlength="500"
				/>
				<text v-else class="text-view block">{{ form.description || '无' }}</text>
			</view>

			<!-- 图片 -->
			<view class="field">
				<text class="field-label">图片</text>
				<view class="img-grid">
					<view class="img-item" v-for="(img, i) in form.images" :key="i">
						<image class="img" :src="resolveUrl(img)" mode="aspectFill" @click="previewImage(i)" />
						<view class="img-del" v-if="!isDetail" @click="removeImage(i)">×</view>
					</view>
					<view class="img-add" @click="chooseImage" v-if="!isDetail && form.images.length < 6">
						<text class="img-add-plus">+</text>
						<text class="img-add-text">上传</text>
					</view>
				</view>
			</view>
		</scroll-view>

		<view class="bottom-bar" v-if="!isDetail">
			<view class="submit-btn" @click="onSubmit">确定</view>
		</view>
	</view>
</template>

<script>
import { getLaundryRegList, createLaundryReg } from '../../api/workspace'
import { appStore } from '../../utils/store'
import { BASE_URL } from '../../utils/config'

export default {
	data() {
		return {
			isDetail: false,
			scrollHeight: 400,
			typeOptions: [
				{ label: '错衣', value: 'WRONG_CLOTH' },
				{ label: '缺衣', value: 'MISSING_CLOTH' }
			],
			form: {
				title: '',
				type: '',
				typeLabel: '',
				description: '',
				images: []
			}
		}
	},
	onLoad(options) {
		this.isDetail = !!options.id
		if (this.isDetail) this.loadDetail(options.id)
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		async loadDetail(id) {
			try {
				const res = await getLaundryRegList({})
				const arr = Array.isArray(res) ? res : []
				const item = arr.find(i => String(i.id) === String(id))
				if (item) {
					this.form = {
						title: item.title,
						type: item.type,
						typeLabel: item.type === 'MISSING_CLOTH' ? '缺衣' : '错衣',
						description: item.description,
						images: this.parseImages(item.images)
					}
				}
			} catch (e) {
				console.error('loadDetail error', e)
			}
		},
		parseImages(v) {
			try { return JSON.parse(v || '[]') } catch (e) { return [] }
		},
		onTypeChange(e) {
			const opt = this.typeOptions[e.detail.value]
			this.form.type = opt.value
			this.form.typeLabel = opt.label
		},
		chooseImage() {
			uni.chooseImage({
				count: 6 - this.form.images.length,
				sizeType: ['compressed'],
				sourceType: ['album', 'camera'],
				success: (res) => {
					(res.tempFilePaths || []).forEach(p => this.uploadImage(p))
				}
			})
		},
		uploadImage(path) {
			uni.showLoading({ title: '上传中...' })
			uni.uploadFile({
				url: BASE_URL + '/web/operation/upload',
				filePath: path,
				name: 'file',
				success: (res) => {
					try {
						const body = JSON.parse(res.data)
						if (body && body.code === 200) this.form.images.push(body.data)
						else uni.showToast({ title: (body && body.message) || '上传失败', icon: 'none' })
					} catch (e) {
						uni.showToast({ title: '上传解析失败', icon: 'none' })
					}
				},
				fail: () => uni.showToast({ title: '网络异常', icon: 'none' }),
				complete: () => uni.hideLoading()
			})
		},
		removeImage(i) { this.form.images.splice(i, 1) },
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
			if (!this.form.title) return uni.showToast({ title: '请输入标题', icon: 'none' })
			if (!this.form.type) return uni.showToast({ title: '请选择类型', icon: 'none' })
			const user = appStore.currentUser || {}
			uni.showLoading({ title: '提交中...' })
			try {
				await createLaundryReg({
					title: this.form.title,
					type: this.form.type,
					description: this.form.description,
					images: JSON.stringify(this.form.images),
					reporterId: user.userId || 0,
					reporterName: user.name || '护工',
					orgId: 2
				})
				uni.hideLoading()
				uni.showToast({ title: '登记成功', icon: 'success' })
				setTimeout(() => {
					uni.redirectTo({ url: '/pages/workspace/laundry-reg-list' })
				}, 900)
			} catch (e) {
				uni.hideLoading()
			}
		},
		goBack() {
			uni.reLaunch({ url: '/pages/workspace/laundry-reg-list' })
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			const q = uni.createSelectorQuery().in(this)
			q.select('.app-header').boundingClientRect()
			q.exec(res => {
				const h = res[0] ? res[0].height : 100
				this.scrollHeight = sysInfo.windowHeight - h - (this.isDetail ? 0 : 100)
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
	padding: 28rpx;
	margin-bottom: 20rpx;
}
.field-label {
	display: block;
	font-size: 28rpx;
	font-weight: 600;
	color: #1F2937;
	margin-bottom: 20rpx;
}
.input {
	height: 64rpx;
	font-size: 28rpx;
	color: #333;
}
.input-ph { color: #BBB; }
.text-view { font-size: 28rpx; color: #1F2937; line-height: 1.6; }
.text-view.block { display: block; }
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
