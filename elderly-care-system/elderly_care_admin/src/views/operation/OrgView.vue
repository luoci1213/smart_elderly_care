<template>
  <CommonPage title="机构管理">
    <template #search>
      <el-form :model="query" inline>
        <el-form-item label="机构名称">
          <el-input v-model="query.keyword" placeholder="请输入机构名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="管理员姓名">
          <el-input v-model="query.adminName" placeholder="请输入管理员姓名" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </template>

    <template #action>
      <el-button type="primary" @click="handleAdd">新增机构</el-button>
    </template>

    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column label="序号" width="70" align="center">
        <template #default="{ $index }">
          {{ (query.pageNum - 1) * query.pageSize + $index + 1 }}
        </template>
      </el-table-column>
      <el-table-column prop="orgName" label="机构名称" min-width="160" show-overflow-tooltip />
      <el-table-column label="区域" min-width="150" show-overflow-tooltip>
        <template #default="{ row }">
          {{ regionText(row) }}
        </template>
      </el-table-column>
      <el-table-column prop="contactPerson" label="管理员姓名" min-width="110" />
      <el-table-column prop="contactPhone" label="联系电话" min-width="130" />
      <el-table-column prop="adminAccount" label="管理员账号" min-width="120" />
      <el-table-column prop="adminPassword" label="管理员密码" min-width="110" />

      <el-table-column label="操作" fixed="right" width="240">
        <template #default="{ row }">
          <div class="action-btns">
            <el-button link type="primary" icon="Switch" @click="handleEnter(row)">进入系统</el-button>
            <el-button link type="primary" icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="query.pageNum"
      v-model:page-size="query.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next"
      class="pagination"
      @change="loadData"
    />
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import CommonPage from '@/components/common/CommonPage.vue'
import { listOrgs, deleteOrg } from '@/api/operation'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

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

const handleEnter = (row) => {
  userStore.setOrgId(row.orgId)
  ElMessage.success(`已进入「${row.orgName}」管理系统`)
  router.push('/institution/elderly')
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
.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
.action-btns {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: nowrap;
}
</style>
