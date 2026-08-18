<template>
	<view class="page">
		<app-header :title="typeName" @back="goBack" />

		<!-- 搜索框 -->
		<view class="search-wrap">
			<input
				class="search-input"
				type="text"
				placeholder="请输入老人姓名"
				placeholder-class="search-ph"
				v-model="keyword"
			/>
		</view>

		<!-- 老人列表 + 输入表单 -->
		<scroll-view
			class="form-scroll"
			scroll-y
			:style="{ height: scrollHeight + 'px' }"
		>
			<view v-for="(item, index) in filteredList" :key="index" class="elderly-card">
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
						<text class="elderly-name">{{ item.elderlyName }}</text>
						<text class="info-line">楼层：{{ item.floorNo || '—' }}</text>
						<text class="info-line">床位：{{ item.bedNo || '—' }}</text>
					</view>
				</view>

				<!-- 类型输入区 -->
				<view class="input-area">
					<!-- 血压：两个输入框 -->
					<template v-if="type === 'blood_pressure'">
						<input
							class="measure-input"
							type="number"
							v-model="forms[index].systolic"
							placeholder="请输入血压值"
							placeholder-class="input-ph"
						/>
						<input
							class="measure-input"
							type="number"
							v-model="forms[index].diastolic"
							placeholder="请输入血糖值"
							placeholder-class="input-ph"
						/>
					</template>
					<!-- 血糖：一个输入框 -->
					<template v-else-if="type === 'blood_sugar'">
						<input
							class="measure-input full"
							type="digit"
							v-model="forms[index].value"
							placeholder="请输入血糖值"
							placeholder-class="input-ph"
						/>
					</template>
					<!-- 体温：一个输入框 -->
					<template v-else-if="type === 'body_temperature'">
						<input
							class="measure-input full"
							type="digit"
							v-model="forms[index].value"
							placeholder="请输入体温值"
							placeholder-class="input-ph"
						/>
					</template>
				</view>
			</view>

			<view class="empty-wrap" v-if="filteredList.length === 0 && !loading">
				<text class="empty-text">暂无数据</text>
			</view>

			<view style="height: 160rpx"></view>
		</scroll-view>

		<!-- 底部提交按钮 -->
		<view class="bottom-bar">
			<view class="submit-btn" @click="onSubmit">提交测量结果</view>
		</view>
	</view>
</template>

<script>
import { getElderlyList } from '../../api/institution'
import { saveBloodPressure, saveBloodSugar, saveBodyTemperature } from '../../api/vital'
import { appStore } from '../../utils/store'

