<template>
  <div class="role-manage">
    <!-- 新增按钮 -->
    <div class="action-bar">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>

    <!-- 数据表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" stripe style="width:100%">
        <el-table-column type="index" label="序号" width="60" align="center" :index="(i) => (queryParams.pageNum - 1) * queryParams.pageSize + i + 1" />
        <el-table-column prop="roleName" label="角色名称" min-width="160" />
        <el-table-column label="关联账号数" width="120">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="showAccountList(row)">{{ row.accountCount }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="creatorName" label="创建人" min-width="100" />
        <el-table-column label="创建日期" min-width="160">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, prev, pager, next, sizes, jumper"
          @current-change="loadData"
          @size-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listRoles, deleteRole } from '@/api/operation'

const router = useRouter()

const loading = ref(false)
const total = ref(0)
const tableData = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

function formatDate(v) {
  if (!v) return '-'
  return String(v).replace('T', ' ').slice(0, 19)
}

async function loadData() {
  loading.value = true
  try {
    const res = await listRoles(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function showAccountList(row) {
  ElMessage.info(`查看角色 [${row.roleName}] 下的 ${row.accountCount} 个账号`)
}

function handleAdd() {
  router.push('/operation/role-form')
}

function handleEdit(row) {
  router.push(`/operation/role-form?id=${row.roleId}`)
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除角色 "${row.roleName}" 吗？`, '警告', { type: 'error' })
  } catch (e) { return }
  try {
    await deleteRole(row.roleId)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // 错误已在拦截器中提示（如角色下有关联账号）
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.role-manage {
  padding: 16px;
  height: 100%;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
}

.action-bar {
  margin-bottom: 16px;
}

.table-wrap {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-sizing: border-box;
  overflow: hidden;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
