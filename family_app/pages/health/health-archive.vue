<template>
  <view class="page">
    <app-header title="健康档案" @back="goBack" />

    <!-- 顶部 Tab 切换 -->
    <view class="tab-bar">
      <view
        v-for="(tab, idx) in tabs"
        :key="idx"
        class="tab-item"
        :class="{ active: currentTab === idx }"
        @click="switchTab(idx)"
      >{{ tab }}</view>
    </view>

    <!-- 内容区域 -->
    <scroll-view class="content-scroll" scroll-y :style="{ height: scrollHeight + 'px' }">

      <!-- Tab 0: 健康档案 -->
      <view v-if="currentTab === 0" class="tab-content">
        <!-- 基本信息卡片 -->
        <view class="card" v-if="elderlyInfo">
          <!-- 头像 + 姓名 -->
          <view class="info-row avatar-row">
            <text class="label">头像：</text>
            <img
              class="avatar-img"
              :src="avatarSrc"
              @error="onAvatarError"
            />
          </view>
          <view class="info-row"><text class="label">姓名</text><text class="value">{{ elderlyInfo.elderlyName || '--' }}</text></view>
          <view class="info-row"><text class="label">性别</text><text class="value">{{ genderText(elderlyInfo.gender) }}</text></view>
          <view class="info-row"><text class="label">民族</text><text class="value">{{ elderlyInfo.nation || '--' }}</text></view>
          <view class="info-row"><text class="label">籍贯</text><text class="value">{{ elderlyInfo.originPlace || '--' }}</text></view>
          <view class="info-row"><text class="label">出生年月</text><text class="value">{{ fmtDate(elderlyInfo.birthday) }}</text></view>
          <view class="info-row"><text class="label">家庭住址</text><text class="value">{{ elderlyInfo.householdAddress || '--' }}</text></view>
          <view class="info-row"><text class="label">联系方式</text><text class="value">{{ elderlyInfo.phone || '--' }}</text></view>
          <view class="info-row"><text class="label">护理等级</text><text class="value">{{ elderlyInfo.careLevelName || '--' }}</text></view>
          <view class="info-row"><text class="label">入院日期</text><text class="value">{{ fmtDate(elderlyInfo.checkInDate) }}</text></view>
          <view class="info-row"><text class="label">床位号</text><text class="value">{{ elderlyInfo.bedNo || '--' }}</text></view>
        </view>

        <!-- 病史介绍 -->
        <view class="section-block" v-if="healthRecord">
          <view class="section-title">病史介绍</view>
          <view class="section-body">
            <view class="sub-row" v-if="parseJson(healthRecord.diseaseHistory).length">
              <text class="sub-label">现患疾病</text>
              <text class="sub-value">{{ parseJson(healthRecord.diseaseHistory).join('、') || '--' }}</text>
            </view>
            <view class="sub-row">
              <text class="sub-label">既往病史</text>
              <text class="sub-value">{{ healthRecord.pastDiseases || '--' }}</text>
            </view>
            <view class="sub-row">
              <text class="sub-label">家族病史</text>
              <text class="sub-value">{{ healthRecord.familyDiseaseHistory || '--' }}</text>
            </view>
            <view class="sub-row">
              <text class="sub-label">过敏信息</text>
              <text class="sub-value">{{ healthRecord.allergyInfo || '无' }}</text>
            </view>
          </view>
        </view>

        <!-- 体格检查 -->
        <view class="section-block" v-if="healthRecord">
          <view class="section-title">体格检查</view>
          <view class="section-body">
            <view class="sub-row"><text class="sub-label">T：</text><text class="sub-value">{{ healthRecord.temperature || '--' }}℃</text></view>
            <view class="sub-row"><text class="sub-label">P：</text><text class="sub-value">{{ healthRecord.pulse || '--' }}次/分</text></view>
            <view class="sub-row"><text class="sub-label">R：</text><text class="sub-value">{{ healthRecord.respiration || '--' }}次/分</text></view>
            <view class="sub-row"><text class="sub-label">BP：</text><text class="sub-value">{{ healthRecord.bloodPressure || '--' }}mmHg</text></view>
            <view class="sub-row"><text class="sub-label">一般情况</text><text class="sub-value">{{ healthRecord.currentSymptoms || '--' }}</text></view>
            <view class="sub-row"><text class="sub-label">身高</text><text class="sub-value">{{ healthRecord.heightExam || healthRecord.height || '--' }}cm</text></view>
            <view class="sub-row"><text class="sub-label">体重</text><text class="sub-value">{{ healthRecord.weightExam || healthRecord.weight || '--' }}kg</text></view>
            <view class="sub-row"><text class="sub-label">BMI</text><text class="sub-value">{{ healthRecord.bmi || '--' }}</text></view>
          </view>
        </view>

        <!-- 诊断与建议 -->
        <view class="section-block" v-if="healthRecord">
          <view class="section-title">诊断</view>
          <view class="section-body text-block">
            <text>{{ healthRecord.diagnosis || '暂无数据' }}</text>
          </view>
        </view>

        <!-- 医生建议 -->
        <view class="section-block" v-if="healthRecord">
          <view class="section-title">医生建议</view>
          <view class="section-body text-block">
            <text>{{ healthRecord.doctorAdvice || '暂无数据' }}</text>
          </view>
        </view>

        <view class="bottom-space"></view>
      </view>

      <!-- Tab 1: 入院记录 -->
      <view v-if="currentTab === 1" class="tab-content">
        <view v-if="admissionList.length === 0 && !loading" class="empty-tip">暂无入院记录</view>
        <view v-for="(item, idx) in admissionList" :key="idx" class="record-item">
          <view class="record-dot"></view>
          <view class="record-body">
            <view class="record-header">
              <text class="record-time">{{ fmtDateTime(item.admissionDate) }}</text>
              <text class="record-name">{{ item.operatorName || '' }}</text>
            </view>
            <view class="record-content">{{ item.content || '' }}</view>
          </view>
        </view>
        <view class="bottom-space"></view>
      </view>

      <!-- Tab 2: 出院记录 -->
      <view v-if="currentTab === 2" class="tab-content">
        <view v-if="dischargeList.length === 0 && !loading" class="empty-tip">暂无出院记录</view>
        <view v-for="(item, idx) in dischargeList" :key="idx" class="discharge-card">
          <view class="discharge-section">
            <view class="discharge-subtitle">在院期间生活状况</view>
            <view class="discharge-text">{{ splitContent(item.content, 0) }}</view>
          </view>
          <view class="discharge-section">
            <view class="discharge-subtitle">出院情况</view>
            <view class="discharge-text">{{ splitContent(item.content, 1) }}</view>
          </view>
        </view>
        <view class="bottom-space"></view>
      </view>

      <!-- Tab 3: 体检报告 -->
      <view v-if="currentTab === 3" class="tab-content">
        <view v-if="examList.length === 0 && !loading" class="empty-tip">暂无体检报告</view>
        <view v-for="(report, rIdx) in examList" :key="rIdx" class="exam-group">
          <view v-for="(cat, cIdx) in parseReportItems(report.reportItems)" :key="cIdx" class="exam-category">
            <view class="exam-cat-name">{{ cat.itemName }}</view>
            <view class="exam-images">
              <view v-for="(img, iIdx) in cat.images" :key="iIdx" class="exam-img-wrap">
                <image
                  v-if="img"
                  class="exam-img"
                  :src="img.startsWith('/static/') ? img : resolveUrl(img)"
                  mode="aspectFill"
                  @click="previewImage(img, cat.images)"
                />
                <view v-else class="exam-img-placeholder">
                  <text class="placeholder-icon">&#x1F5BC;</text>
                </view>
              </view>
            </view>
          </view>
        </view>
        <view class="bottom-space"></view>
      </view>

    </scroll-view>
  </view>
