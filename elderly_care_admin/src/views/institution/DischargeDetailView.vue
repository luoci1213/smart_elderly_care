<template>
  <div class="discharge-detail-page">
    <el-card v-loading="loading" shadow="never">
      <template #header>
        <div class="detail-header">
          <span class="detail-title">出院详情</span>
          <el-tag :type="statusType(detail.status)">{{ statusLabel(detail.status) }}</el-tag>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="老人姓名">{{ detail.elderlyName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ genderText(detail.gender) }}</el-descriptions-item>
        <el-descriptions-item label="身份证号码">{{ detail.idCard || '-' }}</el-descriptions-item>
        <el-descriptions-item label="床位">{{ detail.bedNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="房间">{{ detail.roomNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detail.applicantName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="预计出院时间">{{ detail.expectedDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际出院时间">{{ detail.actualDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="出院原因" :span="2">{{ detail.dischargeReason || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ fmt(detail.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ fmt(detail.updatedAt) }}</el-descriptions-item>
      </el-descriptions>

      <div class="detail-footer">
        <el-button @click="goBack">返回</el-button>
        <el-button v-if="detail.status === 'PENDING'" type="primary" @click="goConfirm">确认出院</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDischargeDetail, confirmDischarge } from '@/api/institution'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = reactive({
  elderlyName: '', gender: '', idCard: '', bedNo: '', roomNo: '', applicantName: '',
  expectedDate: '', actualDate: '', dischargeReason: '', remark: '', status: '',
  createdAt: '', updatedAt: ''
})

const statusLabel = (s) => {
  const map = { PENDING: '待出院', COMPLETED: '已出院', CANCELLED: '已取消' }
  return map[s] || s || '-'
}
const statusType = (s) => ({ PENDING: 'warning', COMPLETED: 'success', CANCELLED: 'info' }[s] || 'info')
const genderText = (g) => (g === 'M' ? '男' : g === 'F' ? '女' : '-')
const fmt = (v) => {
  if (!v) return '-'
  const s = String(v)
  return s.length >= 10 ? s.substring(0, 10) : s
}

const load = async () => {
  const id = route.query.id
  if (!id) { ElMessage.warning('缺少记录ID'); return }
  loading.value = true
  try {
    const res = await getDischargeDetail(id)
    Object.assign(detail, res.data || {})
  } catch (e) {
    console.error(e)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => router.push('/institution/check-out')

const goConfirm = async () => {
  try {
    await confirmDischarge(route.query.id)
    ElMessage.success('已确认出院')
    load()
  } catch (e) { ElMessage.error('操作失败') }
}

onMounted(load)
</script>

<style scoped lang="scss">
.discharge-detail-page { padding: 16px; }
.detail-header { display: flex; align-items: center; justify-content: space-between; }
.detail-title { font-size: 16px; font-weight: 600; color: #303133; }
.detail-footer { margin-top: 20px; display: flex; gap: 12px; justify-content: flex-end; }
</style>
