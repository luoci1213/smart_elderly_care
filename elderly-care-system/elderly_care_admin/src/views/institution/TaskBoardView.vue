<template>
  <div class="task-board-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <div class="search-item">
        <label>负责人：</label>
        <el-input v-model="searchForm.assigneeName" placeholder="请输入执行人姓名" clearable style="width: 220px" />
      </div>
      <div class="search-item">
        <label>任务状态：</label>
        <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 160px">
          <el-option label="进行中" :value="0" />
          <el-option label="已完成" :value="1" />
          <el-option label="逾期未完成" :value="2" />
        </el-select>
      </div>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- Tab 筛选 -->
    <div class="tab-filter">
      <div
        class="tab-item"
        :class="{ active: activeTab === 'all' }"
        @click="switchTab('all')"
      >全部（{{ stats.all || 0 }}）</div>
      <div
        class="tab-item"
        :class="{ active: activeTab === '0' }"
        @click="switchTab('0')"
      >进行中（{{ stats['0'] || 0 }}）</div>
      <div
        class="tab-item"
        :class="{ active: activeTab === '1' }"
        @click="switchTab('1')"
      >已完成（{{ stats['1'] || 0 }}）</div>
      <div
        class="tab-item"
        :class="{ active: activeTab === '2' }"
        @click="switchTab('2')"
      >逾期未完成（{{ stats['2'] || 0 }}）</div>
    </div>

    <!-- 卡片网格 -->
    <div class="card-grid" v-loading="loading">
      <div class="task-card" v-for="item in list" :key="item.taskId">
        <div class="card-header">
          <span class="task-name">{{ item.taskName }}</span>
          <el-avatar :size="32" :src="getAvatar(item.assigneeName)">
            {{ (item.assigneeName || '?').charAt(0) }}
          </el-avatar>
        </div>
        <div class="card-status" :class="'status-' + item.status">
          {{ statusText(item.status) }}
        </div>
        <div class="card-deadline">
          截止日期：{{ formatDeadline(item.deadline) }}
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="!loading && list.length === 0" class="empty-state">
        <EmptyState description="暂无任务数据" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getTaskBoard } from '@/api/institution'
import { getAvatar } from '@/utils/avatar'
import EmptyState from '@/components/common/EmptyState.vue'

const loading = ref(false)
const list = ref([])
const stats = ref({})
const activeTab = ref('all')

const searchForm = reactive({
  assigneeName: '',
  status: null
})

// 临时保存搜索条件（用于 tab 切换时保留）
const savedSearch = reactive({
  assigneeName: '',
  status: null
})

function statusText(status) {
  const map = { 0: '进行中', 1: '已完成', 2: '逾期未完成' }
  return map[status] || '未知'
}

function formatDeadline(deadline) {
  if (!deadline) return '-'
  const d = new Date(deadline)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}:00`
}

async function fetchData() {
  loading.value = true
  try {
    const params = {
      orgId: 1,
      pageNum: 1,
      pageSize: 100
    }
    if (savedSearch.assigneeName) params.assigneeName = savedSearch.assigneeName
    if (savedSearch.status !== null && savedSearch.status !== '') params.status = savedSearch.status
    // tab 状态覆盖搜索栏的状态
    if (activeTab.value !== 'all') {
      params.status = parseInt(activeTab.value)
    }

    const res = await getTaskBoard(params)
    if (res.code === 200) {
      list.value = res.data.list || []
      stats.value = res.data.stats || {}
    }
  } catch (e) {
    console.error('获取任务看板失败', e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  savedSearch.assigneeName = searchForm.assigneeName
  savedSearch.status = searchForm.status
  activeTab.value = searchForm.status !== null && searchForm.status !== '' ? String(searchForm.status) : 'all'
  fetchData()
}

function handleReset() {
  searchForm.assigneeName = ''
  searchForm.status = null
  savedSearch.assigneeName = ''
  savedSearch.status = null
  activeTab.value = 'all'
  fetchData()
}

function switchTab(tab) {
  activeTab.value = tab
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.task-board-page {
  padding: 20px;
  width: 100%;
}
.search-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}
.search-item {
  display: flex;
  align-items: center;
  gap: 8px;
}
.search-item label {
  font-size: 14px;
  color: #333;
  white-space: nowrap;
}
.tab-filter {
  display: flex;
  gap: 0;
  margin-bottom: 24px;
  border-bottom: 1px solid #E4E7ED;
}
.tab-item {
  padding: 10px 20px;
  cursor: pointer;
  font-size: 14px;
  color: #606266;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}
.tab-item:hover {
  color: #409EFF;
}
.tab-item.active {
  color: #409EFF;
  border-bottom-color: #409EFF;
  font-weight: 500;
}
.card-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.task-card {
  background: #F8F9FA;
  border-radius: 6px;
  padding: 16px;
  border: 1px solid #EBEEF5;
  transition: box-shadow 0.2s;
}
.task-card:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.task-name {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}
.card-status {
  font-size: 13px;
  margin-bottom: 12px;
}
.status-0 { color: #E6A23C; }
.status-1 { color: #67C23A; }
.status-2 { color: #F56C6C; }
.card-deadline {
  font-size: 12px;
  color: #909399;
}
.empty-state {
  grid-column: 1 / -1;
  padding: 40px 0;
}
</style>