</template>

<script>
import { appStore } from '../../utils/store'
import {
  getFamilyElderly,
  getHealthArchive,
  getAdmissionRecords,
  getDischargeRecords,
  getExaminationReports
} from '../../api/health'

export default {
  data() {
    return {
      tabs: ['健康档案', '入院记录', '出院记录', '体检报告'],
      currentTab: 0,
      scrollHeight: 500,
      loading: false,
      // 数据
      elderlyInfo: null,
      healthRecord: null,
      admissionList: [],
      dischargeList: [],
      examList: [],
      avatarSrc: '/static/icons/avatar-virtual.png'
    }
  },
  onLoad(options) {
    if (options.tab !== undefined) {
      this.currentTab = parseInt(options.tab)
    }
    this.calcScrollHeight()
    this.loadAllData()
  },
  methods: {
    goBack() {
      uni.reLaunch({ url: '/pages/service/service' })
    },

    switchTab(idx) {
      this.currentTab = idx
    },

    calcScrollHeight() {
      const sysInfo = uni.getSystemInfoSync()
      // header(44) + tab-bar(44) ≈ 88
      this.scrollHeight = sysInfo.windowHeight - 100
    },

    async loadAllData() {
      this.loading = true
      try {
        // 多重获取 userId：优先 store → 其次 storage 重读
        let user = appStore.currentUser || {}
        let userId = user.userId || user.id || ''
        if (!userId) {
          try {
            const saved = uni.getStorageSync('currentUser')
            if (saved && (saved.userId || saved.id)) {
              userId = saved.userId || saved.id
              appStore.currentUser = { ...user, ...saved }
            }
          } catch (e) {}
        }

        console.log('[health-archive] userId:', userId)

        if (!userId) {
          uni.showToast({ title: '请先登录', icon: 'none' })
          this.loading = false
          return
        }

        // 1. 获取关联老人（拿 elderlyId）
        const familyRes = await getFamilyElderly(userId)
        // 接口返回嵌套结构 { elderlyInfo: {...}, contactInfo: {...} }
        const ei = (familyRes && familyRes.elderlyInfo) || familyRes || {}
        const elderlyId = ei.elderlyId

        console.log('[health-archive] elderlyId:', elderlyId, 'familyRes keys:', Object.keys(familyRes || {}))

        if (!elderlyId) {
          uni.showToast({ title: '未找到关联老人', icon: 'none' })
          this.loading = false
          return
        }

        // elderlyInfo 先放 family-elderly 数据（保证有 elderlyId/profilePhoto）
        this.elderlyInfo = { ...ei }
        // 头像使用本地虚拟人物照片（后端 uploads 图片在 H5 端加载不稳定，已替换为本地静态资源）
        this.avatarSrc = '/static/icons/avatar-virtual.png'

        // 并行加载 4 个 tab 数据
        const [archiveRes, admitRes, dischargeRes, examRes] = await Promise.allSettled([
          getHealthArchive(elderlyId),
          getAdmissionRecords(elderlyId),
          getDischargeRecords(elderlyId),
          getExaminationReports(elderlyId)
        ])

        if (archiveRes.status === 'fulfilled' && archiveRes.value) {
          const rawHR = archiveRes.value.healthRecord || {}
          // API 返回 snake_case，模板读 camelCase，做映射
          this.healthRecord = {
            diseaseHistory: rawHR.disease_history,
            pastDiseases: rawHR.past_diseases,
            familyDiseaseHistory: rawHR.family_disease_history,
            allergyInfo: rawHR.allergy_info,
            temperature: rawHR.temperature,
            pulse: rawHR.pulse,
            respiration: rawHR.respiration,
            bloodPressure: rawHR.blood_pressure,
            currentSymptoms: rawHR.current_symptoms,
            diagnosis: rawHR.diagnosis,
            doctorAdvice: rawHR.doctor_advice,
            // 保留其他字段
            ...rawHR
          }
          // 用 health-archive 的 elderlyInfo 补充完整字段
          const hi = archiveRes.value.elderlyInfo
          if (hi) {
            const merged = {
              ...this.elderlyInfo,
              phone: hi.phone || this.elderlyInfo.phone || this.elderlyInfo.elderlyPhone,
              householdAddress: hi.household_address || hi.householdAddress || this.elderlyInfo.household_address,
              originPlace: hi.origin_place || hi.originPlace || this.elderlyInfo.origin_place,
              bedNo: hi.bedNo || this.elderlyInfo.bedNo || this.elderlyInfo.bedId,
              careLevelName: hi.careLevelName || this.elderlyInfo.careLevelName,
              profilePhoto: hi.avatar || this.elderlyInfo.profilePhoto || this.elderlyInfo.avatar
            }
            this.elderlyInfo = merged
            // 头像固定使用本地虚拟人物照片
            this.avatarSrc = '/static/icons/avatar-virtual.png'
          }
        }
        if (admitRes.status === 'fulfilled' && Array.isArray(admitRes.value)) {
          this.admissionList = admitRes.value
        }
        if (dischargeRes.status === 'fulfilled' && Array.isArray(dischargeRes.value)) {
          this.dischargeList = dischargeRes.value
        }
        if (examRes.status === 'fulfilled') {
          const d = examRes.value
          if (Array.isArray(d)) {
            this.examList = d
          } else if (d && d.records) {
            this.examList = d.records
          } else if (d && d.list) {
            this.examList = d.list
          } else {
            this.examList = []
          }
        }
      } catch (e) {
        console.error('loadAllData error', e)
      } finally {
        this.loading = false
      }
    },

    // ===== 工具方法 =====
    onAvatarError(e) {
      console.warn('[health-avatar] 图片加载失败, src=', this.avatarSrc, ' event=', e)
      // 虚拟照片为本地静态资源，理论上不会失败；若失败则回退到默认图标
      this.avatarSrc = '/static/icons/mine.png'
    },

    resolveUrl(path) {
      if (!path) return '/static/icons/mine.png'
      if (path.startsWith('http')) return path
      return 'http://localhost:8080/api/' + path
    },

    genderText(g) {
      if (g === 'M' || g === '男') return '男'
      if (g === 'F' || g === '女') return '女'
      return g || '--'
    },

    fmtDate(d) {
      if (!d) return '--'
      if (typeof d === 'string') return d.substring(0, 10)
      if (d instanceof Date) {
        const y = d.getFullYear()
        const m = String(d.getMonth() + 1).padStart(2, '0')
        const dd = String(d.getDate()).padStart(2, '0')
        return `${y}-${m}-${dd}`
      }
      return String(d).substring(0, 10)
    },

    fmtDateTime(d) {
      if (!d) return '--'
      const s = String(d)
      return s.replace('T', ' ').substring(0, 16)
    },

    parseJson(str) {
      if (!str) return []
      try {
        const arr = JSON.parse(str)
        return Array.isArray(arr) ? arr : []
      } catch (e) {
        return []
      }
    },

    // 体检项目名称 → 本地默认图片映射
    getExamDefaultImage(itemName) {
      const map = {
        '肝功能+HbsAg': '/static/exam-images/exam-liver.png',
        '血脂全套': '/static/exam-images/exam-lipid.png',
        '血、尿、粪常规': '/static/exam-images/exam-routine.png',
        '血糖': '/static/exam-images/exam-glucose.png',
        '心电图': '/static/exam-images/exam-ecg.png',
        '胸透': '/static/exam-images/exam-chest-xray.png',
        '脑CT': '/static/exam-images/exam-brain-ct.png',
        '骨密度': '/static/exam-images/exam-bone-density.png',
        'B超': '/static/exam-images/exam-ultrasound.png',
        '体检表': '/static/exam-images/exam-physical.png'
      }
      // 精确匹配优先，否则模糊匹配
      if (map[itemName]) return map[itemName]
      for (const key in map) {
        if (itemName && itemName.includes(key)) return map[key]
        if (key.includes(itemName || '')) return map[key]
      }
      return '/static/exam-images/exam-physical.png' // 兜底
    },

    parseReportItems(str) {
      if (!str) return []
      try {
        const arr = JSON.parse(str)
        if (!Array.isArray(arr)) return []
        // 给每个 images 为空的检查项填入本地默认图片
        return arr.map(cat => ({
          ...cat,
          images: (cat.images && cat.images.length > 0)
            ? cat.images
            : [this.getExamDefaultImage(cat.itemName)]
        }))
      } catch (e) {
        return []
      }
    },

    splitContent(content, partIndex) {
      if (!content) return '暂无数据'
      // 按段落拆分，取第 partIndex 部分
      const parts = content.split(/[。！？]\s*/).filter(s => s.trim())
      if (parts.length <= 1) return content
      if (partIndex === 0) {
        return parts.slice(0, Math.ceil(parts.length / 2)).join('。') + '。'
      }
      return parts.slice(Math.ceil(parts.length / 2)).join('。') + '。'
    },

    previewImage(current, urls) {
      const validUrls = urls.filter(u => u).map(u => this.resolveUrl(u))
      uni.previewImage({ current: this.resolveUrl(current), urls: validUrls })
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #F5F5F5;
}

/* Tab 栏 */
.tab-bar {
  display: flex;
  background: #FFFFFF;
  border-bottom: 1rpx solid #EEEEEE;
}
.tab-item {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
  font-size: 26rpx;
  color: #666666;
  position: relative;
  transition: color 0.2s;
}
.tab-item.active {
  color: #2BB673;
  font-weight: 600;
}
.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 30%;
  width: 40%;
  height: 4rpx;
  background: #2BB673;
  border-radius: 2rpx;
}

/* 滚动区域 */
.content-scroll {
  flex: 1;
}

.tab-content {
  padding: 16rpx 24rpx;
}

/* 卡片 */
.card {
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}

.info-row {
  display: flex;
  align-items: center;
  padding: 14rpx 0;
  border-bottom: 1rpx solid #F0F0F0;
}
.info-row:last-child {
  border-bottom: none;
}
.label {
  width: 140rpx;
  font-size: 28rpx;
  color: #333333;
  flex-shrink: 0;
}
.value {
  flex: 1;
  font-size: 28rpx;
  color: #333333;
  text-align: right;
  word-break: break-all;
}

/* 头像行 */
.avatar-row {
  align-items: center !important;
}
.avatar-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 16rpx;
  border: 2rpx solid #EEEEEE;
  margin-left: auto;
  background-color: #F0F0F0;
}

