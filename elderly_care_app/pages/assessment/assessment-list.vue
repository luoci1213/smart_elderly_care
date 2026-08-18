<template>
	<view class="page">
		<app-header title="护理等级评估" @back="goBack" />

		<segment-tabs :tabs="tabs" :value="currentTab" @change="switchTab" />

		<!-- 搜索框 -->
		<view class="search-wrap">
			<input
				class="search-input"
				type="text"
				placeholder="请输入老人姓名"
				placeholder-class="search-ph"
				v-model="keyword"
				@confirm="loadList"
			/>
		</view>

		<!-- 老人列表 -->
		<scroll-view class="list-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">
			<view v-if="!loading && list.length === 0" class="empty-wrap">
				<text class="empty-text">暂无评估记录</text>
			</view>

			<app-card
				v-for="(item, index) in list"
				:key="index"
				:icon="item.avatarUrl ? resolveUrl(item.avatarUrl) : ''"
				:avatar-text="item.elderlyName ? item.elderlyName[0] : '老'"
				icon-bg="#2BB673"
				:title="item.elderlyName"
				:desc="`楼层 ${item.floorNo || '—'} · 床位 ${item.bedNo || '—'}`"
				:rows="[{ label: '护理等级', value: item.careLevelName || '--' }]"
				@click="goDetail(item)"
			/>
		</scroll-view>

		<!-- 底部评估按钮 -->
		<view class="bottom-bar">
			<view class="submit-btn" @click="onAssess">评估</view>
		</view>
	</view>
</template>

<script>
import { getAssessmentList, saveAssessmentLevel } from '../../api/assessment'
import { appStore } from '../../utils/store'

export default {
	data() {
		return {
			statusBarHeight: 20,
			tabs: [
				{ value: 'all', label: '全部' },
				{ value: 'pending', label: '待评估' },
				{ value: 'done', label: '已评估' }
			],
			currentTab: 'all',
			keyword: '',
			list: [],
			loading: false,
			showFilter: false,
			scrollHeight: 0
		}
	},
	onLoad() {
		const sysInfo = uni.getSystemInfoSync()
		this.statusBarHeight = sysInfo.statusBarHeight || 20
		// 兜底高度，onReady 精确测量覆盖
		this.scrollHeight = sysInfo.windowHeight - 300
		this.loadList()
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		goBack() {
			uni.$goHome()
		},
		switchTab(val) {
			if (this.currentTab === val) return
			this.currentTab = val
			this.loadList()
		},
		async loadList() {
			this.loading = true
			try {
				const res = await getAssessmentList({
					tab: this.currentTab,
					keyword: this.keyword
				})
				this.list = Array.isArray(res) ? res : []
			} catch (e) {
				console.error('loadList error', e)
			}
			this.loading = false
		},
		goDetail(item) {
			uni.navigateTo({
				url: '/pages/assessment/assessment-detail?elderlyId=' + item.elderlyId +
					'&elderlyName=' + encodeURIComponent(item.elderlyName || '')
			})
		},
		onAssess() {
			uni.showToast({ title: '请选择老人进行评估', icon: 'none' })
		},
		resolveUrl(url) {
			if (!url) return ''
			if (url.startsWith('http')) return url
			return 'http://localhost:8080/api' + url
		},
		// 精确测量头部 + Tab + 搜索栏 + 底栏高度，给滚动区设定占满整屏的像素高度
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.select('.seg-tabs').boundingClientRect()
				.select('.search-wrap').boundingClientRect()
				.select('.bottom-bar').boundingClientRect()
				.exec(res => {
					const [hero, tab, search, bottom] = res
					const used = (hero && hero.height || 0) + (tab && tab.height || 0) +
						(search && search.height || 0) + (bottom && bottom.height || 0)
					if (hero && hero.height > 0) {
						this.scrollHeight = sysInfo.windowHeight - used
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
	overflow: hidden;
}

.search-wrap {
	padding: 16rpx 24rpx;
	background: #fff;
	flex-shrink: 0;
}
.search-input {
	height: 72rpx;
	background: #F5F6F8;
	border-radius: 36rpx;
	padding: 0 28rpx;
	font-size: 28rpx;
}
.search-ph { color: #BBB; }

.list-scroll {
	padding: 20rpx 24rpx 24rpx;
	box-sizing: border-box;
}

.empty-wrap {
	display: flex;
	justify-content: center;
	padding-top: 200rpx;
}
.empty-text { color: #999; font-size: 28rpx; }

.bottom-bar {
	padding: 16rpx 32rpx;
	background: #fff;
	border-top: 1rpx solid #EEE;
	padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
	flex-shrink: 0;
}
.submit-btn {
	height: 88rpx;
	line-height: 88rpx;
	text-align: center;
	background: linear-gradient(135deg, #35CEA6, #2BB673);
	color: #fff;
	font-size: 32rpx;
	font-weight: 600;
	border-radius: 44rpx;
}
</style>
