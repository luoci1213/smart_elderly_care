<template>
  <CommonPage :breadcrumb="[{ title: '预定登记', link: '/institution/booking' }, { title: '预定详情' }]" :show-search="false" :show-table="false">
    <!-- 顶部老人信息卡片 -->
    <div class="elderly-info-card">
      <div class="info-left">
        <AvatarCell :avatar="data.elderlyAvatar || data.avatar" :size="64" :hide-name="true" />
        <div class="info-fields">
          <div class="info-row"><span class="label">老人姓名：</span><span class="value">{{ data.elderlyName || '-' }}</span></div>
          <div class="info-row"><span class="label">身份证护服号：</span><span class="value">{{ data.idCard || '-' }}</span></div>
          <div class="info-row"><span class="label">床位号：</span><span class="value">{{ data.bedNo || '-' }}</span></div>
        </div>
      </div>
      <div class="info-right">
        <span class="status-text" :style="{ color: bookingStatusInfo.color }">{{ bookingStatusInfo.label }}</span>
      </div>
    </div>

    <!-- 预定信息 -->
    <div class="section-card">
      <div class="section-header">
        <span class="section-dot"></span>
        <span class="section-title">预定信息</span>
      </div>
      <div class="info-grid">
        <div class="grid-item"><span class="label">预定人姓名：</span><span class="value">{{ data.bookerName || '-' }}</span></div>
        <div class="grid-item"><span class="label">预定人电话：</span><span class="value">{{ data.bookerPhone || '-' }}</span></div>
        <div class="grid-item"><span class="label">与老人关系：</span><span class="value">{{ data.relationship || '-' }}</span></div>
        <div class="grid-item"><span class="label">预定床位：</span><span class="value">{{ data.bedNo || '-' }}</span></div>
        <div class="grid-item"><span class="label">开始日期：</span><span class="value">{{ data.startDate || '-' }}</span></div>
        <div class="grid-item"><span class="label">预定时长（月）：</span><span class="value">{{ data.durationMonths ?? '-' }}</span></div>
        <div class="grid-item"><span class="label">定金应收：</span><span class="value price">{{ data.depositAmount != null ? `¥${Number(data.depositAmount).toFixed(2)}` : '-' }}</span></div>
      </div>
    </div>

    <!-- 预定协议 -->
    <div class="section-card">
      <div class="section-header">
        <span class="section-dot blue"></span>
        <span class="section-title">预定协议</span>
      </div>
      <div class="agreement-list" v-loading="loading">
        <template v-if="agreements.length > 0">
          <div v-for="(doc, idx) in agreements" :key="idx" class="agreement-card">
            <div class="doc-preview">
              <img v-if="isImage(doc)" :src="resolveUrl(doc.fileUrl)" alt="" />
              <div v-else class="pdf-fallback">
                <el-icon :size="48" color="#409eff"><Document /></el-icon>
                <span>PDF 协议文档</span>
              </div>
            </div>
            <div class="doc-name">{{ doc.fileName || `服务收费管理协议书${idx + 1}版` }}</div>
            <div class="doc-action">
              <a :href="resolveUrl(doc.fileUrl)" target="_blank" rel="noopener" class="download-link">
                <el-button size="small" type="primary">查看/下载</el-button>
              </a>
            </div>
          </div>
        </template>
        <EmptyState v-else description="暂无协议文档" />
      </div>
    </div>

    <!-- 返回按钮 -->
    <div class="footer-btn">
      <el-button @click="goBack">返回</el-button>
    </div>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Document } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import AvatarCell from '@/components/common/AvatarCell.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getBookingDetail, listBookings, listElderly } from '@/api/institution'

const route = useRoute()
const router = useRouter()
const loading = ref(false)

const data = reactive({
  bookingId: '',
  elderlyId: '',
  elderlyName: '',
  idCard: '',
  gender: '',
  bedNo: '',
  bedId: '',
  avatar: '',
  elderlyAvatar: '',
  bookerName: '',
  bookerPhone: '',
  relationship: '',
  startDate: '',
  durationMonths: null,
  depositAmount: null,
  status: ''
})

const agreements = ref([])

const genderText = (g) => {
  if (g === 'M' || g === '男') return '男'
  if (g === 'F' || g === '女') return '女'
  return g || '-'
}

