<template>
	<view class="page">
		<app-header title="新增日常记录" @back="goBack" />

		<!-- 记录类型选择 -->
		<view class="type-bar">
			<scroll-view scroll-x class="type-scroll">
				<view
					class="type-chip"
					v-for="(t, i) in typeList"
					:key="i"
					:class="{ active: form.recordType === t.key }"
					@click="form.recordType = t.key"
				>{{ t.label }}</view>
			</scroll-view>
		</view>

		<!-- 搜索框 -->
		<view class="search-wrap">
			<input
				class="search-input"
				type="text"
				placeholder="请输入老人姓名筛选"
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
						<text v-else class="avatar-text">{{ item.elderlyName ? item.elderlyName[0] : '老' }}</text>
					</view>
					<view class="info-col">
						<text class="elderly-name">{{ item.elderlyName }}</text>
						<text class="info-line">楼层：{{ item.floorNo || '—' }} · 床位：{{ item.bedNo || '—' }}</text>
					</view>
				</view>

				<!-- 动态输入区 -->
				<view class="input-area">
					<!-- 饮食：餐次+食量+备注 -->
					<template v-if="form.recordType === 'diet'">
						<picker mode="selector" :range="mealOptions" @change="(e) => onPicker(e, index, 'meal')">
							<view class="picker-input">{{ forms[index].meal || '选择餐次' }}</view>
						</picker>
						<input class="measure-input" type="text" v-model="forms[index].content" placeholder="饮食情况（如：正常、食欲差等）" placeholder-class="input-ph" />
					</template>
					<!-- 睡眠：时长+质量 -->
					<template v-else-if="form.recordType === 'sleep'">
						<input class="measure-input half" type="digit" v-model="forms[index].duration" placeholder="睡眠时长(h)" placeholder-class="input-ph" />
						<picker mode="selector" :range="qualityOptions" @change="(e) => onPicker(e, index, 'quality')">
							<view class="picker-input half">{{ forms[index].quality || '睡眠质量' }}</view>
						</picker>
					</template>
					<!-- 活动：内容+时长 -->
					<template v-else-if="form.recordType === 'activity'">
						<input class="measure-input full" type="text" v-model="forms[index].content" placeholder="活动内容（如：散步、做操等）" placeholder-class="input-ph" />
					</template>
					<!-- 情绪：状态选择 -->
					<template v-else-if="form.recordType === 'mood'">
						<picker mode="selector" :range="moodOptions" @change="(e) => onPicker(e, index, 'mood')">
							<view class="picker-input full">{{ forms[index].mood || '选择情绪状态' }}</view>
						</picker>
						<input class="measure-input full" type="text" v-model="forms[index].content" placeholder="补充说明（可选）" placeholder-class="input-ph" />
					</template>
					<!-- 排便：次数+状态 -->
					<template v-else-if="form.recordType === 'bowel'">
						<input class="measure-input half" type="number" v-model="forms[index].count" placeholder="次数" placeholder-class="input-ph" />
						<picker mode="selector" :range="bowelOptions" @change="(e) => onPicker(e, index, 'bowelStatus')">
							<view class="picker-input half">{{ forms[index].bowelStatus || '状态' }}</view>
						</picker>
					</template>
					<!-- 卫生：项目+情况 -->
					<template v-else-if="form.recordType === 'hygiene'">
						<picker mode="selector" :range="hygieneOptions" @change="(e) => onPicker(e, index, 'hygieneItem')">
							<view class="picker-input full">{{ forms[index].hygieneItem || '选择卫生项目' }}</view>
						</picker>
						<input class="measure-input full" type="text" v-model="forms[index].content" placeholder="详细说明（可选）" placeholder-class="input-ph" />
					</template>
					<!-- 默认文本输入 -->
					<template v-else>
						<input class="measure-input full" type="text" v-model="forms[index].content" placeholder="请输入记录内容" placeholder-class="input-ph" />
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
			<view class="submit-btn" @click="onSubmit">提交记录</view>
		</view>
	</view>
</template>

<script>
import { getElderlyList } from '../../api/institution'
import { saveDailyRecord } from '../../api/daily'
import { appStore } from '../../utils/store'

