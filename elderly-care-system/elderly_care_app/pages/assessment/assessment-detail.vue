<template>
	<view class="page">
		<app-header title="护理评估" @back="goBack" />

		<!-- Tab 切换 -->
		<segment-tabs :tabs="tabs" :value="currentTab" @change="switchTab" />

		<!-- 内容区 -->
		<scroll-view class="content-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">

			<!-- ===== 基本信息 Tab ===== -->
			<view v-if="currentTab === 'basic'" class="tab-content">
				<!-- 头像 -->
				<view class="avatar-row">
					<text class="field-label">头像：</text>
					<view class="avatar-box" @click="previewAvatar">
						<image v-if="basic.avatarUrl" class="avatar-img-lg" :src="resolveUrl(basic.avatarUrl)" mode="aspectFill" />
						<image v-else class="avatar-placeholder" src="/static/placeholder.png" mode="aspectFit" />
					</view>
				</view>

				<!-- 基本字段列表 -->
				<view class="info-row"><text class="field-label">老人姓名：</text><text class="field-value">{{ basic.elderlyName || '--' }}</text></view>
				<view class="info-row"><text class="field-label">性别：</text><text class="field-value">{{ basic.gender === 'M' ? '男' : basic.gender === 'F' ? '女' : '--' }}</text></view>
				<view class="info-row"><text class="field-label">出生年月：</text><text class="field-value">{{ basic.birthday || '--' }}</text></view>
				<view class="info-row"><text class="field-label">籍贯：</text><text class="field-value">{{ basic.originPlace || '--' }}</text></view>
				<view class="info-row"><text class="field-label">民族：</text><text class="field-value">{{ basic.nation || '--' }}</text></view>
				<view class="info-row"><text class="field-label">身份证号：</text><text class="field-value">{{ basic.idCard || '--' }}</text></view>
				<view class="info-row"><text class="field-label">政治面貌：</text><text class="field-value">{{ basic.politicalStatus || '--' }}</text></view>
				<view class="info-row"><text class="field-label">社保卡号：</text><text class="field-value">{{ basic.socialSecurityNo || '--' }}</text></view>
				<view class="info-row"><text class="field-label">婚姻状况：</text><text class="field-value">{{ maritalMap[basic.maritalStatus] || '--' }}</text></view>
				<view class="info-row"><text class="field-label">受教育程度：</text><text class="field-value">{{ basic.educationLevel || '--' }}</text></view>
				<view class="info-row"><text class="field-label">最高学历：</text><text class="field-value">{{ basic.highestDegree || '--' }}</text></view>
				<view class="info-row"><text class="field-label">户口所在地：</text><text class="field-value">{{ basic.householdAddress || '--' }}</text></view>
				<view class="info-row"><text class="field-label">现居住地址：</text><text class="field-value">{{ basic.floorNo || '' }}{{ basic.bedNo || '--' }}</text></view>
			</view>

			<!-- ===== 健康信息 Tab ===== -->
			<view v-if="currentTab === 'health'" class="tab-content">
				<!-- 病史介绍 -->
				<view class="section-title">病史介绍</view>
				<view class="section-body">{{ basic.medicalHistory || '高血压、癫痫、听力受损' }}</view>

				<view class="section-title">既往病史</view>
				<view class="section-body">{{ basic.medicalHistory || '高血压、癫痫、听力受损' }}</view>

				<view class="section-title">其他疾病</view>
				<view class="section-body">无</view>

				<!-- 老人自理情况表 -->
				<view class="section-title">老人自理情况</view>
				<view class="adl-table-wrap">
					<view class="adl-table">
						<view class="adl-header">
							<text class="adl-th">维度</text>
							<text class="adl-th">情况</text>
						</view>
						<view v-for="(row, idx) in adlList" :key="idx" class="adl-row">
							<text class="adl-td">{{ row.label }}</text>
							<text class="adl-td adl-val">{{ row.value }}</text>
						</view>
					</view>
				</view>

				<view class="section-title">其他特殊情况说明</view>
				<view class="section-body">需要特别注意老人的听力！</view>

				<!-- 体检报告图片 -->
				<view class="section-title">体检报告</view>
				<view class="report-section">
					<view class="report-group">
						<text class="report-label">肝功能</text>
						<view class="report-imgs">
							<image class="report-img" src="/static/report-placeholder.png" mode="aspectFill" />
							<image class="report-img" src="/static/report-placeholder.png" mode="aspectFill" />
						</view>
					</view>
					<view class="report-group">
						<text class="report-label">脑CT</text>
						<view class="report-imgs">
							<image class="report-img" src="/static/report-placeholder.png" mode="aspectFill" />
							<image class="report-img" src="/static/report-placeholder.png" mode="aspectFill" />
						</view>
					</view>
				</view>
			</view>

			<!-- ===== 家属信息 Tab ===== -->
			<view v-if="currentTab === 'family'" class="tab-content">
				<view v-if="contacts.length === 0" class="empty-hint">
					<text>暂无家属信息</text>
				</view>
				<view v-for="(c, idx) in contacts" :key="idx" class="family-block">
					<view class="info-row"><text class="field-label">姓名</text><text class="field-value">{{ c.familyName || '--' }}</text></view>
					<view class="info-row"><text class="field-label">性别</text><text class="field-value">{{ c.gender === 'M' ? '男' : c.gender === 'F' ? '女' : '--' }}</text></view>
					<view class="info-row"><text class="field-label">身份证号</text><text class="field-value">{{ c.idCard || '--' }}</text></view>
					<view class="info-row"><text class="field-label">联系电话</text><text class="field-value">{{ c.phone || '--' }}</text></view>
					<view class="info-row"><text class="field-label">联系地址</text><text class="field-value">{{ c.address || '--' }}</text></view>
					<view class="info-row"><text class="field-label">与老人关系</text><text class="field-value">{{ relMap[c.relationship] || c.relationship || '--' }}</text></view>
				</view>
			</view>
		</scroll-view>

		<!-- 底部按钮 -->
		<view class="bottom-bar">
			<view class="submit-btn" @click="showLevelModal = true">护理等级评估</view>
		</view>

		<!-- 护理等级选择弹窗 -->
		<view v-if="showLevelModal" class="modal-mask" @click.self="showLevelModal = false">
			<view class="modal-box">
				<!-- 底部操作栏 -->
			<view class="modal-actions">
				<view class="modal-btn cancel" @click="showLevelModal = false">取消</view>
				<view class="modal-btn confirm" @click="doSaveLevel">确定</view>
			</view>

				<!-- 等级选项（始终显示） -->
				<view class="level-picker">
					<view
						v-for="(lv, idx) in levelOptions"
						:key="idx"
						class="level-option"
						:class="{ selected: selectedLevel === lv }"
						@click="selectLevel(lv)"
					>
						<text>{{ lv }}</text>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
