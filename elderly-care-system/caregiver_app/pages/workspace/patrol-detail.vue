<template>
	<view class="page">
		<app-header title="巡查上报详情" @back="goBack" />

		<scroll-view class="detail-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">
			<view class="info-card">
				<view class="info-row">
					<text class="info-label">巡查地址</text>
					<text class="info-value">{{ detail.patrolLocation || '--' }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">巡查上报时间</text>
					<text class="info-value">{{ formatTime(detail.patrolTime) }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">上报人</text>
					<text class="info-value">{{ detail.reporterName || '--' }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">巡查结果</text>
					<view class="status-tag" :class="detail.status === 'ABNORMAL' ? 'tag-abnormal' : 'tag-normal'">
						{{ detail.status === 'ABNORMAL' ? '异常' : '正常' }}
					</view>
				</view>
				<view class="info-row col">
					<text class="info-label">结果记录</text>
					<text class="info-value block">{{ detail.remark || '无' }}</text>
				</view>
			</view>

			<view class="info-card" v-if="images.length">
				<text class="card-title">现场图片</text>
				<view class="img-grid">
					<image
						v-for="(img, i) in images"
						:key="i"
						class="img"
						:src="resolveUrl(img)"
						mode="aspectFill"
						@click="previewImage(i)"
					/>
				</view>
			</view>

			<view style="height: 60rpx"></view>
		</scroll-view>
	</view>
</template>

<script>
import { getNightPatrolDetail } from '../../api/workspace'
import { BASE_URL } from '../../utils/config'

export default {
	data() {
		return {
			scrollHeight: 400,
			detail: {},
			images: []
		}
	},
	onLoad(options) {
		if (options.id) this.loadDetail(options.id)
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		async loadDetail(id) {
			try {
				const res = await getNightPatrolDetail(id)
				this.detail = res || {}
				try {
					this.images = JSON.parse(this.detail.images || '[]')
				} catch (e) {
					this.images = []
				}
			} catch (e) {
				console.error('loadDetail error', e)
			}
		},
		formatTime(t) {
			if (!t) return '--'
			return String(t).replace('T', ' ').slice(0, 16)
		},
		resolveUrl(url) {
			if (!url) return ''
			if (url.startsWith('http')) return url
			return BASE_URL + url
		},
		previewImage(i) {
			const urls = this.images.map(p => this.resolveUrl(p))
			uni.previewImage({ current: urls[i], urls })
		},
		goBack() {
			uni.reLaunch({ url: '/pages/workspace/night-patrol' })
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
.detail-scroll { width: 100%; padding: 24rpx; box-sizing: border-box; }
.info-card {
	background: #fff;
	border-radius: 24rpx;
	padding: 28rpx;
	margin-bottom: 20rpx;
}
.card-title {
	display: block;
	font-size: 28rpx;
	font-weight: 600;
	color: #1F2937;
	margin-bottom: 20rpx;
}
.info-row {
	display: flex;
	align-items: center;
	padding: 16rpx 0;
	border-bottom: 1rpx solid #F2F5F3;
}
.info-row:last-child { border-bottom: none; }
.info-row.col { flex-direction: column; align-items: flex-start; }
.info-label {
	width: 200rpx;
	font-size: 27rpx;
	color: #8A94A6;
	flex-shrink: 0;
}
.info-value { font-size: 27rpx; color: #1F2937; flex: 1; }
.info-value.block { margin-top: 12rpx; line-height: 1.6; }
.status-tag {
	font-size: 22rpx;
	padding: 4rpx 16rpx;
	border-radius: 8rpx;
}
.tag-normal { background: #E8F9F3; color: #22a864; border: 1rpx solid #B8EDD7; }
.tag-abnormal { background: #FFF3E0; color: #E67E22; border: 1rpx solid #FFCC80; }
.img-grid { display: flex; flex-wrap: wrap; gap: 16rpx; margin-top: 8rpx; }
.img {
	width: 200rpx;
	height: 200rpx;
	border-radius: 16rpx;
	background: #F2F5F3;
}
</style>
