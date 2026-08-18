<template>
  <div class="outing-detail-page">
    <!-- 状态标签 -->
    <div class="status-header">
      <span class="status-badge" :class="'badge-' + (detail.status || '').toLowerCase()">{{ getStatusText(detail.status) }}</span>
    </div>

    <!-- 申请信息 -->
    <div class="section-card">
      <div class="section-title"><span class="title-dot"></span> 申请信息</div>

      <div class="info-card">
        <div class="card-label">* 老人信息</div>
        <div class="elderly-info-grid">
          <div class="info-item"><span class="label">头像：</span><AvatarCell :avatar="detail.avatar" :name="detail.elderlyName" :size="42" hide-name /></div>
          <div class="info-item"><span class="label">身份证号：</span><span class="value">{{ detail.idCard || '-' }}</span></div>
          <div class="info-item"><span class="label">房间号：</span><span class="value">{{ detail.roomNo ? detail.roomNo + '室' : '-' }}</span></div>
          <div class="info-item"><span class="label">姓名：</span><span class="value name-val">{{ detail.elderlyName || '-' }}</span></div>
          <div class="info-item"><span class="label">联系电话：</span><span class="value">{{ detail.phone || '-' }}</span></div>
          <div class="info-item"><span class="label">床位号：</span><span class="value">{{ detail.bedNo || '-' }}</span></div>
          <div class="info-item"><span class="label">性别：</span><span class="value">{{ detail.gender === 'M' ? '男' : detail.gender === 'F' ? '女' : '-' }}</span></div>
          <div class="info-item"><span class="label">家庭地址：</span><span class="value">{{ detail.addressBefore || '-' }}</span></div>
        </div>
      </div>

      <el-descriptions :column="2" border size="default" style="margin-top: 16px;">
        <el-descriptions-item label="陪同人类型">{{ accompanyTypeMap[detail.accompanyType] || detail.accompanyType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="陪同人姓名">{{ detail.accompanyName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="陪同人电话">{{ detail.accompanyPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="陪同人地址">{{ detail.accompanyAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="外出时间">{{ detail.outingDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="计划返回时间">{{ formatDate(detail.expectedReturn) }}</el-descriptions-item>
        <el-descriptions-item label="外出原因" :span="2">{{ detail.outingReason || '-' }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <!-- 审批流程 -->
    <div class="section-card">
      <div class="section-title"><span class="title-dot"></span> 审批流程</div>
      <div class="approval-flow" v-if="detail.approvalFlow && detail.approvalFlow.length">
        <template v-for="(node, idx) in detail.approvalFlow" :key="idx">
          <div class="flow-node">
            <img v-if="node.avatar" :src="resolveUrl(node.avatar)" class="flow-avatar" />
            <div v-else class="flow-avatar-placeholder">{{ (node.name || '?')[0] }}</div>
            <span class="flow-name">{{ node.name }}</span>
          </div>
          <span v-if="idx < detail.approvalFlow.length - 1" class="flow-arrow">></span>
        </template>
      </div>
      <div v-else class="empty-text">暂无审批流程</div>
    </div>

    <!-- 日志 -->
    <div class="section-card">
      <div class="section-title"><span class="title-dot"></span> 日志</div>
      <div class="log-timeline" v-if="detail.logs && detail.logs.length">
        <div v-for="(log, idx) in detail.logs" :key="idx" class="log-item">
          <div class="log-avatar-wrap">
            <div class="log-avatar-placeholder small">{{ (log.user || '?')[0] }}</div>
          </div>
          <div class="log-content">
            <div class="log-time">{{ log.time || '-' }}</div>
            <div class="log-action">{{ log.user || '' }} {{ log.action || '' }}</div>
          </div>
          <div v-if="idx < detail.logs.length - 1" class="log-line"></div>
        </div>
      </div>
      <div v-else class="empty-text">暂无日志</div>
    </div>

    <!-- 操作按钮 -->
    <div class="footer-bar">
      <el-button type="primary" @click="handleApprove" v-if="detail.status === 'PENDING'">审批通过</el-button>
      <el-button @click="handleReject" v-if="detail.status === 'PENDING'">审批拒绝</el-button>
      <el-button @click="goBack">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AvatarCell from '@/components/common/AvatarCell.vue'
import { getOutingDetail, approveOuting, rejectOuting } from '@/api/institution'
import { getAvatar } from '@/utils/avatar'

const route = useRoute()
const router = useRouter()
const detail = ref({})

const statusMap = {
  PENDING: '待审批',
  APPROVED: '审批通过',
  REJECTED: '审批拒绝'
}

const accompanyTypeMap = {
  FAMILY: '家属',
  STAFF: '员工',
  OTHER: '其他'
}

function getStatusText(s) { return statusMap[s] || s || '-' }

function resolveUrl(url) {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return getAvatar(url)
}

function formatDate(d) {
  if (!d) return '-'
  const s = String(d)
  return s.replace('T', ' ').substring(0, 16)
}

async function loadDetail() {
  const id = route.params.id
  if (!id) return
  try {
    const res = await getOutingDetail(id)
    detail.value = res.data || {}
  } catch (e) { console.error(e) }
}

const handleApprove = () => {
  ElMessageBox.confirm('确认通过该外出申请？', '提示', { type: 'warning' }).then(async () => {
    try {
      await approveOuting(detail.value.outingId)
      ElMessage.success('已通过')
      router.back()
    } catch (e) { console.error(e) }
  })
}

const handleReject = () => {
  ElMessageBox.confirm('确认驳回该外出申请？', '提示', { type: 'warning' }).then(async () => {
    try {
      await rejectOuting(detail.value.outingId)
      ElMessage.success('已驳回')
      router.back()
    } catch (e) { console.error(e) }
  })
}

function goBack() { router.back() }

onMounted(() => { loadDetail() })
</script>

<style scoped lang="scss">
.outing-detail-page { padding: 20px; background: #f5f7fa; min-height: calc(100vh - 120px); }

.status-header { text-align: right; margin-bottom: 12px; }
.status-badge {
  display: inline-block; padding: 4px 16px; border-radius: 4px;
  font-size: 14px; font-weight: 600;
  &.badge-pending { background: #fdf6ec; color: #e6a23c; }
  &.badge-approved { background: #f0f9eb; color: #67c23a; }
  &.badge-rejected { background: #fef0f0; color: #f56c6c; }
}

.section-card {
  background: #fff; border-radius: 8px; padding: 20px 24px;
  margin-bottom: 16px; box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.section-title {
  font-size: 15px; font-weight: 600; color: #303133;
  margin-bottom: 16px; display: flex; align-items: center; gap: 6px;
}
.title-dot { width: 4px; height: 16px; background: #409eff; border-radius: 2px; flex-shrink: 0; }

.info-card { border: 1px solid #ebeef5; border-radius: 4px; padding: 16px 20px; }
.card-label { font-size: 13px; color: #606266; margin-bottom: 12px; }
.elderly-info-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px 24px; }
.info-item { display: flex; align-items: center; gap: 4px; font-size: 14px; }
.label { color: #909399; white-space: nowrap; min-width: 70px; }
.value { color: #303133; }
.name-val { color: #409eff; font-weight: 500; }

.approval-flow { display: flex; align-items: center; gap: 12px; padding: 10px 0; }
.flow-node { display: flex; flex-direction: column; align-items: center; gap: 4px; }
.flow-avatar { width: 44px; height: 44px; border-radius: 50%; object-fit: cover; border: 2px solid #ebeef5; }
.flow-avatar-placeholder { width: 44px; height: 44px; border-radius: 50%; background: #409eff; color: #fff; display: flex; align-items: center; justify-content: center; font-size: 16px; font-weight: 600; }
.flow-name { font-size: 12px; color: #606266; }
.flow-arrow { color: #c0c4cc; font-size: 18px; font-weight: bold; }

.log-timeline { position: relative; padding-left: 20px; }
.log-item { position: relative; padding-bottom: 20px; padding-left: 28px; }
.log-avatar-wrap { position: absolute; left: -20px; top: 2px; }
.log-avatar-placeholder.small { width: 32px; height: 32px; border-radius: 50%; background: #909399; color: #fff; display: flex; align-items: center; justify-content: center; font-size: 12px; font-weight: 600; }
.log-content { }
.log-time { font-size: 13px; color: #909399; margin-bottom: 4px; }
.log-action { font-size: 14px; color: #303133; }
.log-line { position: absolute; left: -5px; top: 36px; width: 1px; height: calc(100% - 4px); background: #dcdfe6; }

.empty-text { color: #909399; font-size: 14px; padding: 12px 0; }

.footer-bar { text-align: center; padding: 20px 0; gap: 12px; display: flex; justify-content: center; }
</style>
