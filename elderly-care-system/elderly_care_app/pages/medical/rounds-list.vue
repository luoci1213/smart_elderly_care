<template>
	<view class="page">
		<!-- 导航栏 -->
		<app-header title="医生查房" @back="goBack" />

		<!-- 列表区域 -->
		<scroll-view
			class="list-scroll"
			scroll-y
			:style="{ height: scrollHeight + 'px' }"
			:refresher-enabled="true"
			:refresher-triggered="refreshing"
			refresher-default-style="black"
			@refresherrefresh="onRefresh"
		>
			<!-- 查房记录卡片 -->
			<app-card
				v-for="(item, index) in list"
				:key="index"
				:title="item.elderlyName || '未知老人'"
				:tag="item.doctorAdvice ? '异常' : '正常'"
				:tag-type="item.doctorAdvice ? 'abnormal' : 'normal'"
				:rows="[{ label: '查房时间：', value: item.recordTime }, { label: '查房人：', value: item.operatorName }]"
				@click="goDetail(item)"
			/>

			<!-- 空状态 -->
			<view class="empty-wrap" v-if="!loading && list.length === 0">
				<text class="empty-text">暂无查房记录</text>
			</view>

			<!-- 底部留白 -->
			<view style="height: 180rpx"></view>
		</scroll-view>

		<!-- 右下角新增按钮 -->
		<app-fab @click="goCreate" />
	</view>
</template>

<script>
import { getRoundsList } from '../../api/medical'

export default {
	data() {
		return {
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
				const res = await getRoundsList({})
				this.list = Array.isArray(res) ? res : []
			} catch (e) {
				console.error('loadList error', e)
				this.list = []
			}
			this.loading = false
		},
		onRefresh() {
			this.refreshing = true
			this.loadList().then(() => {
				this.refreshing = false
			})
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.exec(res => {
					const header = (res[0] && res[0].height) || 0
					if (header > 0) {
						this.scrollHeight = sysInfo.windowHeight - header
					} else {
						setTimeout(() => this.measureScrollHeight(), 200)
					}
				})
		},
		goDetail(item) {
			uni.navigateTo({
				url: `/pages/medical/rounds-detail?id=${item.id}&elderlyId=${item.elderlyId}&elderlyName=${encodeURIComponent(item.elderlyName || '')}`
			})
		},
		goCreate() {
			uni.navigateTo({ url: '/pages/medical/rounds-create' })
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
</script>

<style scoped>
.page {
	display: flex;
	flex-direction: column;
	height: 100vh;
	background: #F3F7F5;
	box-sizing: border-box;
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

.empty-text {
	font-size: 28rpx;
	color: #AAA;
}
</style>
