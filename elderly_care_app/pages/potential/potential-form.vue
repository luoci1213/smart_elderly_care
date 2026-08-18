<template>
	<view class="page">
		<app-header :title="isEdit ? '潜在客户' : '新增潜在客户'" @back="goBack" />

		<!-- 表单区域 -->
		<scroll-view scroll-y class="form-area" :style="{ height: scrollHeight + 'px' }">
			<!-- 老人信息 -->
			<view class="section">
				<view class="section-title">老人信息</view>
				<view class="form-item">
					<text class="form-label">老人姓名：</text>
					<input class="form-input" v-model="form.elderlyName" placeholder="请输入老人姓名" />
				</view>
				<view class="form-item">
					<text class="form-label">老人性别：</text>
					<picker :range="genderOptions" range-key="label" :value="genderIndex" @change="onGenderChange" mode="selector">
						<view class="form-picker">{{ form.gender || '请选择' }}</view>
					</picker>
				</view>
				<view class="form-item">
					<text class="form-label">身份证号：</text>
					<input class="form-input" v-model="form.idCardNo" placeholder="请输入身份证号" />
				</view>
				<view class="form-item block">
					<text class="form-label">老人状况：</text>
					<textarea class="form-textarea" v-model="form.elderlyCondition" placeholder="请输入老人身体状况描述" auto-height />
				</view>
			</view>

			<!-- 家属信息 -->
			<view class="section">
				<view class="section-header">
					<text class="section-title">家属信息</text>
					<view class="add-family-btn" @click="showFamilyModal(null, -1)">新增</view>
				</view>

				<!-- 家属卡片列表 -->
				<view v-for="(fam, fIdx) in familyList" :key="fIdx" class="family-card">
					<view class="family-header">
						<view class="family-info">
							<view class="info-row"><text class="flabel">姓名</text><text class="fvalue">{{ fam.name }}</text></view>
							<view class="info-row"><text class="flabel">性别</text><text class="fvalue">{{ fam.gender }}</text></view>
							<view class="info-row"><text class="flabel">身份证</text><text class="fvalue">{{ fam.idCardNo }}</text></view>
							<view class="info-row"><text class="flabel">联系电话</text><text class="fvalue">{{ fam.phone }}</text></view>
							<view class="info-row"><text class="flabel">联系地址</text><text class="fvalue">{{ fam.address }}</text></view>
							<view class="info-row"><text class="flabel">与老人关系</text><text class="fvalue">{{ fam.relationship }}</text></view>
						</view>
						<view class="family-actions">
							<text class="fbtn edit-btn" @click="showFamilyModal(fam, fIdx)">编辑</text>
							<text class="fbtn del-btn" @click="removeFamily(fIdx)">删除</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 需求总结 -->
			<view class="section">
				<view class="section-title">需求总结</view>
				<view class="form-item block">
					<text class="form-label">房间需求</text>
					<textarea class="form-textarea" v-model="form.roomRequirement" placeholder="请输入房间需求" auto-height />
				</view>
				<view class="form-item block">
					<text class="form-label">意向描述</text>
					<textarea class="form-textarea" v-model="form.intentionRequirement" placeholder="请输入意向描述" auto-height />
				</view>
			</view>
		</scroll-view>

		<!-- 底部保存按钮 -->
		<view class="bottom-bar">
			<view class="save-btn" @click="onSave">保存</view>
		</view>

		<!-- 家属弹窗 -->
		<view class="modal-mask" v-if="showFamily" @click="showFamily = false">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-cancel" @click="showFamily = false">取消</text>
					<text class="modal-title">{{ editingFamilyIndex >= 0 ? '编辑家属' : '新增家属' }}</text>
					<view style="width:80rpx"></view>
				</view>
				<scroll-view scroll-y class="modal-body">
					<view class="mitem">
						<text class="mlabel">姓名</text>
						<input class="minput" v-model="familyForm.name" placeholder="请输入姓名" />
					</view>
					<view class="mitem">
						<text class="mlabel">联系电话</text>
						<input class="minput" v-model="familyForm.phone" placeholder="请输入联系电话" type="tel" />
					</view>
					<view class="mitem">
						<text class="mlabel">身份证号</text>
						<input class="minput" v-model="familyForm.idCardNo" placeholder="请输入身份证号" />
					</view>
					<view class="mitem">
						<text class="mlabel">与老人关系</text>
						<picker :range="relationOptions" range-key="label" @change="onRelationChange" mode="selector">
							<view class="mpicker">{{ familyForm.relationship ? (relationMap[familyForm.relationship] || familyForm.relationship) : '请选择' }}</view>
						</picker>
					</view>
					<view class="mitem">
						<text class="mlabel">性别</text>
						<picker :range="genderOptions" range-key="label" :value="famGenderIndex" @change="onFamGenderChange" mode="selector">
							<view class="mpicker">{{ familyForm.gender || '请选择' }}</view>
						</picker>
					</view>
					<view class="mitem">
						<text class="mlabel">联系地址</text>
						<input class="minput" v-model="familyForm.address" placeholder="请输入联系地址" />
					</view>
				</scroll-view>
				<view class="modal-footer">
					<view class="confirm-btn" @click="onConfirmFamily">确定</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
