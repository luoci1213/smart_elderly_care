<template>
  <div class="room-type-manage">
    <!-- 新增按钮 -->
    <SearchToolbar>
      <template #right>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增房间类型</el-button>
      </template>
    </SearchToolbar>

    <!-- 表格 -->
    <div class="table-card-box">
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="typeName" label="房型名称" min-width="100" />
        <el-table-column prop="bedCount" label="床位数" width="80" align="center" />
        <el-table-column label="床位费（元/天）" width="130" align="center">
          <template #default="{ row }">
            <span class="price-text">{{ row.bedPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deposit" label="定金（元/天）" width="110" align="center" />
        <el-table-column label="关联房间数" width="100" align="center">
          <template #default="{ row }">
            {{ row.roomCount || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="房型简介" min-width="140" show-overflow-tooltip />
        <el-table-column prop="creatorName" label="创建人" width="90" align="center" />
        <el-table-column label="创建时间" width="170" align="center" >
              <template #default="{ row }">{{ $fmt(row.createdAt) }}</template>
            </el-table-column>
        <el-table-column label="操作" min-width="160" align="center">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="roomTypeActions" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无房间类型" />
        </template>
      </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <span class="total-text">共 {{ total }} 条</span>
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="prev, pager, next, sizes, jumper"
        background
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑房型' : '新增房型'"
      width="520px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="房型名称" prop="typeName">
          <el-input v-model="form.typeName" placeholder="请输入房型名称" />
        </el-form-item>
        <el-form-item label="床位数" prop="bedCount">
          <el-input-number v-model="form.bedCount" :min="1" :max="20" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="床位费" prop="bedPrice">
          <el-input v-model="form.bedPrice" placeholder="请输入床位费">
            <template #append>元/天</template>
          </el-input>
        </el-form-item>
        <el-form-item label="定金" prop="deposit">
          <el-input v-model="form.deposit" placeholder="请输入定金">
            <template #append>元/天</template>
          </el-input>
        </el-form-item>
        <el-form-item label="房型简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="不错的房间" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="saving">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" title="删除确认" width="400px">
      <p style="font-size: 15px; color: #303133; margin-bottom: 8px;">是否确认删除该房型</p>
      <p style="font-size: 13px; color: #909399;">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete" :loading="deleting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { listRoomTypes, saveRoomType, updateRoomType, deleteRoomType } from '@/api/institution'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

// 弹窗
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)
const form = reactive({
  typeId: null,
  typeName: '',
  bedCount: 1,
  bedPrice: '',
  deposit: '',
  description: ''
})

const rules = {
  typeName: [{ required: true, message: '请输入房型名称', trigger: 'blur' }],
  bedCount: [{ required: true, message: '请输入床位数', trigger: 'blur' }],
  bedPrice: [{ required: true, message: '请输入床位费', trigger: 'blur' }],
  deposit: [{ required: true, message: '请输入定金', trigger: 'blur' }]
}

// 删除
const deleteDialogVisible = ref(false)
const deleting = ref(false)
const deleteTarget = ref(null)

async function fetchData() {
  loading.value = true
  try {
    const res = await listRoomTypes({ pageNum: pageNum.value, pageSize: pageSize.value })
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { typeId: null, typeName: '', bedCount: 1, bedPrice: '', deposit: '', description: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    typeId: row.typeId,
    typeName: row.typeName,
    bedCount: row.bedCount,
    bedPrice: String(row.bedPrice || ''),
    deposit: String(row.deposit || ''),
    description: row.description || ''
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  try {
    await formRef.value.validate()
  } catch { return }
  saving.value = true
  try {
    if (isEdit.value) {
      await updateRoomType(form)
      ElMessage.success('修改成功')
    } else {
      await saveRoomType(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } finally {
    saving.value = false
  }
}

function handleDelete(row) {
  deleteTarget.value = row
  deleteDialogVisible.value = true
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  deleting.value = true
  try {
    await deleteRoomType(deleteTarget.value.typeId)
    ElMessage.success('删除成功')
    deleteDialogVisible.value = false
    fetchData()
  } finally {
    deleting.value = false
  }
}

const roomTypeActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '删除', icon: Delete, onClick: (row) => handleDelete(row) }
]

onMounted(fetchData)
</script>

<style scoped lang="scss">
.room-type-manage {
  padding: 20px;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: 16px;
  gap: 12px;
}
.total-text {
  color: #909399;
  font-size: 13px;
}
.price-text {
  color: #409eff;
  font-weight: 500;
}
</style>
