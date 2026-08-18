<template>
	<view class="page">
		<app-header title="床位更换详情" @back="goBack" />

		<scroll-view scroll-y class="detail-area" :style="{ height: scrollHeight + 'px' }">
			<!-- 老人信息 -->
			<view class="section">
				<view class="section-title">老人信息</view>
				<!-- 头像 -->
				<view class="avatar-row">
					<text class="info-label">头像：</text>
					<view class="avatar-box" @click="previewAvatar">
						<image v-if="detail.avatar" class="avatar-img" :src="resolveUrl(detail.avatar)" mode="aspectFill" />
						<view v-else class="avatar-placeholder">✕</view>
					</view>
				</view>
				<view class="info-row"><text class="info-label">老人姓名：</text><text class="info-value">{{ detail.elderlyName || detail.name || '--' }}</text></view>
				<view class="info-row"><text class="info-label">性别：</text><text class="info-value">{{ detail.gender === 'M' ? '男' : detail.gender === 'F' ? '女' : '--' }}</text></view>
				<view class="info-row"><text class="info-label">出生年月：</text><text class="info-value">{{ detail.birthday || '--' }}</text></view>
				<view class="info-row"><text class="info-label">年龄：</text><text class="info-value">{{ detail.age || '--' }}</text></view>
				<view class="info-row"><text class="info-label">身份证号：</text><text class="info-value">{{ detail.idCard || '--' }}</text></view>
				<view class="info-row"><text class="info-label">籍贯：</text><text class="info-value">{{ detail.originPlace || '--' }}</text></view>
				<view class="info-row"><text class="info-label">民族：</text><text class="info-value">{{ detail.nation || '--' }}</text></view>
				<view class="info-row"><text class="info-label">政治面貌：</text><text class="info-value">{{ detail.politicalStatus || '--' }}</text></view>
				<view class="info-row"><text class="info-label">社保卡号：</text><text class="info-value">{{ detail.socialSecurityNo || '--' }}</text></view>
				<view class="info-row"><text class="info-label">受教育程度：</text><text class="info-value">{{ detail.educationLevel || '--' }}</text></view>
				<view class="info-row"><text class="info-label">最高学历：</text><text class="info-value">{{ detail.highestDegree || '--' }}</text></view>
				<view class="info-row"><text class="info-label">户口所在地：</text><text class="info-value">{{ detail.householdAddress || '--' }}</text></view>
				<view class="info-row"><text class="info-label">联系电话：</text><text class="info-value">{{ detail.phone || '--' }}</text></view>
				<view class="info-row"><text class="info-label">婚姻状况：</text><text class="info-value">{{ maritalMap[detail.maritalStatus] || '--' }}</text></view>
				<view class="info-row"><text class="info-label">紧急联系人：</text><text class="info-value">{{ detail.emergencyContact || '--' }}</text></view>
				<view class="info-row"><text class="info-label">紧急联系电话：</text><text class="info-value">{{ detail.emergencyPhone || '--' }}</text></view>
				<view class="info-row"><text class="info-label">家庭地址：</text><text class="info-value">{{ detail.address || '--' }}</text></view>
				<view class="info-row"><text class="info-label">入住日期：</text><text class="info-value">{{ detail.checkInDate || '--' }}</text></view>
				<view class="info-row"><text class="info-label">护理员：</text><text class="info-value">{{ detail.caregiverName || '--' }}</text></view>
				<view class="info-row"><text class="info-label">房间号：</text><text class="info-value">{{ detail.roomNo || detail.originalRoom || '--' }}</text></view>
			</view>

			<!-- 床位变更 -->
			<view class="section">
				<view class="bed-change-grid">
					<view class="bed-col">
						<text class="bed-label">原床位为</text>
						<text class="bed-value">{{ originalBedText }}</text>
					</view>
					<view class="bed-col">
						<text class="bed-label">更换床位为</text>
						<text class="bed-value">{{ targetBedText }}</text>
					</view>
				</view>
			</view>

			<!-- 更换原因 -->
			<view class="section" v-if="detail.reason || detail.transferReason">
				<view class="section-title">更换原因</view>
				<view class="reason-text">{{ detail.reason || detail.transferReason || '--' }}</view>
			</view>

			<!-- 审批流 -->
			<view class="section" v-if="approvalFlow.length > 0">
				<view class="section-title">审批流</view>
				<view class="flow-row">
					<view v-for="(node, idx) in approvalFlow" :key="idx" class="flow-node">
						<view class="flow-avatar-wrap">
							<image
								v-if="node.avatar"
								class="flow-avatar"
								:src="resolveUrl(node.avatar)"
								mode="aspectFill"
							/>
							<view v-else class="flow-avatar-placeholder">头像</view>
						</view>
						<text class="flow-name">{{ node.name }}</text>
						<text v-if="idx < approvalFlow.length - 1" class="flow-arrow">＞</text>
					</view>
				</view>
			</view>

			<!-- 日志 -->
			<view class="section" v-if="logs.length > 0">
				<view class="section-title">日志</view>
				<view v-for="(log, idx) in logs" :key="idx" class="log-item">
					<view class="log-left">
						<image
							v-if="log.avatar"
							class="log-avatar"
							:src="resolveUrl(log.avatar)"
							mode="aspectFill"
						/>
						<view v-else class="log-avatar-sm">头像</view>
					</view>
					<view class="log-right">
						<text class="log-time">{{ formatTime(log.time) }}</text>
						<text class="log-action">{{ log.user }} {{ log.action }}</text>
					</view>
				</view>
			</view>

			<!-- 底部按钮区 -->
			<view class="bottom-actions" v-if="isPending">
				<view class="action-btn btn-reject" @click="onReject">审批拒绝</view>
				<view class="action-btn btn-approve" @click="onApprove">审批通过</view>
			</view>
			<view style="height:140rpx"></view>
		</scroll-view>
	</view>
