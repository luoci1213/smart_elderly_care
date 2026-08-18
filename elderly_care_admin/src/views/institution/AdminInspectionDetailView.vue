<template>
  <div class="admin-inspection-detail-page">
    <el-card v-loading="loading" shadow="never" class="detail-card">
      <div class="detail-head">
        <div class="head-info">
          <span class="head-name">{{ detail.inspector || '-' }}</span>
          <span class="head-meta">记录时间：{{ detail.inspectDate || detail.createdAt || '-' }}</span>
          <span class="head-meta">部门：{{ detail.deptName || '-' }}</span>
        </div>
        <el-button @click="goBack">返回</el-button>
      </div>

      <section class="inspect-section">
        <h4 class="section-title"><span class="title-dot"></span>生活护理</h4>
        <div class="field-group">
          <div class="field-item">
            <label>情况概览</label>
            <p>{{ detail.livingCareOverview || '无' }}</p>
          </div>
          <div class="field-item">
            <label>处置意见</label>
            <p>{{ detail.livingCareHandling || '无' }}</p>
          </div>
        </div>
      </section>

      <section class="inspect-section">
        <h4 class="section-title"><span class="title-dot"></span>医疗护理</h4>
        <div class="field-group">
          <div class="field-item">
            <label>情况概览</label>
            <p>{{ detail.medicalCareOverview || '无' }}</p>
          </div>
          <div class="field-item">
            <label>处置意见</label>
            <p>{{ detail.medicalCareHandling || '无' }}</p>
          </div>
        </div>
      </section>

      <section class="inspect-section">
        <h4 class="section-title"><span class="title-dot"></span>后勤保障</h4>
        <div class="field-group">
          <div class="field-item">
            <label>情况概览</label>
            <p>{{ detail.logisticsOverview || '无' }}</p>
          </div>
          <div class="field-item">
            <label>处置意见</label>
            <p>{{ detail.logisticsHandling || '无' }}</p>
          </div>
        </div>
      </section>

      <section class="inspect-section">
        <h4 class="section-title"><span class="title-dot"></span>安全隐患</h4>
        <div class="field-group">
          <div class="field-item">
            <label>情况概览</label>
            <p>{{ detail.safetyOverview || '无' }}</p>
          </div>
          <div class="field-item">
            <label>处置意见</label>
            <p>{{ detail.safetyHandling || '无' }}</p>
          </div>
        </div>
      </section>

      <section class="inspect-section">
        <h4 class="section-title"><span class="title-dot"></span>意见或建议</h4>
        <div class="field-group">
          <div class="field-item full">
            <label>查房建议</label>
            <p>{{ detail.suggestion || '无' }}</p>
          </div>
        </div>
      </section>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAdminInspection } from '@/api/institution'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = reactive({
  id: null,
  inspector: '',
  inspectDate: '',
  createdAt: '',
  deptName: '',
  livingCareOverview: '',
  livingCareHandling: '',
  medicalCareOverview: '',
  medicalCareHandling: '',
  logisticsOverview: '',
  logisticsHandling: '',
  safetyOverview: '',
  safetyHandling: '',
  suggestion: ''
})

const load = async () => {
  const id = route.query.id
  if (!id) { ElMessage.warning('缺少记录ID'); return }
  loading.value = true
  try {
    const res = await getAdminInspection(id)
    Object.assign(detail, res.data || {})
  } catch (e) {
    console.error(e)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => router.push('/institution/admin-inspection')

onMounted(load)
</script>

<style scoped lang="scss">
.admin-inspection-detail-page {
  padding: 16px;
}

.detail-card {
  border-radius: 8px;
}

.detail-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;

  .head-info {
    display: flex;
    align-items: baseline;
    flex-wrap: wrap;
    gap: 16px;
  }

  .head-name {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
  }

  .head-meta {
    font-size: 13px;
    color: #909399;
  }
}

.inspect-section {
  margin-bottom: 22px;
  padding: 18px;
  background: #fafbfc;
  border-radius: 8px;
  border: 1px solid #f0f0f0;

  .section-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 14px;
    display: flex;
    align-items: center;

    .title-dot {
      width: 4px;
      height: 16px;
      background: #409eff;
      border-radius: 2px;
      margin-right: 8px;
      display: inline-block;
      flex-shrink: 0;
    }
  }

  .field-group {
    display: flex;
    flex-wrap: wrap;
    gap: 0 16px;

    .field-item {
      flex: 1 1 100%;
      margin-bottom: 14px;
      min-width: 0;

      &:last-child {
        margin-bottom: 0;
      }

      &.half {
        flex: 1 1 calc(50% - 8px);
        min-width: 220px;
      }

      &.full {
        flex: 1 1 100%;
      }

      > label {
        display: block;
        font-size: 13px;
        color: #606266;
        font-weight: 500;
        margin-bottom: 6px;
      }

      > p {
        font-size: 13px;
        color: #303133;
        line-height: 1.7;
        background: #fff;
        padding: 12px 14px;
        border-radius: 6px;
        white-space: pre-wrap;
        word-break: break-all;
        border: 1px solid #ebeef5;
        margin: 0;
      }
    }
  }
}
</style>
