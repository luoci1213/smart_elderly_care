<template>
	<view class="page">
		<app-header title="潜在客户" @back="goBack" />

		<segment-tabs :tabs="tabs" :value="currentTab" @change="switchTab" />

		<!-- 列表 -->
		<scroll-view scroll-y class="list-area" :style="{ height: scrollHeight + 'px' }">
			<view v-if="list.length === 0" class="empty-state">
				<text class="empty-text">暂无数据</text>
			</view>
			<app-card
				v-for="(item, index) in list"
				:key="index"
				:avatar-text="item.elderlyName ? item.elderlyName[0] : '客'"
				icon-bg="#2BB673"
			>
				<view class="pc-header">
					<text class="pc-name">{{ item.elderlyName }}</text>
					<text class="pc-tag" :class="'pc-' + item.status">{{ statusMap[item.status] || item.status }}</text>
				</view>
				<view class="pc-row"><text class="pc-label">身份证号：</text><text class="pc-value">{{ item.gender || '--' }}</text></view>
				<view class="pc-row"><text class="pc-label">来源渠道：</text><text class="pc-value">{{ item.idCardNo || '--' }}</text></view>
				<view class="pc-row"><text class="pc-label">创建日期：</text><text class="pc-value">{{ item.createTime || '--' }}</text></view>
				<view class="pc-ops">
					<text class="pc-op edit" @click.stop="goEdit(item)">编辑</text>
					<text class="pc-op del" @click.stop="doDelete(item)">删除</text>
				</view>
			</app-card>
		</scroll-view>

		<app-fab @click="goCreate" />
	</view>
</template>

<script>
import { getPotentialList, deletePotential } from '../../api/potential'
import { appStore } from '../../utils/store'

const tabs = [
	{ value: 'all', label: '全部' },
	{ value: 'POTENTIAL', label: '未签约' },
	{ value: 'RESERVED', label: '预定中' },
	{ value: 'ADMITTED', label: '已入院' }
]

const statusMap = {
	POTENTIAL: '未签约',
	RESERVED: '预定中',
	ADMITTED: '已入院'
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
		goCreate() {
			uni.navigateTo({ url: '/pages/potential/potential-form' })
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
				const res = await getPotentialList(params)
				const data = res && (res.records || res.list || [])
				this.list = Array.isArray(data) ? data : []
			} catch (e) {
				console.error('loadList error', e)
			}
		},
		goEdit(item) {
			uni.navigateTo({ url: '/pages/potential/potential-form?id=' + item.id })
		},
		doDelete(item) {
			uni.showModal({
				title: '确认删除',
				content: `确定要删除「${item.elderlyName}」吗？`,
				success: async (res) => {
					if (res.confirm) {
						await deletePotential(item.id)
						uni.showToast({ title: '已删除', icon: 'success' })
						this.loadList()
					}
				}
			})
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
.list-area { padding: 20rpx 24rpx 140rpx; box-sizing: border-box; }

.pc-header {
	display: flex; justify-content: space-between; align-items: flex-start;
	margin-bottom: 14rpx;
}
.pc-name { font-size: 30rpx; font-weight: 600; color: #1F2937; }

/* 状态标签 */
.pc-tag {
	padding: 4rpx 16rpx; border-radius: 8rpx; font-size: 22rpx;
	border: 1rpx solid; white-space: nowrap; flex-shrink: 0; margin-left: 12rpx;
}
.pc-POTENTIAL { color: #FF9F43; border-color: #FF9F43; background: #FFF6EB; }
.pc-RESERVED { color: #3B82F6; border-color: #3B82F6; background: #EAF1FE; }
.pc-ADMITTED { color: #2BB673; border-color: #2BB673; background: #EAF8F0; }

.pc-row { display: flex; margin-bottom: 10rpx; }
.pc-row:last-of-type { margin-bottom: 0; }
.pc-label { font-size: 26rpx; color: #8A94A6; white-space: nowrap; margin-right: 8rpx; }
.pc-value { font-size: 26rpx; color: #5A6675; word-break: break-all; }

/* 操作按钮 */
.pc-ops {
	display: flex; justify-content: flex-end; gap: 32rpx;
	margin-top: 16rpx; padding-top: 16rpx; border-top: 1rpx solid #f0f0f0;
}
.pc-op { font-size: 26rpx; padding: 6rpx 20rpx; border-radius: 8rpx; }
.pc-op.edit { color: #2BB673; background: #EAF8F0; }
.pc-op.del { color: #FF5A5A; background: #FFF0F0; }

.empty-state { display: flex; justify-content: center; align-items: center; padding: 120rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
</style>
