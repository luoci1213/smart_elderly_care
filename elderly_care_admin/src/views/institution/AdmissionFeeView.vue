<template>
  <div class="admission-fee-view">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <span class="search-label">老人姓名：</span>
      <el-input v-model="searchForm.elderlyName" placeholder="请输入" clearable style="width: 180px" />
      <span class="search-label">状态：</span>
      <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 120px">
        <el-option label="待缴费" value="PENDING" />
        <el-option label="已缴费" value="PAID" />
      </el-select>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" border style="width: 100%">
        <el-table-column type="index" label="序号" width="55" align="center" />
        <el-table-column prop="elderlyName" label="老人" min-width="70" align="center" />
        <el-table-column prop="gender" label="性别" width="55" align="center" />
        <el-table-column prop="age" label="年龄" width="50" align="center" />
        <el-table-column prop="bedNo" label="床位" min-width="80" align="center" />
        <el-table-column prop="checkInDate" label="入住日期" min-width="95" align="center" />
        <el-table-column prop="days" label="核定天数" width="75" align="center" />
        <el-table-column prop="deposit" label="押金" min-width="80" align="right">
          <template #default="{ row }">{{ fmtMoney(row.deposit) }}</template>
        </el-table-column>
        <el-table-column prop="oneTimeFee" label="一次性代办费" min-width="100" align="right">
          <template #default="{ row }">{{ fmtMoney(row.oneTimeFee) }}</template>
        </el-table-column>
        <el-table-column prop="bedFee" label="床位费" min-width="75" align="right">
          <template #default="{ row }">{{ fmtMoney(row.bedFee) }}</template>
        </el-table-column>
        <el-table-column prop="careFee" label="护理费" min-width="75" align="right">
          <template #default="{ row }">{{ fmtMoney(row.careFee) }}</template>
        </el-table-column>
        <el-table-column prop="mealFee" label="膳食费" min-width="75" align="right">
          <template #default="{ row }">{{ fmtMoney(row.mealFee) }}</template>
        </el-table-column>
        <el-table-column prop="andingDeduction" label="定金抵扣" min-width="85" align="right">
          <template #default="{ row }">{{ fmtMoney(row.andingDeduction) }}</template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="合计" min-width="80" align="right">
          <template #default="{ row }"><b>{{ fmtMoney(row.totalAmount) }}</b></template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            {{ row.status === 'PAID' ? '已缴费' : '待缴费' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <div class="op-btns">
              <el-button v-if="row.status === 'PENDING'" link type="primary" @click="handleSettle(row)">缴费结算</el-button>
              <el-button link type="primary" @click="handleDetail(row)">查看明细</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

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

    <!-- 核定结算弹窗 -->
    <el-dialog v-model="settleVisible" title="缴费结算" width="520px" destroy-on-close>
      <div class="dialog-body" v-if="settleRow.id">
        <!-- 老人信息 -->
        <div class="info-header">
          <div class="avatar-box">
            <img v-if="settleRow.avatar" :src="resolveUrl(settleRow.avatar)" class="avatar-img" />
            <div v-else class="avatar-ph">{{ settleRow.elderlyName?.charAt(0) || '?' }}</div>
          </div>
          <div class="info-grid">
            <div class="ig-row"><span class="ig-lbl">老人姓名：</span><span>{{ settleRow.elderlyName }}</span></div>
            <div class="ig-row"><span class="ig-lbl">身份证/护照号：</span><span>{{ settleRow.idCard || '-' }}</span></div>
            <div class="ig-row"><span class="ig-lbl">床位号：</span><span>{{ settleRow.bedNo }}</span></div>
            <div class="ig-row"><span class="ig-lbl">入住时间：</span><span>{{ settleRow.checkInDate }} 至 {{ settleRow.checkInDate }}</span></div>
          </div>
        </div>

        <!-- 核定信息 -->
        <div class="section-block">
          <div class="sb-row"><span class="sb-lbl required">*</span>核定期间：<span class="sb-val">{{ settleRow.checkInDate }} 至 2020-04-05</span></div>
          <div class="sb-row"><span class="sb-lbl required">*</span>核定天数：<span class="sb-val">{{ settleRow.days || 30 }} 天</span></div>
        </div>

        <!-- 费用明细 -->
        <div class="section-block">
          <div class="sb-title"><span class="sb-lbl required">*</span>费用明细</div>
          <table class="fee-detail-table">
            <thead><tr><th>序号</th><th>项目名称</th><th>小计（元）</th></tr></thead>
            <tbody>
              <tr><td>1</td><td>床位费</td><td class="amt">{{ fmtMoney(settleRow.bedFee) }}</td></tr>
              <tr><td>2</td><td>护理费</td><td class="amt">{{ fmtMoney(settleRow.careFee) }}</td></tr>
              <tr><td>3</td><td>膳食费</td><td class="amt">{{ fmtMoney(settleRow.mealFee) }}</td></tr>
              <tr><td>4</td><td>押金</td><td class="amt">{{ fmtMoney(settleRow.deposit) }}</td></tr>
              <tr><td>5</td><td>一次性生活费</td><td class="amt">{{ fmtMoney(settleRow.oneTimeFee) }}</td></tr>
              <tr><td>6</td><td>定金抵扣</td><td class="amt">{{ fmtMoney(settleRow.andingDeduction) || '0.00' }}</td></tr>
              <tr class="total-tr"><td colspan="2">合计</td><td class="amt total-amt">{{ fmtMoney(settleRow.totalAmount) }}</td></tr>
            </tbody>
          </table>
        </div>

        <!-- 核定缴费 -->
        <div class="section-block">
          <div class="sb-row"><span class="sb-lbl required">*</span>核定缴费金额：<span class="sb-val highlight">{{ fmtMoney(settleRow.totalAmount) }}</span></div>
        </div>
      </div>
      <template #footer>
        <el-button @click="settleVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSettle">确认收款</el-button>
      </template>
    </el-dialog>

    <!-- 查看明细弹窗 -->
    <el-dialog v-model="detailVisible" title="查看明细" width="520px" destroy-on-close>
      <div class="dialog-body" v-if="detailRow.id">
        <div class="info-header">
          <div class="avatar-box">
            <div class="avatar-ph">{{ detailRow.elderlyName?.charAt(0) || '?' }}</div>
          </div>
          <div class="info-grid">
            <div class="ig-row"><span class="ig-lbl">老人姓名：</span><span>{{ detailRow.elderlyName }}</span></div>
            <div class="ig-row"><span class="ig-lbl">身份证/护照号：</span><span>{{ detailRow.idCard || '-' }}</span></div>
            <div class="ig-row"><span class="ig-lbl">床位号：</span><span>{{ detailRow.bedNo }}</span></div>
            <div class="ig-row"><span class="ig-lbl">入住时间：</span><span>{{ detailRow.checkInDate }} 至 {{ detailRow.checkInDate }}</span></div>
          </div>
        </div>
        <div class="section-block">
          <div class="sb-row"><span class="sb-lbl required">*</span>核定期间：<span class="sb-val">{{ detailRow.checkInDate }} 至 2020-04-05</span></div>
          <div class="sb-row"><span class="sb-lbl required">*</span>核定天数：<span class="sb-val">{{ detailRow.days || 30 }} 天</span></div>
        </div>
        <div class="section-block">
          <div class="sb-title"><span class="sb-lbl required">*</span>费用明细</div>
          <table class="fee-detail-table">
            <thead><tr><th>序号</th><th>项目名称</th><th>小计（元）</th></tr></thead>
            <tbody>
              <tr><td>1</td><td>床位费</td><td class="amt">{{ fmtMoney(detailRow.bedFee) }}</td></tr>
              <tr><td>2</td><td>护理费</td><td class="amt">{{ fmtMoney(detailRow.careFee) }}</td></tr>
              <tr><td>3</td><td>膳食费</td><td class="amt">{{ fmtMoney(detailRow.mealFee) }}</td></tr>
              <tr><td>4</td><td>押金</td><td class="amt">{{ fmtMoney(detailRow.deposit) }}</td></tr>
              <tr><td>5</td><td>一次性生活费</td><td class="amt">{{ fmtMoney(detailRow.oneTimeFee) }}</td></tr>
              <tr><td>6</td><td>定金抵扣</td><td class="amt">{{ fmtMoney(detailRow.andingDeduction) || '0.00' }}</td></tr>
              <tr class="total-tr"><td colspan="2">合计</td><td class="amt total-amt">{{ fmtMoney(detailRow.totalAmount) }}</td></tr>
            </tbody>
          </table>
        </div>
        <div class="section-block">
          <div class="sb-row"><span class="sb-lbl required">*</span>核定缴费金额：<span class="sb-val highlight">{{ fmtMoney(detailRow.totalAmount) }}</span></div>
          <div class="sb-row"><span class="sb-lbl"></span>收款人：<span class="sb-val">{{ detailRow.settledBy || '-' }}</span></div>
          <div class="sb-row"><span class="sb-lbl"></span>收款日期：<span class="sb-val">{{ detailRow.settledAt ? detailRow.settledAt.replace('T',' ') : '-' }}</span></div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listAdmissionFees, settleAdmissionFee, getAdmissionFeeDetail } from '@/api/institution'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({ elderlyName: '', status: '' })

