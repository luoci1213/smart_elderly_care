<template>
	<view class="page">
		<app-header title="日常记录详情" @back="goBack" />

		<scroll-view
			class="detail-scroll"
			scroll-y
			:style="{ height: scrollHeight + 'px' }"
		>
			<!-- 老人信息卡片 -->
			<view class="section" v-if="detail">
				<view class="section-title">老人信息</view>
				<view class="section-body">
					<view class="info-row">
						<text class="field-label">姓名：</text>
						<text class="field-value">{{ detail.elderlyName || '--' }}</text>
					</view>
					<view class="info-row">
						<text class="field-label">性别：</text>
						<text class="field-value">{{ detail.gender === 'M' ? '男' : detail.gender === 'F' ? '女' : '--' }}</text>
					</view>
					<view class="info-row">
						<text class="field-label">楼层：</text>
						<text class="field-value">{{ detail.floorNo || '--' }}</text>
					</view>
					<view class="info-row">
						<text class="field-label">床位：</text>
						<text class="field-value">{{ detail.bedNo || '--' }}</text>
					</view>
				</view>
			</view>

			<!-- 记录信息 -->
			<view class="section" v-if="detail">
				<view class="section-title">记录信息</view>
				<view class="section-body">
					<view class="info-row">
						<text class="field-label">记录类型：</text>
						<text class="field-value type-tag">{{ typeLabel(detail.recordType) }}</text>
					</view>
					<view class="info-row">
						<text class="field-label">记录日期：</text>
						<text class="field-value">{{ detail.recordDate || '--' }}</text>
					</view>
					<view class="info-row">
						<text class="field-label">记录内容：</text>
					</view>
					<view class="content-box">
						<text class="content-text">{{ detail.content || '--' }}</text>
					</view>
					<view class="info-row">
						<text class="field-label">记录人：</text>
						<text class="field-value">{{ detail.operatorName || '--' }}</text>
					</view>
					<view class="info-row">
						<text class="field-label">创建时间：</text>
						<text class="field-value">{{ formatTime(detail.createTime) }}</text>
					</view>
				</view>
			</view>

			<view style="height: 60rpx"></view>
		</scroll-view>

		<!-- 底部操作 -->
		<view class="bottom-bar">
			<view class="del-btn" @click="onDelete">删除</view>
			<view class="submit-btn" @click="goBack">返回列表</view>
		</view>
	</view>
</template>

<script>
import { getDailyRecordDetail, deleteDailyRecord } from '../../api/daily'

export default {
	data() {
		return {
			recordId: null,
			detail: null,
			scrollHeight: 0,
			typeMap: {
				diet: '饮食记录',
				sleep: '睡眠记录',
				activity: '活动记录',
				mood: '情绪记录',
				bowel: '排便记录',
				hygiene: '卫生记录'
			}
		}
	},
	onLoad(options) {
		this.recordId = options.id
		if (this.recordId) this.loadDetail()
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		async loadDetail() {
			try {
				const res = await getDailyRecordDetail(this.recordId)
				this.detail = res || {}
			} catch (e) {
				console.error('loadDetail error', e)
			}
		},
		typeLabel(type) {
			return this.typeMap[type] || type || '其他'
		},
		formatTime(dt) {
			if (!dt) return ''
			return dt.replace('T', ' ').substring(0, 16)
		},
		onDelete() {
			uni.showModal({
				title: '确认删除',
				content: '确定要删除这条记录吗？',
				success: async (res) => {
					if (res.confirm) {
						try {
							await deleteDailyRecord(this.recordId)
							uni.showToast({ title: '已删除', icon: 'success' })
							setTimeout(() => {
								uni.reLaunch({ url: '/pages/daily/daily-list' })
							}, 800)
						} catch (e) {
							uni.showToast({ title: '删除失败', icon: 'none' })
						}
					}
				}
			})
		},
		goBack() {
			uni.reLaunch({ url: '/pages/daily/daily-list' })
		},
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

.detail-scroll {
	flex: 1;
	padding: 24rpx;
	box-sizing: border-box;
}

.section {
	background: #fff;
	border-radius: 24rpx;
	margin-bottom: 24rpx;
	overflow: hidden;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}

.section-title {
	padding: 28rpx 32rpx 16rpx;
	font-size: 30rpx;
	font-weight: 600;
	color: #1F2937;
	border-bottom: 1rpx solid #F5F5F5;
}

.section-body {
	padding: 8rpx 32rpx 28rpx;
}

.info-row {
	display: flex;
	align-items: flex-start;
	padding: 12rpx 0;
	line-height: 1.6;
}

.field-label {
	flex-shrink: 0;
	width: 180rpx;
	font-size: 28rpx;
	color: #888;
}

.field-value {
	flex: 1;
	font-size: 28rpx;
	color: #333;
	word-break: break-all;
}

.type-tag {
	color: #2BB673;
	font-weight: 600;
}

.content-box {
	margin: 12rpx 0 12rpx 180rpx;
	padding: 20rpx 24rpx;
	background: #FAFCF9;
	border-radius: 16rpx;
	border: 1rpx solid #E8F5EE;
}

.content-text {
	font-size: 28rpx;
	color: #444;
	line-height: 1.7;
}

.bottom-bar {
	position: fixed;
	left: 0; right: 0; bottom: 0;
	display: flex;
	gap: 20rpx;
	padding: 16rpx 32rpx;
	background: #fff;
	border-top: 1rpx solid #EEE;
	z-index: 99;
	padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
}

.del-btn {
	width: 180rpx;
	height: 88rpx;
	line-height: 88rpx;
	text-align: center;
	background: #FFF0F0;
	color: #E74C3C;
	font-size: 30rpx;
	font-weight: 600;
	border-radius: 44rpx;
	flex-shrink: 0;
}

.submit-btn {
	flex: 1;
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
