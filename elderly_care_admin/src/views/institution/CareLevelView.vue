<template>
  <CommonPage title="护理等级">
    <template #action>
      <el-button type="primary" @click="handleAdd">新增护理等级</el-button>
    </template>

    <template #search>
      <el-form :model="query" inline @submit.prevent="handleSearch">
        <el-form-item label="关键词：">
          <el-input v-model="query.keyword" placeholder="等级名称/描述" clearable style="width: 220px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </template>

    <!-- 表格 -->
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column type="index" label="序号" width="60" :index="(index) => (query.pageNum - 1) * query.pageSize + index + 1" />
      <el-table-column prop="level_name" label="护理等级" min-width="100" />
      <el-table-column prop="elderly_count" label="关联老人数" width="110" align="center">
        <template #default="{ row }">
          <span>{{ row.elderly_count || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="等级描述" min-width="200" show-overflow-tooltip />
      <el-table-column label="操作" width="220" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="careLevelActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无护理等级" />
      </template>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑护理等级' : '新增护理等级'" width="540px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="等级名称" prop="levelName">
          <el-input v-model="form.levelName" placeholder="请输入等级名称" maxlength="30" show-word-limit />
        </el-form-item>
        <el-form-item label="等级描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入等级描述" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认 -->
    <el-dialog v-model="deleteVisible" title="删除确认" width="400px">
      <p>是否确认删除该护理等级</p>
      <p style="color: #999; font-size: 13px;">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { Edit, Delete, Setting } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import { listCareLevels, saveCareLevel, updateCareLevel, deleteCareLevel } from '@/api/institution'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await listCareLevels(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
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

const handleReset = () => {
  query.keyword = ''
  query.pageNum = 1
  loadData()
}

// ---- 新增/编辑 ----
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  levelName: '',
  description: ''
})
const currentId = ref(null)

const rules = {
  levelName: [{ required: true, message: '请输入等级名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入等级描述', trigger: 'blur' }]
}

const resetForm = () => {
  form.levelName = ''
  form.description = ''
  currentId.value = null
  isEdit.value = false
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  currentId.value = row.levelId
  form.levelName = row.level_name || ''
  form.description = row.description || ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch { return }

  try {
    if (isEdit.value) {
      await updateCareLevel(currentId.value, form)
      ElMessage.success('更新成功')
    } else {
      await saveCareLevel({ ...form, creatorName: '管理员' })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

// ---- 删除 ----
const deleteVisible = ref(false)
const deleteTarget = ref(null)

const handleDelete = (row) => {
  deleteTarget.value = row
  deleteVisible.value = true
}

const confirmDelete = async () => {
  try {
    await deleteCareLevel(deleteTarget.value.levelId)
    ElMessage.success('删除成功')
    deleteVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

// ---- 配置护理项目（跳转子页面）----
const handleConfig = (row) => {
  router.push({
    path: '/institution/care-level-config',
    query: { levelId: row.levelId, levelName: row.level_name }
  })
}

const careLevelActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '删除', type: 'danger', icon: Delete, onClick: (row) => handleDelete(row) },
  { label: '配置护理项目', icon: Setting, onClick: (row) => handleConfig(row) }
]

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
