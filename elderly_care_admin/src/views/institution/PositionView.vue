<template>
  <div class="position-page">
    <!-- 操作栏 -->
    <div class="action-bar">
      <el-button type="primary" @click="handleAdd">新增岗位</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table v-loading="loading" :data="tableData" border>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="postName" label="岗位名称" min-width="140" />
        <el-table-column prop="accountCount" label="关联账号数" width="110" align="center">
          <template #default="{ row }">
            <span class="link-num">{{ row.accountCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="creator" label="创建人" width="100" align="center" />
        <el-table-column prop="createdAt" label="创建日期" min-width="160" align="center" />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <div class="op-btns">
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑岗位' : '新增岗位'" width="700px" :close-on-click-modal="false">
      <el-form :model="form" label-width="90px">
        <el-form-item label="岗位名称" required>
          <el-input v-model="form.postName" placeholder="请输入" maxlength="30" style="width: 300px" />
        </el-form-item>
        <el-form-item label="权限配置" required>
          <div class="perm-tree">
            <el-checkbox
              v-model="checkAll"
              :indeterminate="isIndeterminate"
              @change="handleCheckAllChange"
            >全选</el-checkbox>
            <div class="perm-grid">
              <div v-for="(group, gi) in permGroups" :key="gi" class="perm-col">
                <el-checkbox
                  v-model="group.checked"
                  :indeterminate="group.indeterminate"
                  @change="(val) => handleGroupChange(gi, val)"
                >{{ group.label }}</el-checkbox>
                <div class="perm-sub">
                  <el-checkbox
                    v-for="(item, ii) in group.children"
                    :key="ii"
                    v-model="item.checked"
                    @change="() => handleItemChange(gi)"
                  >{{ item.label }}</el-checkbox>
                </div>
              </div>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认 -->
    <el-dialog v-model="delVisible" title="删除确认" width="400px">
      <p>{{ delMsg }}</p>
      <p class="del-hint">{{ delHint }}</p>
      <template #footer>
        <el-button @click="delVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const delVisible = ref(false)
const isEdit = ref(false)
const delMsg = ref('')
const delHint = ref('')
const delId = ref(null)

// 权限树数据
const allPerms = [
  { label: '工作台', value: 'dashboard' },
  { label: '膳食管理', value: 'meal' },
  { label: '出院管理', value: 'discharge' },
  { label: '配送管理', value: 'delivery' },
  { label: '菜品管理', value: 'dish' },
  { label: '配送管理2', value: 'delivery2' },
  { label: '套餐管理', value: 'package' },
  { label: '人事管理', value: 'hr' },
  { label: '部门管理', value: 'dept' },
  { label: '来访登记', value: 'visit' },
  { label: '老人列表', value: 'elderly_list' },
  { label: '服务管理', value: 'service' },
  { label: '服务项目管理', value: 'service_item' },
  { label: '服务等级管理', value: 'service_level' },
  { label: '排班方案管理', value: 'schedule_plan' },
  { label: '护工排班', value: 'caregiver_schedule' },
  { label: '护工服务查询', value: 'caregiver_query' },
  { label: '基础数据', value: 'basic_data' },
  { label: '房间设置', value: 'room' },
  { label: '房间类型管理', value: 'room_type' },
  { label: '床位类型管理', value: 'bed_type' },
  { label: '服务类型管理', value: 'service_type' },
  { label: '账号设置', value: 'account' },
]

// 分组
const permGroups = reactive([
  {
    label: '工作台', checked: false, indeterminate: false,
    children: [{ label: '工作台', value: 'dashboard', checked: false }]
  },
  {
    label: '出入院管理', checked: false, indeterminate: false,
    children: [
      { label: '预定登记', value: 'booking', checked: false },
      { label: '入住登记', value: 'checkin', checked: false },
      { label: '老人列表', value: 'elderly_list', checked: false },
      { label: '来访登记', value: 'visit', checked: false }
    ]
  },
  {
    label: '服务管理', checked: false, indeterminate: false,
    children: [
      { label: '服务项目管理', value: 'service_item', checked: false },
      { label: '服务等级管理', value: 'service_level', checked: false },
      { label: '排班方案管理', value: 'schedule_plan', checked: false },
      { label: '护工排班', value: 'caregiver_schedule', checked: false },
      { label: '护工服务查询', value: 'caregiver_query', checked: false }
    ]
  },
  {
    label: '膳食管理', checked: false, indeterminate: false,
    children: [
      { label: '菜品管理', value: 'dish', checked: false },
      { label: '配送管理', value: 'delivery', checked: false },
      { label: '套餐管理', value: 'package', checked: false }
    ]
  },
  {
    label: '人事管理', checked: false, indeterminate: false,
    children: [
      { label: '部门管理', value: 'dept', checked: false },
      { label: '岗位管理', value: 'position', checked: false },
      { label: '员工管理', value: 'employee', checked: false }
    ]
  },
  {
    label: '基础数据', checked: false, indeterminate: false,
    children: [
      { label: '房间设置', value: 'room', checked: false },
      { label: '房间类型管理', value: 'room_type', checked: false },
      { label: '床位类型管理', value: 'bed_type', checked: false },
      { label: '服务类型管理', value: 'service_type', checked: false },
      { label: '账号设置', value: 'account', checked: false }
    ]
  }
])

const checkAll = ref(false)
const isIndeterminate = ref(false)

const form = reactive({ id: null, postName: '', permissions: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/web/institution/position/list')
    tableData.value = res.data || []
  } catch (e) {} finally { loading.value = false }
}

const resetPermGroups = () => {
  checkAll.value = false
  isIndeterminate.value = false
  permGroups.forEach(g => {
    g.checked = false
    g.indeterminate = false
    g.children.forEach(c => c.checked = false)
  })
}

const setPermissionsFromJson = (jsonStr) => {
  resetPermGroups()
  if (!jsonStr) return
  let perms
  try { perms = JSON.parse(jsonStr) } catch (e) { return }
  permGroups.forEach(g => {
    const childVals = g.children.map(c => c.value)
    const allChecked = childVals.every(v => perms.includes(v))
    const someChecked = childVals.some(v => perms.includes(v))
    g.checked = allChecked
    g.indeterminate = !allChecked && someChecked
    g.children.forEach(c => { c.checked = perms.includes(c.value) })
  })
  updateCheckAll()
}

const getSelectedPerms = () => {
  const selected = []
  permGroups.forEach(g => {
    g.children.forEach(c => {
      if (c.checked) selected.push(c.label)
    })
  })
  return JSON.stringify(selected)
}

const updateCheckAll = () => {
  const totalItems = permGroups.reduce((sum, g) => sum + g.children.length, 0)
  const checkedItems = permGroups.reduce((sum, g) => sum + g.children.filter(c => c.checked).length, 0)
  checkAll.value = checkedItems === totalItems
  isIndeterminate.value = checkedItems > 0 && checkedItems < totalItems
}

const handleCheckAllChange = (val) => {
  permGroups.forEach(g => {
    g.checked = val
    g.indeterminate = false
    g.children.forEach(c => c.checked = val)
  })
  isIndeterminate.value = false
}

const handleGroupChange = (gi, val) => {
  permGroups[gi].children.forEach(c => c.checked = val)
  permGroups[gi].indeterminate = false
  updateCheckAll()
}

const handleItemChange = (gi) => {
  const group = permGroups[gi]
  const allChecked = group.children.every(c => c.checked)
  const someChecked = group.children.some(c => c.checked)
  group.checked = allChecked
  group.indeterminate = !allChecked && someChecked
  updateCheckAll()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, postName: '', permissions: '' })
  resetPermGroups()
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  try {
    const res = await request.get(`/web/institution/position/${row.id}`)
    const d = res.data || {}
    Object.assign(form, { id: d.id, postName: d.postName || '', permissions: d.permissions || '' })
    setPermissionsFromJson(d.permissions || '')
    dialogVisible.value = true
  } catch (e) {}
}

