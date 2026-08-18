<template>
	<view class="page">
		<app-header title="查房登记" @back="goBack" />

		<!-- 表单区域 -->
		<scroll-view
			class="form-scroll"
			scroll-y
			:style="{ height: scrollHeight + 'px' }"
		>
			<!-- 老人信息卡 -->
			<view class="info-card">
				<view class="avatar-circle">
					<image
						v-if="elderlyAvatar"
						class="avatar-img"
						:src="resolveUrl(elderlyAvatar)"
						mode="aspectFill"
					/>
					<text v-else class="avatar-text">老人</text>
				</view>
				<view class="info-right">
					<view class="info-row">
						<text class="info-label">姓名：</text>
						<text class="info-value">{{ elderlyName }}</text>
					</view>
					<view class="info-row">
						<text class="info-label">楼层：</text>
						<text class="info-value">{{ floorNo }}</text>
					</view>
					<view class="info-row">
						<text class="info-label">床位：</text>
						<text class="info-value">{{ bedNo }}</text>
					</view>
				</view>
			</view>

			<!-- 基本情况 -->
			<view class="section">
				<text class="section-title">基本情况</text>

				<view class="form-item" v-for="(field, key) in basicFields" :key="key">
					<text class="form-label">{{ field.label }}</text>
					<picker :range="field.options" @change="(e) => onBasicChange(key, e)">
						<view class="form-picker">
							<text :class="basicForm[key] ? 'picker-val' : 'picker-ph'">
								{{ basicForm[key] || field.label }}
							</text>
							<text class="picker-arrow">▾</text>
						</view>
					</picker>
				</view>

				<!-- 异常情况备注 -->
				<view class="textarea-wrap">
					<textarea
						class="remark-area"
						placeholder="异常情况登记"
						placeholder-class="ph-text"
						v-model="doctorAdvice"
						:auto-height="true"
						:maxlength="500"
					></textarea>
				</view>
			</view>

			<!-- 生命体征 -->
			<view class="section">
				<text class="section-title">生命体征</text>

				<view class="form-item" v-for="(field, key) in vitalFields" :key="'v_' + key">
					<text class="form-label">{{ field.label }}</text>
					<picker :range="field.options" @change="(e) => onVitalChange(key, e)">
						<view class="form-picker">
							<text :class="vitalForm[key] ? 'picker-val' : 'picker-ph'">
								{{ vitalForm[key] || field.label }}
							</text>
							<text class="picker-arrow">▾</text>
						</view>
					</picker>
				</view>
			</view>

			<!-- 保存按钮 -->
			<view class="save-btn-wrap">
				<view class="save-btn" @click="onSave">保存</view>
			</view>

			<view style="height: 60rpx"></view>
		</scroll-view>
	</view>
</template>

<script>
import { updateRoundRecord, getRoundDetail } from '../../api/medical'
import { appStore } from '../../utils/store'

const BASIC_OPTIONS = ['正常', '异常']
const VITAL_OPTIONS = ['正常', '异常']

