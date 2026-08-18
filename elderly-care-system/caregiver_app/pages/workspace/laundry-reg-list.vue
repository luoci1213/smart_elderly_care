<template>
	<view class="page">
		<app-header title="错衣登记" @back="goBack" />

		<scroll-view
			class="list-scroll"
			scroll-y
			:style="{ height: scrollHeight + 'px' }"
			:refresher-enabled="true"
			:refresher-triggered="refreshing"
			refresher-default-style="black"
			@refresherrefresh="onRefresh"
		>
			<view class="reg-card" v-for="(item, index) in list" :key="index" @click="goDetail(item)">
				<view class="card-head">
					<text class="card-title">{{ item.title }}</text>
					<view class="type-tag" :class="item.type === 'MISSING_CLOTH' ? 'type-missing' : 'type-wrong'">
						{{ item.type === 'MISSING_CLOTH' ? '缺衣' : '错衣' }}
					</view>
				</view>
				<text class="card-desc">{{ item.description }}</text>
				<view class="card-imgs" v-if="getImages(item).length">
					<image
						v-for="(img, i) in getImages(item).slice(0, 2)"
						:key="i"
						class="card-img"
						:src="resolveUrl(img)"
						mode="aspectFill"
					/>
				</view>
				<view class="card-foot">
					<view class="radio-dot"></view>
					<text class="foot-name">{{ item.reporterName }}</text>
					<text class="foot-time">{{ formatTime(item.createdAt) }}</text>
				</view>
			</view>

			<view class="empty-wrap" v-if="!loading && list.length === 0">
				<text class="empty-text">暂无登记记录</text>
			</view>
			<view style="height: 200rpx"></view>
		</scroll-view>

		<app-fab @click="goCreate" />
	</view>
</template>

<script>
import { getLaundryRegList } from '../../api/workspace'
import { BASE_URL } from '../../utils/config'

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
				const res = await getLaundryRegList({})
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
		getImages(item) {
			try {
				return JSON.parse(item.images || '[]')
			} catch (e) {
				return []
			}
		},
		goDetail(item) {
			// 列表卡片点击进入详情（详情复用登记表单只读展示）
			uni.navigateTo({ url: `/pages/workspace/laundry-reg-form?id=${item.id}` })
		},
		goCreate() {
			uni.navigateTo({ url: '/pages/workspace/laundry-reg-form' })
		},
		goBack() {
			uni.$goHome()
		},
		resolveUrl(url) {
			if (!url) return ''
			if (url.startsWith('http')) return url
			return BASE_URL + url
		},
		formatTime(t) {
			if (!t) return '--'
			return String(t).replace('T', ' ').slice(0, 16)
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			const q = uni.createSelectorQuery().in(this)
			q.select('.app-header').boundingClientRect()
			q.exec(res => {
				const h = res[0] ? res[0].height : 100
				this.scrollHeight = sysInfo.windowHeight - h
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
.list-scroll { width: 100%; padding: 24rpx; box-sizing: border-box; }
.reg-card {
	background: #fff;
	border-radius: 24rpx;
	padding: 28rpx;
	margin-bottom: 20rpx;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}
.card-head {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 14rpx;
}
.card-title { font-size: 30rpx; font-weight: 600; color: #1F2937; flex: 1; margin-right: 16rpx; }
.type-tag {
	font-size: 22rpx;
	padding: 4rpx 16rpx;
	border-radius: 8rpx;
	flex-shrink: 0;
}
.type-wrong { background: #FFF3E0; color: #E67E22; border: 1rpx solid #FFCC80; }
.type-missing { background: #E8F1FE; color: #3B82F6; border: 1rpx solid #BFD6FB; }
.card-desc {
	display: block;
	font-size: 26rpx;
	color: #5A6675;
	line-height: 1.6;
	margin-bottom: 16rpx;
}
.card-imgs { display: flex; gap: 16rpx; margin-bottom: 16rpx; }
.card-img {
	width: 160rpx;
	height: 160rpx;
	border-radius: 14rpx;
	background: #F2F5F3;
}
.card-foot {
	display: flex;
	align-items: center;
	padding-top: 16rpx;
	border-top: 1rpx solid #F2F5F3;
}
.radio-dot {
	width: 22rpx;
	height: 22rpx;
	border-radius: 50%;
	border: 4rpx solid #2BB673;
	margin-right: 14rpx;
	flex-shrink: 0;
}
.foot-name { font-size: 25rpx; color: #8A94A6; }
.foot-time { font-size: 25rpx; color: #B8C0CC; margin-left: auto; }
.empty-wrap { display: flex; justify-content: center; padding-top: 200rpx; }
.empty-text { font-size: 28rpx; color: #AAA; }
</style>
