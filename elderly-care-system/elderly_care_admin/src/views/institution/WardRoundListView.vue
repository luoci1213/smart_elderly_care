<template>
  <div class="ward-round-page">
    <!-- 搜索区 -->
    <SearchToolbar>
      <template #left>
        <el-form :model="query" inline>
          <el-form-item label="老人">
            <el-input v-model="query.keyword" placeholder="请输入" clearable style="width: 200px" />
          </el-form-item>
          <el-form-item label="床位：">
            <el-select v-model="query.bedNo" placeholder="请选择" clearable style="width: 160px">
              <el-option v-for="b in bedOptions" :key="b" :label="b" :value="b" />
            </el-select>
          </el-form-item>
          <el-form-item label="时间：">
            <el-select v-model="query.timeRange" placeholder="请选择" clearable style="width: 140px">
              <el-option label="今天" value="today" />
              <el-option label="本周" value="week" />
              <el-option label="本月" value="month" />
            </el-select>
          </el-form-item>
        </el-form>
      </template>
      <template #right>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </template>
    </SearchToolbar>

    <!-- 表格 -->
    <div class="table-card-box">
      <el-table v-loading="loading" :data="tableData" border stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column label="记录时间" min-width="150" align="center">
          <template #default="{ row }">
            {{ (row.recordTime || '').replace('T', ' ') }}
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="记录人" min-width="100" align="center" />
        <el-table-column prop="elderlyName" label="老人姓名" min-width="120" align="center">
          <template #default="{ row }">
            <AvatarCell :name="row.elderlyName" :src="getAvatar(row.elderlyName)" :size="30" />
          </template>
        </el-table-column>
        <el-table-column prop="bedNo" label="床位" min-width="120" align="center" />
        <el-table-column label="操作" width="110" align="center">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="wardRoundActions" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无查房记录" />
        </template>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @current-change="loadData"
        @size-change="loadData"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { View } from '@element-plus/icons-vue'
import request from '@/utils/request'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import AvatarCell from '@/components/common/AvatarCell.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getAvatar } from '@/utils/avatar'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const bedOptions = ref([])

const query = reactive({
  keyword: '',
  bedNo: '',
  timeRange: '',
  pageNum: 1,
  pageSize: 10
})

async function loadBedOptions() {
  try {
    const res = await request.get('/web/institution/bed/list', { params: { orgId: 1, pageNum: 1, pageSize: 999 } })
    const beds = res.data?.records || []
    bedOptions.value = beds.map(b => b.bedNo).filter(Boolean)
  } catch (e) {
    console.error(e)
  }
}

async function loadData() {
  loading.value = true
  try {
    const params = { orgId: 1, ...query }
    if (!params.keyword) delete params.keyword
    if (!params.bedNo) delete params.bedNo
    if (!params.timeRange) delete params.timeRange
    const res = await request.get('/web/institution/ward-round-record/list', { params })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadData()
}

function resetQuery() {
  query.keyword = ''
  query.bedNo = ''
  query.timeRange = ''
  query.pageNum = 1
  loadData()
}

function goDetail(row) {
  router.push({
    path: '/institution/ward-round-detail',
    query: { id: row.id }
  })
}

const wardRoundActions = [
  { label: '查看记录', icon: View, onClick: (row) => goDetail(row) }
]

onMounted(() => {
  loadBedOptions()
  loadData()
})
</script>

<style scoped>
.ward-round-page { padding: 16px; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