// 预定状态只有 3 种：预定待提交 / 预定中 / 已取消（按规则归类，不穷举英文键）
const STATUS_COLOR = {
  warning: '#303133',
  success: '#303133',
  danger: '#303133',
  info: '#303133',
  '': '#303133'
}
// 解析 status（兼容真数组 / "['PENDING']" 类数组字符串 / 纯字符串）
const parseStatus = (s) => {
  if (!s) return ''
  if (Array.isArray(s)) return s[0] || ''
  const str = String(s).trim()
  if (str.startsWith('[') && str.endsWith(']')) {
    const m = str.match(/['"]?(\w+)['"]?\]/)
    return m ? m[1] : str
  }
  return str
}
const bookingStatusInfo = computed(() => {
  const s = data.status
  if (!s) return { label: '未知', type: '', color: '#606266' }
  const val = parseStatus(s)
  let label, type
  if (val === 'PENDING' || val === '预定待提交') {
    label = '预定待提交'; type = 'warning'
  } else if (val === 'CANCELLED' || val === '已取消') {
    label = '已取消'; type = 'danger'
  } else {
    label = '预定中'; type = 'success'   // 其余所有英文状态值统一归为「预定中」
  }
  return { label, type, color: STATUS_COLOR[type] || '#606266' }
})

const isImage = (doc) => {
  const url = (doc.fileUrl || '').toLowerCase()
  return /\.(jpg|jpeg|png|gif|webp)$/.test(url)
}

const resolveUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `/api${url}` // 经 Vite /api 代理
}

const goBack = () => {
  router.back()
}

const loadDetail = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    // 尝试调详情接口，失败则从列表中查找
    let found = null
    try {
      const res = await getBookingDetail(id)
      if (res.code === 200 && res.data) {
        found = res.data
      }
    } catch (e) {
      // fallback: 从列表中找
    }

    if (!found) {
      const res = await listBookings({ pageNum: 1, pageSize: 999 })
      if (res.code === 200 && res.data?.list) {
        found = res.data.list.find(item => String(item.bookingId) === String(id))
      }
    }

    if (found) {
      Object.assign(data, found)
      // 协议文档（如果有）
      if (found.agreements) {
        agreements.value = found.agreements
      }
      // detail 接口不返回 avatar，需回补
      if (!data.avatar && data.elderlyId) {
        try {
          const eRes = await listElderly({ pageNum: 1, pageSize: 1, elderlyId: data.elderlyId })
          if (eRes.code === 200 && eRes.data?.list?.length) {
            data.avatar = eRes.data.list[0].avatar || ''
          }
        } catch (_) { /* ignore */ }
      }
    }
  } catch (e) { /* handled by interceptor */ }
  finally { loading.value = false }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped lang="scss">
/* 老人信息卡片 */
.elderly-info-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  background: #fff;
  border-radius: 10px;
  border: 1px solid #ebeef5;
  margin-bottom: 20px;
}
.info-left {
  display: flex;
  align-items: center;
  gap: 20px;
}
.info-fields {
  .info-row {
    font-size: 14px;
    line-height: 1.8;
    .label { color: #606266; margin-right: 8px; }
    .value { color: #303133; font-weight: 500; }
  }
}

/* 区块卡片 */
.section-card {
  background: #fff;
  border-radius: 10px;
  border: 1px solid #ebeef5;
  padding: 20px 24px;
  margin-bottom: 20px;
}
.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 18px;
}
.section-dot {
  width: 4px;
  height: 16px;
  background: #409eff;
  border-radius: 2px;
  flex-shrink: 0;
}
.section-dot.blue { background: #409eff; }
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px 40px;
}
.grid-item {
  font-size: 14px;
  line-height: 1.8;
  .label { color: #606266; }
  .value { color: #303133; }
  .value.price { color: #e6a23c; font-weight: 600; }
}

/* 协议列表 */
.agreement-list {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}
.agreement-card {
  width: 220px;
  transition: transform .2s, box-shadow .2s;
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0,0,0,.1);
  }
}
.doc-preview {
  width: 100%;
  height: 280px;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafafa;
  img { width: 100%; height: 100%; object-fit: cover; }
}
.pdf-fallback {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  height: 100%;
  color: #409eff;
  font-size: 14px;
}
.download-link {
  text-decoration: none;
}
.doc-name {
  margin-top: 8px;
  font-size: 13px;
  color: #606266;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.status-text {
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 1px;
}
.doc-action {
  margin-top: 4px;
  text-align: center;
}

/* 底部按钮 */
.footer-btn {
  text-align: center;
  padding: 20px 0 8px;
}
</style>