// 核定结算弹窗
const settleVisible = ref(false)
const settleRow = ref({})
const settledBy = ref('')
const settledAt = ref('')

// 查看明细弹窗
const detailVisible = ref(false)
const detailRow = ref({})

function fmtMoney(val) {
  if (val == null) return '0.00'
  return Number(val).toFixed(2)
}
function resolveUrl(url) {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return '/uploads' + url
}

function handleSearch() { pageNum.value = 1; loadData() }
function handleReset() {
  searchForm.elderlyName = ''; searchForm.status = ''; pageNum.value = 1; loadData()
}

async function loadData() {
  loading.value = true
  try {
    const res = await listAdmissionFees({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function handleSettle(row) {
  settleRow.value = { ...row }
  settledBy.value = ''
  settledAt.value = new Date().toISOString().slice(0, 19).replace('T', ' ')
  settleVisible.value = true
}
async function confirmSettle() {
  try {
    await settleAdmissionFee({ id: settleRow.value.id })
    ElMessage.success('收款成功')
    settleVisible.value = false
    loadData()
  } catch (e) { /* handled */ }
}

async function handleDetail(row) {
  try {
    const res = await getAdmissionFeeDetail(row.id)
    detailRow.value = res.data || {}
  } catch (e) {
    detailRow.value = { ...row }
  }
  detailVisible.value = true
}

onMounted(loadData)
</script>

<style scoped>
.admission-fee-view { padding: 16px; background: #fff; border-radius: 4px; }

.search-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.search-label { font-size: 14px; color: #606266; white-space: nowrap; }
.table-wrap { border-radius: 8px; overflow: hidden; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

/* 弹窗通用 */
.dialog-body { padding: 0 4px; }
.info-header { display: flex; gap: 16px; margin-bottom: 18px; }
.avatar-box { flex-shrink: 0; }
.avatar-img { width: 56px; height: 56px; border-radius: 50%; object-fit: cover; }
.avatar-ph {
  width: 56px; height: 56px; border-radius: 50%; background: #e8f4ff;
  display: flex; align-items: center; justify-content: center;
  font-size: 24px; color: #409eff; font-weight: bold;
}
.info-grid { flex: 1; display: flex; flex-direction: column; gap: 6px; }
.ig-row { font-size: 13px; line-height: 1.8; }
.ig-lbl { color: #909399; }

.section-block { margin-bottom: 16px; }
.sb-row { display: flex; align-items: center; padding: 7px 0; font-size: 14px; }
.sb-lbl { color: #f56c6c; margin-right: 2px; }
.sb-lbl.required::before { content: '*'; }
.sb-val { color: #303133; }
.sb-val.highlight { color: #409eff; font-weight: 600; font-size: 15px; }
.sb-title { font-size: 14px; font-weight: 500; margin-bottom: 6px; }

.fee-detail-table { width: 100%; max-width: 420px; border-collapse: collapse; font-size: 13px; }
.fee-detail-table th {
  text-align: left; padding: 9px 12px; background: #f5f7fa;
  border: 1px solid #ebeef5; color: #606266; font-weight: 500;
}
.fee-detail-table td {
  padding: 8px 12px; border: 1px solid #ebeef5; color: #303133;
}
.fee-detail-table .amt { text-align: right; font-variant-numeric: tabular-nums; }
.fee-detail-table .total-tr { background: #fafafa; font-weight: 600; }
.fee-detail-table .total-amt { color: #303133; }
.op-btns { display: flex; gap: 8px; justify-content: center; }
</style>
