<template>
	<view class="page">
		<!-- 导航栏 -->
		<app-header title="护士测量" @back="goBack" />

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
			<!-- 测量记录卡片 -->
			<app-card
				v-for="(item, index) in list"
				:key="index"
				:title="item.measureType"
				:rows="[{ label: '测量时间：', value: formatTime(item.createTime) }, { label: '查房人：', value: item.operatorName }]"
				:show-arrow="false"
			/>

			<!-- 空状态 -->
			<view class="empty-wrap" v-if="!loading && list.length === 0">
				<text class="empty-text">暂无测量记录</text>
			</view>

			<view style="height: 180rpx"></view>
		</scroll-view>

		<!-- 右下角新增按钮 -->
		<app-fab @click="showTypePicker" />

		<!-- 类型选择弹窗 -->
		<view class="picker-mask" v-if="showPicker" @click="showPicker = false">
			<view class="picker-panel" @click.stop>
				<view class="picker-header">
					<text class="picker-cancel" @click="showPicker = false">取消</text>
					<text class="picker-title">选择测量类型</text>
					<text class="picker-confirm" @click="confirmType">确定</text>
				</view>
				<view class="type-options">
					<view
						class="type-option"
						v-for="(t, i) in typeList"
						:key="i"
						:class="{ active: selectedType === t.key }"
						@click="selectedType = t.key"
					>{{ t.label }}</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
import { getVitalList } from '../../api/vital'

export default {
	data() {
		return {
			list: [],
			loading: false,
			refreshing: false,
			scrollHeight: 0,
			showPicker: false,
			selectedType: 'blood_pressure',
			typeList: [
				{ key: 'blood_pressure', label: '血压测量' },
				{ key: 'blood_sugar', label: '血糖测量' },
				{ key: 'body_temperature', label: '体温测量' }
			]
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
				const res = await getVitalList({})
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
		showTypePicker() {
			this.showPicker = true
		},
		confirmType() {
			this.showPicker = false
			const labelMap = { blood_pressure: '血压测量', blood_sugar: '血糖测量', body_temperature: '体温测量' }
			uni.navigateTo({
				url: `/pages/vital/vital-record?type=${this.selectedType}&typeName=${encodeURIComponent(labelMap[this.selectedType])}`
			})
		},
		formatTime(dt) {
			if (!dt) return ''
			return dt.replace('T', ' ').substring(0, 16)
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

/* 类型选择弹窗 */
.picker-mask {
	position: fixed;
	top: 0; left: 0; right: 0; bottom: 0;
	background: rgba(0,0,0,0.5);
	z-index: 999;
	display: flex;
	align-items: flex-end;
}

.picker-panel {
	width: 100%;
	background: #fff;
	border-radius: 24rpx 24rpx 0 0;
	padding-bottom: env(safe-area-inset-bottom);
}

.picker-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 28rpx 32rpx;
	border-bottom: 1rpx solid #F0F0F0;
}

.picker-cancel {
	font-size: 30rpx;
	color: #999;
}

.picker-title {
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
}

.picker-confirm {
	font-size: 30rpx;
	color: #35cea6;
	font-weight: 600;
}

.type-options {
	padding: 24rpx 32rpx;
}

.type-option {
	text-align: center;
	padding: 28rpx 0;
	font-size: 32rpx;
	color: #333;
	border-bottom: 1rpx solid #F5F5F5;
}

.type-option.active {
	color: #35cea6;
	font-weight: 600;
}
</style>
