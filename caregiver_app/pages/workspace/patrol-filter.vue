<template>
	<view class="page">
		<app-header title="筛选" @back="goBack" />

		<scroll-view class="form-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">
			<!-- 巡查上报时间 -->
			<view class="field">
				<text class="field-label">巡查上报时间</text>
				<picker class="picker" mode="date" :value="form.date" @change="onDateChange">
					<view class="picker-inner">
						<text :class="form.date ? 'picker-value' : 'picker-ph'">{{ form.date || '全部时间' }}</text>
						<text class="picker-arrow">&#8250;</text>
					</view>
				</picker>
			</view>

			<!-- 巡查地点 -->
			<view class="field">
				<text class="field-label">巡查地点</text>
				<picker class="picker" :range="locationOptions" @change="onLocationChange">
					<view class="picker-inner">
						<text :class="form.location ? 'picker-value' : 'picker-ph'">{{ form.location || '全部地点' }}</text>
						<text class="picker-arrow">&#8250;</text>
					</view>
				</picker>
			</view>

			<!-- 巡查状态 -->
			<view class="field">
				<text class="field-label">巡查状态</text>
				<picker class="picker" :range="statusOptions" range-key="label" @change="onStatusChange">
					<view class="picker-inner">
						<text :class="form.statusLabel ? 'picker-value' : 'picker-ph'">{{ form.statusLabel || '全部状态' }}</text>
						<text class="picker-arrow">&#8250;</text>
					</view>
				</picker>
			</view>
		</scroll-view>

		<view class="bottom-bar">
			<view class="btn reset" @click="onReset">重置</view>
			<view class="btn confirm" @click="onApply">筛选</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			scrollHeight: 400,
			locationOptions: [],
			statusOptions: [
				{ label: '全部状态', value: '' },
				{ label: '正常', value: 'NORMAL' },
				{ label: '异常', value: 'ABNORMAL' }
			],
			form: { date: '', location: '', status: '', statusLabel: '' },
			eventChannel: null
		}
	},
	onLoad() {
		const ec = this.getOpenerEventChannel && this.getOpenerEventChannel()
		this.eventChannel = ec || null
		if (ec && ec.on) {
			ec.on('initData', (data) => {
				const locations = (data && data.locations) || []
				this.locationOptions = ['全部地点', ...locations]
				const f = (data && data.filters) || {}
				this.form = {
					date: f.date || '',
					location: f.location || '',
					status: f.status || '',
					statusLabel: f.status === 'NORMAL' ? '正常' : (f.status === 'ABNORMAL' ? '异常' : '')
				}
			})
		}
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		onDateChange(e) { this.form.date = e.detail.value },
		onLocationChange(e) {
			const v = this.locationOptions[e.detail.value]
			this.form.location = v === '全部地点' ? '' : v
		},
		onStatusChange(e) {
			const opt = this.statusOptions[e.detail.value]
			this.form.status = opt.value
			this.form.statusLabel = opt.label === '全部状态' ? '' : opt.label
		},
		onReset() {
			this.form = { date: '', location: '', status: '', statusLabel: '' }
		},
		onApply() {
			const result = {
				date: this.form.date,
				location: this.form.location,
				status: this.form.status
			}
		if (this.eventChannel && this.eventChannel.emit) {
			this.eventChannel.emit('applyFilter', result)
		}
		// 固定跳转：写全局存储 + reLaunch 回夜巡页（确保无论页面栈状态都能返回）
		try { uni.setStorageSync('patrol_filter', result) } catch (e) {}
		uni.reLaunch({ url: '/pages/workspace/night-patrol' })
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

.bottom-bar {
	position: fixed;
	left: 0; right: 0; bottom: 0;
	display: flex;
	gap: 24rpx;
	padding: 16rpx 32rpx;
	background: #fff;
	border-top: 1rpx solid #EEE;
	z-index: 99;
}
.btn {
	flex: 1;
	height: 88rpx;
	line-height: 88rpx;
	text-align: center;
	border-radius: 44rpx;
	font-size: 32rpx;
	font-weight: 600;
}
.btn.reset {
	color: #2BB673;
	border: 1rpx solid #2BB673;
	background: #fff;
}
.btn.confirm {
	color: #fff;
	background: linear-gradient(135deg, #35cea6, #22a864);
}
</style>