export default {
	data() {
		return {
			statusBarHeight: 20,
			scrollHeight: 400,
			elderlyId: null,
			elderlyName: '',
			floorNo: '',
			bedNo: '',
			elderlyAvatar: '',
			mode: 'create',
			doctorAdvice: '',
			basicFields: {
				spirit: { label: '精神', options: BASIC_OPTIONS },
				diet: { label: '饮食', options: BASIC_OPTIONS },
				sleep: { label: '睡眠', options: BASIC_OPTIONS },
				stool: { label: '大便', options: BASIC_OPTIONS },
				urine: { label: '小便', options: BASIC_OPTIONS },
				communication: { label: '交流', options: BASIC_OPTIONS },
				memory: { label: '记忆', options: BASIC_OPTIONS }
			},
			vitalFields: {
				temperature: { label: '体温', options: VITAL_OPTIONS },
				pulse: { label: '脉搏', options: VITAL_OPTIONS },
				respiration: { label: '呼吸', options: VITAL_OPTIONS },
				blood_pressure: { label: '血压', options: VITAL_OPTIONS }
			},
			basicForm: {
				spirit: '', diet: '', sleep: '', stool: '', urine: '', communication: '', memory: ''
			},
			vitalForm: {
				temperature: '', pulse: '', respiration: '', blood_pressure: ''
			}
		}
	},
	onLoad(options) {
		const sysInfo = uni.getSystemInfoSync()
		this.statusBarHeight = sysInfo.statusBarHeight || 20
		this.elderlyId = options.elderlyId || null
		this.elderlyName = decodeURIComponent(options.elderlyName || '')
		this.floorNo = decodeURIComponent(options.floorNo || '')
		this.bedNo = decodeURIComponent(options.bedNo || '')
		this.mode = options.mode || 'detail'

		// 如果是编辑模式（从列表点进来），尝试加载已有数据
		if (options.id) {
			this.loadDetail(options.id)
		}
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		async loadDetail(id) {
			try {
				const res = await getRoundDetail(id)
				if (!res) return
				// 回填老人信息
				this.elderlyName = res.elderlyName || this.elderlyName
				this.floorNo = res.floorNo || ''
				this.bedNo = res.bedNo || ''
				this.elderlyAvatar = res.avatarUrl || ''
				this.doctorAdvice = res.doctorAdvice || ''
				// 回填基本情况（JSON 字符串解析）
				if (res.basicInfo) {
					try {
						const basic = typeof res.basicInfo === 'string' ? JSON.parse(res.basicInfo) : res.basicInfo
						Object.keys(basic).forEach(k => {
							if (this.basicForm.hasOwnProperty(k)) {
								this.$set(this.basicForm, k, basic[k])
							}
						})
					} catch (e) { /* ignore */ }
				}
				// 回填生命体征（JSON 字符串解析）
				if (res.vitalSigns) {
					try {
						const vital = typeof res.vitalSigns === 'string' ? JSON.parse(res.vitalSigns) : res.vitalSigns
						Object.keys(vital).forEach(k => {
							if (this.vitalForm.hasOwnProperty(k)) {
								this.$set(this.vitalForm, k, vital[k])
							}
						})
					} catch (e) { /* ignore */ }
				}
			} catch (e) {
				console.error('loadDetail error', e)
			}
		},
		onBasicChange(key, e) {
			this.$set(this.basicForm, key, this.basicFields[key].options[e.detail.value])
		},
		onVitalChange(key, e) {
			this.$set(this.vitalForm, key, this.vitalFields[key].options[e.detail.value])
		},
		async onSave() {
			// 校验必填
			for (const k of Object.keys(this.basicForm)) {
				if (!this.basicForm[k]) {
					return uni.showToast({ title: `请选择${this.basicFields[k].label}`, icon: 'none' })
				}
			}
			for (const k of Object.keys(this.vitalForm)) {
				if (!this.vitalForm[k]) {
					return uni.showToast({ title: `请选择${this.vitalFields[k].label}`, icon: 'none' })
				}
			}

			const data = {
				elderlyId: this.elderlyId,
				operatorName: (appStore.currentUser && appStore.currentUser.name) || '',
				basicInfo: JSON.stringify(this.basicForm),
				vitalSigns: JSON.stringify(this.vitalForm),
				doctorAdvice: this.doctorAdvice
			}

			uni.showLoading({ title: '保存中...' })
			try {
				const res = await updateRoundRecord(data)
				uni.hideLoading()
				// request.js 已解包，POST 成功即表示成功（失败会走 catch）
				uni.showToast({ title: '保存成功', icon: 'success' })
				setTimeout(() => {
					uni.reLaunch({ url: '/pages/medical/rounds-list' })
				}, 800)
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '网络错误', icon: 'none' })
			}
		},
		goBack() {
			uni.reLaunch({ url: '/pages/medical/rounds-list' })
		},
		resolveUrl(url) {
			if (!url) return ''
			if (url.startsWith('http')) return url
			return 'http://localhost:8080/api' + url
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.exec(res => {
					const h = res[0] ? res[0].height : 100
					if (h > 0) {
						this.scrollHeight = sysInfo.windowHeight - h
					} else {
						setTimeout(() => this.measureScrollHeight(), 200)
					}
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
	overflow: hidden;
}

.form-scroll {
}

/* 老人信息卡 */
.info-card {
	margin: 20rpx 24rpx;
	background: #fff;
	border-radius: 24rpx;
	padding: 32rpx;
	display: flex;
	align-items: center;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}

.avatar-circle {
	width: 96rpx;
	height: 96rpx;
	border-radius: 50%;
	background: #E8F5EE;
	border: 2rpx solid #D0EBDD;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	margin-right: 28rpx;
	overflow: hidden;
}

.avatar-img {
	width: 100%;
	height: 100%;
	border-radius: 50%;
}

.avatar-text {
	font-size: 24rpx;
	color: #35cea6;
}

.info-right {
	flex: 1;
}

.info-row {
	display: flex;
	align-items: center;
	padding: 6rpx 0;
}

.info-label {
	font-size: 28rpx;
	color: #5a6675;
	width: 120rpx;
}

.info-value {
	font-size: 28rpx;
	color: #1f2937;
	font-weight: 500;
}

/* 区块 */
.section {
	margin: 0 24rpx 20rpx;
	background: #fff;
	border-radius: 24rpx;
	padding: 32rpx;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}

.section-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #1f2937;
	margin-bottom: 24rpx;
	display: block;
}

/* 表单项 */
.form-item {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 18rpx 0;
	border-bottom: 1rpx solid #f0f4f1;
}

.form-item:last-of-type {
	border-bottom: none;
}

.form-label {
	font-size: 28rpx;
	color: #5a6675;
	width: 140rpx;
	flex-shrink: 0;
}

.form-picker {
	flex: 1;
	display: flex;
	align-items: center;
	justify-content: flex-end;
	min-height: 56rpx;
}

.picker-val {
	font-size: 28rpx;
	color: #333;
}

.picker-ph {
	font-size: 28rpx;
	color: #CCC;
}

.picker-arrow {
	font-size: 24rpx;
	color: #BBB;
	margin-left: 8rpx;
}

/* 文本域 */
.textarea-wrap {
	margin-top: 16rpx;
}

.remark-area {
	width: 100%;
	min-height: 160rpx;
	background: #FAFAFA;
	border-radius: 12rpx;
	padding: 20rpx 24rpx;
	font-size: 28rpx;
	color: #1f2937;
	box-sizing: border-box;
	border: 1rpx solid #e8ede9;
}

.ph-text {
	color: #CCC;
}

/* 保存按钮 */
.save-btn-wrap {
	padding: 40rpx 48rpx 20rpx;
}

.save-btn {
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
