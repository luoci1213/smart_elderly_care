<template>
  <div class="medication-plan-page">
    <!-- 搜索区域 -->
    <div class="search-section">
      <span class="search-label">老人</span>
      <el-input v-model="queryParams.elderlyName" placeholder="请输入" clearable style="width: 200px" />
      <el-button type="primary" @click="fetchData">查询</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="elderlyName" label="老人姓名" min-width="120" />
      <el-table-column prop="drugCount" label="用药品种数" min-width="110" align="center">
        <template #default="{ row }">{{ row.drugCount || 0 }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="120" align="center">
        <template #default="{ row }">
          <el-button type="primary" link @click="goSetting(row)">用药计划设置</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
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
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  elderlyName: '',
  pageNum: 1,
  pageSize: 10
})

async function fetchData() {
  loading.value = true
  try {
    const params = {
      elderlyName: queryParams.elderlyName || undefined,
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    const res = await request.get('/web/institution/medication-plan/list', { params })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  queryParams.elderlyName = ''
  queryParams.pageNum = 1
  fetchData()
}

function goSetting(row) {
  console.log('=== 列表页 goSetting ===')
  console.log('row 完整内容:', JSON.stringify(row, null, 2))
  console.log('row.elderlyId:', row.elderlyId)
  console.log('row.elderlyName:', row.elderlyName)
  router.push({
    path: '/institution/medication-plan-setting',
    query: { elderlyId: row.elderlyId, elderlyName: row.elderlyName }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.medication-plan-page { padding: 16px; }
.search-section {
  display: flex; align-items: center; gap: 12px;
  background: #fff; padding: 16px 24px; border-radius: 4px;
  margin-bottom: 16px; box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.search-label { font-size: 14px; color: #606266; white-space: nowrap; }
.pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
