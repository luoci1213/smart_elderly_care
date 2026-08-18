<template>
  <CommonPage title="通知公告">
    <template #search>
      <el-form :model="query" inline>
        <el-form-item label="公告类型">
          <el-select v-model="query.msgType" placeholder="请选择" clearable style="width: 160px">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </template>

    <template #action>
      <el-button type="primary" @click="handleAdd">发布公告</el-button>
    </template>

    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="msgId" label="ID" min-width="80" show-overflow-tooltip />
      <el-table-column prop="msgType" label="类型" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          {{ getDictLabel('noticeType', row.msgType) }}
        </template>
      </el-table-column>
      <el-table-column prop="msgTitle" label="标题" min-width="180" show-overflow-tooltip />
      <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip />
      <el-table-column label="发布时间" min-width="160" show-overflow-tooltip >
            <template #default="{ row }">{{ $fmt(row.createdAt) }}</template>
          </el-table-column>

      <el-table-column label="操作" fixed="right" min-width="120" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="noticeActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无通知公告" />
      </template>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布公告'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="公告类型" prop="msgType">
          <el-select v-model="form.msgType" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="msgTitle">
          <el-input v-model="form.msgTitle" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, Delete } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { listNotices, saveNotice, updateNotice, deleteNotice } from '@/api/operation'
import { useUserStore } from '@/store/user'
import { getDictLabel } from '@/utils/dict'

const typeOptions = [
  { value: 'NOTICE', label: '通知' },
  { value: 'ANNOUNCEMENT', label: '公告' },
  { value: 'ACTIVITY', label: '活动' }
]

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({})

const query = reactive({
  pageNum: 1,
  pageSize: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await listNotices(query)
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
  query.pageNum = 1
  query.pageSize = 10
  query.msgType = ''
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.keys(form).forEach(k => delete form[k])
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteNotice(row.msgId)
      ElMessage.success('删除成功')
      loadData()
    } catch (e) {
      console.error(e)
    }
  })
}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await updateNotice(form.msgId, form)
      ElMessage.success('更新成功')
    } else {
      await saveNotice(form)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const noticeActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '删除', type: 'danger', icon: Delete, onClick: (row) => handleDelete(row) }
]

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
