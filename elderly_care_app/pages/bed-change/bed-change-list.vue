<template>
	<view class="page">
		<!-- 渐变头部 -->
		<app-header title="床位更换审批" @back="goBack" />

		<!-- Tab栏 -->
		<segment-tabs :tabs="tabs" :value="currentTab" @change="switchTab" />

		<!-- 列表 -->
		<scroll-view scroll-y class="list-area" :style="{ height: scrollHeight + 'px' }">
			<view v-if="list.length === 0" class="empty-state">
				<text class="empty-text">暂无数据</text>
			</view>

			<app-card
				v-for="(item, index) in list"
				:key="index"
				:title="item.elderlyName || '--'"
				:tag="statusText(item.status)"
				:tag-type="statusTagType(item.status)"
				:rows="[
					{ label: '身份证号', value: item.idCard || '--' },
					{ label: '原床位', value: item.originalBed || item.fromBedId || '--' },
					{ label: '变更床位', value: item.targetBed || item.toBedId || '--' },
					{ label: '申请人', value: item.applicantName || item.handlerName || '--' },
					{ label: '创建日期', value: formatDate(item.createdAt || item.created_at) }
				]"
				@click="goDetail(item)"
			/>
		</scroll-view>
	</view>
</template>

<script>
import { getBedChangeList, approveBedChange, rejectBedChange } from '../../api/bed-change'
import { appStore } from '../../utils/store'

export default {
	data() {
		return {
			statusBarHeight: 20,
			currentTab: 0,
			tabs: [
				{ label: '全部', value: 0 },
				{ label: '待审批', value: 1 },
				{ label: '审批通过', value: 2 },
				{ label: '审批拒绝', value: 3 }
			],
			list: [],
			pageNum: 1,
			pageSize: 20,
			scrollHeight: 0
		}
	},
	onLoad() {
		const sysInfo = uni.getSystemInfoSync()
		this.statusBarHeight = sysInfo.statusBarHeight || 20
		// 兜底：头部 + Tab 约 150；onReady 精确测量会覆盖
		this.scrollHeight = sysInfo.windowHeight - 150
		this.loadList()
	},
	onReady() {
		this.measureScrollHeight()
	},
	onPullDownRefresh() {
		this.pageNum = 1
		this.list = []
		this.loadList()
	},
	methods: {
		switchTab(idx) {
			this.currentTab = idx
			this.pageNum = 1
			this.list = []
			this.loadList()
		},
		async loadList() {
			try {
				const statusMap = [null, '0', '1', '2']
				const params = {
					orgId: 1,
					pageNum: this.pageNum,
					pageSize: this.pageSize,
					status: statusMap[this.currentTab]
				}
				const res = await getBedChangeList(params)
				const data = res && (res.records || res.list)
				const arr = Array.isArray(data) ? data : (Array.isArray(res) ? res : [])
				if (this.pageNum === 1) {
					this.list = arr
				} else {
					this.list = this.list.concat(arr)
				}
			} catch (e) {
				console.error('loadList error', e)
			} finally {
				uni.stopPullDownRefresh()
			}
		},
		goDetail(item) {
			uni.navigateTo({
				url: '/pages/bed-change/bed-change-detail?id=' + (item.transfer_id || item.changeId || item.id)
			})
		},
		goBack() {
			uni.reLaunch({ url: '/pages/index/index' })
		},
		statusText(s) {
			if (s === 0 || s === 'PENDING') return '待审批'
			if (s === 1 || s === 'APPROVED') return '审批通过'
			return '审批拒绝'
		},
		statusClass(s) {
			if (s === 0 || s === 'PENDING') return 'tag-pending'
			if (s === 1 || s === 'APPROVED') return 'tag-approved'
			return 'tag-rejected'
		},
		statusTagType(s) {
			if (s === 0 || s === 'PENDING') return 'warning'
			if (s === 1 || s === 'APPROVED') return 'success'
			return 'danger'
		},
		formatDate(d) {
			if (!d) return '--'
			return String(d).substring(0, 16).replace('T', ' ')
		},
		// 精确测量头部 + Tab 栏高度，给滚动区设定占满整屏的像素高度（消除底部灰底）
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.select('.seg-tabs').boundingClientRect()
				.exec(res => {
					const header = (res[0] && res[0].height) || 0
					const tabs = (res[1] && res[1].height) || 0
					if (header > 0) {
						this.scrollHeight = sysInfo.windowHeight - header - tabs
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
	overflow: hidden;
}

.list-area {
	padding: 24rpx;
	box-sizing: border-box;
}

.empty-state { display: flex; justify-content: center; padding-top: 200rpx; }
.empty-text { font-size: 28rpx; color: #999; }
</style>