/* 区块 */
.section-block {
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}
.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333333;
  padding-bottom: 16rpx;
  border-bottom: 1rpx solid #F0F0F0;
  margin-bottom: 16rpx;
}
.section-body {
  padding-top: 8rpx;
}
.sub-row {
  display: flex;
  justify-content: space-between;
  padding: 10rpx 0;
  font-size: 26rpx;
}
.sub-label {
  color: #666666;
  flex-shrink: 0;
  margin-right: 16rpx;
}
.sub-value {
  color: #333333;
  text-align: right;
  word-break: break-all;
}
.text-block {
  font-size: 26rpx;
  color: #666666;
  line-height: 1.7;
}

/* 入院记录 */
.record-item {
  display: flex;
  margin-bottom: 24rpx;
}
.record-dot {
  width: 20rpx;
  height: 20rpx;
  border-radius: 50%;
  border: 4rpx solid #2BB673;
  background: #FFFFFF;
  flex-shrink: 0;
  margin-top: 8rpx;
  margin-right: 16rpx;
}
.record-body {
  flex: 1;
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
}
.record-header {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}
.record-time {
  font-size: 26rpx;
  color: #999999;
  margin-right: 16rpx;
}
.record-name {
  font-size: 28rpx;
  color: #333333;
  font-weight: 500;
}
.record-content {
  font-size: 26rpx;
  color: #666666;
  line-height: 1.6;
}

