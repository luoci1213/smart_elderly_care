<template>
  <div class="employee-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="员工姓名：">
          <el-input v-model="query.name" placeholder="请输入" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="联系方式：">
          <el-input v-model="query.phone" placeholder="请输入" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="身份证号：">
          <el-input v-model="query.idCard" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="所属部门：">
          <el-select v-model="query.deptId" placeholder="请选择" clearable style="width: 140px">
            <el-option v-for="d in deptOptions" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属岗位：">
          <el-select v-model="query.positionId" placeholder="请选择" clearable style="width: 140px">
            <el-option v-for="p in positionOptions" :key="p.value" :label="p.label" :value="p.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态：">
          <el-select v-model="query.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="启用" value="ACTIVE" />
            <el-option label="停用" value="DISABLED" />
          </el-select>
        </el-form-item>
      </el-form>
    </div>

    <!-- 按钮区 -->
    <div class="btn-bar">
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="resetQuery">重置</el-button>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="index" label="序号" width="55" align="center" />
        <el-table-column label="头像" width="70" align="center">
          <template #default="{ row }">
            <AvatarCell :name="row.name" :src="resolveUrl(row.avatar)" :size="32" hide-name />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="姓名" width="110">
          <template #default="{ row }">
            <span class="name-cell">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系方式" min-width="120" />
        <el-table-column prop="idCard" label="身份证号" min-width="170" />
        <el-table-column prop="deptName" label="所属部门" min-width="100" />
        <el-table-column prop="positionName" label="所属岗位" min-width="100" />
        <el-table-column prop="account" label="账号" min-width="100" />
        <el-table-column prop="password" label="密码" min-width="80" />
        <el-table-column prop="creator" label="创建人" width="80" align="center" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <div class="op-btns">
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button
                link
                :type="row.status === 'ACTIVE' ? 'warning' : 'success'"
                @click="handleToggle(row)"
              >{{ row.status === 'ACTIVE' ? '禁用' : '启用' }}</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="query.pageNum"
      v-model:page-size="query.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
      @change="loadData"
    />

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑员工' : '新增员工'" width="560px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px">
        <el-form-item label="员工头像" required>
          <el-upload
            class="avatar-uploader"
            action=""
            :show-file-list="false"
            :http-request="handleUpload"
            accept=".jpg,.jpeg,.png,.gif,.webp"
          >
            <img v-if="form.avatar" :src="resolveUrl(form.avatar)" class="avatar-img" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="员工姓名" required>
          <el-input v-model="form.name" placeholder="请输入员工姓名" maxlength="20" />
        </el-form-item>
        <el-form-item label="联系方式" required>
          <el-input v-model="form.phone" placeholder="请输入联系方式" maxlength="20" />
        </el-form-item>
        <el-form-item label="身份证号" required>
          <el-input v-model="form.idCard" placeholder="请输入身份证号" maxlength="18" />
        </el-form-item>
        <el-form-item label="所属部门" required>
          <el-select v-model="form.deptId" placeholder="请选择" style="width: 100%">
            <el-option v-for="d in deptOptions" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属岗位" required>
          <el-select v-model="form.positionId" placeholder="请选择" style="width: 100%">
            <el-option v-for="p in positionOptions" :key="p.value" :label="p.label" :value="p.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="账号" required>
          <el-input v-model="form.account" placeholder="请输入账号" maxlength="30" />
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="form.password" placeholder="请输入密码" maxlength="30" show-password />
        </el-form-item>
        <el-form-item label="是否护工" required>
          <el-radio-group v-model="form.isCaregiver">
            <el-radio :label="1">是</el-radio>
            <el-radio :label="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { uploadFile } from '@/api/operation'
import AvatarCell from '@/components/common/AvatarCell.vue'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const deptOptions = ref([])
const positionOptions = ref([])

const query = reactive({
  name: '', phone: '', idCard: '',
  deptId: null, positionId: null, status: '',
  pageNum: 1, pageSize: 10
})

