<template>
	<view class="page">
		<app-header title="催收管理" @back="goBack" />

		<segment-tabs :tabs="tabs" :value="currentTab" @change="switchTab" />

		<!-- 月份筛选 -->
		<view class="filter-bar">
			<picker mode="date" fields="month" :value="currentMonth" @change="onMonthChange" class="month-picker">
				<view class="picker-text">{{ currentMonth || '全部月份' }} ▼</view>
			</picker>
		</view>

		<!-- 列表 -->
		<scroll-view scroll-y class="list-area" :style="{ height: scrollHeight + 'px' }" @scrolltolower="loadMore">
			<view v-if="list.length === 0 && !loading" class="empty-wrap">
				<text class="empty-text">暂无记录</text>
			</view>

			<app-card
				v-for="(item, index) in list"
				:key="index"
				:avatar-text="item.elderlyName ? item.elderlyName[0] : '催'"
				icon-bg="#2BB673"
				:title="item.elderlyName"
				:tag="item.status === 'PAID' ? '已缴费' : '待缴费'"
				:tag-type="item.status === 'PAID' ? 'success' : 'warning'"
				:rows="[
					{ label: '床位', value: item.bedNo || '--' },
					{ label: '入住时间', value: item.checkInDate || '--' },
					{ label: '应付金额', value: item.totalAmount || '0.00' }
				]"
				@click="goDetail(item)"
			/>

			<view v-if="loading" class="load-tip">
				<text>加载中...</text>
			</view>
			<view v-if="!loading && list.length > 0 && noMore" class="load-tip">
				<text>没有更多了</text>
			</view>
		</scroll-view>
	</view>
</template>

<script>
import { getCollectionList } from '../../api/collection'

const tabs = [
	{ value: '', label: '全部' },
	{ value: 'PENDING', label: '待缴费' },
	{ value: 'PAID', label: '已缴费' }
]

export default {
	data() {
		return {
			statusBarHeight: 20,
			currentTab: '',
			currentMonth: '',
			list: [],
			pageNum: 1,
			pageSize: 20,
			loading: false,
			noMore: false,
			scrollHeight: 0
		}
	},
	onLoad() {
		const info = uni.getSystemInfoSync()
		this.statusBarHeight = info.statusBarHeight || 20
		// 默认不筛选月份，显示全部数据
		this.currentMonth = ''
		const sysInfo = uni.getSystemInfoSync()
		this.scrollHeight = sysInfo.windowHeight - 200
		this.loadList()
	},
	onReady() {
		this.measureScrollHeight()
	},
	onShow() {
		if (this.list.length > 0) {
			this.refreshList()
		}
	},
	onBackPress() {
		this.goBack()
		return true
	},
	methods: {
		goBack() {
			uni.$goHome()
		},
		switchTab(val) {
			if (this.currentTab === val) return
			this.currentTab = val
			this.refreshList()
		},
		onMonthChange(e) {
			this.currentMonth = e.detail.value
			this.refreshList()
		},
		refreshList() {
			this.pageNum = 1
			this.noMore = false
			this.list = []
			this.loadList()
		},
		async loadList() {
			if (this.loading || this.noMore) return
			this.loading = true
			try {
				const params = {
					pageNum: this.pageNum,
					pageSize: this.pageSize
				}
				if (this.currentMonth) params.billingMonth = this.currentMonth
				if (this.currentTab) params.status = this.currentTab

				const res = await getCollectionList(params)
				const data = (res && res.records) || (res && res.list) || []
				const total = (res && res.total) || 0

				if (this.pageNum === 1) this.list = data
				else this.list = this.list.concat(data)

				if (this.list.length >= total) this.noMore = true
				else this.pageNum++
			} catch (e) {
				console.error('加载失败', e)
			} finally {
				this.loading = false
			}
		},
		loadMore() {
			this.loadList()
		},
		goDetail(item) {
			uni.navigateTo({
				url: '/pages/collection/collection-detail?id=' + item.id
			})
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.select('.seg-tabs').boundingClientRect()
				.select('.filter-bar').boundingClientRect()
				.exec(res => {
					const [hero, tab, filter] = res
					const used = (hero && hero.height || 0) + (tab && tab.height || 0) + (filter && filter.height || 0)
					if (hero && hero.height > 0) {
						this.scrollHeight = sysInfo.windowHeight - used
					} else {
						setTimeout(() => this.measureScrollHeight(), 200)
					}
				})
		}
	}
}
</script>

<style scoped>
.page { display: flex; flex-direction: column; height: 100vh; background: #F3F7F5; overflow: hidden; box-sizing: border-box; }

/* 月份筛选栏 */
.filter-bar {
	display: flex; align-items: center;
	padding: 16rpx 24rpx; background: #fff;
	border-bottom: 1rpx solid #E8EDE9; flex-shrink: 0;
}
.month-picker { display: inline-block; }
.picker-text { font-size: 26rpx; color: #2BB673; font-weight: 500; }

/* 列表区 */
.list-area { padding: 20rpx 24rpx 24rpx; box-sizing: border-box; }

.empty-wrap { display: flex; justify-content: center; padding-top: 200rpx; }
.empty-text { font-size: 28rpx; color: #bbb; }

.load-tip { text-align: center; padding: 20rpx 0; font-size: 24rpx; color: #ccc; }
</style>
