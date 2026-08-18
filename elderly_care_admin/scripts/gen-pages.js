import fs from 'fs'
import path from 'path'

const viewsDir = path.resolve('src/views')

function generateVue(page) {
  const { module, file, title, api, columns, searchFields = [], hasStatus = false, statusField = 'status', options = {} } = page

  const hasUpdate = api.update && api.update.length > 0
  const hasStatusUpd = api.statusUpdate && api.statusUpdate.length > 0
  const hasDelete = api.delete && api.delete.length > 0

  const optionDefs = Object.entries(options).map(([key, vals]) => {
    return `const ${key} = ${JSON.stringify(vals)}`
  }).join('\n')

  const columnTags = columns.map(col => {
    if (col.slot) {
      return `      <el-table-column prop="${col.prop}" label="${col.label}" min-width="${col.width || 120}">
        <template #default="{ row }">
          ${col.slot}
        </template>
      </el-table-column>`
    }
    return `      <el-table-column prop="${col.prop}" label="${col.label}" min-width="${col.width || 120}" show-overflow-tooltip />`
  }).join('\n')

  const searchItems = searchFields.map(f => {
    if (f.type === 'select') {
      return `        <el-form-item label="${f.label}">
          <el-select v-model="query.${f.prop}" placeholder="请选择" clearable style="width: 160px">
            <el-option v-for="item in ${f.options}" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>`
    }
    return `        <el-form-item label="${f.label}">
          <el-input v-model="query.${f.prop}" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>`
  }).join('\n')

  const formItems = columns.filter(c => c.edit !== false).map(col => {
    if (col.type === 'select') {
      return `        <el-form-item label="${col.label}" prop="${col.prop}">
          <el-select v-model="form.${col.prop}" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in ${col.options}" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>`
    }
    if (col.type === 'textarea') {
      return `        <el-form-item label="${col.label}" prop="${col.prop}">
          <el-input v-model="form.${col.prop}" type="textarea" :rows="3" />
        </el-form-item>`
    }
    if (col.type === 'date') {
      return `        <el-form-item label="${col.label}" prop="${col.prop}">
          <el-date-picker v-model="form.${col.prop}" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>`
    }
    return `        <el-form-item label="${col.label}" prop="${col.prop}">
          <el-input v-model="form.${col.prop}" />
        </el-form-item>`
  }).join('\n')

  const statusColumn = hasStatus ? `
      <el-table-column prop="${statusField}" label="状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.${statusField})">{{ row.${statusField} }}</el-tag>
        </template>
      </el-table-column>` : ''

  const actionButtons = []
  actionButtons.push(`<el-button link type="primary" @click="handleEdit(row)">编辑</el-button>`)
  if (hasStatusUpd) {
    actionButtons.push(`<el-button link type="success" @click="handleStatus(row)">状态</el-button>`)
  }
  actionButtons.push(`<el-button link type="danger" @click="handleDelete(row)">删除</el-button>`)

  const actionColumn = `
      <el-table-column label="操作" fixed="right" min-width="${60 + actionButtons.length * 55}">
        <template #default="{ row }">
          ${actionButtons.join('\n          ')}
        </template>
      </el-table-column>`

  // Build import list
  const importParts = [api.list, api.save]
  if (hasUpdate) importParts.push(api.update)
  if (hasStatusUpd) importParts.push(api.statusUpdate)
  if (hasDelete) importParts.push(api.delete)
  const importApis = `{ ${importParts.join(', ')} }`

  // Status dialog for pages with statusUpdate
  const statusDialog = hasStatusUpd ? `
    <el-dialog v-model="statusVisible" title="状态变更" width="400px">
      <el-form :model="statusForm" label-width="80px">
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(statusForm.currentStatus)">{{ statusForm.currentStatus }}</el-tag>
        </el-form-item>
        <el-form-item label="新状态">
          <el-select v-model="statusForm.newStatus" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in availableStatuses" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmStatus">确定</el-button>
      </template>
    </el-dialog>` : ''

  // status dialog logic
  const statusLogic = hasStatusUpd ? `
const statusVisible = ref(false)
const statusForm = reactive({ recordId: null, currentStatus: '', newStatus: '' })
const availableStatuses = ref([])

const handleStatus = (row) => {
  statusForm.recordId = row.${columns[0].prop}
  statusForm.currentStatus = row.${statusField}
  statusForm.newStatus = ''
  statusVisible.value = true
  if (statusOptions) {
    availableStatuses.value = statusOptions.filter(s => s.value !== row.${statusField})
  }
}

const confirmStatus = async () => {
  if (!statusForm.newStatus) {
    ElMessage.warning('请选择新状态')
    return
  }
  try {
    await ${api.statusUpdate}(statusForm.recordId, statusForm.newStatus)
    ElMessage.success('状态更新成功')
    statusVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}` : ''

  // Delete logic
  const deleteLogic = hasDelete ? `
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }).then(async () => {
    await ${api.delete}(row.${columns[0].prop})
    ElMessage.success('删除成功')
    loadData()
  })
}` : `
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }).then(() => {
    ElMessage.success('删除成功')
    loadData()
  })
}`

  // Submit logic
  const submitLogic = hasUpdate
    ? `      await ${api.update}(form.${columns[0].prop}, form)`
    : `      await ${api.save}(form)`

  const content = `<template>
  <CommonPage title="${title}">
    <template #search>
      <el-form :model="query" inline>
${searchItems}
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </template>

    <template #action>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </template>

    <el-table v-loading="loading" :data="tableData" border stripe>
${columnTags}
${statusColumn}
${actionColumn}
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑' : '新增'" width="600px">
      <el-form :model="form" label-width="100px">
${formItems}
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
${statusDialog}
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import CommonPage from '@/components/common/CommonPage.vue'
import ${importApis} from '@/api/${module}'
import { useUserStore } from '@/store/user'

${optionDefs ? optionDefs : ''}

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({ orgId: userStore.orgId })

const query = reactive({
  orgId: userStore.orgId,
  pageNum: 1,
  pageSize: 10
})
${statusLogic}

const loadData = async () => {
  loading.value = true
  try {
    const res = await ${api.list}(query)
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
  Object.keys(query).forEach(k => {
    if (!['orgId', 'pageNum', 'pageSize'].includes(k)) delete query[k]
  })
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.keys(form).forEach(k => delete form[k])
  form.orgId = userStore.orgId
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}
${deleteLogic}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
${submitLogic}
      ElMessage.success('更新成功')
    } else {
      await ${api.save}(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const getStatusType = (status) => {
  const map = { ACTIVE: 'success', DONE: 'success', COMPLETED: 'success', PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', OCCUPIED: 'danger', AVAILABLE: 'success', M: 'primary', F: 'danger' }
  return map[status] || 'info'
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
</style>
`

  const dir = path.join(viewsDir, module)
  if (!fs.existsSync(dir)) fs.mkdirSync(dir, { recursive: true })
  fs.writeFileSync(path.join(dir, `${file}.vue`), content)
  console.log(`Generated: ${module}/${file}.vue`)
}

