<template>
  <div class="detail-page">
    <!-- 状态标签 -->
    <div class="status-header">
      <span :class="'status-tag status-' + (detail.status || '').toLowerCase()">{{ getStatusText(detail.status) }}</span>
    </div>

    <!-- 老人信息 -->
    <div class="section-title"><span class="bar"></span> 老人信息</div>

    <!-- 老人信息 -->
    <div class="info-card">
      <div class="card-label">* 老人信息</div>
      <div class="info-grid">
        <div class="info-item"><label>头像：</label><AvatarCell :src="resolveUrl(detail.avatar)" :size="40" /></div>
        <div class="info-item"><label>身份证号：</label>{{ detail.idCard || '-' }}</div>
        <div class="info-item"><label>房间号：</label>{{ detail.roomNo || '-' }}</div>
        <div class="info-item"><label>姓名：</label>{{ detail.name || detail.elderlyName || '-' }}</div>
        <div class="info-item"><label>联系电话：</label>{{ detail.phone || '-' }}</div>
        <div class="info-item"><label>床位号：</label>{{ detail.bedNo || '-' }}</div>
        <div class="info-item"><label>性别：</label>{{ detail.gender || '-' }}</div>
        <div class="info-item"><label>家庭地址：</label>{{ detail.address || '-' }}</div>
        <div class="info-item"><label>护理等级：</label>{{ detail.careLevel || detail.oldLevel || '-' }}<router-link to="#" style="color:#409eff;margin-left:8px;font-size:12px;">查看详情 >></router-link></div>
      </div>
    </div>

    <!-- 变更信息 -->
    <div class="change-info">
      <div class="info-row"><span class="required">*</span> 更换等级为 &nbsp;&nbsp; <strong>{{ detail.newLevel || '-' }}</strong></div>
      <div class="info-row"><span class="required">*</span> 更换原因 &nbsp;&nbsp; {{ detail.changeReason || '-' }}</div>
    </div>

    <!-- 审批流程 -->
    <div class="section-title"><span class="bar"></span> 审批流程</div>
    <div class="approval-flow" v-if="detail.approvalFlow && detail.approvalFlow.length">
      <template v-for="(node, idx) in detail.approvalFlow" :key="idx">
        <div class="flow-node">
          <AvatarCell :src="resolveUrl(node.avatar)" :size="42" />
          <div class="flow-name">{{ node.name }}</div>
        </div>
        <span v-if="idx < detail.approvalFlow.length - 1" class="flow-arrow">></span>
      </template>
    </div>

    <!-- 日志 -->
    <div class="section-title"><span class="bar"></span> 日志</div>
    <div class="timeline" v-if="detail.logs && detail.logs.length">
      <div class="timeline-item" v-for="(log, idx) in detail.logs" :key="idx">
        <AvatarCell :src="''" :size="36" />
        <div class="timeline-content">
          <div class="time">{{ formatTime(detail.createdAt) }}</div>
          <div class="desc">{{ log }}</div>
        </div>
        <div v-if="idx < detail.logs.length - 1" class="timeline-line"></div>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="action-btns" v-if="detail.status === 'PENDING'">
      <el-button type="primary" @click="handleApprove">审批通过</el-button>
      <el-button @click="handleReject">审批拒绝</el-button>
      <el-button @click="goBack">返回</el-button>
    </div>
    <div class="action-btns" v-else>
      <el-button @click="goBack">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCareLevelChangeDetail, approveCareLevelChangeApi, rejectCareLevelChangeApi } from '@/api/institution'
import AvatarCell from '@/components/common/AvatarCell.vue'
import { getAvatar } from '@/utils/avatar'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const detail = ref({})

function resolveUrl(url) {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return getAvatar(url)
}

const statusMap = { PENDING: '待审批', APPROVED: '审批通过', REJECTED: '审批拒绝' }
function getStatusText(s) { return statusMap[s] || s || '-' }

function formatTime(t) {
  if (!t) return ''
  const d = new Date(t)
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())} ${pad(d.getHours())}: ${pad(d.getMinutes())} :00`
}

async function loadDetail() {
  const id = route.params.id
  if (!id) return
  try {
    const res = await getCareLevelChangeDetail(id)
    detail.value = res.data || {}
  } catch (e) { console.error(e) }
}

async function handleApprove() {
  try {
    await approveCareLevelChangeApi(detail.value.id)
    ElMessage.success('已通过')
    loadDetail()
  } catch (e) { console.error(e) }
}

async function handleReject() {
  try {
    await rejectCareLevelChangeApi(detail.value.id)
    ElMessage.success('已拒绝')
    loadDetail()
  } catch (e) { console.error(e) }
}

function goBack() {
  router.push('/institution/care-level-approval')
}

onMounted(() => { loadDetail() })
</script>

<style scoped lang="scss">
.detail-page { padding: 24px; background: #f5f7fa; min-height: calc(100vh - 120px); }

.status-header { text-align: right; margin-bottom: 16px; }

.status-tag {
  display: inline-block; padding: 6px 20px; border-radius: 4px;
  font-size: 15px; font-weight: 600;
  &.status-pending { background: #fdf6ec; color: #e6a23c; border: 1px solid #faecd8; }
  &.status-approved { background: #f0f9eb; color: #67c23a; border: 1px solid #e1f3d8; }
  &.status-rejected { background: #fef0f0; color: #f56c6c; border: 1px solid #fde2e2; }
}

.section-title { font-size: 15px; font-weight: 600; margin: 20px 0 14px; display: flex; align-items: center; gap: 8px;
  .bar { width: 4px; height: 16px; background: #409eff; border-radius: 2px; }
}

.info-card {
  background: #fff; padding: 18px 22px; border-radius: 6px; border: 1px solid #ebeef5;
  .card-label { font-size: 13px; color: #606266; margin-bottom: 10px; }
}

.info-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px 30px; }
.info-item { display: flex; align-items: center; font-size: 14px;
  label { color: #909399; white-space: nowrap; min-width: 70px; }
}

.change-info { background: #fff; padding: 16px 22px; border-radius: 6px; border: 1px solid #ebeef5; margin-top: 14px;
  .info-row { padding: 8px 0; font-size: 14px; line-height: 1.8;
    .required { color: #f56c6c; }
  }
}

.approval-flow { display: flex; align-items: center; gap: 16px; padding: 16px 0; }
.flow-node { display: flex; flex-direction: column; align-items: center; gap: 6px; }
.flow-name { font-size: 12px; color: #606266; }
.flow-arrow { color: #c0c4cc; font-size: 16px; }

.timeline { position: relative; padding-left: 8px; }
.timeline-item { display: flex; gap: 14px; position: relative; padding-bottom: 28px;
  .timeline-content {
    .time { font-size: 13px; color: #909399; margin-bottom: 4px; }
    .desc { font-size: 14px; color: #303133; }
  }
  .timeline-line { position: absolute; left: 17px; top: 44px; width: 2px; height: calc(100% - 20px); background: #dcdfe6; }
}
.timeline-item:last-child .timeline-line { display: none; }

.action-btns { margin-top: 32px; display: flex; justify-content: center; gap: 12px; }
</style>
