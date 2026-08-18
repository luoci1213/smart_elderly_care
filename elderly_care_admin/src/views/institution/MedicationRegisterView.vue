<template>
  <div class="medication-register-page">
    <SearchToolbar>
      <template #left>
        <span class="search-label">老人：</span>
        <el-input v-model="queryParams.elderlyName" placeholder="请输入" clearable style="width: 200px" />
        <span class="search-label">登记时间：</span>
        <el-date-picker
          v-model="queryParams.registerDate"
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

    <div class="table-card-box">
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="elderlyName" label="老人姓名" min-width="120">
          <template #default="{ row }">
            <AvatarCell :name="row.elderlyName" :src="getAvatar(row.elderlyName)" />
          </template>
        </el-table-column>
        <el-table-column prop="drugCount" label="用药品种数" min-width="100" align="center">
          <template #default="{ row }">{{ row.drugCount || 0 }}</template>
        </el-table-column>
        <el-table-column prop="registrarName" label="登记人" min-width="90" />
        <el-table-column label="最新登记时间" min-width="140">
          <template #default="{ row }">{{ $fmt(row.latestDate) || '--' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110" align="center">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="medActions" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无用药登记" />
        </template>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import AvatarCell from '@/components/common/AvatarCell.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getAvatar } from '@/utils/avatar'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  elderlyName: '',
  registerDate: '',
  pageNum: 1,
  pageSize: 10
})

async function fetchData() {
  loading.value = true
  try {
    const params = {
      elderlyName: queryParams.elderlyName || undefined,
      registerDate: queryParams.registerDate || undefined,
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    const res = await request.get('/web/institution/medication-register/list', { params })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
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
  queryParams.registerDate = ''
  queryParams.pageNum = 1
  fetchData()
}

function goDetail(row) {
  router.push({
    path: '/institution/medication-detail',
    query: { elderlyId: row.elderlyId, elderlyName: row.elderlyName }
  })
}

const medActions = [
  { label: '用药登记', icon: Edit, onClick: (row) => goDetail(row) }
]

onMounted(fetchData)
</script>

<style scoped>
.medication-register-page { padding: 16px; }
.search-label { font-size: 14px; color: #606266; white-space: nowrap; }
.pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