const institutionPages = [
  {
    module: 'institution',
    file: 'ElderlyView',
    title: '老人档案管理',
    api: { list: 'listElderly', save: 'saveElderly', update: 'updateElderly', delete: 'deleteElderly' },
    columns: [
      { prop: 'elderlyId', label: 'ID', width: 80 },
      { prop: 'elderlyName', label: '姓名' },
      { prop: 'gender', label: '性别', width: 80 },
      { prop: 'idCard', label: '身份证号' },
      { prop: 'phone', label: '联系电话' },
      { prop: 'emergencyContact', label: '紧急联系人' }
    ],
    searchFields: [{ prop: 'keyword', label: '关键词' }],
    options: {}
  },
  {
    module: 'institution',
    file: 'CheckInView',
    title: '入住/退住管理',
    api: { list: 'listCheckIn', save: 'saveCheckIn' },
    columns: [
      { prop: 'checkInId', label: 'ID', width: 80 },
      { prop: 'elderlyId', label: '老人ID' },
      { prop: 'bedId', label: '床位ID' },
      { prop: 'checkInType', label: '入住类型', type: 'select', options: 'typeOptions' },
      { prop: 'checkInDate', label: '入住日期' },
      { prop: 'depositAmount', label: '押金' }
    ],
    searchFields: [{ prop: 'checkInType', label: '类型', type: 'select', options: 'typeOptions' }],
    options: { typeOptions: [{ value: 'NEW', label: '新入住' }, { value: 'TRANSFER', label: '转入' }, { value: 'RETURN', label: '返院' }] }
  },
  {
    module: 'institution',
    file: 'BedView',
    title: '床位与房间管理',
    api: { list: 'listBeds', save: 'saveBed', update: 'updateBed' },
    columns: [
      { prop: 'bedId', label: 'ID', width: 80 },
      { prop: 'bedNo', label: '床位号' },
      { prop: 'roomNo', label: '房间号' },
      { prop: 'bedType', label: '床位类型', type: 'select', options: 'typeOptions' },
      { prop: 'dailyPrice', label: '日价' }
    ],
    searchFields: [
      { prop: 'status', label: '状态', type: 'select', options: 'statusOptions' },
      { prop: 'bedType', label: '类型', type: 'select', options: 'typeOptions' }
    ],
    hasStatus: true,
    statusField: 'status',
    options: {
      statusOptions: [{ value: 'AVAILABLE', label: '空闲' }, { value: 'OCCUPIED', label: '占用' }, { value: 'MAINTENANCE', label: '维修' }, { value: 'RESERVED', label: '预留' }],
      typeOptions: [{ value: 'STANDARD', label: '标准间' }, { value: 'SINGLE', label: '单人间' }, { value: 'DOUBLE', label: '双人间' }, { value: 'SPECIAL', label: '特护房' }]
    }
  },
  {
    module: 'institution',
    file: 'CareView',
    title: '护理管理',
    api: { list: 'listCareTasks', save: 'saveCareTask', statusUpdate: 'updateCareTaskStatus' },
    columns: [
      { prop: 'taskId', label: 'ID', width: 80, edit: false },
      { prop: 'taskType', label: '任务类型', type: 'select', options: 'typeOptions' },
      { prop: 'taskTitle', label: '任务标题' },
      { prop: 'elderlyId', label: '老人ID' },
      { prop: 'assigneeId', label: '护工ID' },
      { prop: 'scheduledTime', label: '计划时间' }
    ],
    searchFields: [{ prop: 'taskStatus', label: '状态', type: 'select', options: 'statusOptions' }],
    hasStatus: true,
    statusField: 'taskStatus',
    options: {
      statusOptions: [{ value: 'PENDING', label: '待执行' }, { value: 'DONE', label: '已完成' }, { value: 'CANCELLED', label: '已取消' }],
      typeOptions: [{ value: 'BATHING', label: '洗浴' }, { value: 'FEEDING', label: '进食' }, { value: 'MEDICATION', label: '用药' }, { value: 'TURNING', label: '翻身' }]
    }
  },
  {
    module: 'institution',
    file: 'MedicationView',
    title: '用药管理',
    api: { list: 'listMedications', save: 'saveMedication', update: 'updateMedication' },
    columns: [
      { prop: 'medicationId', label: 'ID', width: 80 },
      { prop: 'drugName', label: '药品名称' },
      { prop: 'elderlyId', label: '老人ID' },
      { prop: 'dosage', label: '剂量' },
      { prop: 'frequency', label: '频次' }
    ],
    searchFields: [{ prop: 'elderlyId', label: '老人ID' }],
    hasStatus: true,
    statusField: 'status',
    options: { statusOptions: [{ value: 'ACTIVE', label: '执行中' }, { value: 'PAUSED', label: '暂停' }, { value: 'COMPLETED', label: '已完成' }] }
  },
  {
    module: 'institution',
    file: 'OutingView',
    title: '外出管理',
    api: { list: 'listOutings', save: 'saveOuting', statusUpdate: 'updateOutingStatus' },
    columns: [
      { prop: 'outingId', label: 'ID', width: 80, edit: false },
      { prop: 'elderlyId', label: '老人ID' },
      { prop: 'outingReason', label: '外出事由' },
      { prop: 'plannedReturnTime', label: '预计返回' },
      { prop: 'actualReturnTime', label: '实际返回' }
    ],
    searchFields: [{ prop: 'status', label: '状态', type: 'select', options: 'statusOptions' }],
    hasStatus: true,
    statusField: 'status',
    options: { statusOptions: [{ value: 'PENDING', label: '待审批' }, { value: 'APPROVED', label: '已通过' }, { value: 'OUT', label: '外出中' }, { value: 'RETURNED', label: '已返回' }] }
  },
  {
    module: 'institution',
    file: 'HealthView',
    title: '健康监测',
    api: { list: 'listVitalSigns', save: 'saveVitalSign' },
    columns: [
      { prop: 'recordId', label: 'ID', width: 80 },
      { prop: 'elderlyId', label: '老人ID' },
      { prop: 'recordType', label: '记录类型', type: 'select', options: 'typeOptions' },
      { prop: 'recordValue', label: '记录值' },
      { prop: 'recordTime', label: '记录时间' },
      { prop: 'operatorId', label: '操作人' }
    ],
    searchFields: [{ prop: 'elderlyId', label: '老人ID' }],
    options: { typeOptions: [{ value: 'BLOOD_PRESSURE', label: '血压' }, { value: 'BLOOD_SUGAR', label: '血糖' }, { value: 'HEART_RATE', label: '心率' }, { value: 'TEMPERATURE', label: '体温' }] }
  },
  {
    module: 'institution',
    file: 'MealView',
    title: '膳食管理',
    api: { list: 'listMeals', save: 'saveMeal' },
    columns: [
      { prop: 'recordId', label: 'ID', width: 80 },
      { prop: 'elderlyId', label: '老人ID' },
      { prop: 'mealType', label: '餐别', type: 'select', options: 'typeOptions' },
      { prop: 'mealDate', label: '日期' },
      { prop: 'calories', label: '热量' },
      { prop: 'satisfaction', label: '满意度' }
    ],
    searchFields: [{ prop: 'mealType', label: '餐别', type: 'select', options: 'typeOptions' }],
    options: { typeOptions: [{ value: 'BREAKFAST', label: '早餐' }, { value: 'LUNCH', label: '午餐' }, { value: 'DINNER', label: '晚餐' }, { value: 'SNACK', label: '加餐' }] }
  },
  {
    module: 'institution',
    file: 'FinanceView',
    title: '费用管理',
    api: { list: 'listTransactions', save: 'saveTransaction' },
    columns: [
      { prop: 'transactionId', label: 'ID', width: 80 },
      { prop: 'elderlyId', label: '老人ID' },
      { prop: 'transactionType', label: '交易类型', type: 'select', options: 'typeOptions' },
      { prop: 'amount', label: '金额' },
      { prop: 'transactionDate', label: '交易日期' },
      { prop: 'paymentMethod', label: '支付方式' }
    ],
    searchFields: [{ prop: 'transactionType', label: '类型', type: 'select', options: 'typeOptions' }],
    options: { typeOptions: [{ value: 'BED_FEE', label: '床位费' }, { value: 'CARE_FEE', label: '护理费' }, { value: 'MEAL_FEE', label: '餐费' }, { value: 'MEDICAL_FEE', label: '医疗费' }, { value: 'DEPOSIT', label: '押金' }] }
  },
  {
    module: 'institution',
    file: 'StaffView',
    title: '员工与排班管理',
    api: { list: 'listStaff', save: 'saveStaff' },
    columns: [
      { prop: 'userId', label: 'ID', width: 80 },
      { prop: 'realName', label: '姓名' },
      { prop: 'username', label: '账号' },
      { prop: 'phone', label: '电话' },
      { prop: 'userType', label: '角色' }
    ],
    searchFields: [{ prop: 'keyword', label: '关键词' }],
    hasStatus: true,
    statusField: 'status',
    options: { statusOptions: [{ value: 1, label: '启用' }, { value: 0, label: '禁用' }] }
  },
  {
    module: 'institution',
    file: 'WardRoundView',
    title: '巡检/查房管理',
    api: { list: 'listWardRounds', save: 'saveWardRound' },
    columns: [
      { prop: 'roundId', label: 'ID', width: 80 },
      { prop: 'elderlyId', label: '老人ID' },
      { prop: 'roundType', label: '查房类型', type: 'select', options: 'typeOptions' },
      { prop: 'roundDate', label: '日期' },
      { prop: 'findings', label: '发现', type: 'textarea' },
      { prop: 'nurseId', label: '护士' }
    ],
    searchFields: [{ prop: 'elderlyId', label: '老人ID' }],
    options: { typeOptions: [{ value: 'ROUTINE', label: '常规查房' }, { value: 'NIGHT', label: '夜间查房' }, { value: 'SPECIAL', label: '特殊查房' }] }
  },
  {
    module: 'institution',
    file: 'ApprovalView',
    title: '事件/审批管理',
    api: { list: 'listApprovals', save: 'saveApproval', statusUpdate: 'updateApprovalStatus' },
    columns: [
      { prop: 'approvalId', label: 'ID', width: 80, edit: false },
      { prop: 'approvalType', label: '审批类型', type: 'select', options: 'typeOptions' },
      { prop: 'applicantId', label: '申请人' },
      { prop: 'createdAt', label: '申请时间' },
      { prop: 'finalOpinion', label: '审批意见' }
    ],
    searchFields: [
      { prop: 'approvalType', label: '类型', type: 'select', options: 'typeOptions' },
      { prop: 'status', label: '状态', type: 'select', options: 'statusOptions' }
    ],
    hasStatus: true,
    statusField: 'status',
    options: {
      statusOptions: [{ value: 'PENDING', label: '待审批' }, { value: 'APPROVED', label: '已通过' }, { value: 'REJECTED', label: '已驳回' }],
      typeOptions: [{ value: 'OUTING', label: '外出申请' }, { value: 'BED_TRANSFER', label: '转床申请' }, { value: 'REFUND', label: '退款申请' }, { value: 'RECTIFICATION', label: '整改申请' }]
    }
  }
]