const handleDelete = (row) => {
  delId.value = row.id
  delMsg.value = `是否确认删除该部门`
  delHint.value = `该部门关联了若干员工`
  delVisible.value = true
}

const submitForm = async () => {
  if (!form.postName || !form.postName.trim()) {
    ElMessage.warning('请输入岗位名称')
    return
  }
  form.permissions = getSelectedPerms()
  try {
    await request.post('/web/institution/position', form)
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {}
}

const confirmDelete = async () => {
  try {
    await request.delete(`/web/institution/position/${delId.value}`)
    ElMessage.success('删除成功')
    delVisible.value = false
    loadData()
  } catch (e) {}
}

onMounted(() => { loadData() })
</script>

<style scoped lang="scss">
.position-page { padding: 20px; }
.action-bar { margin-bottom: 16px; }
.table-wrap { border-radius: 8px; overflow: hidden; }
.op-btns { display: flex; gap: 4px; justify-content: center; }

.perm-tree {
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 16px;
  background: #fafafa;
}
.perm-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 32px;
  margin-top: 10px;
}
.perm-col {
  .perm-sub {
    margin-top: 6px;
    padding-left: 20px;
    display: flex;
    flex-direction: column;
    gap: 6px;
  }
}
.link-num { color: #409eff; cursor: pointer; font-weight: 500; }
.del-hint { color: #999; font-size: 13px; margin-top: 4px; }
</style>
