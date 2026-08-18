<template>
	<view class="page">
		<app-header title="投诉建议" @back="goBack" />

		<segment-tabs :tabs="tabs" :value="currentTab" @change="switchTab" />

		<!-- 列表 -->
		<scroll-view scroll-y class="list-area" :style="{ height: scrollHeight + 'px' }">
			<view v-if="list.length === 0" class="empty-state">
				<text class="empty-text">暂无数据</text>
			</view>
			<app-card
				v-for="(item, index) in list"
				:key="index"
				:avatar-text="item.submitterName ? item.submitterName[0] : '投'"
				icon-bg="#2BB673"
				@click="goDetail(item)"
			>
				<view class="cm-header">
					<text class="cm-name">{{ item.title }}</text>
					<text class="cm-tag" :class="'cm-' + item.status">{{ statusMap[item.status] || item.status }}</text>
				</view>
				<view class="cm-row"><text class="cm-label">反馈渠道：</text><text class="cm-value">{{ item.channel || '--' }}</text></view>
				<view class="cm-row"><text class="cm-label">投诉建议人：</text><text class="cm-value">{{ item.submitterName || '--' }}</text></view>
				<view class="cm-row"><text class="cm-label">提交时间：</text><text class="cm-value">{{ item.createdAt || '--' }}</text></view>
				<view class="cm-row"><text class="cm-label">处理人：</text><text class="cm-value">{{ item.handlerName || '—' }}</text></view>
				<view v-if="item.status === 'PENDING'" class="cm-action">
					<text class="cm-handle" @click.stop="doResolve(item)">标记已处理</text>
				</view>
			</app-card>
		</scroll-view>
	</view>
</template>

<script>
import { getComplaintList, updateComplaint } from '../../api/complaint'
import { appStore } from '../../utils/store'

const tabs = [
	{ value: 'all', label: '全部' },
	{ value: 'PENDING', label: '待处理' },
	{ value: 'RESOLVED', label: '已处理' }
]

const statusMap = {
	PENDING: '待处理',
	RESOLVED: '已处理',
	REJECTED: '已拒绝'
}

export default {
	data() {
		return {
			statusBarHeight: 20,
			tabs,
			currentTab: 'all',
			list: [],
			statusMap,
			pageNum: 1,
			pageSize: 50,
			scrollHeight: 0
		}
	},
	onLoad() {
		const sysInfo = uni.getSystemInfoSync()
		this.statusBarHeight = sysInfo.statusBarHeight || 20
		this.scrollHeight = sysInfo.windowHeight - 200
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
			this.currentTab = val
			this.pageNum = 1
			this.list = []
			this.loadList()
		},
		async loadList() {
			try {
				const params = { pageNum: this.pageNum, pageSize: this.pageSize }
				if (this.currentTab !== 'all') params.status = this.currentTab
				const res = await getComplaintList(params)
				const data = res && (res.records || [])
				this.list = Array.isArray(data) ? data : []
			} catch (e) {
				console.error('loadList error', e)
			}
		},
		goDetail(item) {
			uni.navigateTo({ url: '/pages/complaint/complaint-detail?id=' + item.id })
		},
		async doResolve(item) {
			try {
				await updateComplaint(item.id, { status: 'RESOLVED', handlerName: (appStore.currentUser || {}).name || '管理员' })
				uni.showToast({ title: '已标记为已处理', icon: 'success' })
				this.loadList()
			} catch (e) {
				uni.showToast({ title: '操作失败', icon: 'none' })
			}
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.select('.seg-tabs').boundingClientRect()
				.exec(res => {
					const [hero, tab] = res
					const used = (hero && hero.height || 0) + (tab && tab.height || 0)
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
.page { display: flex; flex-direction: column; height: 100vh; background: #F3F7F5; overflow: hidden; box-sizing: border-box; }

/* 列表 */
.list-area { padding: 20rpx 24rpx 40rpx; box-sizing: border-box; }

.cm-header {
	display: flex; justify-content: space-between; align-items: flex-start;
	margin-bottom: 14rpx;
}
.cm-name { font-size: 30rpx; font-weight: 600; color: #1F2937; flex: 1; margin-right: 12rpx; }

/* 状态标签 */
.cm-tag {
	padding: 4rpx 16rpx; border-radius: 8rpx; font-size: 22rpx;
	border: 1rpx solid; white-space: nowrap; flex-shrink: 0;
}
.cm-PENDING { color: #FF9F43; border-color: #FF9F43; background: #FFF6EB; }
.cm-RESOLVED { color: #2BB673; border-color: #2BB673; background: #EAF8F0; }
.cm-REJECTED { color: #FF5A5A; border-color: #FF5A5A; background: #FFF0F0; }

.cm-row { display: flex; margin-bottom: 10rpx; }
.cm-row:last-of-type { margin-bottom: 0; }
.cm-label { font-size: 26rpx; color: #8A94A6; white-space: nowrap; margin-right: 8rpx; }
.cm-value { font-size: 26rpx; color: #5A6675; word-break: break-all; flex: 1; }

/* 操作按钮 */
.cm-action {
	display: flex; justify-content: center; margin-top: 16rpx;
	padding-top: 16rpx; border-top: 1rpx solid #f5f5f5;
}
.cm-handle {
	font-size: 26rpx; color: #2BB673; padding: 8rpx 32rpx;
	border: 1rpx solid #2BB673; border-radius: 20rpx;
}

.empty-state { display: flex; justify-content: center; align-items: center; padding: 120rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
</style>
