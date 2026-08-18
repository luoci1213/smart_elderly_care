<template>
  <div class="approval-setting-container">
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="flowName" label="审批流名称" min-width="200" />
      <el-table-column label="更新日期" width="180" align="center" >
            <template #default="{ row }">{{ $fmt(row.updatedAt) }}</template>
          </el-table-column>
      <el-table-column label="操作" min-width="140" align="center">
        <template #default="{ row }">
          <el-button type="primary" link @click="goConfig(row)">配置审批流</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <span class="total-text">共 {{ total }} 条</span>
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="prev, pager, next, sizes, jumper"
        background
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listApprovalFlows } from '@/api/institution'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await listApprovalFlows({ pageNum: pageNum.value, pageSize: pageSize.value })
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

const goConfig = (row) => {
  router.push(`/institution/approval-flow-detail?flowId=${row.flowId}&flowName=${encodeURIComponent(row.flowName)}`)
}

onMounted(fetchData)
</script>

<style scoped>
.approval-setting-container {
  padding: 20px;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: 16px;
  gap: 12px;
}
.total-text {
  color: #909399;
  font-size: 13px;
}
</style>
