<template>
  <CommonPage title="质量督导">
    <template #search>
      <el-form :model="query" inline>
        <el-form-item label="机构ID">
          <el-input v-model="query.orgId" placeholder="机构ID" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>
    </template>

    <el-tabs v-model="activeTab" type="border-card" @tab-change="loadData">
      <el-tab-pane label="质量评估" name="inspection">
        <el-table :data="inspectionList" border stripe v-loading="loading">
          <el-table-column prop="evalId" label="ID" width="80" />
          <el-table-column prop="orgId" label="机构ID" />
          <el-table-column prop="evalScore" label="评分" />
          <el-table-column label="评估日期" >
            <template #default="{ row }">{{ $fmt(row.evalDate) }}</template>
          </el-table-column>
          <el-table-column prop="evaluatorId" label="评估人" />
          <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        </el-table>
        <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" class="pagination" @change="loadData" />
      </el-tab-pane>

      <el-tab-pane label="问题整改" name="rectification">
        <el-table :data="rectificationList" border stripe v-loading="loading">
          <el-table-column prop="approvalId" label="ID" width="80" />
          <el-table-column prop="orgId" label="机构ID" />
          <el-table-column prop="approvalType" label="类型">
            <template #default="{ row }">
              {{ getDictLabel('approvalType', row.approvalType) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">{{ getDictLabel('approvalStatus', row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="finalOpinion" label="整改意见" show-overflow-tooltip />
        </el-table>
        <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" class="pagination" @change="loadData" />
      </el-tab-pane>
    </el-tabs>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import CommonPage from '@/components/common/CommonPage.vue'
import { listInspections, listRectification } from '@/api/center'
import { getDictLabel } from '@/utils/dict'

const activeTab = ref('inspection')
const loading = ref(false)
const inspectionList = ref([])
const rectificationList = ref([])
const total = ref(0)

const query = reactive({
  orgId: '',
  pageNum: 1,
  pageSize: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.orgId) delete params.orgId
    if (activeTab.value === 'inspection') {
      const res = await listInspections(params)
      inspectionList.value = res.data?.records || []
      total.value = res.data?.total || 0
    } else {
      const res = await listRectification(params)
      rectificationList.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const map = { ACTIVE: 'success', DONE: 'success', COMPLETED: 'success', PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', OCCUPIED: 'danger', AVAILABLE: 'success', M: 'primary', F: 'danger' }
  return map[status] || 'info'
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