export default {
	data() {
		return {
			scrollHeight: 400,
			type: '',
			typeName: '',
			keyword: '',
			list: [],
			loading: false,
			forms: [] // 每个老人的表单数据
		}
	},
	computed: {
		filteredList() {
			if (!this.keyword) return this.list
			const kw = this.keyword.toLowerCase()
			return this.list.filter(e => (e.elderlyName || '').toLowerCase().includes(kw))
		}
	},
	onLoad(options) {
		this.type = options.type || 'blood_pressure'
		this.typeName = decodeURIComponent(options.typeName || '血压测量')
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
				const raw = (res && res.list) || (res && res.records) || (Array.isArray(res) ? res : [])
				// 过滤掉无床位/已出院的老人
				const arr = raw.filter(e => e.bedId || e.bedNo)
				this.list = arr.map(e => ({
					...e,
					floorNo: e.floorNo || '',
					bedNo: e.bedNo || ''
				}))
				// 初始化每个老人的表单
				this.forms = arr.map(() => {
					if (this.type === 'blood_pressure') return { systolic: '', diastolic: '' }
					return { value: '' }
				})
			} catch (e) {
				console.error('loadElderly error', e)
			}
			this.loading = false
		},
		async onSubmit() {
			// 收集有填值的记录
			const records = []
			for (let i = 0; i < this.filteredList.length; i++) {
				const item = this.filteredList[i]
				const form = this.forms[this.list.indexOf(item)]
				if (!form) continue

				if (this.type === 'blood_pressure') {
					if (!form.systolic) continue
					records.push({
						orgId: 1,
						elderlyId: item.elderlyId,
						elderlyName: item.elderlyName,
						bedNo: item.bedNo,
						recordDate: new Date().toISOString().split('T')[0],
						systolic: Number(form.systolic),
						diastolic: form.diastolic ? Number(form.diastolic) : 0,
						pulseRate: 0,
						operatorName: (appStore.currentUser && appStore.currentUser.name) || ''
					})
				} else if (this.type === 'blood_sugar') {
					if (!form.value) continue
					records.push({
						orgId: 1,
						elderlyId: item.elderlyId,
						elderlyName: item.elderlyName,
						bedNo: item.bedNo,
						recordDate: new Date().toISOString().split('T')[0],
						bloodSugarValue: Number(form.value),
						measureType: '空腹',
						operatorName: (appStore.currentUser && appStore.currentUser.name) || ''
					})
				} else if (this.type === 'body_temperature') {
					if (!form.value) continue
					records.push({
						orgId: 1,
						elderlyId: item.elderlyId,
						elderlyName: item.elderlyName,
						bedNo: item.bedNo,
						recordDate: new Date().toISOString().split('T')[0],
						bodyTemperature: Number(form.value),
						operatorName: (appStore.currentUser && appStore.currentUser.name) || ''
					})
				}
			}

			if (records.length === 0) {
				return uni.showToast({ title: '请至少填写一条测量数据', icon: 'none' })
			}

			uni.showLoading({ title: '提交中...' })
			try {
				let saveFn
				if (this.type === 'blood_pressure') saveFn = saveBloodPressure
				else if (this.type === 'blood_sugar') saveFn = saveBloodSugar
				else saveFn = saveBodyTemperature

				// 逐条提交
				for (const r of records) {
					await saveFn(r)
				}
				uni.hideLoading()
				uni.showToast({ title: '提交成功', icon: 'success' })
				setTimeout(() => {
					uni.reLaunch({ url: '/pages/vital/vital-list' })
				}, 800)
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '网络错误', icon: 'none' })
			}
		},
		goBack() {
			uni.reLaunch({ url: '/pages/vital/vital-list' })
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			const query = uni.createSelectorQuery().in(this)
			query.select('.app-header').boundingClientRect()
			query.select('.search-wrap').boundingClientRect()
			query.exec(res => {
				const headerH = res[0] ? res[0].height : 100
				const searchH = res[1] ? res[1].height : 64
				this.scrollHeight = sysInfo.windowHeight - headerH - searchH
			})
		},
		resolveUrl(url) {
			if (!url) return ''
			if (url.startsWith('http')) return url
			return 'http://localhost:8080/api' + url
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

.form-scroll {
	flex: 1;
}

.elderly-card {
	margin: 16rpx 24rpx;
	background: #fff;
	border-radius: 24rpx;
	padding: 28rpx 32rpx;
	box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05);
}

.card-left {
	display: flex;
	align-items: center;
	margin-bottom: 20rpx;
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

.elderly-name {
	font-size: 30rpx;
	font-weight: 600;
	color: #1F2937;
	display: block;
	margin-bottom: 6rpx;
}

.info-line {
	font-size: 26rpx;
	color: #5a6675;
	line-height: 1.6;
	display: block;
}

.input-area {
	display: flex;
	gap: 16rpx;
	margin-top: 12rpx;
}

.measure-input {
	flex: 1;
	height: 72rpx;
	background: #FAFAFA;
	border: 1rpx solid #e8ede9;
	border-radius: 10rpx;
	padding: 0 20rpx;
	font-size: 28rpx;
	color: #333;
	box-sizing: border-box;
}

.measure-input.full {
	width: 100%;
	flex: none;
}

.input-ph {
	color: #CCC;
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
	left: 0; right: 0; bottom: 0;
	padding: 16rpx 32rpx;
	background: #fff;
	border-top: 1rpx solid #EEE;
	z-index: 99;
	padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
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
