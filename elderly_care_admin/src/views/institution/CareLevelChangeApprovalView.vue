<template>
  <div class="care-level-approval-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :model="searchForm" inline>
        <el-form-item label="老人姓名：">
          <el-input v-model="searchForm.elderlyName" placeholder="请输入" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="身份证号码：">
          <el-input v-model="searchForm.idCard" placeholder="请输入" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="性别：">
          <el-select v-model="searchForm.gender" placeholder="请选择" clearable style="width:110px">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批状态：">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width:120px">
            <el-option label="待审批" value="PENDING" />
            <el-option label="审批通过" value="APPROVED" />
            <el-option label="审批拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
      </el-form>
      <div class="search-btns">
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="bedNo" label="床位" width="70" align="center" />
        <el-table-column prop="roomNo" label="房间" width="70" align="center" />
        <el-table-column prop="elderlyName" label="老人姓名" min-width="100" align="center" />
        <el-table-column prop="gender" label="性别" width="60" align="center" />
        <el-table-column prop="idCard" label="身份证号" min-width="170" align="center" />
        <el-table-column prop="oldLevel" label="原护理等级" width="100" align="center" />
        <el-table-column prop="newLevel" label="现护理等级" width="100" align="center" />
        <el-table-column prop="reviewer" label="申请人" width="90" align="center" />
        <el-table-column prop="applyDate" label="申请日期" width="150" align="center" />
        <el-table-column label="审批状态" width="100" align="center">
          <template #default="{ row }">
            <span :class="'status-' + (row.status || '').toLowerCase()">{{ getStatusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" min-width="120" align="center">
          <template #default="{ row }">
            <div class="op-btns">
              <router-link v-if="row.status === 'PENDING'" :to="'/institution/care-level-approval/' + row.id" class="link-btn">审批</router-link>
              <router-link :to="'/institution/care-level-approval/' + row.id" class="link-btn">详情</router-link>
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
        :page-sizes="[10, 20, 50]"
        layout="total, prev, pager, next, sizes, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listCareLevelChangeApprovals } from '@/api/institution'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  elderlyName: '',
  idCard: '',
  gender: '',
  status: ''
})

const statusMap = {
  PENDING: '待审批',
  APPROVED: '审批通过',
  REJECTED: '审批拒绝'
}
function getStatusText(s) { return statusMap[s] || s || '-' }

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  searchForm.elderlyName = ''
  searchForm.idCard = ''
  searchForm.gender = ''
  searchForm.status = ''
  pageNum.value = 1
  loadData()
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listCareLevelChangeApprovals({
      ...searchForm,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => { loadData() })
</script>

<style scoped lang="scss">
.care-level-approval-page { padding: 20px; background: #f5f7fa; min-height: calc(100vh - 120px); }

.search-bar {
  background: #fff;
  padding: 18px 22px;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
  border-bottom: 1px solid #ebeef5;
}
.search-btns { margin-left: auto; }

.table-wrap {
  background: #fff;
  padding: 16px;
}

.pagination-wrap {
  padding: 16px;
  display: flex;
  justify-content: flex-end;
}

.status-pending { color: #e6a23c; font-weight: 500; }
.status-approved { color: #67c23a; font-weight: 500; }
.status-rejected { color: #f56c6c; font-weight: 500; }

.op-btns { display: flex; gap: 8px; justify-content: center; }
.link-btn { color: #409eff; cursor: pointer; font-size: 13px; &:hover { text-decoration: underline; } }
</style>
