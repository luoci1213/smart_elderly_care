<template>
	<view class="page">
		<app-header title="行政查房" @back="goBack" />

		<!-- 列表 -->
		<scroll-view scroll-y class="list-area" :style="{ height: scrollHeight + 'px' }">
			<view v-if="list.length === 0" class="empty-state">
				<text class="empty-text">暂无查房记录</text>
			</view>
			<app-card
				v-for="(item, index) in list"
				:key="index"
				:avatar-text="item.inspector ? item.inspector[0] : '查'"
				icon-bg="#2BB673"
				:title="item.inspector || '--'"
				:rows="[{ label: '查房时间', value: item.inspectDate || '--' }]"
			/>
		</scroll-view>

		<!-- 新增按钮 -->
		<app-fab @click="goCreate" />
	</view>
</template>

<script>
import { getInspectList } from '../../api/admin-inspect'
import { appStore } from '../../utils/store'

export default {
	data() {
		return {
			statusBarHeight: 20,
			list: [],
			scrollHeight: 0
		}
	},
	onLoad() {
		const sysInfo = uni.getSystemInfoSync()
		this.statusBarHeight = sysInfo.statusBarHeight || 20
		this.scrollHeight = sysInfo.windowHeight - 100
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
			uni.navigateTo({ url: '/pages/admin-inspect/admin-inspect-form' })
		},
		async loadList() {
			try {
				const res = await getInspectList({ pageNum: 1, pageSize: 100 })
				const data = res && (res.records || res.list || [])
				this.list = Array.isArray(data) ? data : []
			} catch (e) {
				console.error('loadList error', e)
			}
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.exec(res => {
					const hero = res[0]
					if (hero && hero.height > 0) {
						this.scrollHeight = sysInfo.windowHeight - hero.height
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

.empty-state { display: flex; justify-content: center; align-items: center; padding: 120rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
</style>
