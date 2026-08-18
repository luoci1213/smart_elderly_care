<template>
  <div class="night-patrol-page">
    <!-- 搜索 + 操作栏 -->
    <SearchToolbar>
      <template #left>
        <el-form :inline="true" :model="queryParams" class="search-form">
          <el-form-item label="上报人：">
            <el-input v-model="queryParams.reporterName" placeholder="请输入" clearable style="width: 160px" />
          </el-form-item>
          <el-form-item label="巡检地点：">
            <el-select v-model="queryParams.location" placeholder="请选择" clearable style="width: 180px">
              <el-option v-for="item in addressList" :key="item.addressId" :label="item.addressName" :value="item.addressName" />
            </el-select>
          </el-form-item>
          <el-form-item label="巡检上报时间：">
            <el-date-picker
              v-model="queryParams.dateRange"
              type="daterange"
              range-separator="-"
              start-placeholder="请选择"
              end-placeholder="请选择"
              value-format="YYYY-MM-DD"
              style="width: 260px"
            />
          </el-form-item>
          <el-form-item label="巡检状态：">
            <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 140px">
              <el-option label="正常" :value="0" />
              <el-option label="异常" :value="1" />
              <el-option label="待处理" :value="2" />
            </el-select>
          </el-form-item>
        </el-form>
      </template>
      <template #right>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="success" @click="handleExport">EXCEL导出</el-button>
        <el-button @click="handleAddressManage">地址管理</el-button>
      </template>
    </SearchToolbar>

    <!-- 表格 -->
    <div class="table-card-box">
      <el-table
        :data="tableData"
        border
        stripe
        style="width: 100%"
        v-loading="loading"
        table-layout="fixed"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="location" label="巡检地点" min-width="160" show-overflow-tooltip />
        <el-table-column label="二维码" width="90" align="center">
          <template #default="{ row }">
            <img v-if="row.qrCode" :src="row.qrCode" class="qr-thumb" @click="previewQr(row.qrCode)" />
            <span v-else class="qr-placeholder">—</span>
          </template>
        </el-table-column>
        <el-table-column label="巡检上报时间" min-width="170" align="center" >
              <template #default="{ row }">{{ $fmt(row.reportTime) }}</template>
            </el-table-column>
        <el-table-column prop="reporterName" label="上报人" min-width="100" align="center" />
        <el-table-column prop="status" label="巡检状态" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : row.status === 1 ? 'danger' : 'warning'" size="small">
              {{ row.status === 0 ? '正常' : row.status === 1 ? '异常' : '待处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="巡检记录" min-width="200" show-overflow-tooltip />
        <template #empty>
          <EmptyState description="暂无夜巡记录" />
        </template>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </div>

    <!-- 二维码预览大图 -->
    <el-dialog v-model="qrPreviewVisible" title="二维码预览" width="400px">
      <div style="text-align: center">
        <img :src="previewUrl" style="max-width: 350px; max-height: 350px" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from '@/utils/request'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

// 巡检地址列表（用于搜索下拉）
const addressList = ref([])

const queryParams = reactive({
  reporterName: '',
  location: '',
  dateRange: null,
  status: '',
  pageNum: 1,
  pageSize: 10,
  orgId: 1
})

// 二维码预览
const qrPreviewVisible = ref(false)
const previewUrl = ref('')

// 获取所有巡检地址（用于下拉）
async function fetchAddressList() {
  try {
    const res = await axios.get('/web/institution/patrol-address/all')
    addressList.value = res.data || []
  } catch (e) {
    console.error('获取巡检地址失败', e)
  }
}

async function fetchData() {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (params.dateRange && params.dateRange.length === 2) {
      params.startDate = params.dateRange[0]
      params.endDate = params.dateRange[1]
    }
    delete params.dateRange
    const res = await axios.get('/web/institution/night-patrol/list', { params })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('获取夜巡记录失败', e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  fetchData()
}

function handleReset() {
  queryParams.reporterName = ''
  queryParams.location = ''
  queryParams.dateRange = null
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchData()
}

function handleExport() {
  ElMessage.success('导出功能开发中')
}

function handleAddressManage() {
  router.push('/institution/patrol-address')
}

function previewQr(url) {
  previewUrl.value = url
  qrPreviewVisible.value = true
}

onMounted(() => {
  fetchData()
  fetchAddressList()
})
</script>

<style scoped>
.night-patrol-page {
  width: 100%;
  padding: 16px 20px;
  box-sizing: border-box;
}
.search-form .el-form-item {
  margin-bottom: 12px;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.qr-thumb {
  width: 44px;
  height: 44px;
  object-fit: contain;
  cursor: pointer;
  border: 1px solid #eee;
  border-radius: 4px;
}
.qr-placeholder {
  color: #c0c4cc;
}
</style>
