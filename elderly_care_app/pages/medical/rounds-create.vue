<template>
	<view class="page">
		<app-header title="查房登记" @back="goBack" />

		<!-- Tab 切换 -->
		<view class="seg-tabs-wrap">
			<segment-tabs :tabs="tabs" :value="currentTab" @change="switchTab($event)" />
		</view>

		<!-- 搜索框 -->
		<view class="search-wrap">
			<input
				class="search-input"
				type="text"
				placeholder="请输入老人姓名"
				placeholder-class="search-ph"
				v-model="keyword"
				@input="onSearch"
			/>
		</view>

		<!-- 老人列表 -->
		<scroll-view
			class="list-scroll"
			scroll-y
			:style="{ height: scrollHeight + 'px' }"
		>
			<view class="elderly-card" v-for="(item, index) in filteredList" :key="index">
				<view class="card-left">
					<view class="avatar-circle">
						<image
							v-if="item.avatarUrl"
							class="avatar-img"
							:src="resolveUrl(item.avatarUrl)"
							mode="aspectFill"
						/>
						<text v-else class="avatar-text">老人</text>
					</view>
					<view class="info-col">
						<view class="name-row">
							<text class="elderly-name">{{ item.elderlyName }}</text>
							<view class="status-tag" :class="getStatusClass(item)">
								{{ getStatusText(item) }}
							</view>
						</view>
						<text class="info-line">楼层：{{ item.floorNo || '—' }}</text>
						<text class="info-line">床位：{{ item.bedNo || '—' }}</text>
					</view>
				</view>
				<view class="card-action" @click="goEdit(item)">编辑</view>
			</view>

			<view class="empty-wrap" v-if="filteredList.length === 0 && !loading">
				<text class="empty-text">暂无数据</text>
			</view>

			<view style="height: 140rpx"></view>
		</scroll-view>

		<!-- 底部提交按钮 -->
		<view class="bottom-bar">
			<view class="submit-btn" @click="onSubmit">提交查房结果</view>
		</view>
	</view>
</template>

<script>
import { getElderlyList } from '../../api/institution'
import { submitRoundRecords } from '../../api/medical'

