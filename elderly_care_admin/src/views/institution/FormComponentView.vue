<template>
  <div class="form-component">
    <!-- 搜索区 -->
    <div class="search-bar">
      <el-input v-model="searchForm.formName" placeholder="请输入" clearable style="width: 240px" />
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 新增按钮 -->
    <div style="margin-bottom: 16px">
      <el-button type="primary" @click="handleAdd">新增表单</el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="form_name" label="表单名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="related_objects" label="关联对象" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.related_objects ? JSON.parse(row.related_objects || '[]').join('、') : '' }}
        </template>
      </el-table-column>
      <el-table-column prop="creator_name" label="创建人" width="100" align="center" />
      <el-table-column prop="created_at" label="创建时间" width="160" align="center">
        <template #default="{ row }">{{ formatTime(row.created_at) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listForms, deleteForm } from '@/api/institution'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ formName: '' })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const formatTime = (t) => {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 16)
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listForms({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      formName: searchForm.formName || undefined
    })
    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.pageNum = 1; loadData() }
const handleReset = () => { searchForm.formName = ''; handleSearch() }

const handleAdd = () => {
  router.push({ path: '/institution/form-builder', query: { mode: 'add' } })
}

const handleEdit = (row) => {
  router.push({ path: '/institution/form-builder', query: { mode: 'edit', formId: row.form_id, formName: row.form_name } })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除表单「${row.form_name}」吗？`, '提示', { type: 'warning' }).then(async () => {
    await deleteForm(row.form_id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => loadData())
</script>

<style scoped>
.form-component { padding: 20px; }
.search-bar {
  display: flex; gap: 12px; margin-bottom: 20px;
  padding: 18px 20px; background: #fff; border-radius: 4px;
}
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