const form = reactive({
  id: null, name: '', avatar: '', phone: '', idCard: '',
  deptId: null, deptName: '', positionId: null, positionName: '',
  account: '', password: '', isCaregiver: 0
})

const resolveUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `/api${url}`
}

const loadOptions = async () => {
  try {
    const res = await request.get('/web/institution/employee/options')
    deptOptions.value = res.data?.departments || []
    positionOptions.value = res.data?.positions || []
  } catch (e) {}
}

const loadData = async () => {
  loading.value = true
  try {
    const params = { ...query }
    Object.keys(params).forEach(k => { if (params[k] === '' || params[k] === null || params[k] === undefined) delete params[k] })
    const res = await request.get('/web/institution/employee/list', { params })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {} finally { loading.value = false }
}

const handleSearch = () => { query.pageNum = 1; loadData() }

const resetQuery = () => {
  query.name = ''; query.phone = ''; query.idCard = ''
  query.deptId = null; query.positionId = null; query.status = ''
  query.pageNum = 1; query.pageSize = 10
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null, name: '', avatar: '', phone: '', idCard: '',
    deptId: null, deptName: '', positionId: null, positionName: '',
    account: '', password: '', isCaregiver: 0
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleToggle = async (row) => {
  const action = row.status === 'ACTIVE' ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确认${action}该员工？`, '提示', { type: 'warning' })
    await request.put('/web/institution/employee/toggle-status', { id: row.id })
    ElMessage.success(`${action}成功`)
    loadData()
  } catch (e) { /* cancel */ }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该员工？', '提示', { type: 'warning' })
    await request.delete(`/web/institution/employee/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) { /* cancel */ }
}

const handleUpload = async ({ file }) => {
  try {
    const res = await uploadFile(file)
    form.avatar = res.data || ''
    ElMessage.success('头像上传成功')
  } catch (e) {}
}

const submitForm = async () => {
  if (!form.name || !form.name.trim()) { ElMessage.warning('请输入员工姓名'); return }
  if (!form.phone || !form.phone.trim()) { ElMessage.warning('请输入联系方式'); return }
  if (!form.idCard || !form.idCard.trim()) { ElMessage.warning('请输入身份证号'); return }
  if (!form.deptId) { ElMessage.warning('请选择所属部门'); return }
  if (!form.positionId) { ElMessage.warning('请选择所属岗位'); return }
  if (!form.account || !form.account.trim()) { ElMessage.warning('请输入账号'); return }
  if (!isEdit.value && (!form.password || !form.password.trim())) { ElMessage.warning('请输入密码'); return }

  // 填充名称
  const selDept = deptOptions.value.find(d => d.value === form.deptId)
  if (selDept) form.deptName = selDept.label
  const selPos = positionOptions.value.find(p => p.value === form.positionId)
  if (selPos) form.positionName = selPos.label

  try {
    await request.post('/web/institution/employee', { ...form })
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {}
}

onMounted(() => {
  loadOptions()
  loadData()
})
</script>

<style scoped lang="scss">
.employee-page { padding: 20px; }
.search-bar {
  display: flex; flex-wrap: wrap; gap: 12px 16px; align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}
.btn-bar { margin-bottom: 16px; display: flex; gap: 8px; }
.table-wrap { border-radius: 8px; overflow: hidden; }
.op-btns { display: flex; flex-wrap: wrap; gap: 4px 8px; justify-content: center; }
.name-cell { white-space: nowrap; }
.pagination { margin-top: 16px; justify-content: flex-end; }

.avatar-uploader {
  .avatar-img { width: 64px; height: 64px; border-radius: 6px; object-fit: cover; }
  :deep(.el-upload) { border: 1px dashed #dcdfe6; border-radius: 6px; cursor: pointer; width: 64px; height: 64px; overflow: hidden; &:hover { border-color: #409eff; } }
}
.avatar-uploader-icon { font-size: 24px; color: #8c939d; width: 64px; height: 64px; text-align: center; line-height: 64px; }
</style>
