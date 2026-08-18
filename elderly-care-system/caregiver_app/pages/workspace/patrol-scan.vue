<template>
	<view class="page">
		<app-header title="扫码" @back="goBack" />

		<view class="scan-body">
			<view class="scan-frame" @click="doScan">
				<view class="corner tl"></view>
				<view class="corner tr"></view>
				<view class="corner bl"></view>
				<view class="corner br"></view>
				<view class="scan-line"></view>
				<text class="scan-placeholder">扫码识别区域</text>
			</view>
			<text class="scan-hint">请对准特定位置的二维码扫描</text>
			<view class="scan-btn" @click="doScan">
				<text class="scan-btn-text">点击扫码</text>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	methods: {
		doScan() {
			// #ifdef APP-PLUS
			uni.scanCode({
				success: (res) => {
					const loc = (res.result || '').trim()
					uni.navigateTo({
						url: '/pages/workspace/patrol-report?location=' + encodeURIComponent(loc)
					})
				},
				fail: () => {
					uni.showToast({ title: '已取消扫码', icon: 'none' })
				}
			})
			// #endif
			// #ifndef APP-PLUS
			uni.showToast({ title: '请在 APP 端使用扫码', icon: 'none' })
			setTimeout(() => {
				uni.navigateTo({ url: '/pages/workspace/patrol-report?location=' + encodeURIComponent('1F自行车停车棚') })
			}, 1200)
			// #endif
		},
		goBack() {
			uni.reLaunch({ url: '/pages/workspace/night-patrol' })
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
	background: #1f2a24;
	box-sizing: border-box;
}
.scan-body {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 0 60rpx;
}
.scan-frame {
	position: relative;
	width: 460rpx;
	height: 460rpx;
	border: 2rpx solid rgba(53, 206, 166, 0.5);
	border-radius: 16rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	background: rgba(53, 206, 166, 0.05);
}
.corner {
	position: absolute;
	width: 48rpx;
	height: 48rpx;
	border-color: #35CEA6;
	border-style: solid;
	border-width: 0;
}
.tl { top: -2rpx; left: -2rpx; border-top-width: 6rpx; border-left-width: 6rpx; border-top-left-radius: 16rpx; }
.tr { top: -2rpx; right: -2rpx; border-top-width: 6rpx; border-right-width: 6rpx; border-top-right-radius: 16rpx; }
.bl { bottom: -2rpx; left: -2rpx; border-bottom-width: 6rpx; border-left-width: 6rpx; border-bottom-left-radius: 16rpx; }
.br { bottom: -2rpx; right: -2rpx; border-bottom-width: 6rpx; border-right-width: 6rpx; border-bottom-right-radius: 16rpx; }
.scan-line {
	position: absolute;
	left: 8rpx;
	right: 8rpx;
	height: 3rpx;
	background: linear-gradient(90deg, transparent, #35CEA6, transparent);
	animation: scanMove 2.4s ease-in-out infinite;
}
@keyframes scanMove {
	0% { top: 20rpx; }
	50% { top: 420rpx; }
	100% { top: 20rpx; }
}
.scan-placeholder {
	font-size: 28rpx;
	color: rgba(255, 255, 255, 0.5);
}
.scan-hint {
	margin-top: 48rpx;
	font-size: 28rpx;
	color: rgba(255, 255, 255, 0.75);
}
.scan-btn {
	margin-top: 60rpx;
	padding: 22rpx 80rpx;
	background: linear-gradient(135deg, #35CEA6, #22a864);
	border-radius: 44rpx;
}
.scan-btn-text {
	color: #fff;
	font-size: 30rpx;
	font-weight: 600;
}
</style>
