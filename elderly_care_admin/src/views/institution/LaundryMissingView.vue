<template>
  <div class="laundry-page">
    <!-- 搜索栏 -->
    <SearchToolbar>
      <template #left>
        <span class="search-label">发布人：</span>
        <el-input v-model="queryParams.publisherName" placeholder="请输入" clearable style="width: 160px" />
        <span class="search-label">发布时间：</span>
        <el-date-picker
          v-model="queryParams.publishDate"
          type="date"
          placeholder="请选择"
          value-format="YYYY-MM-DD"
          style="width: 160px"
        />
        <span class="search-label">类型：</span>
        <el-select v-model="queryParams.type" placeholder="请选择" clearable style="width: 120px">
          <el-option label="缺衣" value="缺衣" />
          <el-option label="错衣" value="错衣" />
        </el-select>
        <span class="search-label">状态：</span>
        <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
          <el-option label="已解决" value="已解决" />
          <el-option label="未解决" value="未解决" />
        </el-select>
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
        <el-table-column prop="publisherName" label="发布人" min-width="90" />
        <el-table-column label="发布时间" min-width="140">
          <template #default="{ row }">
            {{ formatDateTime(row.publish_time) }}
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" min-width="80" />
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === '已解决' ? 'success' : 'warning'" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" align="center">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="laundryActions" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无数衣错衣记录" />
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
    <el-dialog v-model="detailVisible" title="查看详情" width="560px" destroy-on-close>
      <div class="detail-content" v-if="detailData">
        <div class="detail-title">{{ detailData.title }}</div>
        <div class="detail-desc">{{ detailData.content }}</div>
        <div class="detail-images" v-if="imageList.length > 0">
          <div class="image-item" v-for="(img, idx) in imageList" :key="idx">
            <el-image :src="img" fit="cover" :preview-src-list="imageList" :initial-index="idx">
              <template #error>
                <div class="image-placeholder">图片</div>
              </template>
            </el-image>
          </div>
        </div>
        <div class="detail-footer-info">
          {{ detailData.publisherName }} {{ formatDateTime(detailData.publish_time) }}发布
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">取消</el-button>
        <el-button type="primary" @click="detailVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { View } from '@element-plus/icons-vue'
import axios from '@/utils/request'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import SearchToolbar from '@/components/common/SearchToolbar.vue'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  publisherName: '',
  publishDate: '',
  type: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

// 详情弹窗
const detailVisible = ref(false)
const detailData = ref(null)

const imageList = computed(() => {
  if (!detailData.value?.images) return []
  try {
    const parsed = JSON.parse(detailData.value.images)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
})

function formatDateTime(val) {
  if (!val) return '--'
  const d = new Date(val)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}.${m}.${day} ${h}:${min}`
}

async function fetchData() {
  loading.value = true
  try {
    const params = {
      publisherName: queryParams.publisherName || undefined,
      publishDate: queryParams.publishDate || undefined,
      type: queryParams.type || undefined,
      status: queryParams.status || undefined,
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    const res = await axios.get('/web/institution/laundry-missing/list', { params })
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
  queryParams.publisherName = ''
  queryParams.publishDate = ''
  queryParams.type = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchData()
}

function handleDetail(row) {
  detailData.value = row
  detailVisible.value = true
}

const laundryActions = [
  { label: '详情', icon: View, onClick: (row) => handleDetail(row) }
]

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.laundry-page {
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
.detail-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 12px;
}
.detail-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  margin-bottom: 16px;
  white-space: pre-wrap;
  word-break: break-all;
}
.detail-images {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
.image-item {
  width: 120px;
  height: 90px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
  :deep(.el-image) {
    width: 100%;
    height: 100%;
  }
}
.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 14px;
}
.detail-footer-info {
  font-size: 14px;
  color: #909399;
  text-align: right;
}
</style>