import { getAssessmentDetail, saveAssessmentLevel } from '../../api/assessment'
import { appStore } from '../../utils/store'

export default {
	data() {
		return {
			statusBarHeight: 20,
			scrollHeight: 400,
			tabs: [
				{ value: 'basic', label: '基本信息' },
				{ value: 'health', label: '健康信息' },
				{ value: 'family', label: '家属信息' }
			],
			currentTab: 'basic',
			elderlyId: null,
			elderlyName: '',
			basic: {},
			contacts: [],
			showLevelModal: false,
			selectedLevel: '',
			levelOptions: ['轻度', '中度', '重度', '专护'],
			maritalMap: { MARRIED: '已婚', SINGLE: '未婚', DIVORCED: '离异', WIDOWED: '丧偶' },
			relMap: { SPOUSE: '配偶', SON: '儿子', DAUGHTER: '女儿', FATHER: '父亲', MOTHER: '母亲', BROTHER: '兄弟', SISTER: '姐妹', OTHER: '其他' },
			adlList: [
				{ label: '继度', value: '正常' },
				{ label: '进食', value: '正常' },
				{ label: '洗澡', value: '轻度依赖' },
				{ label: '修饰', value: '中度依赖' },
				{ label: '穿衣', value: '重度依赖' },
				{ label: '如厕、排便', value: '正常' },
				{ label: '移动', value: '轻度依赖' },
				{ label: '认知能力', value: '中度依赖' },
				{ label: '情绪能力', value: '重度依赖' },
				{ label: '视力', value: '正常' },
				{ label: '听力', value: '轻度依赖' }
			]
		}
	},
	onLoad(options) {
		this.elderlyId = options.elderlyId
		this.elderlyName = decodeURIComponent(options.elderlyName || '')
		this.loadDetail()
	},
	onReady() {
		this.measureScrollHeight()
	},
	methods: {
		goBack() {
			uni.reLaunch({ url: '/pages/assessment/assessment-list' })
		},
		switchTab(val) {
			this.currentTab = val
		},
		async loadDetail() {
			try {
				const res = await getAssessmentDetail(this.elderlyId)
				if (res) {
					this.basic = res.basic || {}
					this.contacts = Array.isArray(res.contacts) ? res.contacts : []
				}
			} catch (e) {
				console.error('loadDetail error', e)
			}
		},
		resolveUrl(url) {
			if (!url) return ''
			if (url.startsWith('http')) return url
			return 'http://localhost:8080/api' + url
		},
		previewAvatar() {
			if (this.basic.avatarUrl) {
				uni.previewImage({ urls: [this.resolveUrl(this.basic.avatarUrl)] })
			}
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.select('.seg-tabs').boundingClientRect()
				.select('.bottom-bar').boundingClientRect()
				.exec(res => {
					const [hero, tab, bottom] = res
					const used = (hero && hero.height || 0) + (tab && tab.height || 0) + (bottom && bottom.height || 0)
					if (hero && hero.height > 0) {
						this.scrollHeight = sysInfo.windowHeight - used
					} else {
						setTimeout(() => this.measureScrollHeight(), 200)
					}
				})
		},
		selectLevel(lv) {
			this.selectedLevel = lv
		},
		async doSaveLevel() {
			if (!this.selectedLevel) {
				uni.showToast({ title: '请先选择护理等级', icon: 'none' })
				return
			}
			try {
				await saveAssessmentLevel({
					elderlyId: this.elderlyId,
					levelName: this.selectedLevel,
					operatorName: (appStore.currentUser && appStore.currentUser.name) || ''
				})
				uni.showToast({ title: '评估成功', icon: 'success' })
				setTimeout(() => {
					this.showLevelModal = false
					this.selectedLevel = ''
					this.loadDetail()
				}, 1500)
			} catch (e) {
				console.error('saveLevel error', e)
			}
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

.content-scroll { background: #fff; }
.tab-content { padding: 24rpx 32rpx; }

/* 基本信息 */
.avatar-row { display: flex; align-items: center; margin-bottom: 24rpx; }
.field-label { font-size: 28rpx; color: #5a6675; min-width: 180rpx; flex-shrink: 0; }
.field-value { font-size: 28rpx; color: #1f2937; flex: 1; word-break: break-all; }
.info-row { display: flex; align-items: flex-start; margin-bottom: 20rpx; line-height: 1.6; }
.avatar-box { width: 120rpx; height: 120rpx; border: 2rpx dashed #CCC; border-radius: 12rpx; overflow: hidden; display: flex; align-items: center; justify-content: center; }
.avatar-img-lg { width: 100%; height: 100%; }
.avatar-placeholder { width: 80rpx; height: 80rpx; opacity: 0.3; }

/* 健康信息 */
.section-title { font-size: 28rpx; color: #1f2937; font-weight: 600; margin-top: 32rpx; margin-bottom: 12rpx; }
.section-body { font-size: 26rpx; color: #5a6675; line-height: 1.6; margin-bottom: 16rpx; padding: 16rpx; background: #FAFAFA; border-radius: 8rpx; }

/* ADL 表格 */
.adl-table-wrap { margin: 16rpx 0; }
.adl-table { border: 1rpx solid #EEE; border-radius: 8rpx; overflow: hidden; }
.adl-table.sm { font-size: 24rpx; }
.adl-header { display: flex; background: #F5F6F8; }
.adl-th { flex: 1; text-align: center; padding: 14rpx 0; font-size: 26rpx; font-weight: 600; color: #333; }
.adl-row { display: flex; border-top: 1rpx solid #EEE; }
.adl-td { flex: 1; text-align: center; padding: 14rpx 0; font-size: 26rpx; color: #666; }
.adl-val { color: #333; }

/* 体检报告 */
.report-section { margin-top: 24rpx; }
.report-group { margin-bottom: 24rpx; }
.report-label { font-size: 26rpx; color: #666; margin-bottom: 12rpx; display: block; }
.report-imgs { display: flex; gap: 16rpx; }
.report-img { width: 200rpx; height: 150rpx; background: #F0F0F0; border-radius: 8rpx; }

/* 家属 */
.family-block { padding: 20rpx 0; border-bottom: 1rpx solid #f0f4f1; }
.family-block:last-child { border-bottom: none; }
.empty-hint { text-align: center; padding: 100rpx 0; color: #999; font-size: 28rpx; }

/* 底部按钮 */
.bottom-bar { position: fixed; bottom: 0; left: 0; right: 0; padding: 20rpx 32rpx; background: #fff; border-top: 1rpx solid #e8ede9; z-index: 99; padding-bottom: calc(20rpx + env(safe-area-inset-bottom)); }
.submit-btn { height: 88rpx; line-height: 88rpx; text-align: center; background: linear-gradient(135deg, #35CEA6, #22A864); color: #fff; font-size: 32rpx; font-weight: 600; border-radius: 44rpx; }

/* Modal */
.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); z-index: 999; display: flex; align-items: flex-end; justify-content: center; }
.modal-box { width: 100%; background: #fff; border-radius: 24rpx 24rpx 0 0; display: flex; flex-direction: column; padding-bottom: env(safe-area-inset-bottom); }

.modal-actions { display: flex; gap: 16rpx; padding: 28rpx 32rpx; }
.modal-btn { flex: 1; height: 72rpx; line-height: 72rpx; text-align: center; border-radius: 36rpx; font-size: 28rpx; }
.modal-btn.cancel { background: #F5F5F5; color: #666; }
.modal-btn.confirm { background: linear-gradient(135deg, #35CEA6, #2BB673); color: #fff; }

.level-picker { padding: 8rpx 32rpx 32rpx; }
.level-option { text-align: center; padding: 24rpx 0; font-size: 30rpx; color: #333; border-bottom: 1rpx solid #F5F5F5; }
.level-option.selected { color: #2BB673; font-weight: 600; }
.level-option:last-child { border-bottom: none; }
</style>
