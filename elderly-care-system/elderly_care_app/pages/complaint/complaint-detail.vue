<template>
	<view class="page">
		<app-header title="投诉建议详情" @back="goBack" />

		<!-- 内容 -->
		<scroll-view scroll-y class="content-area" :style="{ height: scrollHeight + 'px' }">
			<!-- 投诉建议信息 -->
			<view class="section">
				<view class="section-title">投诉建议信息</view>

				<view class="info-row"><text class="label">标题：</text><text class="value">{{ info.title || '--' }}</text></view>
				<view class="info-row"><text class="label">状态：</text><text class="value">{{ statusMap[info.status] || info.status || '--' }}</text></view>
				<view class="info-row"><text class="label">投诉反馈渠道：</text><text class="value">{{ info.channel || '--' }}</text></view>
				<view class="info-row"><text class="label">投诉人：</text><text class="value">{{ info.submitterName || '--' }}</text></view>
				<view class="info-row"><text class="label">投诉时间：</text><text class="value">{{ info.createdAt || '--' }}</text></view>
				<view class="info-row"><text class="label">关联老人：</text><text class="value">{{ info.elderlyName || '--' }}</text></view>

				<view class="content-block">
					<text class="label block-label">投诉建议内容：</text>
					<text class="content-text">{{ info.content || '--' }}</text>
					<!-- 真实图片 -->
					<view class="image-grid" v-if="imageList.length > 0">
						<view v-for="(img, idx) in imageList" :key="idx" class="image-placeholder" @click="previewImage(idx)">
							<image :src="resolveUrl(img)" mode="aspectFill" class="thumb-img" />
						</view>
					</view>
				</view>
			</view>

			<!-- 处理日志 -->
			<view class="section">
				<view class="section-title">处理日志</view>

				<view v-if="logs.length === 0" class="no-log">
					<text class="no-log-text">暂无处理记录</text>
				</view>

				<view v-for="(log, idx) in logs" :key="idx" class="log-item">
					<view class="log-line">
						<!-- 头像 -->
						<view class="avatar-circle">
							<text class="avatar-text">{{ (log.handlerName || '管').charAt(0) }}</text>
							<view v-if="idx < logs.length - 1" class="line-down"></view>
						</view>
						<!-- 内容 -->
						<view class="log-body">
							<text class="log-time">{{ log.time || '--' }}</text>
							<text class="log-content">{{ log.content || '--' }}</text>
						</view>
					</view>
				</view>
			</view>
		</scroll-view>
	</view>
</template>

<script>
import { getComplaintList, updateComplaint } from '../../api/complaint'
import { appStore } from '../../utils/store'

const statusMap = {
	PENDING: '待处理',
	RESOLVED: '已处理',
	REJECTED: '已拒绝'
}

export default {
	data() {
		return {
			statusBarHeight: 20,
			scrollHeight: 400,
			recordId: null,
			info: {},
			statusMap,
			logs: []
		}
	},
	computed: {
		imageList() {
			const imgs = this.info.images
			if (!imgs) return []
			try {
				const parsed = typeof imgs === 'string' ? JSON.parse(imgs) : imgs
				return Array.isArray(parsed) ? parsed : []
			} catch (e) {
				return []
			}
		}
	},
	onLoad(options) {
		if (options && options.id) {
			this.recordId = options.id
			this.loadDetail()
		}
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		goBack() {
			uni.reLaunch({ url: '/pages/complaint/complaint-list' })
		},
		async loadDetail() {
			try {
				// 用列表接口获取单条详情（后端无单独detail接口）
				const res = await getComplaintList({ pageNum: 1, pageSize: 200 })
				const records = res && (res.records || [])
				const item = records.find(r => Number(r.id) === Number(this.recordId))
				if (item) {
					this.info = item
					this.buildLogs(item)
				}
			} catch (e) {
				console.error('loadDetail error', e)
			}
		},
		buildLogs(item) {
			this.logs = []
			// 创建日志
			if (item.createdAt) {
				this.logs.push({
					handlerName: item.submitterName || '用户',
					time: item.createdAt,
					content: `${item.submitterName || '用户'}创建了投诉建议`
				})
			}
			// 处理日志
			if (item.status === 'RESOLVED' || item.status === 'REJECTED') {
				this.logs.push({
					handlerName: item.handlerName || '管理员',
					time: item.handledAt || item.createdAt,
					content: item.handleResult || item.replyContent || `已${statusMap[item.status]}`
				})
			}
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			const query = uni.createSelectorQuery().in(this)
			query.select('.app-header').boundingClientRect()
			query.exec(res => {
				const h = res[0] ? res[0].height : 100
				this.scrollHeight = sysInfo.windowHeight - h
			})
		},
		resolveUrl(url) {
			if (!url) return ''
			if (url.startsWith('http')) return url
			return 'http://localhost:8080/api' + url
		},
		previewImage(idx) {
			const urls = this.imageList.map(img => this.resolveUrl(img))
			uni.previewImage({ urls, current: idx })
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
	box-sizing: border-box;
}

/* 内容 */
.content-area { width: 100%; box-sizing: border-box; }

.section { margin: 20rpx 24rpx; background: #ffffff; border-radius: 24rpx; padding: 8rpx 28rpx; box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05); }
.section-title { font-size: 28rpx; font-weight: 600; color: #1f2937; margin-bottom: 8rpx; padding-top: 16rpx; }

.info-row { display: flex; align-items: center; padding: 18rpx 0; border-bottom: 1rpx solid #f0f4f1; }
.info-row:last-child { border-bottom: none; }
.label { font-size: 28rpx; color: #5a6675; white-space: nowrap; margin-right: 12rpx; min-width: 160rpx; flex-shrink: 0; }
.value { font-size: 28rpx; color: #1f2937; word-break: break-all; flex: 1; }

/* 内容块 */
.content-block { margin-top: 18rpx; padding-bottom: 12rpx; }
.block-label { font-size: 28rpx; color: #5a6675; display: block; margin-bottom: 12rpx; }
.content-text { font-size: 28rpx; color: #1f2937; line-height: 1.6; display: block; }

/* 图片 */
.image-grid { display: flex; gap: 16rpx; margin-top: 16rpx; flex-wrap: wrap; }
.image-placeholder {
	width: 140rpx; height: 140rpx; border-radius: 10rpx;
	background: #f0f2f5; overflow: hidden;
}
.thumb-img { width: 100%; height: 100%; }

/* 处理日志 */
.no-log { padding: 40rpx 0; text-align: center; }
.no-log-text { font-size: 26rpx; color: #999; }

.log-item { position: relative; }
.log-line { display: flex; align-items: flex-start; }

.avatar-circle {
	width: 72rpx; height: 72rpx; border-radius: 50%;
	background: #EAF8F0; border: 2rpx solid #22A864;
	display: flex; align-items: center; justify-content: center;
	flex-shrink: 0; position: relative; z-index: 1;
}
.avatar-text { font-size: 26rpx; color: #22A864; font-weight: 600; }

.line-down {
	position: absolute; top: 72rpx; left: 50%; transform: translateX(-50%);
	width: 2rpx; height: 60rpx; background: #e8ede9;
}

.log-body { margin-left: 20rpx; padding-top: 4rpx; flex: 1; }
.log-time { display: block; font-size: 24rpx; color: #8A94A6; margin-bottom: 6rpx; }
.log-content { display: block; font-size: 28rpx; color: #1f2937; line-height: 1.5; }
</style>
