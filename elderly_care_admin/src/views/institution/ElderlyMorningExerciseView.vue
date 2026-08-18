<template>
  <div class="activity-page">
    <!-- 搜索栏 -->
    <SearchToolbar>
      <template #left>
        <span class="search-label">老人姓名：</span>
        <el-input v-model="queryParams.elderlyName" placeholder="请输入" clearable style="width: 160px" />
        <span class="search-label">上报时间：</span>
        <el-date-picker
          v-model="queryParams.reportDate"
          type="date"
          placeholder="请选择"
          value-format="YYYY-MM-DD"
          style="width: 160px"
        />
      </template>
      <template #right>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </template>
    </SearchToolbar>

    <!-- 表格 -->
    <div class="table-card-box">
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column label="上报时间" min-width="120">
          <template #default="{ row }">
            {{ formatDateTime(row.reportTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="reporterName" label="上报人" min-width="100" />
        <el-table-column prop="elderlyName" label="老人姓名" min-width="120">
          <template #default="{ row }">
            <AvatarCell :name="row.elderlyName" :src="getAvatar(row.elderlyName)" :size="30" />
          </template>
        </el-table-column>
        <el-table-column prop="bedNo" label="床位号" min-width="90" />
        <el-table-column label="操作" width="110" align="center">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="detailActions" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无晨练记录" />
        </template>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </div>

    <!-- 查看详情弹窗 -->
    <el-dialog v-model="detailVisible" title="查看详情" width="500px" destroy-on-close>
      <div class="detail-content" v-if="detailData">
        <div class="detail-row">
          <span class="detail-label">老人：</span>
          <span class="detail-value">{{ detailData.elderlyName }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">老人晨练内容：</span>
          <span class="detail-value content-text">{{ detailData.content }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { View } from '@element-plus/icons-vue'
import axios from '@/utils/request'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import AvatarCell from '@/components/common/AvatarCell.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getAvatar } from '@/utils/avatar'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  elderlyName: '',
  reportDate: '',
  pageNum: 1,
  pageSize: 10
})

// 详情弹窗
const detailVisible = ref(false)
const detailData = ref(null)

function formatDateTime(val) {
  if (!val) return '--'
  const d = new Date(val)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}`
}

async function fetchData() {
  loading.value = true
  try {
    const params = {
      elderlyName: queryParams.elderlyName || undefined,
      reportDate: queryParams.reportDate || undefined,
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    const res = await axios.get('/web/institution/elderly-morning-exercise/list', { params })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('查询失败:', e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  fetchData()
}

function handleReset() {
  queryParams.elderlyName = ''
  queryParams.reportDate = ''
  queryParams.pageNum = 1
  fetchData()
}

function handleDetail(row) {
  detailData.value = row
  detailVisible.value = true
}

const detailActions = [
  { label: '查看详情', icon: View, onClick: (row) => handleDetail(row) }
]

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.activity-page {
  padding: 20px;
}
.search-label {
  font-size: 14px;
  color: #606266;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.detail-content {
  padding: 0 10px;
}
.detail-row {
  margin-bottom: 16px;
  line-height: 1.6;
}
.detail-label {
  color: #909399;
  font-size: 14px;
  min-width: 110px;
  display: inline-block;
}
.detail-value {
  color: #303133;
  font-size: 14px;
}
.content-text {
  display: inline-block;
  white-space: pre-wrap;
  word-break: break-all;
  line-height: 1.8;
}
</style>
