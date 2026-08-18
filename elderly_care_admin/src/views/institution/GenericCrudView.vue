<template>
  <div class="page-container">
    <div class="toolbar">
      <div class="search-area">
        <el-input
          v-if="searchField"
          v-model="query.keyword"
          :placeholder="searchPlaceholder"
          clearable
          style="width: 220px"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>
      <el-button v-if="enableCrud" type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
    </div>

    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column
        v-for="col in columns"
        :key="col.prop"
        :prop="col.prop"
        :label="col.label"
        :width="col.width"
        :min-width="col.minWidth || 120"
        show-overflow-tooltip
      >
        <template #default="{ row }">
          <el-tag v-if="col.type === 'select'" :type="tagType(row[col.prop])" size="small">
            {{ optionLabel(col, row[col.prop]) }}
          </el-tag>
          <span v-else>{{ row[col.prop] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" :width="opWidth" align="center" fixed="right">
        <template #default="{ row }">
          <template v-if="enableApprove">
            <el-button link type="success" size="small" @click="handleApprove(row)">通过</el-button>
            <el-button link type="danger" size="small" @click="handleReject(row)">驳回</el-button>
          </template>
          <template v-if="enableCrud">
            <el-button v-if="enableApprove" link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-else link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑' + title : '新增' + title" width="640px" @closed="resetForm">
      <el-form :model="form" label-width="110px">
        <el-form-item
          v-for="col in formColumns"
          :key="col.prop"
          :label="col.label"
          :prop="col.prop"
          :rules="col.required ? [{ required: true, message: '请输入' + col.label, trigger: 'blur' }] : []"
        >
          <el-select v-if="col.type === 'select'" v-model="form[col.prop]" placeholder="请选择" style="width: 100%">
            <el-option v-for="opt in col.options" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
          <el-date-picker
            v-else-if="col.type === 'date'"
            v-model="form[col.prop]"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
          <el-input-number
            v-else-if="col.type === 'number'"
            v-model="form[col.prop]"
            :precision="2"
            :step="1"
            style="width: 100%"
          />
          <el-input
            v-else-if="col.type === 'textarea'"
            v-model="form[col.prop]"
            type="textarea"
            :rows="3"
            placeholder="请输入"
          />
          <el-input v-else v-model="form[col.prop]" placeholder="请输入" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { crudList, crudSave, crudUpdate, crudDelete, crudApprove, crudReject } from '@/api/institution'

const props = defineProps({
  prefix: { type: String, required: true },
  title: { type: String, default: '' },
  columns: { type: Array, required: true },
  enableCrud: { type: Boolean, default: true },
  enableApprove: { type: Boolean, default: false },
  searchField: { type: String, default: '' },
  idField: { type: String, default: 'id' }
})

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ keyword: '', pageNum: 1, pageSize: 10 })
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({})

const searchPlaceholder = computed(() => {
  const c = props.columns.find(x => x.prop === props.searchField)
  return c ? '请输入' + c.label : '请输入关键字'
})
const formColumns = computed(() => props.columns.filter(c => c.prop !== 'id'))
const opWidth = computed(() => (props.enableApprove && props.enableCrud) ? 200 : (props.enableApprove ? 160 : 140))

function optionLabel(col, val) {
  if (!col.options) return val
  const f = col.options.find(o => o.value === val)
  return f ? f.label : val
}
function tagType(val) {
  if (!val) return 'info'
  const success = ['ACTIVE', 'APPROVED', 'NORMAL', 'PENDING', 'CHECKED_IN', '已通过', '已确认', '已提交', '已入住', '生效中', '正常', '待审批', '待提交', '待处理', '待入住']
  const danger = ['REJECTED', 'DISABLED', '已驳回', '已取消', '已放弃', '禁用']
  const warning = ['待审批', '待提交', '待处理', '待入住', '待执行', '待催收', '待核定', '待结算', '待发']
  if (success.includes(val)) return 'success'
  if (danger.includes(val)) return 'danger'
  if (warning.includes(val)) return 'warning'
  return 'info'
}

function defaultForm() {
  const f = {}
  props.columns.forEach(c => {
    if (c.prop === 'id') return
    f[c.prop] = c.type === 'number' ? 0 : ''
  })
  return f
}

function loadData() {
  loading.value = true
  const params = { pageNum: query.pageNum, pageSize: query.pageSize }
  if (props.searchField && query.keyword) params[props.searchField] = query.keyword
  crudList(props.prefix, params).then(res => {
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    } else {
      ElMessage.error(res.msg || '查询失败')
    }
  }).catch(() => {}).finally(() => { loading.value = false })
}

function handleSearch() { query.pageNum = 1; loadData() }
function resetSearch() { query.keyword = ''; query.pageNum = 1; loadData() }

function handleAdd() {
  isEdit.value = false
  Object.assign(form, defaultForm())
  dialogVisible.value = true
}
function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, defaultForm(), JSON.parse(JSON.stringify(row)))
  dialogVisible.value = true
}
function handleSubmit() {
  const data = JSON.parse(JSON.stringify(form))
  const req = isEdit.value ? crudUpdate(props.prefix, data) : crudSave(props.prefix, data)
  req.then(res => {
    if (res.code === 200) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  })
}
function resetForm() {
  Object.keys(form).forEach(k => delete form[k])
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除该记录吗？', '提示', { type: 'warning' }).then(() => {
    crudDelete(props.prefix, row[props.idField]).then(res => {
      if (res.code === 200) { ElMessage.success('删除成功'); loadData() }
      else ElMessage.error(res.msg || '删除失败')
    })
  }).catch(() => {})
}
function handleApprove(row) {
  crudApprove(props.prefix, row[props.idField]).then(res => {
    if (res.code === 200) { ElMessage.success('已通过'); loadData() }
    else ElMessage.error(res.msg || '操作失败')
  })
}
function handleReject(row) {
  crudReject(props.prefix, row[props.idField]).then(res => {
    if (res.code === 200) { ElMessage.success('已驳回'); loadData() }
    else ElMessage.error(res.msg || '操作失败')
  })
}

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 16px; }
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.search-area { display: flex; gap: 8px; align-items: center; }
.pagination { margin-top: 16px; text-align: right; }
</style>