/* 出院记录 */
.discharge-card {
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}
.discharge-section {
  margin-bottom: 24rpx;
}
.discharge-section:last-child {
  margin-bottom: 0;
}
.discharge-subtitle {
  font-size: 28rpx;
  font-weight: 600;
  color: #333333;
  margin-bottom: 12rpx;
}
.discharge-text {
  font-size: 26rpx;
  color: #666666;
  line-height: 1.7;
}

/* 体检报告 */
.exam-group {
  margin-bottom: 16rpx;
}
.exam-category {
  background: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}
.exam-cat-name {
  font-size: 28rpx;
  font-weight: 500;
  color: #333333;
  margin-bottom: 16rpx;
}
.exam-images {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}
.exam-img-wrap {
  width: 200rpx;
  height: 160rpx;
}
.exam-img {
  width: 200rpx;
  height: 160rpx;
  border-radius: 8rpx;
  border: 2rpx solid #EEEEEE;
}
.exam-img-placeholder {
  width: 200rpx;
  height: 160rpx;
  border-radius: 8rpx;
  background: #E8F5E9;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2rpx dashed #2BB673;
}
.placeholder-icon {
  font-size: 48rpx;
}

/* 空状态 */
.empty-tip {
  text-align: center;
  padding: 80rpx 0;
  color: #999999;
  font-size: 28rpx;
}

.bottom-space { height: 40rpx; }
</style>