export default {
	data() {
		return {
			scrollHeight: 400,
			keyword: '',
			list: [],
			loading: false,
			forms: [],
			form: {
				recordType: 'diet'
			},
			typeList: [
				{ key: 'diet', label: '饮食' },
				{ key: 'sleep', label: '睡眠' },
				{ key: 'activity', label: '活动' },
				{ key: 'mood', label: '情绪' },
				{ key: 'bowel', label: '排便' },
				{ key: 'hygiene', label: '卫生' }
			],
			mealOptions: ['早餐', '午餐', '晚餐', '加餐'],
			qualityOptions: ['良好', '一般', '较差', '失眠'],
			moodOptions: ['愉悦', '平静', '焦虑', '低落', '烦躁'],
			bowelOptions: ['正常', '便秘', '腹泻', '失禁'],
			hygieneOptions: ['洗澡', '更衣', '洗漱', '修剪指甲', '口腔护理', '其他']
		}
	},
	computed: {
		filteredList() {
			if (!this.keyword) return this.list
			const kw = this.keyword.toLowerCase()
			return this.list.filter(e => (e.elderlyName || '').toLowerCase().includes(kw))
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
				const raw = (res && res.list) || (res && res.records) || (Array.isArray(res) ? res : [])
				const arr = raw.filter(e => e.bedId || e.bedNo)
				this.list = arr.map(e => ({
					...e,
					floorNo: e.floorNo || '',
					bedNo: e.bedNo || ''
				}))
				this.forms = arr.map(() => ({ content: '' }))
			} catch (e) {
				console.error('loadElderly error', e)
			}
			this.loading = false
		},
		onPicker(e, index, field) {
			const options = this[field + 'Options'] || []
			const val = options[e.detail.value]
			this.$set(this.forms, index, { ...this.forms[index], [field]: val })
		},
		async onSubmit() {
			const records = []
			for (let i = 0; i < this.filteredList.length; i++) {
				const item = this.filteredList[i]
				const formIdx = this.list.indexOf(item)
				const f = this.forms[formIdx]
				if (!f) continue

				// 检查是否有填写内容
				const hasContent = f.content && f.content.trim()
				const hasOther = Object.keys(f).some(k => k !== 'content' && f[k])

				if (!hasContent && !hasOther) continue

				let content = f.content || ''
				// 将 picker 值拼入 content
				if (f.meal) content = '【' + f.meal + '】' + (content ? ' ' + content : '')
				if (f.quality) content = (content ? content + ' ' : '') + '质量:' + f.quality
				if (f.duration) content = (content ? content + ' ' : '') + '时长:' + f.duration + 'h'
				if (f.mood) content = '【' + f.mood + '】' + (content ? ' ' + content : '')
				if (f.count !== undefined && f.count !== '') content = (content ? content + ' ' : '') + '次数:' + f.count
				if (f.bowelStatus) content = (content ? content + ' ' : '') + '状态:' + f.bowelStatus
				if (f.hygieneItem) content = '【' + f.hygieneItem + '】' + (content ? ' ' + content : '')

				records.push({
					orgId: 1,
					elderlyId: item.elderlyId,
					elderlyName: item.elderlyName,
					floorNo: item.floorNo,
					bedNo: item.bedNo,
					recordType: this.form.recordType,
					content: content.trim(),
					recordDate: new Date().toISOString().split('T')[0],
					operatorName: (appStore.currentUser && appStore.currentUser.name) || ''
				})
			}

			if (records.length === 0) {
				return uni.showToast({ title: '请至少填写一条记录', icon: 'none' })
			}

			uni.showLoading({ title: '提交中...' })
			try {
				for (const r of records) {
					await saveDailyRecord(r)
				}
				uni.hideLoading()
				uni.showToast({ title: '提交成功', icon: 'success' })
				setTimeout(() => {
					uni.reLaunch({ url: '/pages/daily/daily-list' })
				}, 800)
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '网络错误', icon: 'none' })
			}
		},
		goBack() {
			uni.reLaunch({ url: '/pages/daily/daily-list' })
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			const query = uni.createSelectorQuery().in(this)
			query.select('.app-header').boundingClientRect()
			query.select('.type-bar').boundingClientRect()
			query.select('.search-wrap').boundingClientRect()
			query.exec(res => {
				const headerH = res[0] ? res[0].height : 100
				const typeH = res[1] ? res[1].height : 80
				const searchH = res[2] ? res[2].height : 64
				this.scrollHeight = sysInfo.windowHeight - headerH - typeH - searchH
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

/* 类型选择栏 */
.type-bar {
	flex-shrink: 0;
	padding: 16rpx 0;
	background: #fff;
	border-bottom: 1rpx solid #F0F0F0;
}

.type-scroll {
	white-space: nowrap;
	padding: 0 24rpx;
}

.type-chip {
	display: inline-block;
	padding: 12rpx 28rpx;
	margin-right: 16rpx;
	font-size: 26rpx;
	color: #666;
	background: #F5F6F8;
	border-radius: 32rpx;
	border: 2rpx solid transparent;
	transition: all 0.2s;
}

.type-chip.active {
	color: #2BB673;
	background: #E8F5EE;
	border-color: #2BB673;
	font-weight: 600;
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
	box-sizing: border-box;
}

.search-ph { color: #BBB; }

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
	flex-wrap: wrap;
	margin-top: 12rpx;
}

.measure-input {
	flex: 1;
	min-width: 0;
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

.measure-input.half {
	flex: 1;
	min-width: 140rpx;
}

.picker-input {
	flex: 1;
	min-width: 140rpx;
	height: 72rpx;
	line-height: 72rpx;
	background: #FAFAFA;
	border: 1rpx solid #e8ede9;
	border-radius: 10rpx;
	padding: 0 20rpx;
	font-size: 28rpx;
	color: #333;
	box-sizing: border-box;
}

.picker-input.full {
	width: 100%;
	flex: none;
}

.picker-input.half {
	flex: 1;
	min-width: 140rpx;
}

.input-ph { color: #CCC; }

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
