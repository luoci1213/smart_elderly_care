<template>
  <div class="bed-change-detail">
    <!-- 顶部状态 -->
    <div class="detail-header">
      <span class="status-badge" :class="'status-' + detail.status">{{ statusText(detail.status) }}</span>
    </div>

    <!-- 老人信息 -->
    <div class="section-block">
      <div class="section-title"><span class="title-bar"></span> 老人信息</div>
      <div class="info-card">
        <div class="info-row"><span class="info-label">头像：</span>
          <el-avatar :size="40" :src="resolveUrl(detail.avatar)" />
          <span class="info-label ml20">身份证号：</span><span class="info-value">{{ detail.idCard || '-' }}</span>
          <span class="info-label ml20">房间号：</span><span class="info-value">{{ detail.originalRoom || '-' }}{{ detail.originalBed ? detail.originalBed.replace(detail.originalRoom || '', '') : '' }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">姓名：</span><span class="info-value name-val">{{ detail.elderlyName || '-' }}</span>
          <span class="info-label ml20">联系电话：</span><span class="info-value">{{ detail.phone || '-' }}</span>
          <span class="info-label ml20">床位号：</span><span class="info-value">{{ detail.originalBed || '-' }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">性别：</span><span class="info-value">{{ detail.gender === 'M' ? '男' : '女' }}</span>
          <span class="info-label ml20">家庭地址：</span><span class="info-value">{{ detail.address || '-' }}</span>
        </div>
      </div>
    </div>

    <!-- 更换床位 -->
    <div class="section-block">
      <div class="info-row">
        <span class="info-label required">更换床位为</span>
        <span class="info-value target-bed">{{ detail.targetBed || '-' }}</span>
      </div>
    </div>

    <!-- 更换原因 -->
    <div class="section-block">
      <div class="info-row">
        <span class="info-label required">更换原因</span>
        <span class="info-value reason-text">{{ detail.reason || '-' }}</span>
      </div>
    </div>

    <!-- 审批流程 -->
    <div class="section-block">
      <div class="section-title"><span class="title-bar"></span> 审批流程</div>
      <div class="flow-row">
        <template v-for="(node, idx) in (detail.approvalFlow || [])" :key="idx">
          <div class="flow-node">
            <el-avatar :size="36" :src="resolveUrl(node.avatar)" :class="{ 'opacity-50': !node.done }" />
            <span class="flow-name" :class="{ 'text-gray': !node.done }">{{ node.name }}</span>
          </div>
          <span v-if="idx < (detail.approvalFlow || []).length - 1" class="flow-arrow">></span>
        </template>
      </div>
    </div>

    <!-- 日志 -->
    <div class="section-block">
      <div class="section-title"><span class="title-bar"></span> 日志</div>
      <div class="log-timeline">
        <div v-for="(log, idx) in (detail.logs || [])" :key="idx" class="log-item">
          <div class="log-left">
            <el-avatar :size="28" :src="resolveUrl(log.avatar)" />
            <div v-if="idx < (detail.logs || []).length - 1" class="log-line"></div>
          </div>
          <div class="log-right">
            <div class="log-time">{{ log.time }}</div>
            <div class="log-action">{{ log.user }} {{ log.action }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="btn-wrap" v-if="detail.status === 0">
      <el-button type="primary" @click="handleApprove(1)">审批通过</el-button>
      <el-button @click="handleApprove(2)">审批拒绝</el-button>
      <el-button @click="goBack">返回</el-button>
    </div>
    <div class="btn-wrap" v-else>
      <el-button @click="goBack">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getBedChangeDetail, approveBedChangeApi, rejectBedChangeApi } from '@/api/institution'

const route = useRoute()
const router = useRouter()
const detail = ref({})

function resolveUrl(url) {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return 'http://localhost:8080/api' + url
}

function statusText(s) {
  return { 0: '待审批', 1: '审批通过', 2: '审批拒绝' }[s] || '未知'
}

async function loadDetail() {
  const id = route.query.id
  if (!id) return
  try {
    const res = await getBedChangeDetail(id)
    detail.value = res.data || {}
  } catch (e) { console.error(e) }
}

function goBack() { router.back() }

async function handleApprove(type) {
  try {
    const fn = type === 1 ? approveBedChangeApi : rejectBedChangeApi
    await fn(detail.value.changeId)
    ElMessage.success(type === 1 ? '已通过' : '已拒绝')
    router.back()
  } catch (e) { /* handled */ }
}

onMounted(loadDetail)
</script>

<style scoped>
.bed-change-detail { padding: 16px; background: #fff; border-radius: 4px; }

.detail-header { display: flex; justify-content: flex-end; margin-bottom: 16px; }
.status-badge {
  padding: 4px 16px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
}
.status-0 { background: #fdf6ec; color: #e6a23c; }
.status-1 { background: #f0f9eb; color: #67c23a; }
.status-2 { background: #fef0f0; color: #f56c6c; }

.section-block { margin-bottom: 24px; }
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.title-bar {
  width: 4px;
  height: 16px;
  background: #409eff;
  border-radius: 2px;
  display: inline-block;
}

.info-card {
  padding: 16px 20px;
  background: #fafafa;
  border-radius: 4px;
}
.info-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  font-size: 14px;
  line-height: 1.8;
}
.info-row:last-child { margin-bottom: 0; }
.info-label { color: #909399; white-space: nowrap; min-width: 70px; }
.info-label.required::before { content: '*'; color: #f56c6c; margin-right: 2px; }
.info-value { color: #303133; }
.name-val { font-weight: 500; }
.target-bed { font-weight: 600; color: #303133; }
.reason-text { color: #606266; max-width: 600px; }
.ml20 { margin-left: 20px; }

/* 审批流程 */
.flow-row { display: flex; align-items: center; gap: 12px; padding: 8px 0; }
.flow-node { display: flex; flex-direction: column; align-items: center; gap: 4px; }
.flow-name { font-size: 12px; color: #303133; }
.flow-arrow { color: #c0c4cc; font-size: 16px; }
.opacity-50 { opacity: 0.5; }
.text-gray { color: #c0c4cc; }

/* 日志时间线 */
.log-timeline { padding: 4px 0; }
.log-item { display: flex; gap: 12px; position: relative; }
.log-left { display: flex; flex-direction: column; align-items: center; }
.log-line {
  width: 2px;
  flex: 1;
  background: #dcdfe6;
  margin-top: 4px;
  min-height: 30px;
}
.log-right { padding-top: 2px; }
.log-time { font-size: 13px; color: #909399; margin-bottom: 2px; }
.log-action { font-size: 13px; color: #606266; }

.btn-wrap { display: flex; justify-content: center; gap: 12px; margin-top: 32px; padding-bottom: 16px; }
</style>
