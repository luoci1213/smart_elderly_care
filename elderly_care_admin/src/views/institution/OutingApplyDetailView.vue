<template>
  <div class="outing-detail-page">
    <div class="section-card">
      <div class="section-title"><span class="title-dot"></span> 外出申请详情</div>
      <el-descriptions :column="2" border size="default" v-if="detail.outingId">
        <el-descriptions-item label="老人姓名">
          <AvatarCell v-if="detail.elderlyName" :name="detail.elderlyName" :src="getAvatar(detail.elderlyName)" :size="32" />
          <span v-else>--</span>
        </el-descriptions-item>
        <el-descriptions-item label="床位号">{{ detail.bedNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="外出时间" :span="2">{{ detail.dateRange || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审批状态">
          <el-tag :type="getStatusType(detail.status)">{{ getStatusLabel(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ $fmt(detail.createdAt) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="陪同人员类型">{{ getAccompanyTypeLabel(detail.accompanyType) }}</el-descriptions-item>
        <el-descriptions-item label="陪同人员姓名">{{ detail.accompanyName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="陪同人员电话">{{ detail.accompanyPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="陪同人员地址">{{ detail.accompanyAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="外出原因" :span="2">{{ detail.outingReason || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-else description="数据加载中..." :image-size="80" />
    </div>

    <div class="footer-bar">
      <el-button @click="goBack">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from '@/utils/request'
import AvatarCell from '@/components/common/AvatarCell.vue'
import { getAvatar } from '@/utils/avatar'

const route = useRoute()
const router = useRouter()
const detail = ref({})

const statusMap = {
  PENDING: { label: '待审批', type: 'warning' },
  APPROVED: { label: '审批通过', type: 'success' },
  REJECTED: { label: '审批拒绝', type: 'danger' },
  OUT: { label: '外出中', type: '' },
  RETURNED: { label: '已返回', type: 'info' }
}
const accompanyTypeMap = {
  FAMILY: '家属',
  STAFF: '护工',
  OTHER: '其他'
}

function getStatusLabel(status) { return statusMap[status]?.label || status || '-' }
function getStatusType(status) { return statusMap[status]?.type || 'info' }
function getAccompanyTypeLabel(type) { return accompanyTypeMap[type] || type || '-' }

async function fetchDetail() {
  const id = route.params.id
  if (!id) return
  try {
    const res = await axios.get(`/web/institution/outing/${id}`)
    detail.value = res.data || {}
  } catch (e) {
    console.error('加载外出申请详情失败:', e)
  }
}

function goBack() { router.back() }

onMounted(() => { fetchDetail() })
</script>

<style scoped lang="scss">
.outing-detail-page {
  padding: 20px;
  max-width: 800px;
}
.section-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.title-dot {
  width: 4px;
  height: 16px;
  background: #409eff;
  border-radius: 2px;
  flex-shrink: 0;
}
.footer-bar {
  text-align: center;
  padding: 20px 0;
}
</style>
