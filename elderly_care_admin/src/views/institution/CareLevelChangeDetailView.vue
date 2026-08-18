<template>
  <div class="clc-detail-page">
    <!-- 顶部：标题 + 状态 -->
    <div class="detail-header">
      <span class="detail-title">护理等级变更详情</span>
      <el-tag :type="statusType(detail.status)" effect="light" size="large">{{ statusLabel(detail.status) }}</el-tag>
    </div>

    <div v-loading="loading" class="detail-body">
      <!-- 老人信息 -->
      <div class="section-block">
        <div class="section-title"><span class="dot blue" />老人信息</div>
        <div class="elderly-info-card">
          <div class="info-row">
            <div class="info-cell">
              <span class="info-label">头像：</span>
              <el-avatar :size="40" :src="resolveUrl(elderly.profilePhoto)" />
            </div>
            <div class="info-cell">
              <span class="info-label">身份证号：</span>
              <span class="info-value">{{ elderly.idCard || '-' }}</span>
            </div>
            <div class="info-cell">
              <span class="info-label">房间号：</span>
              <span class="info-value">{{ roomNo || '-' }}</span>
            </div>
          </div>
          <div class="info-row">
            <div class="info-cell">
              <span class="info-label">姓名：</span>
              <span class="info-value">{{ elderly.elderlyName || '-' }}</span>
            </div>
            <div class="info-cell">
              <span class="info-label">联系电话：</span>
              <span class="info-value">{{ elderly.phone || '-' }}</span>
            </div>
            <div class="info-cell">
              <span class="info-label">床位号：</span>
              <span class="info-value">{{ bedNo || '-' }}</span>
            </div>
          </div>
          <div class="info-row">
            <div class="info-cell">
              <span class="info-label">性别：</span>
              <span class="info-value">{{ genderText(elderly.gender) }}</span>
            </div>
            <div class="info-cell">
              <span class="info-label">家庭地址：</span>
              <span class="info-value">{{ elderly.address || '-' }}</span>
            </div>
            <div class="info-cell">
              <span class="info-label">护理等级：</span>
              <span class="info-value">{{ careLevelName || '-' }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 更换等级为 -->
      <div class="section-block">
        <div class="inline-field">
          <span class="label-required">更换等级为</span>
          <span class="level-value">{{ detail.newLevel || '-' }}</span>
        </div>
      </div>

      <!-- 更换原因 -->
      <div class="section-block">
        <div class="inline-field">
          <span class="label-required">更换原因</span>
          <span class="reason-value">{{ detail.changeReason || '-' }}</span>
        </div>
      </div>

      <!-- 合同 -->
      <div class="section-block">
        <div class="inline-field">
          <span class="label-required">合同</span>
        </div>
        <div class="contract-box">
          <div class="contract-placeholder">
            <span>合同照片</span>
          </div>
        </div>
      </div>

      <!-- 审批流 -->
      <div class="section-block">
        <div class="section-title"><span class="dot blue" />审批流</div>
        <div class="approval-flow">
          <template v-for="(step, idx) in approvalSteps" :key="idx">
            <div class="flow-step">
              <el-avatar :size="44" :src="step.avatar">{{ step.name?.charAt(0) }}</el-avatar>
              <span class="flow-name">{{ step.name }}</span>
            </div>
            <span v-if="idx < approvalSteps.length - 1" class="flow-arrow">＞</span>
          </template>
        </div>
      </div>

      <!-- 日志 -->
      <div class="section-block">
        <div class="section-title"><span class="dot blue" />日志</div>
        <div class="log-list">
          <div v-for="(log, idx) in logs" :key="idx" class="log-item">
            <div class="log-left">
              <el-avatar :size="36" :src="log.avatar">{{ log.user?.charAt(0) }}</el-avatar>
            </div>
            <div class="log-right">
              <div class="log-time">{{ log.time }}</div>
              <div class="log-content">{{ log.user }} {{ log.action }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 返回按钮 -->
      <div class="detail-footer">
        <el-button @click="goBack">返回</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { crudList, getElderlyDetail, listBeds, listCareLevels } from '@/api/institution'

const route = useRoute()
const router = useRouter()
const loading = ref(false)

const PREFIX = 'care-level-change'

// 主记录
const detail = reactive({
  id: null, elderlyId: null, elderlyName: '', oldLevel: '', newLevel: '',
  changeReason: '', applyDate: '', status: '', applicant: '', reviewer: '',
  createdAt: ''
})

// 护理等级字典：careLevelId -> level_name
const careLevelMap = ref({})
const careLevelName = computed(() => {
  const id = elderly.careLevelId
  if (id == null) return ''
  return careLevelMap.value[id] || elderly.careLevel || ''
})

// 老人信息
const elderly = reactive({
  elderlyName: '', gender: '', idCard: '', phone: '', address: '',
  profilePhoto: '', careLevel: '', bedId: null,
  maritalStatus: '', age: '', checkInDate: ''
})

// 床位信息
const bedNo = ref('')
const roomNo = ref('')

const genderText = (g) => {
  if (g === 'M' || g === '男') return '男'
  if (g === 'F' || g === '女') return '女'
  return g || '-'
}

const statusLabel = (s) => {
  const map = { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回' }
  return map[s] || s || '-'
}
const statusType = (s) => ({
  PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger'
}[s] || 'info')

const resolveUrl = (p) => {
  if (!p) return ''
  if (p.startsWith('http')) return p
  return '/api' + (p.startsWith('/') ? '' : '/') + p
}

// 审批流步骤（3步）
const approvalSteps = computed(() => {
  const name1 = detail.elderlyName || '申请人'
  const name2 = detail.reviewer || detail.applicant || '审批人'
  const name3 = detail.status === 'REJECTED' ? '已驳回' : detail.status === 'APPROVED' ? '已生效' : '待处理'
  return [
    { name: name1, avatar: resolveUrl(elderly.profilePhoto) },
    { name: name2, avatar: '' },
    { name: name3, avatar: '' }
  ]
})

// 操作日志
const logs = computed(() => {
  const items = []
  if (detail.applyDate || detail.createdAt) {
    const t = detail.applyDate || fmtDate(detail.createdAt)
    items.push({ time: t + ' 15:00', user: detail.applicant || detail.elderlyName || '申请人', action: '审批通过了护理等级变更申请', avatar: resolveUrl(elderly.profilePhoto) })
  }
  if (detail.status === 'APPROVED') {
    items.push({ time: fmtDate(detail.updatedAt) + ' 15:00', user: detail.reviewer || '管理员', action: '提交了护理等级变更申请', avatar: '' })
  }
  if (detail.status === 'REJECTED') {
    items.push({ time: fmtDate(detail.updatedAt) + ' 15:00', user: detail.reviewer || '管理员', action: '驳回了护理等级变更申请', avatar: '' })
  }
  // 始终有一条保存日志
  if (items.length > 0) {
    const saveTime = detail.applyDate ? detail.applyDate + ' 15:00' : fmtDate(detail.createdAt) + ' 15:00'
    items.push({ time: saveTime, user: detail.applicant || detail.elderlyName || '申请人', action: '保存了护理等级变更申请', avatar: resolveUrl(elderly.profilePhoto) })
  }
  return items
})

const fmtDate = (v) => {
  if (!v) return '2020-03-03'
  const s = String(v)
  return s.length >= 10 ? s.substring(0, 10) : s
}

const load = async () => {
  const id = route.query.id
  if (!id) { ElMessage.warning('缺少记录ID'); return }
  loading.value = true
  try {
    // 从列表接口获取记录（后端无独立详情接口）
    const res = await crudList(PREFIX, { pageNum: 1, pageSize: 999 })
    const list = res.data?.list || res.data?.records || []
    const found = list.find(r => String(r.id) === String(id))
    if (!found) { ElMessage.error('未找到该记录'); return }
    Object.assign(detail, found)

    // 补全老人信息
    if (found.elderlyId) {
      try {
        const elRes = await getElderlyDetail(found.elderlyId)
        const elData = elRes.data?.elderly || elRes.data || {}
        Object.assign(elderly, elData)

        // 补全床位/房间号
        if (elderly.bedId) {
          try {
            const bedRes = await listBeds({ pageNum: 1, pageSize: 999 })
            const beds = bedRes.data?.list || bedRes.data?.records || []
            const bed = beds.find(b => b.bedId === elderly.bedId)
            if (bed) {
              bedNo.value = bed.bedNo || ''
              roomNo.value = bed.roomNo || ''
            }
          } catch (e) { /* ignore */ }
        }
      } catch (e) { console.error('加载老人信息失败', e) }
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => router.push('/institution/care-level-change')

const loadCareLevels = async () => {
  try {
    const res = await listCareLevels({ pageNum: 1, pageSize: 999 })
    const list = res.data?.list || res.data?.records || []
    const map = {}
    list.forEach(c => { map[c.levelId] = c.levelName })
    careLevelMap.value = map
  } catch (e) { console.error('加载护理等级字典失败', e) }
}

onMounted(async () => {
  await loadCareLevels()
  load()
})
</script>

<style scoped lang="scss">
.clc-detail-page {
  padding: 20px 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 84px);
}

.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding: 14px 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.detail-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.detail-body {
  background: #fff;
  border-radius: 8px;
  padding: 24px 28px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.section-block {
  margin-bottom: 28px;
  &:last-of-type { margin-bottom: 0; }
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
  .dot {
    width: 8px; height: 8px; border-radius: 50%; display: inline-block;
    &.blue { background: #409eff; }
  }
}

/* ===== 老人信息卡（3×3 网格） ===== */
.elderly-info-card {
  border: 1px solid #ebeef5;
  border-radius: 6px;
  padding: 18px 22px;
  background: #fafbfc;
}
.info-row {
  display: flex;
  gap: 32px;
  & + .info-row { margin-top: 12px; }
}
.info-cell {
  min-width: 160px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.info-label {
  color: #909399;
  font-size: 13px;
  white-space: nowrap;
}
.info-value {
  color: #303133;
  font-size: 13px;
}

/* ===== 行内字段 ===== */
.inline-field {
  display: flex;
  align-items: baseline;
  gap: 12px;
  padding: 4px 0;
}
.label-required {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  white-space: nowrap;
  &::before {
    content: '*';
    color: #f56c6c;
    margin-right: 4px;
  }
}
.level-value {
  font-size: 15px;
  font-weight: 700;
  color: #409eff;
}
.reason-value {
  font-size: 14px;
  color: #606266;
}

/* ===== 合同 ===== */
.contract-box {
  margin-top: 10px;
}
.contract-placeholder {
  width: 120px;
  height: 120px;
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 13px;
  background: #fafafa;
}

/* ===== 审批流 ===== */
.approval-flow {
  display: flex;
  align-items: center;
  gap: 8px;
}
.flow-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}
.flow-name {
  font-size: 13px;
  color: #606266;
  white-space: nowrap;
}
.flow-arrow {
  font-size: 18px;
  color: #909399;
  margin-top: 18px;
}

/* ===== 日志 ===== */
.log-list {
  position: relative;
  padding-left: 8px;
}
.log-item {
  display: flex;
  gap: 14px;
  position: relative;
  padding-bottom: 24px;
  &:not(:last-child)::after {
    content: '';
    position: absolute;
    left: 17px;
    top: 48px;
    bottom: 0;
    width: 1.5px;
    border-left: 1.5px dashed #dcdfe6;
  }
}
.log-left {
  flex-shrink: 0;
}
.log-right {
  flex: 1;
  padding-top: 2px;
}
.log-time {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}
.log-content {
  font-size: 14px;
  color: #303133;
}

/* ===== 底部 ===== */
.detail-footer {
  margin-top: 36px;
  display: flex;
  justify-content: center;
  padding-top: 24px;
  border-top: 1px solid #ebeef5;
}
</style>
