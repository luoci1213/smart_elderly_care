<template>
	<view class="page">
		<app-header title="行政查房登记" @back="goBack" />

		<!-- 表单 -->
		<scroll-view scroll-y class="form-area" :style="{ height: scrollHeight + 'px' }">
			<!-- 生活护理 -->
			<view class="section">
				<view class="section-title">生活护理</view>
				<view class="field-group">
					<text class="field-label">情况概要</text>
					<textarea class="field-textarea" v-model="form.livingCareOverview" placeholder="" auto-height />
				</view>
				<view class="field-group">
					<text class="field-label">处室意见</text>
					<textarea class="field-textarea" v-model="form.livingCareHandling" placeholder="" auto-height />
				</view>
			</view>

			<!-- 医疗护理 -->
			<view class="section">
				<view class="section-title">医疗护理</view>
				<view class="field-group">
					<text class="field-label">情况概要</text>
					<textarea class="field-textarea" v-model="form.medicalCareOverview" placeholder="" auto-height />
				</view>
				<view class="field-group">
					<text class="field-label">处理意见</text>
					<textarea class="field-textarea" v-model="form.medicalCareHandling" placeholder="" auto-height />
				</view>
			</view>

			<!-- 后勤保障 -->
			<view class="section">
				<view class="section-title">后勤保障</view>
				<view class="field-group">
					<text class="field-label">情况概要</text>
					<textarea class="field-textarea" v-model="form.logisticsOverview" placeholder="" auto-height />
				</view>
				<view class="field-group">
					<text class="field-label">处理意见</text>
					<textarea class="field-textarea" v-model="form.logisticsHandling" placeholder="" auto-height />
				</view>
			</view>

			<!-- 安全隐患 -->
			<view class="section">
				<view class="section-title">安全隐患</view>
				<view class="field-group">
					<text class="field-label">情况概要</text>
					<textarea class="field-textarea" v-model="form.safetyOverview" placeholder="" auto-height />
				</view>
				<view class="field-group">
					<text class="field-label">处理意见</text>
					<textarea class="field-textarea" v-model="form.safetyHandling" placeholder="" auto-height />
				</view>
			</view>

			<!-- 其他建议 -->
			<view class="section">
				<view class="section-title">其他建议</view>
				<view class="field-group">
					<textarea class="field-textarea full" v-model="form.suggestion" placeholder="" auto-height />
				</view>
			</view>
		</scroll-view>

		<!-- 底部保存按钮 -->
		<view class="bottom-bar">
			<view class="save-btn" @click="onSave">保存</view>
		</view>
	</view>
</template>

<script>
import { saveInspect } from '../../api/admin-inspect'
import { appStore } from '../../utils/store'

export default {
	data() {
		return {
			statusBarHeight: 20,
			scrollHeight: 400,
			form: {
				livingCareOverview: '',
				livingCareHandling: '',
				medicalCareOverview: '',
				medicalCareHandling: '',
				logisticsOverview: '',
				logisticsHandling: '',
				safetyOverview: '',
				safetyHandling: '',
				suggestion: ''
			}
		}
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		goBack() {
			uni.reLaunch({ url: '/pages/admin-inspect/admin-inspect-list' })
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.select('.bottom-bar').boundingClientRect()
				.exec(res => {
					const [hero, bottom] = res
					const used = (hero && hero.height || 0) + (bottom && bottom.height || 0)
					if (hero && hero.height > 0) {
						this.scrollHeight = sysInfo.windowHeight - used
					} else {
						setTimeout(() => this.measureScrollHeight(), 200)
					}
				})
		},
		async onSave() {
			try {
				const user = appStore.currentUser || {}
				const payload = {
					...this.form,
					inspectDate: new Date().toISOString().slice(0, 10),
					inspector: user.name || '管理员',
					deptName: '行政部',
					status: 'NORMAL',
					creatorName: user.name || '管理员'
				}
				await saveInspect(payload)
				uni.showToast({ title: '保存成功', icon: 'success' })
				setTimeout(() => { this.goBack() }, 1000)
			} catch (e) {
				uni.showToast({ title: '保存失败', icon: 'none' })
			}
		}
	},
	onBackPress() {
		this.goBack()
		return true
	}
}
</script>

<style scoped>
.page { display: flex; flex-direction: column; height: 100vh; background: #F3F7F5; overflow: hidden; box-sizing: border-box; }

/* 表单 */
.form-area { padding: 20rpx 24rpx; box-sizing: border-box; width: 100%; }

.section {
	margin: 20rpx 24rpx; background: #fff; border-radius: 24rpx; padding: 28rpx 32rpx;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}
.section-title {
	font-size: 30rpx; font-weight: 600; color: #1f2937; margin-bottom: 24rpx;
}

.field-group { margin-bottom: 20rpx; }
.field-group:last-child { margin-bottom: 0; }

.field-label {
	font-size: 26rpx; color: #5a6675; display: block; margin-bottom: 12rpx;
}
.field-textarea {
	width: 100%; min-height: 120rpx; padding: 16rpx 20rpx; font-size: 28rpx;
	border: 1rpx solid #e8ede9; border-radius: 12rpx; background: #fafafa; color: #1f2937;
	box-sizing: border-box; line-height: 1.5;
}
.field-textarea.full { min-height: 140rpx; }

/* 底部 */
.bottom-bar {
	position: fixed; bottom: 0; left: 0; right: 0;
	padding: 20rpx 32rpx; background: #fff; border-top: 1rpx solid #e8ede9; z-index: 99;
	padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
}
.save-btn {
	height: 88rpx; line-height: 88rpx; text-align: center;
	background: linear-gradient(135deg, #35CEA6, #22A864);
	color: #fff; font-size: 32rpx; font-weight: 600; border-radius: 44rpx;
}
</style>
