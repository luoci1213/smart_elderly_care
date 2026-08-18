<template>
	<view class="page">
		<app-header title="任务交接" @back="goBack" />

		<view class="tabs-wrap">
			<segment-tabs :tabs="tabs" :value="currentTab" @change="onTabChange" />
		</view>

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
				:title="item.elderlyName + '（' + (item.bedNo || '—') + '）'"
				:tag="item.status === 'RECEIVED' ? '已接收' : '待接收'"
				:tag-type="item.status === 'RECEIVED' ? 'success' : 'warning'"
				:rows="[
					{ label: '护理等级：', value: item.careLevel || '—' },
					{ label: '提交人：', value: item.submitterName },
					{ label: '提交时间：', value: formatTime(item.createdAt) }
				]"
				@click="goDetail(item)"
			/>

			<view class="empty-wrap" v-if="!loading && list.length === 0">
				<text class="empty-text">暂无交接任务</text>
			</view>
			<view style="height: 200rpx"></view>
		</scroll-view>
	</view>
</template>

<script>
import { getHandoverList } from '../../api/workspace'

export default {
	data() {
		return {
			tabs: [
				{ label: '全部', value: 'ALL' },
				{ label: '待接收', value: 'PENDING' },
				{ label: '已接收', value: 'RECEIVED' }
			],
			currentTab: 'ALL',
			list: [],
			loading: false,
			refreshing: false,
			scrollHeight: 0
		}
	},
	onLoad() {
		this.loadList()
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
				const res = await getHandoverList(params)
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
			uni.navigateTo({ url: `/pages/workspace/handover-confirm?id=${item.id}` })
		},
		goBack() {
			uni.$goHome()
		},
		formatTime(t) {
			if (!t) return '--'
			return String(t).replace('T', ' ').slice(0, 16)
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			const q = uni.createSelectorQuery().in(this)
			q.select('.app-header').boundingClientRect()
			q.select('.tabs-wrap').boundingClientRect()
			q.exec(res => {
				const h1 = res[0] ? res[0].height : 100
				const h2 = res[1] ? res[1].height : 80
				this.scrollHeight = sysInfo.windowHeight - h1 - h2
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
.tabs-wrap { flex-shrink: 0; background: #fff; }
.list-scroll { width: 100%; padding: 24rpx; box-sizing: border-box; }
.empty-wrap { display: flex; justify-content: center; padding-top: 200rpx; }
.empty-text { font-size: 28rpx; color: #AAA; }
</style>
