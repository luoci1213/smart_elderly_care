<template>
  <div class="account-manage">
    <!-- 新增按钮 -->
    <div class="action-bar">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>

    <!-- 数据表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" stripe style="width:100%">
        <el-table-column type="index" label="序号" width="60" align="center" :index="(i) => (queryParams.pageNum - 1) * queryParams.pageSize + i + 1" />
        <el-table-column prop="realName" label="姓名" min-width="100" />
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <el-table-column prop="username" label="账号" min-width="120" />
        <el-table-column prop="password" label="密码" min-width="100" />
        <el-table-column label="所属角色" min-width="120">
          <template #default="{ row }">
            {{ row.roleName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdByName" label="创建人" min-width="100" />
        <el-table-column label="创建时间" min-width="160">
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑账号' : '新增账号'"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="姓名：" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号：" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="账号：" prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="密码：" prop="password" :rules="isEdit ? [] : rules.password">
          <el-input v-model="form.password" :placeholder="isEdit ? '不修改请留空' : '请输入密码'" show-password />
        </el-form-item>
        <el-form-item label="所属角色：" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择" style="width: 100%">
            <el-option v-for="r in roleOptions" :key="r.roleId" :label="r.roleName" :value="r.roleId" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listAccounts, saveAccount, updateAccount, deleteAccount, listRoles } from '@/api/operation'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const total = ref(0)
const tableData = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

// 弹窗相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const form = reactive({
  realName: '',
  phone: '',
  username: '',
  password: '',
  roleId: null
})
const rules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择所属角色', trigger: 'change' }]
}
const roleOptions = ref([])

function formatDate(v) {
  if (!v) return '-'
  return String(v).replace('T', ' ').slice(0, 19)
}

async function loadData() {
  loading.value = true
  try {
    const res = await listAccounts(queryParams)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function loadRoles() {
  try {
    const res = await listRoles({ pageNum: 1, pageSize: 100 })
    roleOptions.value = res.data?.records || []
  } catch (e) { console.error(e) }
}

function handleAdd() {
  isEdit.value = false
  editId.value = null
  Object.assign(form, { realName: '', phone: '', username: '', password: '', roleId: null })
  // 编辑时密码非必填，重置规则
  rules.password[0].required = true
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  editId.value = row.userId
  // 从列表数据回填（列表中 password 显示为掩码）
  form.realName = row.realName || ''
  form.phone = row.phone || ''
  form.username = row.username || ''
  form.password = row.password || '' // 编辑时回填原密码显示
  // 回填 roleId 需要从角色名匹配
  if (row.roleName && roleOptions.value.length) {
    const found = roleOptions.value.find(r => r.roleName === row.roleName)
    form.roleId = found ? found.roleId : null
  } else {
    form.roleId = null
  }
  // 编辑时密码非必填
  rules.password[0].required = false
  dialogVisible.value = true
}

async function handleSubmit() {
  try {
    await formRef.value.validate()
  } catch { return }

  try {
    const data = { ...form }
    if (!isEdit.value) {
      // 新增时带上创建人信息
      data.createdBy = userStore.userInfo?.userId
      data.createdByName = userStore.userInfo?.realName || userStore.userInfo?.username
    }
    if (isEdit.value) {
      await updateAccount(editId.value, data)
      ElMessage.success('修改成功')
    } else {
      await saveAccount(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    // 错误已在拦截器中提示
  }
}

function resetForm() {
  formRef.value?.resetFields()
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除账号 "${row.realName || row.username}" 吗？此操作不可恢复！`, '警告', { type: 'error' })
    await deleteAccount(row.userId)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {}
}

onMounted(() => {
  loadData()
  loadRoles()
})
</script>

<style scoped lang="scss">
.account-manage {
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
