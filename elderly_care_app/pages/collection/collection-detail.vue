<template>
	<view class="page">
		<app-header title="催收详情" @back="goBack" />

		<scroll-view scroll-y class="detail-area" :style="{ height: scrollHeight + 'px' }">
			<!-- 基本信息：键值对 -->
			<view class="info-card">
				<view class="info-row">
					<text class="info-label">老人：</text>
					<text class="info-value">{{ data.elderlyName || '--' }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">床位：</text>
					<text class="info-value">{{ data.bedNo || '--' }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">入住时间：</text>
					<text class="info-value">{{ data.checkInDate || '--' }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">结算月份：</text>
					<text class="info-value">{{ data.billingMonth || '--' }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">结算天数：</text>
					<text class="info-value">{{ data.days || 30 }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">费用合计：</text>
					<text class="info-value bold">{{ fmt(data.totalAmount) }}</text>
				</view>
			</view>

			<!-- 收费明细表格 -->
			<view class="fee-table">
				<!-- 表头 -->
				<view class="table-header">
					<text class="th th-left">收费项目</text>
					<text class="th th-right">金额</text>
				</view>
				<!-- 表体 -->
				<view class="table-body">
					<view class="tr">
						<text class="td td-left">床位费</text>
						<text class="td td-right">{{ fmt(data.bedFee) }}</text>
					</view>
					<view class="tr">
						<text class="td td-left">护理费</text>
						<text class="td td-right">{{ fmt(data.nursingFee) }}</text>
					</view>
					<view class="tr">
						<text class="td td-left">膳食费</text>
						<text class="td td-right">{{ fmt(data.mealFee) }}</text>
					</view>
					<view class="tr">
						<text class="td td-left">余额抵扣</text>
						<text class="td td-right">{{ fmt(data.deductionInput) }}</text>
					</view>
					<view class="tr">
						<text class="td td-left">长护险抵扣</text>
						<text class="td td-right">{{ fmt(data.longCareDeduction) }}</text>
					</view>
				</view>
			</view>

			<!-- 应收金额 -->
			<view class="total-row">
				<text class="total-label">应收金额：</text>
				<text class="total-val">{{ fmt(data.paidAmount || data.totalAmount) }}</text>
			</view>
		</scroll-view>
	</view>
</template>

<script>
import { getCollectionDetail, getCollectionList } from '../../api/collection'

export default {
	data() {
		return {
			id: '',
			data: {},
			scrollHeight: 400,
			statusBarHeight: 20
		}
	},
	onLoad(opt) {
		this.id = opt.id || ''
		const info = uni.getSystemInfoSync()
		this.statusBarHeight = info.statusBarHeight || 20
		this.scrollHeight = info.windowHeight - 100
		this.loadDetail()
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		async loadDetail() {
			try {
				try {
					const res = await getCollectionDetail(this.id)
					this.data = res || {}
				} catch (e) {
					const res = await getCollectionList({ pageNum: 1, pageSize: 999 })
					const records = res?.records || res?.list || []
					this.data = records.find(r => String(r.id) === String(this.id)) || {}
				}
			} catch (e) {
				console.error('loadDetail error:', e)
			}
		},
		fmt(v) {
			if (v == null) return '0.00'
			return Number(v).toFixed(2)
		},
		goBack() {
			uni.reLaunch({ url: '/pages/collection/collection-list' })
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
.detail-area {
	padding: 24rpx;
	box-sizing: border-box;
	width: 100%;
}

/* ===== 基本信息键值对 ===== */
.info-card {
	background: #ffffff;
	border-radius: 24rpx;
	padding: 8rpx 28rpx;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
	margin-bottom: 24rpx;
}
.info-row {
	display: flex;
	align-items: center;
	padding: 20rpx 0;
	border-bottom: 1rpx solid #f0f4f1;
}
.info-row:last-child {
	border-bottom: none;
}
.info-label {
	font-size: 28rpx;
	color: #5a6675;
	width: 160rpx;
	flex-shrink: 0;
}
.info-value {
	font-size: 28rpx;
	color: #1f2937;
	flex: 1;
}
.info-value.bold {
	font-weight: 700;
}

/* ===== 收费表格 ===== */
.fee-table {
	background: #ffffff;
	border-radius: 24rpx;
	overflow: hidden;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
	margin-bottom: 24rpx;
}
.table-header {
	display: flex;
	background: #f7faf8;
	border-bottom: 2rpx solid #e8ede9;
}
.th {
	font-size: 26rpx;
	font-weight: 600;
	color: #3d4a54;
	padding: 20rpx 24rpx;
	text-align: center;
}
.th-left {
	flex: 1;
	text-align: left;
}
.th-right {
	width: 200rpx;
	text-align: center;
}
.table-body {
}
.tr {
	display: flex;
	border-bottom: 1rpx solid #f0f4f1;
}
.tr:last-child {
	border-bottom: none;
}
.td {
	font-size: 27rpx;
	color: #1f2937;
	padding: 22rpx 24rpx;
	text-align: center;
}
.td-left {
	flex: 1;
	text-align: left;
}
.td-right {
	width: 200rpx;
	text-align: center;
	font-weight: 500;
}

/* ===== 应收金额 ===== */
.total-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	background: #ffffff;
	border-radius: 24rpx;
	padding: 28rpx 32rpx;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}
.total-label {
	font-size: 29rpx;
	color: #5a6675;
	font-weight: 600;
}
.total-val {
	font-size: 34rpx;
	color: #1f2937;
	font-weight: 700;
}
</style>
