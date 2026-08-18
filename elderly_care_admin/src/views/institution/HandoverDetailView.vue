<template>
  <div class="handover-detail-page">
    <!-- 面包屑 -->
    <div class="breadcrumb">
      <span class="crumb-link" @click="goBack">交接记录</span>
      <span class="crumb-sep">/</span>
      <span class="crumb-current">查看明细</span>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <div class="search-item">
        <label>接收状态：</label>
        <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 140px" @change="handleSearch">
          <el-option label="待接收" :value="0" />
          <el-option label="已接收" :value="1" />
        </el-select>
      </div>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="list" v-loading="loading" border stripe style="width: 100%">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column prop="taskName" label="任务名称" align="center" />
      <el-table-column prop="status" label="接收状态" width="140" align="center">
        <template #default="{ row }">
          <span :class="'status-' + row.status">{{ row.status === 0 ? '待接收' : '已接收' }}</span>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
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
import { useRoute, useRouter } from 'vue-router'
import { getHandoverItems } from '@/api/institution'

const route = useRoute()
const router = useRouter()

const handoverId = ref(route.query.handoverId)
const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  status: null
})

async function fetchData() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (searchForm.status !== null && searchForm.status !== '') {
      params.status = searchForm.status
    }
    const res = await getHandoverItems(handoverId.value, params)
    if (res.code === 200) {
      list.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('获取交接明细失败', e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  fetchData()
}

function handleReset() {
  searchForm.status = null
  pageNum.value = 1
  fetchData()
}

function goBack() {
  router.push('/institution/handover-record')
}

onMounted(() => {
  if (!handoverId.value) {
    goBack()
    return
  }
  fetchData()
})
</script>

<style scoped>
.handover-detail-page {
  padding: 20px;
  width: 100%;
}
.breadcrumb {
  margin-bottom: 16px;
  font-size: 14px;
}
.crumb-link {
  color: #409EFF;
  cursor: pointer;
}
.crumb-link:hover {
  text-decoration: underline;
}
.crumb-sep {
  margin: 0 6px;
  color: #C0C4CC;
}
.crumb-current {
  color: #606266;
}
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}
.search-item {
  display: flex;
  align-items: center;
  gap: 6px;
}
.search-item label {
  font-size: 14px;
  color: #333;
  white-space: nowrap;
}
.status-0 { color: #E6A23C; }
.status-1 { color: #67C23A; }
.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
