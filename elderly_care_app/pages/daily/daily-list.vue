<template>
	<view class="page">
		<app-header title="老人日常记录" @back="goBack" />

		<!-- 分类 Tab -->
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

		<!-- 记录列表 -->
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
				:icon="item.avatarUrl ? resolveUrl(item.avatarUrl) : ''"
				:avatar-text="item.elderlyName ? item.elderlyName[0] : '老'"
				icon-bg="#2BB673"
				:title="item.elderlyName || '--'"
				:desc="'楼层 ' + (item.floorNo || '—') + ' · 床位 ' + (item.bedNo || '—')"
				:rows="cardRows(item)"
				:tag="recordTypeLabel(item.recordType)"
				tag-type="success"
				show-arrow
				@click="goDetail(item)"
			/>

			<view class="empty-wrap" v-if="!loading && list.length === 0">
				<text class="empty-text">暂无记录</text>
			</view>

			<view style="height: 180rpx"></view>
		</scroll-view>

		<!-- 右下角新增按钮 -->
		<app-fab @click="goRecord" />
	</view>
</template>

<script>
import { getDailyRecordList } from '../../api/daily'

export default {
	data() {
		return {
			list: [],
			loading: false,
			refreshing: false,
			scrollHeight: 0,
			keyword: '',
			currentTab: 'all',
			tabs: [
				{ value: 'all', label: '全部' },
				{ value: 'diet', label: '饮食' },
				{ value: 'sleep', label: '睡眠' },
				{ value: 'activity', label: '活动' },
				{ value: 'mood', label: '情绪' },
				{ value: 'bowel', label: '排便' },
				{ value: 'hygiene', label: '卫生' }
			],
			typeLabelMap: {
				diet: '饮食',
				sleep: '睡眠',
				activity: '活动',
				mood: '情绪',
				bowel: '排便',
				hygiene: '卫生'
			}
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
				const params = { keyword: this.keyword }
				if (this.currentTab !== 'all') {
					params.recordType = this.currentTab
				}
				const res = await getDailyRecordList(params)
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
		switchTab(val) {
			this.currentTab = val
			this.loadList()
		},
		cardRows(item) {
			const rows = []
			rows.push({ label: '记录类型：', value: this.recordTypeLabel(item.recordType) })
			if (item.content) {
				rows.push({ label: '记录内容：', value: item.content.length > 20 ? item.content.substring(0, 20) + '...' : item.content })
			}
			if (item.createTime) {
				rows.push({ label: '记录时间：', value: formatTime(item.createTime) })
			}
			rows.push({ label: '记录人：', value: item.operatorName || '--' })
			return rows
		},
		recordTypeLabel(type) {
			return this.typeLabelMap[type] || type || '其他'
		},
		goDetail(item) {
			uni.navigateTo({
				url: '/pages/daily/daily-detail?id=' + item.id
			})
		},
		goRecord() {
			uni.navigateTo({
				url: '/pages/daily/daily-record'
			})
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.select('.segment-tabs').boundingClientRect()
				.select('.search-wrap').boundingClientRect()
				.exec(res => {
					let offset = 0
					if (res[0]) offset += res[0].height
					if (res[1]) offset += res[1].height
					if (res[2]) offset += res[2].height
					if (offset > 0) {
						this.scrollHeight = sysInfo.windowHeight - offset
					} else {
						setTimeout(() => this.measureScrollHeight(), 200)
					}
				})
		},
		resolveUrl(url) {
			if (!url) return ''
			if (url.startsWith('http')) return url
			return 'http://localhost:8080/api' + url
		},
		goBack() {
			uni.$goHome()
		}
	},
	onBackPress() {
		this.goBack()
		return true
	}
}

function formatTime(dt) {
	if (!dt) return ''
	return dt.replace('T', ' ').substring(0, 16)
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

.search-wrap {
	flex-shrink: 0;
	padding: 16rpx 24rpx;
	background: #fff;
}

.search-input {
	height: 72rpx;
	background: #F5F6F8;
	border-radius: 36rpx;
	padding: 0 32rpx;
	font-size: 28rpx;
	color: #333;
	box-sizing: border-box;
}

.search-ph { color: #BBB; }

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

.empty-text {
	font-size: 28rpx;
	color: #AAA;
}
</style>