import { getPotentialDetail, createPotential, updatePotential } from '../../api/potential'
import { appStore } from '../../utils/store'

const genderOptions = [
	{ label: '男', value: '男' },
	{ label: '女', value: '女' }
]
const genderMap = { '男': '男', '女': '女' }

const relationOptions = [
	{ label: '父子', value: '父子' },
	{ label: '父女', value: '父女' },
	{ label: '母子', value: '母子' },
	{ label: '母女', value: '母女' },
	{ label: '夫妻', value: '夫妻' },
	{ label: '兄弟姐妹', value: '兄弟姐妹' },
	{ label: '其他', value: '其他' }
]
const relationMap = {
	'父子': '父子', '父女': '父女', '母子': '母子', '母女': '母女',
	'夫妻': '夫妻', '兄弟姐妹': '兄弟姐妹', '其他': '其他'
}

function emptyFamily() {
	return { name: '', gender: '', idCardNo: '', phone: '', address: '', relationship: '' }
}

export default {
	data() {
		return {
			statusBarHeight: 20,
			scrollHeight: 400,
			recordId: null,
			isEdit: false,
			genderOptions,
			relationOptions,
			form: {
				elderlyName: '',
				gender: '',
				idCardNo: '',
				elderlyCondition: '',
				sourceChannel: '在线咨询',
				status: 'POTENTIAL',
				roomRequirement: '',
				intentionRequirement: ''
			},
			familyList: [],
			showFamily: false,
			editingFamilyIndex: -1,
			familyForm: emptyFamily()
		}
	},
	onLoad(options) {
		if (options && options.id) {
			this.recordId = options.id
			this.isEdit = true
			this.loadDetail()
		}
	},
	onReady() {
		this.measureScrollHeight()
	},
	computed: {
		genderIndex() {
			const idx = genderOptions.findIndex(o => o.value === this.form.gender)
			return idx >= 0 ? idx : -1
		},
		famGenderIndex() {
			const idx = genderOptions.findIndex(o => o.value === this.familyForm.gender)
			return idx >= 0 ? idx : -1
		}
	},
	methods: {
		goBack() {
			uni.reLaunch({ url: '/pages/potential/potential-list' })
		},
		measureScrollHeight() {
			const sysInfo = uni.getSystemInfoSync()
			uni.createSelectorQuery().in(this)
				.select('.app-header').boundingClientRect()
				.select('.bottom-bar').boundingClientRect()
				.exec(res => {
					const [hero, bottom] = res
					const used = (hero && hero.height || 0) + (bottom && bottom.height || 0)
					if (hero && hero.height > 0) {
						this.scrollHeight = sysInfo.windowHeight - used
					} else {
						setTimeout(() => this.measureScrollHeight(), 200)
					}
				})
		},
		async loadDetail() {
			try {
				const res = await getPotentialDetail(this.recordId)
				if (!res) return
				this.form.elderlyName = res.elderlyName || ''
				this.form.gender = res.gender || ''
				this.form.idCardNo = res.idCardNo || ''
				this.form.elderlyCondition = res.elderlyCondition || ''
				this.form.sourceChannel = res.sourceChannel || '在线咨询'
				this.form.status = res.status || 'POTENTIAL'
				this.form.roomRequirement = res.roomRequirement || ''
				this.form.intentionRequirement = res.intentionRequirement || ''
				if (res.family && Array.isArray(res.family)) {
					this.familyList = res.family.map(f => ({
						name: f.name || '',
						gender: f.gender || '',
						idCardNo: f.idCardNo || '',
						phone: f.phone || '',
						address: f.address || '',
						relationship: f.relationship || ''
					}))
				}
			} catch (e) { console.error('loadDetail error', e) }
		},

		onGenderChange(e) { this.form.gender = genderOptions[e.detail.value].value },

		// --- 家属弹窗 ---
		showFamilyModal(fam, idx) {
			if (fam && idx >= 0) {
				this.editingFamilyIndex = idx
				this.familyForm = { ...fam }
			} else {
				this.editingFamilyIndex = -1
				this.familyForm = emptyFamily()
			}
			this.showFamily = true
		},
		onRelationChange(e) { this.familyForm.relationship = relationOptions[e.detail.value].value },
		onFamGenderChange(e) { this.familyForm.gender = genderOptions[e.detail.value].value },
		removeFamily(idx) {
			this.familyList.splice(idx, 1)
		},
		onConfirmFamily() {
			const f = this.familyForm
			if (!f.name.trim()) { uni.showToast({ title: '请输入姓名', icon: 'none' }); return }
			if (this.editingFamilyIndex >= 0) {
				this.$set(this.familyList, this.editingFamilyIndex, { ...f })
			} else {
				this.familyList.push({ ...f })
			}
			this.showFamily = false
		},

		// --- 保存 ---
		async onSave() {
			if (!this.form.elderlyName.trim()) {
				uni.showToast({ title: '请输入老人姓名', icon: 'none' }); return
			}
			try {
				const payload = {
					orgId: 2,
					...this.form,
					family: this.familyList
				}
				if (this.isEdit) {
					await updatePotential(this.recordId, payload)
				} else {
					await createPotential(payload)
				}
				uni.showToast({ title: '保存成功', icon: 'success' })
				setTimeout(() => { this.goBack() }, 1000)
			} catch (e) {
				uni.showToast({ title: '保存失败', icon: 'none' })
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

/* 表单 */
.form-area { padding: 20rpx 24rpx; box-sizing: border-box; width: 100%; }

.section { margin: 20rpx 24rpx; background: #fff; border-radius: 24rpx; padding: 28rpx 32rpx; box-shadow: 0 6rpx 20rpx rgba(34, 128, 89, 0.05); }
.section-title { font-size: 28rpx; font-weight: 600; color: #1f2937; margin-bottom: 24rpx; padding-top: 16rpx; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx; }
.section-header .section-title { margin-bottom: 0; padding-top: 16rpx; }

.add-family-btn {
	padding: 6rpx 24rpx; border: 2rpx solid #2BB673; border-radius: 8rpx;
	font-size: 24rpx; color: #2BB673;
}

.form-item { display: flex; align-items: center; padding: 18rpx 0; border-bottom: 1rpx solid #f0f4f1; }
.form-item:last-child { border-bottom: none; }
.form-item.block { align-items: flex-start; flex-direction: column; padding: 18rpx 0; }
.form-label { font-size: 28rpx; color: #5a6675; white-space: nowrap; margin-right: 16rpx; min-width: 160rpx; flex-shrink: 0; }
.form-input {
	flex: 1; height: 72rpx; padding: 0 20rpx; font-size: 28rpx;
	border: 1rpx solid #e8ede9; border-radius: 12rpx; background: #fafafa; color: #1f2937;
}
.form-picker {
	flex: 1; height: 72rpx; line-height: 72rpx; padding: 0 20rpx; font-size: 28rpx;
	border: 1rpx solid #e8ede9; border-radius: 12rpx; background: #fafafa; color: #1f2937;
}
.form-textarea {
	width: 100%; min-height: 120rpx; padding: 16rpx 20rpx; font-size: 28rpx;
	border: 1rpx solid #e8ede9; border-radius: 12rpx; background: #fafafa; box-sizing: border-box; color: #1f2937;
	margin-top: 12rpx;
}

/* 家属卡片 */
.family-card {
	background: #f8f9fb; border-radius: 12rpx; padding: 20rpx 24rpx; margin-bottom: 16rpx;
	border: 1rpx solid #eee;
}
.family-header { display: flex; justify-content: space-between; }
.family-info { flex: 1; }
.info-row { display: flex; margin-bottom: 6rpx; }
.flabel { font-size: 24rpx; color: #5a6675; width: 120rpx; flex-shrink: 0; }
.fvalue { font-size: 24rpx; color: #1f2937; word-break: break-all; }
.family-actions { display: flex; gap: 16rpx; align-items: flex-start; padding-left: 16rpx; }
.fbtn { font-size: 24rpx; padding: 4rpx 14rpx; border-radius: 6rpx; }
.edit-btn { color: #2BB673; background: #EAF8F0; }
.del-btn { color: #F56C6C; background: #FEF0F0; }

/* 底部按钮 */
.bottom-bar {
	position: fixed; bottom: 0; left: 0; right: 0;
	padding: 20rpx 32rpx; background: #fff; border-top: 1rpx solid #e8ede9;
	z-index: 99; padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
}
.save-btn {
	height: 88rpx; line-height: 88rpx; text-align: center;
	background: linear-gradient(135deg, #35CEA6, #22A864);
	color: #fff; font-size: 32rpx; font-weight: 600; border-radius: 44rpx;
}

/* 弹窗 */
.modal-mask {
	position: fixed; top: 0; left: 0; right: 0; bottom: 0;
	background: rgba(0,0,0,0.55); z-index: 200;
	display: flex; align-items: center; justify-content: center;
}
.modal-content {
	width: 600rpx; max-height: 85vh; background: #fff; border-radius: 20rpx;
	display: flex; flex-direction: column; overflow: hidden;
}
.modal-header {
	display: flex; justify-content: space-between; align-items: center;
	padding: 28rpx 32rpx; border-bottom: 1rpx solid #eee;
}
.modal-cancel { font-size: 28rpx; color: #999; }
.modal-title { font-size: 32rpx; font-weight: 600; color: #333; }
.modal-body { padding: 24rpx 32rpx; max-height: 60vh; overflow-y: auto; }
.mitem { margin-bottom: 20rpx; }
.mlabel { font-size: 26rpx; color: #666; display: block; margin-bottom: 8rpx; }
.minput {
	width: 100%; height: 72rpx; padding: 0 20rpx; font-size: 28rpx;
	border: 1rpx solid #ddd; border-radius: 10rpx; box-sizing: border-box;
}
.mpicker {
	width: 100%; height: 72rpx; line-height: 72rpx; padding: 0 20rpx; font-size: 28rpx;
	border: 1rpx solid #ddd; border-radius: 10rpx; color: #333; box-sizing: border-box;
}
.modal-footer { padding: 20rpx 32rpx 32rpx; }
.confirm-btn {
	height: 76rpx; line-height: 76rpx; text-align: center; background: linear-gradient(135deg, #35CEA6, #2BB673);
	color: #fff; font-size: 30rpx; font-weight: 600; border-radius: 38rpx;
}
</style>
