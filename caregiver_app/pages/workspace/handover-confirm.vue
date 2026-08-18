<template>
	<view class="page">
		<app-header :title="detail.status === 'RECEIVED' ? '任务交接详情' : '交接确认'" @back="goBack" />

		<scroll-view class="detail-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">
			<!-- 老人信息卡 -->
			<view class="elderly-card">
				<view class="avatar-circle">
					<text class="avatar-text">{{ getFirstChar(detail.elderlyName) }}</text>
				</view>
				<view class="elderly-info">
					<text class="elderly-name">{{ detail.elderlyName || '--' }}</text>
					<view class="elderly-meta">
						<text class="meta-item">床位：{{ detail.bedNo || '—' }}</text>
						<text class="meta-item">护理等级：{{ detail.careLevel || '—' }}</text>
					</view>
				</view>
			</view>

			<!-- 已接收信息 -->
			<view class="recv-bar" v-if="detail.status === 'RECEIVED'">
				<view class="recv-item">
					<text class="recv-label">接收人</text>
					<text class="recv-value">{{ detail.receiverName || '—' }}</text>
				</view>
				<view class="recv-item">
					<text class="recv-label">接收时间</text>
					<text class="recv-value">{{ formatTime(detail.receiveTime) }}</text>
				</view>
				<view class="recv-item">
					<text class="recv-label">接收任务</text>
					<text class="recv-value">{{ detail.completedTasks || 0 }}/{{ detail.totalTasks || 0 }}</text>
				</view>
			</view>

			<!-- 任务清单 -->
			<view class="task-card">
				<text class="card-title">任务清单</text>
				<view class="task-item" v-for="(t, i) in tasks" :key="i">
					<view class="check-box" :class="{ checked: t._checked }" @click="toggleCheck(i)" v-if="detail.status === 'PENDING'">
						<text v-if="t._checked" class="check-mark">✓</text>
					</view>
					<view class="task-main">
						<view class="task-head">
							<text class="task-name">{{ t.name }}</text>
							<view class="task-tag" :class="statusClass(t.status)">{{ t.status }}</view>
						</view>
						<view class="task-meta">
							<text class="meta-line">时间段：{{ t.time }}</text>
							<text class="meta-line">负责人：{{ t.person }}</text>
							<text class="meta-line">老人：{{ t.elderly }}</text>
						</view>
					</view>
				</view>
				<view class="empty-task" v-if="tasks.length === 0">
					<text>暂无任务明细</text>
				</view>
			</view>

			<view style="height: 60rpx"></view>
		</scroll-view>

		<!-- 确认接收 -->
		<view class="bottom-bar" v-if="detail.status === 'PENDING'">
			<view class="submit-btn" @click="onConfirm">确认接收</view>
		</view>
	</view>
</template>

<script>
import { getHandoverDetail, receiveHandover } from '../../api/workspace'
import { appStore } from '../../utils/store'

