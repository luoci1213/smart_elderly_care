<template>
  <div class="admission-detail">
    <div v-loading="loading" class="detail-content">
      <!-- ===== 申请信息 ===== -->
      <div class="section">
        <div class="section-title"><span class="title-bar"></span>申请信息</div>
        <div class="info-grid">
          <div class="info-item"><label>申请人：</label><span>{{ data.applicantName || '-' }}</span></div>
          <div class="info-item"><label>申请时间：</label><span>{{ fmtDateTime(data.applicantTime) }}</span></div>
          <div class="info-item"><label>申请状态：</label><span class="status-text">{{ statusLabel(data.status) }}</span></div>
        </div>
      </div>

      <!-- ===== 老人信息（含家属信息子表）===== -->
      <div class="section">
        <div class="section-title"><span class="title-bar"></span>老人信息</div>
        <div class="info-grid">
          <div class="info-item"><label>老人姓名：</label><span>{{ data.elderlyName || '-' }}</span></div>
          <div class="info-item"><label>身份证号：</label><span>{{ data.idCard || '-' }}</span></div>
          <div class="info-item"><label>护理等级：</label><span>{{ careLevelText(data.careLevel) || '--' }}</span></div>
        </div>
        <!-- 家属信息子表 -->
        <div class="family-sub">
          <div class="family-label">家属信息：</div>
          <el-table :data="familyList" border size="small" empty-text="-" class="family-table">
            <el-table-column prop="name" label="家属姓名" min-width="100" align="center" />
            <el-table-column prop="relationship" label="与老人关系" min-width="100" align="center" />
            <el-table-column prop="phone" label="联系方式" min-width="130" align="center" />
          </el-table>
        </div>
      </div>

      <!-- ===== 订单信息 ===== -->
      <div class="section">
        <div class="section-title"><span class="title-bar"></span>订单信息</div>
        <div class="info-grid">
          <div class="info-item"><label>下单人：</label><span>{{ data.bookerName || '' }}</span></div>
          <div class="info-item"><label>下单时间：</label><span>{{ fmtDateTime(data.createdAt) }}</span></div>
          <div class="info-item"><label>入住床位：</label><span>{{ data.bedNo || '' }}</span></div>
          <div class="info-item"><label>入住时段：</label><span>{{ stayPeriodText }}</span></div>
          <div class="info-item"><label>护理服务：</label><span>{{ careLevelText(data.careLevel) || '' }}</span></div>
          <div class="info-item"><label>订单合同：</label><span>{{ data.agreementUrl ? '有' : '' }}</span></div>
        </div>
      </div>

      <!-- ===== 财务信息 ===== -->
      <div class="section">
        <div class="section-title"><span class="title-bar"></span>财务信息</div>
        <div class="info-grid finance-grid">
          <div class="info-item"><label>床位费</label><span>{{ fmtMoney(data.bedFee) }}</span></div>
          <div class="info-item"><label>护理费</label><span>{{ fmtMoney(data.careFee) }}</span></div>
          <div class="info-item"><label>膳食费</label><span>{{ fmtMoney(data.mealFee) }}</span></div>
          <div class="info-item"><label>押金</label><span>{{ fmtMoney(data.deposit) }}</span></div>
          <div class="info-item"><label>一次性生活费</label><span>{{ fmtMoney(data.oneTimeFee) }}</span></div>
          <div class="info-item"><label>合计</label><span class="total-amount">{{ fmtMoney(data.totalAmount) }}</span></div>
        </div>
      </div>

      <!-- 返回按钮 -->
      <div class="action-footer">
        <el-button @click="goBack">返回</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAdmissionDetail } from '@/api/institution'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const data = reactive({})
const familyList = ref([])

// ---- 状态翻译 ----
const statusLabel = (status) => {
  const map = {
    PENDING: '待提交', ORDERING: '下单', ASSESSING: '评估',
    COMPLETED: '已完成', CANCELLED: '已取消'
  }
  return map[status] || status || ''
}

// ---- 护理等级 ----
const careLevelText = (level) => {
  const map = { LIGHT: '轻度护理', MEDIUM: '中度护理', HEAVY: '重度护理', SPECIAL: '特级护理' }
  return map[level] || level || ''
}

// ---- 入住时段文字 ----
const stayPeriodText = computed(() => {
  if (!data.checkInDate && !data.durationMonths) return ''
  const start = data.checkInDate || '-'
  if (!data.durationMonths) return start
  return `${start} 起，共 ${data.durationMonths} 个月`
})

// ---- 格式化 ----
const fmtDateTime = (d) => {
  if (!d) return ''
  if (typeof d === 'string') return d.replace('T', ' ').substring(0, 16)
  try { return new Date(d).toISOString().replace('T', ' ').substring(0, 16) } catch { return String(d) }
}

const fmtMoney = (v) => {
  if (v == null || v === '') return ''
  return Number(v).toFixed(2)
}

const goBack = () => router.push('/institution/check-in')

// ---- 加载数据 ----
const loadDetail = async () => {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const res = await getAdmissionDetail(id)
    Object.assign(data, res.data)
    // 构造家属列表
    familyList.value = []
    if (data.bookerName || data.bookerPhone) {
      familyList.value.push({
        name: data.bookerName || '',
        relationship: data.relationship || '',
        phone: data.bookerPhone || ''
      })
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(loadDetail)
</script>

<style scoped lang="scss">
.admission-detail { padding: 0; }
.detail-content { background: transparent; }

.section {
  background: #fff;
  border-radius: 6px;
  padding: 20px 24px;
  margin-bottom: 16px;

  .section-title {
    font-size: 15px; font-weight: 600; color: #303133;
    margin-bottom: 16px; display: flex; align-items: center; gap: 6px;
    .title-bar { width: 4px; height: 16px; background: #409eff; border-radius: 2px; display: inline-block; }
  }
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px 24px;
}
.info-item {
  font-size: 14px; line-height: 28px;
  label { color: #909399; margin-right: 4px; }
  span { color: #303133; }
}

.status-text { color: #303133; font-weight: 600; }

/* 家属信息子表 */
.family-sub {
  margin-top: 12px;
  .family-label {
    font-size: 14px; color: #909399; margin-bottom: 8px;
  }
  .family-table {
    max-width: 520px;
    :deep(th) { background: #f5f7fa !important; color: #606266; font-size: 13px; }
    :deep(td) { font-size: 13px; }
  }
}

/* 财务信息单列 */
.finance-grid {
  grid-template-columns: repeat(3, 1fr);
}
.total-amount { font-weight: 600; }

.action-footer {
  text-align: center; padding: 24px 0 40px;
}
</style>