export default {
	data() {
		return {
			scrollHeight: 400,
			tabs: [
				{ key: 'all', label: '全部' },
				{ key: 'normal', label: '正常' },
				{ key: 'abnormal', label: '异常' }
			],
			currentTab: 'all',
			keyword: '',
			list: [],
			loading: false,
			submittedList: [] // 已编辑提交的记录
		}
	},
	computed: {
		filteredList() {
			let arr = this.list
			if (this.keyword) {
				const kw = this.keyword.toLowerCase()
				arr = arr.filter(e => (e.elderlyName || '').toLowerCase().includes(kw))
			}
			if (this.currentTab === 'normal') {
				arr = arr.filter(e => this.isNormal(e))
			} else if (this.currentTab === 'abnormal') {
				arr = arr.filter(e => !this.isNormal(e))
			}
			return arr
		}
	},
	onLoad() {
		this.loadElderly()
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		async loadElderly() {
			this.loading = true
			try {
				const res = await getElderlyList({ pageNum: 1, pageSize: 100 })
				// request.js 已解包 body.data，res 直接是数据对象
				const raw = (res && res.list) || (res && res.records) || (Array.isArray(res) ? res : [])
				// 过滤掉无床位/已出院的老人
				const arr = raw.filter(e => e.bedId || e.bedNo)
				this.list = arr.map(e => ({
					...e,
					basicInfo: null,
					vitalSigns: null,
					doctorAdvice: '',
					submitted: false
				}))
			} catch (e) {
				console.error('loadElderly error', e)
			}
			this.loading = false
		},
		switchTab(v) {
			this.currentTab = (v && typeof v === 'object' && v.key !== undefined) ? v.key : v
		},
		onSearch() {
			// 实时过滤，computed 自动处理
		},
		isNormal(item) {
			if (!item.basicInfo) return true // 未填写默认正常
			const bi = typeof item.basicInfo === 'string' ? JSON.parse(item.basicInfo || '{}') : item.basicInfo
			return Object.values(bi).every(v => v === '正常')
		},
		getStatusText(item) {
			return this.isNormal(item) ? '正常' : '异常'
		},
		getStatusClass(item) {
			return this.isNormal(item) ? 'tag-normal' : 'tag-abnormal'
		},
		goEdit(item) {
			uni.navigateTo({
				url: `/pages/medical/rounds-detail?elderlyId=${item.elderlyId}&elderlyName=${encodeURIComponent(item.elderlyName || '')}&floorNo=${encodeURIComponent(item.floorNo || '')}&bedNo=${encodeURIComponent(item.bedNo || '')}&mode=create`
			})
		},
		async onSubmit() {
			if (this.submittedList.length === 0) {
				return uni.showToast({ title: '请先编辑查房结果', icon: 'none' })
			}
			uni.showLoading({ title: '提交中...' })
			try {
				const res = await submitRoundRecords({ records: this.submittedList })
				uni.hideLoading()
				// request.js 已解包，POST 成功时 res 即为 body.data（通常为成功标识或对象）
				uni.showToast({ title: '提交成功', icon: 'success' })
				setTimeout(() => {
					uni.reLaunch({ url: '/pages/medical/rounds-list' })
				}, 1000)
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '网络错误', icon: 'none' })
			}
		},
		goBack() {
			uni.reLaunch({ url: '/pages/medical/rounds-list' })
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			const query = uni.createSelectorQuery().in(this)
			query.select('.app-header').boundingClientRect()
			query.select('.seg-tabs-wrap').boundingClientRect()
			query.select('.search-wrap').boundingClientRect()
			query.exec(res => {
				const headerH = res[0] ? res[0].height : 100
				const segH = res[1] ? res[1].height : 44
				const searchH = res[2] ? res[2].height : 64
				this.scrollHeight = sysInfo.windowHeight - headerH - segH - searchH
			})
		},
		resolveUrl(url) {
			if (!url) return ''
			if (url.startsWith('http')) return url
			return 'http://localhost:8080/api' + url
		},
		toggleFilter() {
			uni.showToast({ title: '暂无更多筛选项', icon: 'none' })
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

	.seg-tabs-wrap {
		flex-shrink: 0;
		background: #fff;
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
}

.search-ph {
	color: #BBB;
}

.list-scroll {
	flex: 1;
}

.elderly-card {
	margin: 16rpx 24rpx;
	background: #fff;
	border-radius: 24rpx;
	padding: 28rpx 32rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}

.card-left {
	display: flex;
	align-items: center;
	flex: 1;
	min-width: 0;
}

.avatar-circle {
	width: 88rpx;
	height: 88rpx;
	border-radius: 50%;
	background: #E8F5EE;
	border: 2rpx solid #D0EBDD;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	margin-right: 24rpx;
	overflow: hidden;
}

.avatar-img {
	width: 100%;
	height: 100%;
	border-radius: 50%;
}

.avatar-text {
	font-size: 22rpx;
	color: #35cea6;
}

.info-col {
	flex: 1;
	min-width: 0;
}

.name-row {
	display: flex;
	align-items: center;
	margin-bottom: 8rpx;
}

.elderly-name {
	font-size: 30rpx;
	font-weight: 600;
	color: #1F2937;
	margin-right: 16rpx;
}

.status-tag {
	font-size: 22rpx;
	padding: 4rpx 14rpx;
	border-radius: 8rpx;
	flex-shrink: 0;
}

.tag-normal {
	background: #E8F9F3;
	color: #22a864;
	border: 1rpx solid #B8EDD7;
}

.tag-abnormal {
	background: #FFF3E0;
	color: #E67E22;
	border: 1rpx solid #FFCC80;
}

.info-line {
	font-size: 26rpx;
	color: #5a6675;
	line-height: 1.6;
}

.card-action {
	flex-shrink: 0;
	font-size: 26rpx;
	color: #35cea6;
	padding: 12rpx 24rpx;
	border: 1rpx solid #35cea6;
	border-radius: 28rpx;
	margin-left: 16rpx;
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

.bottom-bar {
	position: fixed;
	left: 0;
	right: 0;
	bottom: 0;
	padding: 16rpx 32rpx;
	background: #fff;
	border-top: 1rpx solid #EEE;
	z-index: 99;
}

.submit-btn {
	height: 88rpx;
	line-height: 88rpx;
	text-align: center;
	background: linear-gradient(135deg, #35cea6, #22a864);
	color: #fff;
	font-size: 32rpx;
	font-weight: 600;
	border-radius: 44rpx;
}
</style>