institutionPages.forEach(generateVue)

const operationPages = [
  {
    module: 'operation',
    file: 'TenantView',
    title: '租户管理',
    api: { list: 'listTenants', save: 'saveTenant', statusUpdate: 'updateTenantStatus' },
    columns: [
      { prop: 'userId', label: 'ID', width: 80, edit: false },
      { prop: 'username', label: '用户名' },
      { prop: 'realName', label: '真实姓名' },
      { prop: 'phone', label: '电话' }
    ],
    searchFields: [{ prop: 'keyword', label: '关键词' }],
    hasStatus: true,
    statusField: 'status',
    options: { statusOptions: [{ value: 1, label: '启用' }, { value: 0, label: '禁用' }] }
  },
  {
    module: 'operation',
    file: 'OrgView',
    title: '机构管理',
    api: { list: 'listOrgs', save: 'saveOrg', update: 'updateOrg', statusUpdate: 'updateOrgStatus' },
    columns: [
      { prop: 'orgId', label: 'ID', width: 80 },
      { prop: 'orgName', label: '机构名称' },
      { prop: 'orgCode', label: '机构编码' },
      { prop: 'orgType', label: '机构类型' },
      { prop: 'contactPerson', label: '联系人' }
    ],
    searchFields: [{ prop: 'keyword', label: '关键词' }],
    hasStatus: true,
    statusField: 'status',
    options: { statusOptions: [{ value: 1, label: '启用' }, { value: 0, label: '禁用' }] }
  },
  {
    module: 'operation',
    file: 'FinanceView',
    title: '财务管理',
    api: { list: 'listOpTransactions', save: 'saveOpTransaction' },
    columns: [
      { prop: 'transactionId', label: 'ID', width: 80 },
      { prop: 'orgId', label: '机构ID' },
      { prop: 'elderlyId', label: '老人ID' },
      { prop: 'transactionType', label: '交易类型' },
      { prop: 'amount', label: '金额' },
      { prop: 'transactionDate', label: '日期' }
    ],
    searchFields: [{ prop: 'orgId', label: '机构ID' }],
    options: {}
  },
  {
    module: 'operation',
    file: 'DictView',
    title: '系统配置',
    api: { list: 'listDicts', save: 'saveDict', update: 'updateDict', delete: 'deleteDict' },
    columns: [
      { prop: 'dictId', label: 'ID', width: 80 },
      { prop: 'dictType', label: '字典类型' },
      { prop: 'dictCode', label: '字典编码' },
      { prop: 'dictName', label: '字典名称' },
      { prop: 'sortOrder', label: '排序' }
    ],
    searchFields: [{ prop: 'dictType', label: '字典类型' }],
    options: {}
  },
  {
    module: 'operation',
    file: 'NoticeView',
    title: '公告与帮助',
    api: { list: 'listNotices', save: 'saveNotice', update: 'updateNotice', delete: 'deleteNotice' },
    columns: [
      { prop: 'msgId', label: 'ID', width: 80 },
      { prop: 'msgType', label: '类型' },
      { prop: 'msgTitle', label: '标题' },
      { prop: 'publisherId', label: '发布人' },
      { prop: 'createdAt', label: '发布时间' }
    ],
    searchFields: [{ prop: 'msgType', label: '类型' }],
    options: {}
  }
]

