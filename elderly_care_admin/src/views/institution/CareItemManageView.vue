<template>
  <div class="care-item-manage">
    <!-- 搜索 + 操作栏 -->
    <SearchToolbar>
      <template #left>
        <el-input v-model="keyword" placeholder="搜索护理项目名称/描述" clearable style="width: 260px" @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="keyword = ''; loadData()">重置</el-button>
      </template>
      <template #right>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增护理项目</el-button>
      </template>
    </SearchToolbar>

    <!-- 表格 -->
    <div class="table-card-box">
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="item_name" label="护理项目" min-width="120" />
        <el-table-column prop="task_type" label="任务形式" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="taskTypeTagType(row.task_type)">{{ row.task_type || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="execution_freq" label="执行频次" width="90" align="center" />
        <el-table-column prop="description" label="项目描述" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="240" align="center" fixed="right">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="careItemActions" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无护理项目" />
        </template>
      </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑护理项目' : '新增护理项目'"
      width="520px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="项目名称" prop="itemName">
          <el-input v-model="form.itemName" placeholder="请输入项目名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="任务形式" prop="taskType">
          <el-select v-model="form.taskType" placeholder="请选择任务形式" style="width: 100%">
            <el-option label="月任务" value="月任务" />
            <el-option label="周任务" value="周任务" />
            <el-option label="天任务" value="天任务" />
            <el-option label="自定义" value="自定义" />
          </el-select>
        </el-form-item>
        <el-form-item label="执行频次" prop="executionFreq">
          <el-input-number v-model="form.executionFreq" :min="1" :max="999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="项目描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入项目描述" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteVisible" title="删除确认" width="400px">
      <p>是否确认删除该护理项目</p>
      <p class="delete-hint">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Setting } from '@element-plus/icons-vue'
import { listCareItems, saveCareItem, updateCareItem, deleteCareItem } from '@/api/institution'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const keyword = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 弹窗
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  itemId: null,
  itemName: '',
  taskType: '',
  executionFreq: 1,
  description: ''
})
const formRules = {
  itemName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  taskType: [{ required: true, message: '请选择任务形式', trigger: 'change' }]
}

// 删除
const deleteVisible = ref(false)
const currentRow = ref(null)

const taskTypeTagType = (type) => {
  const map = { '月任务': '', '周任务': 'success', '天任务': 'warning', '自定义': 'info' }
  return map[type] || ''
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await listCareItems({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value || undefined })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { itemId: null, itemName: '', taskType: '', executionFreq: 1, description: '' })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    itemId: row.item_id || row.itemId,
    itemName: row.item_name,
    taskType: row.task_type,
    executionFreq: row.execution_freq,
    description: row.description
  })
  dialogVisible.value = true
}

// 提交
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch { return }

  try {
    if (isEdit.value) {
      await updateCareItem(form.itemId, form)
      ElMessage.success('更新成功')
    } else {
      await saveCareItem({ ...form, creatorName: '管理员' })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
  }
}

// 删除
const handleDelete = (row) => {
  currentRow.value = row
  deleteVisible.value = true
}

const confirmDelete = async () => {
  try {
    await deleteCareItem(currentRow.value.item_id || currentRow.value.itemId)
    ElMessage.success('删除成功')
    deleteVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

// 配置服务 - 跳转子页面
const handleConfig = (row) => {
  router.push({
    path: '/institution/care-item-config',
    query: { itemId: row.item_id || row.itemId, itemName: row.item_name, description: row.description || '' }
  })
}

const careItemActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '删除', type: 'danger', icon: Delete, onClick: (row) => handleDelete(row) },
  { label: '配置服务', icon: Setting, onClick: (row) => handleConfig(row) }
]

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.care-item-manage {
  padding: 16px;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.delete-hint {
  color: #999;
  font-size: 13px;
  margin-top: 8px;
}
</style>
