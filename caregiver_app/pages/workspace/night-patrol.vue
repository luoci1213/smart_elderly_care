<template>
	<view class="page">
		<app-header title="夜巡管理" @back="goBack" />

		<!-- Tab + 筛选 -->
		<view class="top-bar">
			<view class="tabs-wrap">
				<segment-tabs :tabs="tabs" :value="currentTab" @change="onTabChange" />
			</view>
			<view class="filter-btn" @click="goFilter">
				<text class="filter-text">筛选</text>
			</view>
		</view>

		<!-- 列表 -->
		<scroll-view
			class="list-scroll"
			scroll-y
			:style="{ height: scrollHeight + 'px' }"
			:refresher-enabled="true"
			:refresher-triggered="refreshing"
			refresher-default-style="black"
			@refresherrefresh="onRefresh"
		>
			<app-card
				v-for="(item, index) in list"
				:key="index"
				:title="item.patrolLocation"
				:tag="item.status === 'ABNORMAL' ? '异常' : '正常'"
				:tag-type="item.status === 'ABNORMAL' ? 'abnormal' : 'normal'"
				:rows="[
					{ label: '上报时间：', value: formatTime(item.patrolTime) },
					{ label: '上报人：', value: item.reporterName }
				]"
				@click="goDetail(item)"
			/>

			<view class="empty-wrap" v-if="!loading && list.length === 0">
				<text class="empty-text">暂无巡查记录</text>
			</view>
			<view style="height: 200rpx"></view>
		</scroll-view>

		<!-- 扫码悬浮按钮 -->
		<view class="scan-fab" @click="goScan">
			<text class="scan-fab-text">扫码</text>
		</view>
	</view>
</template>

<script>
import { getNightPatrolList } from '../../api/workspace'

export default {
	data() {
		return {
			tabs: [
				{ label: '全部', value: 'ALL' },
				{ label: '正常', value: 'NORMAL' },
				{ label: '异常', value: 'ABNORMAL' }
			],
			currentTab: 'ALL',
			list: [],
			loading: false,
			refreshing: false,
			scrollHeight: 0,
			filters: { location: '', date: '', status: '' }
		}
	},
	onLoad() {
		this.loadList()
	},
	onShow() {
		// 从筛选页 reLaunch 返回时，通过全局存储应用筛选条件（eventChannel 已失效）
		try {
			const f = uni.getStorageSync('patrol_filter')
			if (f) {
				this.filters = { location: f.location || '', date: f.date || '', status: f.status || '' }
				this.currentTab = f.status || 'ALL'
				uni.removeStorageSync('patrol_filter')
				this.loadList()
			}
		} catch (e) {}
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		async loadList() {
			this.loading = true
			try {
				const params = {}
				if (this.currentTab !== 'ALL') params.status = this.currentTab
				if (this.filters.location) params.location = this.filters.location
				if (this.filters.date) params.date = this.filters.date
				const res = await getNightPatrolList(params)
				this.list = Array.isArray(res) ? res : []
			} catch (e) {
				console.error('loadList error', e)
				this.list = []
			}
			this.loading = false
		},
		onRefresh() {
			this.refreshing = true
			this.loadList().then(() => { this.refreshing = false })
		},
		onTabChange(v) {
			this.currentTab = (v && v.value !== undefined) ? v.value : v
			this.loadList()
		},
		goDetail(item) {
			uni.navigateTo({ url: `/pages/workspace/patrol-detail?id=${item.id}` })
		},
		goScan() {
			uni.navigateTo({ url: '/pages/workspace/patrol-scan' })
		},
		goFilter() {
			const locations = [...new Set(this.list.map(i => i.patrolLocation).filter(Boolean))]
			uni.navigateTo({
				url: '/pages/workspace/patrol-filter',
				success: (res) => {
					res.eventChannel.emit('initData', { locations, filters: this.filters })
				},
				events: {
					applyFilter: (f) => {
						this.filters = f
						this.currentTab = f.status || 'ALL'
						this.loadList()
					}
				}
			})
		},
		goBack() {
			uni.$goHome()
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			const q = uni.createSelectorQuery().in(this)
			q.select('.app-header').boundingClientRect()
			q.select('.top-bar').boundingClientRect()
			q.exec(res => {
				const h1 = res[0] ? res[0].height : 100
				const h2 = res[1] ? res[1].height : 80
				this.scrollHeight = sysInfo.windowHeight - h1 - h2
			})
		},
		formatTime(t) {
			if (!t) return '--'
			return String(t).replace('T', ' ').slice(0, 16)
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
.top-bar {
	flex-shrink: 0;
	display: flex;
	align-items: center;
	background: #fff;
	border-bottom: 1rpx solid #E8EDE9;
}
.tabs-wrap { flex: 1; min-width: 0; }
.filter-btn {
	flex-shrink: 0;
	padding: 0 28rpx;
	display: flex;
	align-items: center;
	height: 100%;
}
.filter-text {
	font-size: 28rpx;
	color: #2BB673;
	font-weight: 500;
}
.list-scroll {
	width: 100%;
	padding: 24rpx;
	box-sizing: border-box;
}
.empty-wrap {
	display: flex;
	justify-content: center;
	padding-top: 200rpx;
}
.empty-text { font-size: 28rpx; color: #AAA; }

.scan-fab {
	position: fixed;
	right: 40rpx;
	bottom: 60rpx;
	width: 112rpx;
	height: 112rpx;
	border-radius: 50%;
	background: linear-gradient(135deg, #35CEA6 0%, #2BB673 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 24rpx rgba(43, 182, 115, 0.4);
	z-index: 50;
}
.scan-fab-text { color: #fff; font-size: 30rpx; font-weight: 600; }
</style>