export default {
	data() {
		return {
			scrollHeight: 400,
			detail: {},
			tasks: []
		}
	},
	onLoad(options) {
		if (options.id) this.loadDetail(options.id)
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		async loadDetail(id) {
			try {
				const res = await getHandoverDetail(id)
				this.detail = res || {}
				let arr = []
				try { arr = JSON.parse(this.detail.taskDetail || '[]') } catch (e) { arr = [] }
				this.tasks = arr.map(t => ({ ...t, _checked: false }))
			} catch (e) {
				console.error('loadDetail error', e)
			}
		},
		toggleCheck(i) {
			this.tasks[i]._checked = !this.tasks[i]._checked
		},
		statusClass(s) {
			if (s === '已完成') return 'tag-success'
			if (s === '进行中') return 'tag-primary'
			if (s === '逾期未完成') return 'tag-warning'
			if (s === '交接异常') return 'tag-danger'
			return 'tag-info'
		},
		getFirstChar(name) {
			if (!name) return '老'
			return name.charAt(0)
		},
		async onConfirm() {
			const user = appStore.currentUser || {}
			uni.showLoading({ title: '接收中...' })
			try {
				await receiveHandover({
					id: this.detail.id,
					receiverId: user.userId || 0,
					receiverName: user.name || '护工'
				})
				uni.hideLoading()
				uni.showToast({ title: '接收成功', icon: 'success' })
				setTimeout(() => {
					uni.redirectTo({ url: '/pages/workspace/handover-list' })
				}, 900)
			} catch (e) {
				uni.hideLoading()
			}
		},
		goBack() {
			uni.reLaunch({ url: '/pages/workspace/handover-list' })
		},
		formatTime(t) {
			if (!t) return '--'
			return String(t).replace('T', ' ').slice(0, 16)
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			const q = uni.createSelectorQuery().in(this)
			q.select('.app-header').boundingClientRect()
			q.exec(res => {
				const h = res[0] ? res[0].height : 100
				this.scrollHeight = sysInfo.windowHeight - h - (this.detail.status === 'PENDING' ? 100 : 0)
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
.detail-scroll { width: 100%; padding: 24rpx; box-sizing: border-box; }

.elderly-card {
	display: flex;
	align-items: center;
	background: #fff;
	border-radius: 24rpx;
	padding: 28rpx;
	margin-bottom: 20rpx;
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
	margin-right: 24rpx;
	flex-shrink: 0;
}
.avatar-text { font-size: 36rpx; color: #2BB673; font-weight: 600; }
.elderly-info { flex: 1; min-width: 0; }
.elderly-name { font-size: 32rpx; font-weight: 600; color: #1F2937; }
.elderly-meta { display: flex; flex-wrap: wrap; margin-top: 10rpx; }
.meta-item { font-size: 25rpx; color: #8A94A6; margin-right: 24rpx; }

.recv-bar {
	display: flex;
	background: #fff;
	border-radius: 24rpx;
	padding: 24rpx;
	margin-bottom: 20rpx;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}
.recv-item { flex: 1; display: flex; flex-direction: column; align-items: center; }
.recv-label { font-size: 24rpx; color: #8A94A6; margin-bottom: 8rpx; }
.recv-value { font-size: 28rpx; color: #1F2937; font-weight: 500; }

.task-card {
	background: #fff;
	border-radius: 24rpx;
	padding: 28rpx;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}
.card-title {
	display: block;
	font-size: 30rpx;
	font-weight: 700;
	color: #1F2937;
	margin-bottom: 20rpx;
}
.task-item {
	display: flex;
	align-items: flex-start;
	padding: 20rpx 0;
	border-bottom: 1rpx solid #F2F5F3;
}
.task-item:last-child { border-bottom: none; }
.check-box {
	width: 40rpx;
	height: 40rpx;
	border-radius: 50%;
	border: 2rpx solid #C8D0DB;
	margin-right: 20rpx;
	margin-top: 6rpx;
	flex-shrink: 0;
	display: flex;
	align-items: center;
	justify-content: center;
}
.check-box.checked { background: #2BB673; border-color: #2BB673; }
.check-mark { color: #fff; font-size: 26rpx; line-height: 1; }
.task-main { flex: 1; min-width: 0; }
.task-head {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 10rpx;
}
.task-name { font-size: 28rpx; font-weight: 600; color: #1F2937; }
.task-tag {
	font-size: 22rpx;
	padding: 4rpx 14rpx;
	border-radius: 8rpx;
	flex-shrink: 0;
}
.task-meta { display: flex; flex-direction: column; }
.meta-line { font-size: 25rpx; color: #5A6675; line-height: 1.7; }
.tag-success { background: #E8F9F3; color: #22a864; border: 1rpx solid #B8EDD7; }
.tag-primary { background: #EAF1FE; color: #3B82F6; border: 1rpx solid #BFD6FB; }
.tag-warning { background: #FFF6EB; color: #FF9F43; border: 1rpx solid #FFD7A8; }
.tag-danger { background: #FFF0F0; color: #FF5A5A; border: 1rpx solid #FFC4C4; }
.tag-info { background: #F3F7F5; color: #8A94A6; border: 1rpx solid #E0E6EE; }
.empty-task { text-align: center; color: #AAA; font-size: 26rpx; padding: 30rpx 0; }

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