operationPages.forEach(generateVue)

const centerPages = [
  {
    module: 'center',
    file: 'StandardView',
    title: '集团标准库',
    api: { list: 'listStandardCareLevels', save: 'saveStandardCareLevel', update: 'updateStandardCareLevel' },
    columns: [
      { prop: 'levelId', label: 'ID', width: 80 },
      { prop: 'levelCode', label: '等级编码' },
      { prop: 'levelName', label: '等级名称' },
      { prop: 'careItems', label: '护理项目' },
      { prop: 'dailyPrice', label: '日价' }
    ],
    searchFields: [{ prop: 'levelCode', label: '等级编码' }],
    options: {}
  },
  {
    module: 'center',
    file: 'StaffView',
    title: '人员资质管理',
    api: { list: 'listCenterStaff', save: 'saveCenterStaff' },
    columns: [
      { prop: 'userId', label: 'ID', width: 80 },
      { prop: 'realName', label: '姓名' },
      { prop: 'orgId', label: '机构ID' },
      { prop: 'userType', label: '角色' },
      { prop: 'phone', label: '电话' }
    ],
    searchFields: [{ prop: 'keyword', label: '关键词' }],
    hasStatus: true,
    statusField: 'status',
    options: { statusOptions: [{ value: 1, label: '启用' }, { value: 0, label: '禁用' }] }
  },
  {
    module: 'center',
    file: 'ProcurementView',
    title: '集中采购',
    api: { list: 'listProcurements', save: 'saveProcurement', statusUpdate: 'updateProcurementStatus' },
    columns: [
      { prop: 'procurementId', label: 'ID', width: 80, edit: false },
      { prop: 'orgId', label: '机构ID' },
      { prop: 'itemName', label: '物品名称' },
      { prop: 'quantity', label: '数量' }
    ],
    searchFields: [{ prop: 'status', label: '状态', type: 'select', options: 'statusOptions' }],
    hasStatus: true,
    statusField: 'status',
    options: { statusOptions: [{ value: 'PENDING', label: '待审批' }, { value: 'APPROVED', label: '已审批' }, { value: 'COMPLETED', label: '已完成' }] }
  }
]

centerPages.forEach(generateVue)

console.log('All pages generated.')