</template>

<script>
import { getBedChangeDetail, approveBedChange, rejectBedChange } from '../../api/bed-change'

export default {
	data() {
		return {
			statusBarHeight: 20,
			scrollHeight: 400,
			recordId: null,
			detail: {},
			approvalFlow: [],
			logs: [],
			maritalMap: { 'MARRIED': '已婚', 'SINGLE': '未婚', 'DIVORCED': '离异', 'WIDOWED': '丧偶' }
		}
	},
	computed: {
		isPending() {
			const s = this.detail.status
			return s === 0 || s === 'PENDING'
		},
		originalBedText() {
			const r = this.detail.originalRoom || ''
			const b = this.detail.originalBed || ''
			if (r && b) return r + b + '床位'
			return b || '--'
		},
		targetBedText() {
			const r = this.detail.targetRoom || ''
			const b = this.detail.targetBed || ''
			if (r && b) return r + b + '02床位'
			return b || '--'
		}
	},
	onLoad(opt) {
		this.recordId = opt.id
		if (this.recordId) this.loadDetail()
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		async loadDetail() {
			try {
				const res = await getBedChangeDetail(this.recordId)
				this.detail = res || {}
				this.approvalFlow = (res && res.approvalFlow) || []
				this.logs = (res && res.logs) || []
			} catch (e) { console.error('loadDetail', e) }
		},
		async onApprove() {
			try {
				await approveBedChange(this.recordId)
				uni.showToast({ title: '已通过', icon: 'success' })
				setTimeout(() => this.loadDetail(), 500)
			} catch (e) {
				uni.showToast({ title: '操作失败', icon: 'none' })
			}
		},
		async onReject() {
			try {
				await rejectBedChange(this.recordId)
				uni.showToast({ title: '已拒绝', icon: 'success' })
				setTimeout(() => this.loadDetail(), 500)
			} catch (e) {
				uni.showToast({ title: '操作失败', icon: 'none' })
			}
		},
		goBack() {
			uni.reLaunch({ url: '/pages/bed-change/bed-change-list' })
		},
		resolveUrl(url) {
			if (!url) return ''
			if (url.startsWith('http')) return url
			return 'http://localhost:8080/api' + url
		},
		previewAvatar() {
			if (this.detail.avatar) {
				uni.previewImage({ urls: [this.resolveUrl(this.detail.avatar)] })
			}
		},
		formatTime(t) {
			if (!t) return '--'
			return String(t).substring(0, 16).replace('T', ' ')
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			const query = uni.createSelectorQuery().in(this)
			query.select('.app-header').boundingClientRect()
			query.exec(res => {
				const h = res[0] ? res[0].height : 100
				this.scrollHeight = sysInfo.windowHeight - h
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
	overflow: hidden;
	box-sizing: border-box;
}
.detail-area { width: 100%; box-sizing: border-box; }

.section { margin: 20rpx 24rpx; background: #ffffff; border-radius: 24rpx; padding: 8rpx 28rpx; box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05); }
.section-title { font-size: 28rpx; font-weight: 600; color: #1f2937; margin-bottom: 8rpx; padding-top: 16rpx; }

.info-row { display: flex; align-items: center; padding: 18rpx 0; border-bottom: 1rpx solid #f0f4f1; }
.info-row:last-child { border-bottom: none; }
.info-label { font-size: 28rpx; color: #5a6675; width: 160rpx; flex-shrink: 0; }
.info-value { font-size: 28rpx; color: #1f2937; flex: 1; word-break: break-all; }

/* 头像行 */
.avatar-row { display: flex; align-items: center; padding: 18rpx 0; border-bottom: 1rpx solid #f0f4f1; }
.avatar-box { width: 100rpx; height: 100rpx; border-radius: 12rpx; overflow: hidden; border: 2rpx solid #EAF8F0; }
.avatar-img { width: 100%; height: 100%; }
.avatar-placeholder { width: 100%; height: 100%; background: #EAF8F0; display: flex; align-items: center; justify-content: center; font-size: 40rpx; color: #A0B0A0; }

.bed-change-grid { display: flex; justify-content: space-around; padding: 18rpx 0; }
.bed-col { text-align: center; }
.bed-label { display: block; font-size: 26rpx; color: #5a6675; margin-bottom: 12rpx; }
.bed-value { display: block; font-size: 30rpx; color: #1f2937; font-weight: 500; }

.reason-text { font-size: 28rpx; color: #5a6675; line-height: 1.8; padding: 12rpx 0; }

.flow-row { display: flex; align-items: center; justify-content: center; }
.flow-node { display: flex; flex-direction: column; align-items: center; margin: 0 16rpx; }
.flow-avatar-wrap { margin-bottom: 10rpx; }
.flow-avatar { width: 80rpx; height: 80rpx; border-radius: 50%; background: #EAF8F0; }
.flow-avatar-placeholder {
	width: 80rpx; height: 80rpx; border-radius: 50%;
	background: #EAF8F0; display: flex; align-items: center; justify-content: center;
	font-size: 20rpx; color: #5a6675;
}
.flow-name { font-size: 24rpx; color: #5a6675; }
.flow-arrow { font-size: 28rpx; color: #ccc; margin-top: -40rpx; }

.log-item { display: flex; margin-bottom: 24rpx; }
.log-left { margin-right: 20rpx; flex-shrink: 0; }
.log-avatar { width: 64rpx; height: 64rpx; border-radius: 50%; background: #EAF8F0; }
.log-avatar-sm {
	width: 64rpx; height: 64rpx; border-radius: 50%; background: #EAF8F0;
	display: flex; align-items: center; justify-content: center; font-size: 18rpx; color: #5a6675;
}
.log-right { flex: 1; }
.log-time { display: block; font-size: 24rpx; color: #8A94A6; margin-bottom: 6rpx; }
.log-action { display: block; font-size: 26rpx; color: #1f2937; line-height: 1.5; }

.bottom-actions {
	position: fixed; bottom: 0; left: 0; right: 0;
	display: flex; gap: 24rpx; padding: 20rpx 32rpx;
	background: #fff; border-top: 1rpx solid #e8ede9; z-index: 99;
}
.action-btn {
	flex: 1; height: 84rpx; line-height: 84rpx; text-align: center;
	border-radius: 12rpx; font-size: 30rpx;
}
.btn-reject { border: 2rpx solid #E65100; color: #E65100; background: #fff; }
.btn-approve { background: linear-gradient(135deg, #35CEA6, #22A864); color: #fff; }
</style>
