<template>
  <div class="cs-detail-view">
    <!-- 投诉建议信息 -->
    <div class="section">
      <div class="section-title"><span class="title-bar"></span>投诉建议信息</div>
      <div class="info-list">
        <div class="info-row">
          <span class="info-label">标题</span>
          <span class="info-value">{{ data.title }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">状态</span>
          <span class="info-value">
            <el-tag :type="data.status === 'PENDING' ? 'warning' : 'success'" size="small">{{ statusLabel(data.status) }}</el-tag>
          </span>
        </div>
        <div class="info-row">
          <span class="info-label">反馈渠道</span>
          <span class="info-value">{{ data.channel || '-' }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">投诉建议人</span>
          <span class="info-value">{{ data.submitterName || '-' }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">投诉时间</span>
          <span class="info-value">{{ formatTime(data.createdAt) }}</span>
        </div>
        <div class="info-row" v-if="data.handledAt">
          <span class="info-label">完成处理时间</span>
          <span class="info-value">{{ formatTime(data.handledAt) }}</span>
        </div>
        <div class="info-row" v-if="data.handlerName">
          <span class="info-label">任务执行人</span>
          <span class="info-value">{{ data.handlerName }}</span>
        </div>
        <div class="info-row full">
          <span class="info-label">投诉建议内容</span>
          <span class="info-value content-text">{{ data.content }}</span>
        </div>
      </div>
    </div>

    <!-- 处理日志 -->
    <div class="section" v-if="timelineItems.length > 0">
      <div class="section-title"><span class="title-bar"></span>处理日志</div>
      <div class="timeline-list">
        <div class="timeline-item" v-for="(item, idx) in timelineItems" :key="idx">
          <div class="tl-avatar">
            <el-avatar :size="36" :style="{ background: item.color }">{{ item.name[0] }}</el-avatar>
          </div>
          <div class="tl-body">
            <div class="tl-time">{{ item.time }}</div>
            <div class="tl-content">{{ item.content }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 返回按钮 -->
    <div class="page-footer">
      <el-button @click="goBack">返回</el-button>
    </div>

    <div v-if="loading" v-loading="true" style="min-height:200px"></div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { listComplaintSuggestions } from '@/api/institution'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const data = ref({})

function statusLabel(status) {
  const map = { PENDING: '待处理', RESOLVED: '已处理' }
  return map[status] || status
}
function formatTime(val) {
  if (!val) return ''
  return String(val).replace('T', ' ')
}
function goBack() {
  router.push('/institution/complaint-suggestion')
}

const timelineItems = computed(() => {
  const items = []
  // 创建记录
  if (data.value.createdAt) {
    items.push({
      name: data.value.creatorName || data.value.submitterName || '?',
      time: formatTime(data.value.createdAt),
      content: `${data.value.creatorName || data.value.submitterName || '用户'} 提交了${data.value.type === 'COMPLAINT' ? '投诉' : '建议'}：${data.value.title || ''}`,
      color: '#67c23a'
    })
  }
  // 处理记录
  if (data.value.handlerName && data.value.handledAt) {
    items.push({
      name: data.value.handlerName,
      time: formatTime(data.value.handledAt),
      content: `${data.value.handlerName} 已处理该${data.value.type === 'COMPLAINT' ? '投诉' : '建议'}，处理结果：${data.value.handleResult || '已完成'}`,
      color: '#409eff'
    })
  }
  return items
})

async function loadData() {
  loading.value = true
  try {
    const res = await listComplaintSuggestions({ pageNum: 1, pageSize: 999 })
    const records = res.data.records || []
    const id = Number(route.query.id)
    data.value = records.find(r => r.id === id) || records[0] || {}
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.cs-detail-view { padding: 20px; }

.section {
  background: #fff;
  border-radius: 8px;
  padding: 24px 28px;
  margin-bottom: 20px;
}
.section-title {
  display: flex;
  align-items: center;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 18px;
}
.title-bar {
  display: inline-block;
  width: 4px;
  height: 15px;
  background: #409eff;
  border-radius: 2px;
  margin-right: 8px;
}

/* 信息列表 - 每行标签+内容 */
.info-list { }
.info-row {
  display: flex;
  align-items: baseline;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
}
.info-row:last-child { border-bottom: none; }
.info-row.full { flex-direction: column; align-items: flex-start; }
.info-label {
  flex-shrink: 0;
  width: 110px;
  font-size: 14px;
  color: #909399;
}
.info-value {
  flex: 1;
  font-size: 14px;
  color: #303133;
  word-break: break-all;
}
.content-text {
  white-space: pre-wrap;
  line-height: 1.7;
  margin-top: 4px;
}

/* 处理日志 */
.timeline-list { padding-top: 4px; }
.timeline-item {
  display: flex;
  gap: 14px;
  position: relative;
}
.timeline-item + .timeline-item::before {
  content: '';
  position: absolute;
  left: 17px;
  top: 48px;
  bottom: -8px;
  width: 2px;
  background: #e4e7ed;
}
.tl-avatar { flex-shrink: 0; padding-top: 2px; }
.tl-body { flex: 1; padding-bottom: 20px; }
.tl-time { font-size: 13px; color: #909399; margin-bottom: 4px; }
.tl-content { font-size: 14px; color: #303133; line-height: 1.6; }

/* 底部返回按钮 */
.page-footer {
  text-align: center;
  padding: 16px 0 8px;
}
</style>
