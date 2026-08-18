<template>
  <div class="org-manage">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="机构名称:">
          <el-input v-model="query.keyword" placeholder="请输入" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="管理员姓名:">
          <el-input v-model="query.adminName" placeholder="请输入" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 新增 + 表格 -->
    <div class="table-area">
      <el-button type="primary" @click="handleAdd" style="margin-bottom: 16px">
        新增
      </el-button>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column prop="orgName" label="机构名称" min-width="140" show-overflow-tooltip />
        <el-table-column label="区域" min-width="130" show-overflow-tooltip>
          <template #default="{ row }">{{ regionText(row) }}</template>
        </el-table-column>
        <el-table-column prop="contactPerson" label="管理员姓名" width="110" />
        <el-table-column prop="contactPhone" label="联系电话" width="140" />
        <el-table-column prop="adminAccount" label="管理员账号" width="120" />
        <el-table-column prop="adminPassword" label="管理员密码" width="110" />
        <el-table-column label="操作" fixed="right" width="120">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, prev, pager, next, sizes, jumper"
        class="pagination"
        @change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listOrgs, deleteOrg } from '@/api/operation'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const query = reactive({
  keyword: '',
  adminName: '',
  pageNum: 1,
  pageSize: 10
})

const regionText = (row) => {
  const p = row.province
  const c = row.city
  if (p && c) {
    return c.startsWith(p) ? p : `${p} ${c}`
  }
  return p || c || '-'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listOrgs(query)
    tableData.value = res.data?.records || res.data || []
    total.value = res.data?.total || tableData.value.length
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.pageNum = 1
  loadData()
}

const resetQuery = () => {
  query.keyword = ''
  query.adminName = ''
  query.pageNum = 1
  loadData()
}

const handleAdd = () => {
  router.push('/operation/org-form')
}

const handleEdit = (row) => {
  router.push(`/operation/org-form?id=${row.orgId}`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确认删除机构「${row.orgName}」？`, '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteOrg(row.orgId)
      ElMessage.success('删除成功')
      loadData()
    } catch (e) {
      console.error(e)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.org-manage {
  padding: 0;
}
.search-bar {
  background: #fff;
  padding: 18px 24px;
  border-radius: 4px;
  margin-bottom: 16px;
  .el-form-item {
    margin-bottom: 0;
  }
}
.table-area {
  background: #fff;
  padding: 16px 24px 24px;
  border-radius: 4px;
}
.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
