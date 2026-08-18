<template>
  <div class="bed-change-approval-view">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <div class="search-item">
        <span class="search-label">老人姓名</span>
        <el-input v-model="searchForm.elderlyName" placeholder="请输入" clearable style="width:160px" />
      </div>
      <div class="search-item">
        <span class="search-label">身份证号码</span>
        <el-input v-model="searchForm.idCard" placeholder="请输入" clearable style="width:180px" />
      </div>
      <div class="search-item">
        <span class="search-label">性别：</span>
        <el-select v-model="searchForm.gender" placeholder="请选择" clearable style="width:110px">
          <el-option label="男" value="M" />
          <el-option label="女" value="F" />
        </el-select>
      </div>
      <div class="search-item">
        <span class="search-label">审批状态：</span>
        <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width:110px">
          <el-option label="待审批" :value="0" />
          <el-option label="审批通过" :value="1" />
          <el-option label="审批拒绝" :value="2" />
        </el-select>
      </div>
    </div>
    <div class="search-btns">
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="elderlyName" label="老人姓名" min-width="100" align="center" />
        <el-table-column label="性别" width="70" align="center">
          <template #default="{ row }">{{ row.gender === 'M' ? '男' : '女' }}</template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" min-width="170" align="center" />
        <el-table-column prop="originalBed" label="原床位" min-width="90" align="center" />
        <el-table-column prop="targetBed" label="变更床位" min-width="90" align="center" />
        <el-table-column prop="applicantName" label="申请人" min-width="80" align="center" />
        <el-table-column prop="applyDate" label="申请日期" min-width="150" align="center" />
        <el-table-column label="审批状态" width="100" align="center">
          <template #default="{ row }">
            <span :class="'status-' + row.status">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right" min-width="120">
          <template #default="{ row }">
            <div class="op-btns">
              <router-link v-if="row.status === 0" :to="'/institution/bed-change-approval-detail?id=' + row.changeId" class="link-btn">审批</router-link>
              <router-link :to="'/institution/bed-change-approval-detail?id=' + row.changeId" class="link-btn">详情</router-link>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next, jumper, sizes"
        :page-sizes="[10,20,50]"
        @change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listBedChangeApprovals } from '@/api/institution'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({ elderlyName: '', idCard: '', gender: '', status: '' })

function statusText(s) {
  return { 0: '待审批', 1: '审批通过', 2: '审批拒绝' }[s] || '未知'
}

async function loadData() {
  loading.value = true
  try {
    const res = await listBedChangeApprovals({
      ...searchForm,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { console.error(e) }
  loading.value = false
}

function handleSearch() { pageNum.value = 1; loadData() }
function handleReset() {
  searchForm.elderlyName = ''; searchForm.idCard = ''
  searchForm.gender = ''; searchForm.status = ''
  pageNum.value = 1; loadData()
}

onMounted(loadData)
</script>

<style scoped>
.bed-change-approval-view { padding: 16px; background: #fff; border-radius: 4px; }

.search-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 16px;
  align-items: center;
  padding-bottom: 16px;
}
.search-item { display: flex; align-items: center; gap: 6px; }
.search-label { font-size: 14px; color: #606266; white-space: nowrap; }

.search-btns { padding-bottom: 16px; border-bottom: 1px solid #ebeef5; margin-bottom: 16px; display: flex; gap: 8px; }

.table-wrap {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #ebeef5;
}
.table-wrap :deep(.el-table) { --el-table-border-color: #ebeef5; }
.table-wrap :deep(.el-table th.el-table__cell),
.table-wrap :deep(.el-table td.el-table__cell) {
  border-right: 1px solid #ebeef5;
}
.table-wrap :deep(.el-table .el-table__cell:last-child) {
  border-right: none;
}

.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

.op-btns { display: flex; justify-content: center; gap: 12px; }
.link-btn { color: #409eff; cursor: pointer; font-size: 13px; text-decoration: none; }
.link-btn:hover { color: #66b1ff; text-decoration: underline; }

.status-0 { color: #e6a23c; }
.status-1 { color: #67c23a; }
.status-2 { color: #f56c6c; }
</style>
