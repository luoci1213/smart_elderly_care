<template>
  <div class="outing-register-detail">
    <!-- 申请信息 -->
    <div class="section-card">
      <div class="section-title"><span class="title-dot"></span> 申请信息</div>

      <div class="sub-section">
        <div class="sub-title">* 老人信息</div>
        <el-descriptions :column="3" border size="small" class="info-table">
          <el-descriptions-item label="头像" :width="100">
            <AvatarCell v-if="detail.elderlyName" :name="detail.elderlyName" :src="getAvatar(detail.elderlyName)" :size="40" />
            <span v-else>--</span>
          </el-descriptions-item>
          <el-descriptions-item label="身份证号">{{ detail.idCard || '--' }}</el-descriptions-item>
          <el-descriptions-item label="房间号">{{ detail.roomNo || '--' }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ detail.elderlyName || '--' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ detail.elderlyPhone || '--' }}</el-descriptions-item>
          <el-descriptions-item label="床位号">{{ detail.bedNo || '--' }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ detail.gender === 1 ? '男' : detail.gender === 0 ? '女' : '--' }}</el-descriptions-item>
          <el-descriptions-item label="家庭地址" :span="2">{{ detail.familyAddress || '--' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="info-row-group">
        <div class="info-row"><span class="info-label">陪同人类型：</span><span class="info-value">{{ accompanyTypeLabel(detail.accompanyType) }}</span></div>
        <div class="info-row"><span class="info-label">陪同人姓名：</span><span class="info-value">{{ detail.accompanyName || '--' }}</span></div>
        <div class="info-row"><span class="info-label">陪同人电话：</span><span class="info-value">{{ detail.accompanyPhone || '--' }}</span></div>
        <div class="info-row"><span class="info-label">陪同人地址：</span><span class="info-value">{{ detail.accompanyAddress || '--' }}</span></div>
        <div class="info-row"><span class="info-label">外出时间：</span><span class="info-value">{{ detail.outingDate || '--' }}</span></div>
        <div class="info-row"><span class="info-label">计划返回时间：</span><span class="info-value">{{ detail.expectedReturn || '--' }}</span></div>
        <div class="info-row"><span class="info-label">外出原因：</span><span class="info-value">{{ detail.outingReason || '--' }}</span></div>
        <div class="info-row" v-if="detail.extensionDate"><span class="info-label">延后返回日期：</span><span class="info-value">{{ detail.extensionDate }}</span></div>
        <div class="info-row" v-if="detail.extensionReason"><span class="info-label">延长期因：</span><span class="info-value">{{ detail.extensionReason }}</span></div>
      </div>
    </div>

    <!-- 日志 -->
    <div class="section-card">
      <div class="section-title"><span class="title-dot"></span> 日志</div>
      <div v-if="logs.length" class="timeline-wrap">
        <el-timeline>
          <el-timeline-item
            v-for="(log, idx) in logs"
            :key="idx"
            :timestamp="log.time"
            placement="top"
          >
            <div class="log-item">
              <div class="log-header">
                <AvatarCell v-if="log.operatorName" :name="log.operatorName" :src="getAvatar(log.operatorName)" :size="28" />
                <span class="log-time">{{ log.time }}</span>
              </div>
              <p class="log-content">{{ log.content }}</p>
              <div v-if="log.images && log.images.length" class="log-images">
                <el-image
                  v-for="(img, i) in log.images"
                  :key="i"
                  :src="img"
                  fit="cover"
                  class="log-img"
                  :preview-src-list="log.images"
                  :initial-index="i"
                />
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
      <el-empty v-else description="暂无日志记录" :image-size="80" />
    </div>

    <!-- 返回 -->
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
const logs = ref([])

const accompanyTypeMap = {
  FAMILY: '家属',
  STAFF: '护工',
  OTHER: '其他'
}
function accompanyTypeMapLabel(type) {
  return accompanyTypeMap[type] || type || '--'
}

async function fetchDetail() {
  const id = route.params.id
  if (!id) return
  try {
    const res = await axios.get(`/web/institution/outing-register/${id}`)
    detail.value = res.data || {}
    // 尝试加载日志
    try {
      const logRes = await axios.get(`/web/institution/outing-register/${id}/logs`)
      logs.value = logRes.data || []
    } catch (e) {
      // 日志接口不存在时忽略
      logs.value = []
    }
  } catch (e) {
    console.error('加载外出登记详情失败:', e)
  }
}

function goBack() {
  router.back()
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped lang="scss">
.outing-register-detail {
  padding: 20px;
  max-width: 960px;
}
.section-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.title-dot {
  width: 4px;
  height: 15px;
  background: #409eff;
  border-radius: 2px;
  flex-shrink: 0;
}
.sub-section {
  margin-bottom: 16px;
}
.sub-title {
  font-size: 13px;
  color: #606266;
  margin-bottom: 10px;
}
.info-table {
  margin-bottom: 4px;
}
.info-row-group {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px 30px;
  padding-top: 8px;
}
.info-row {
  font-size: 14px;
  line-height: 1.8;
}
.info-label {
  color: #909399;
  flex-shrink: 0;
}
.info-value {
  color: #303133;
}
.timeline-wrap {
  padding: 10px 0;
}
.log-item {
  padding-bottom: 4px;
}
.log-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}
.log-time {
  font-size: 13px;
  color: #909399;
}
.log-content {
  margin: 4px 0 0;
  color: #303133;
  font-size: 14px;
  line-height: 1.6;
}
.log-images {
  display: flex;
  gap: 8px;
  margin-top: 8px;
  flex-wrap: wrap;
}
.log-img {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  border: 1px solid #ebeef5;
}
.footer-bar {
  text-align: center;
  padding: 10px 0 20px;
}
</style>
