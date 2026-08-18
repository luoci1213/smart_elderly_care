<template>
  <div class="consult-page" v-loading="loading">
    <!-- 客户（老人）信息卡片 -->
    <div class="customer-card">
      <div class="section-title"><span class="title-bar"></span>客户信息</div>
      <div class="detail-row">
        <div class="detail-item"><span class="label">老人姓名：</span><span class="value">{{ customer.elderlyName || '-' }}</span></div>
        <div class="detail-item"><span class="label">老人性别：</span><span class="value">{{ customer.gender || '-' }}</span></div>
      </div>
      <div class="detail-row">
        <div class="detail-item"><span class="label">身份证号：</span><span class="value">{{ customer.idCardNo || '-' }}</span></div>
        <div class="detail-item"><span class="label">来源渠道：</span><span class="value">{{ customer.sourceChannel || '-' }}</span></div>
      </div>
      <div class="detail-row">
        <div class="detail-item"><span class="label">客户状态：</span><span class="value">{{ customerStatusMap[customer.status] || customer.status || '-' }}</span></div>
        <div class="detail-item"><span class="label">创建日期：</span><span class="value">{{ $fmt(customer.createTime) }}</span></div>
      </div>
      <div class="detail-row">
        <div class="detail-item" style="width:100%"><span class="label">老人状况：</span><span class="value">{{ customer.elderlyCondition || '-' }}</span></div>
      </div>
    </div>

    <!-- 咨询详情卡片 -->
    <div class="consult-detail-card">
      <div class="detail-row">
        <div class="detail-item"><span class="label">咨询类型：</span><span class="value">{{ consultTypeMap[consultDetail.consultType] || consultDetail.consultType || '-' }}</span></div>
        <div class="detail-item"><span class="label">登记日期：</span><span class="value">{{ fmtDateTime(consultDetail.consultDate) }}</span></div>
      </div>
      <div class="detail-row">
        <div class="detail-item"><span class="label">咨询渠道：</span><span class="value">{{ consultChannelMap[consultDetail.consultChannel] || consultDetail.contactMethod || '-' }}</span></div>
        <div class="detail-item"><span class="label">登记人：</span><span class="value">{{ consultDetail.registrar || '-' }}</span></div>
      </div>
      <div class="detail-row">
        <div class="detail-item"><span class="label">咨询人：</span><span class="value">{{ consultDetail.consultantName || '-' }}</span></div>
        <div class="detail-item"><span class="label">计划回访日期：</span><span class="value">{{ consultDetail.planReturnDate || '-' }}</span></div>
      </div>
      <div class="detail-row">
        <div class="detail-item"><span class="label">联系方式：</span><span class="value">{{ consultDetail.phone || '-' }}</span></div>
        <div class="detail-item"><span class="label">回访状态：</span><span class="value">{{ returnStatusMap[consultDetail.returnStatus] || consultDetail.returnStatus || '-' }}</span></div>
      </div>
      <div class="detail-row">
        <div class="detail-item"><span class="label">与老人关系：</span><span class="value">{{ consultDetail.relationship || '-' }}</span></div>
      </div>
    </div>

    <!-- 回访记录区域 -->
    <div class="return-visit-section">
      <div class="section-header">
        <div class="section-title"><span class="title-bar"></span>回访记录</div>
        <el-button type="primary" @click="handleAddVisit">新增回访</el-button>
      </div>

      <!-- 黄色提示条 -->
      <div class="tip-banner" v-show="visitList.length > 0">
        点击新增回访弹出新增回访的弹框，支持编辑回访记录和回访日期
      </div>

      <!-- 时间线式回访列表 -->
      <div class="timeline" v-if="visitList.length > 0">
        <div class="timeline-item" v-for="(item, index) in visitList" :key="item.id">
          <div class="timeline-dot-wrapper">
            <div class="timeline-dot"></div>
            <div class="timeline-line" v-if="index < visitList.length - 1"></div>
          </div>
          <div class="timeline-content">
            <div class="visit-time">{{ fmtDateTime(item.visitDate) }}</div>
            <div class="visit-text">回访记录：{{ item.visitContent }}</div>
            <div class="visit-plan-date">计划回访日期：{{ fmtDateTime(item.planNextDate) }}</div>
          </div>
        </div>
      </div>
      <EmptyState v-else description="暂无回访记录" :image-size="80" />

      <!-- 编辑回访弹窗 -->
      <el-dialog v-model="visitDialogVisible" :title="editIndex >= 0 ? '编辑回访记录' : '新增回访记录'" width="520px" :close-on-click-modal="false">
        <el-form :model="visitForm" label-width="110px" :rules="visitRules" ref="visitFormRef">
          <el-form-item label="回访内容：" prop="visitContent">
            <el-input v-model="visitForm.visitContent" type="textarea" :rows="4" placeholder="请输入回访内容" />
          </el-form-item>
          <el-form-item label="回访日期：" prop="visitDate">
            <el-date-picker v-model="visitForm.visitDate" type="datetime" placeholder="选择日期时间" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
          </el-form-item>
          <el-form-item label="计划回访日期：">
            <el-date-picker v-model="visitForm.planNextDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width:100%" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="visitDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmVisit">确定</el-button>
        </template>
      </el-dialog>
    </div>

    <!-- 返回按钮 -->
    <div class="footer-btns">
      <el-button @click="router.back()">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPotentialCustomer, listConsults, listReturnVisits, createReturnVisit, updateReturnVisit } from '@/api/institution'
import EmptyState from '@/components/common/EmptyState.vue'

const router = useRouter()
const route = useRoute()
const customerId = route.params.id // 列表页传入的是潜在客户ID
const loading = ref(true)

// 客户（老人）基本信息
const customer = ref({})
// 咨询详情
const consultDetail = ref({})
// 回访列表
const visitList = ref([])
// 实际使用的 consultId
let activeConsultId = null

// 弹窗
const visitDialogVisible = ref(false)
const editIndex = ref(-1)
const visitFormRef = ref(null)
const visitForm = reactive({
  visitContent: '', visitDate: '', planNextDate: ''
})
const visitRules = {
  visitContent: [{ required: true, message: '请输入回访内容', trigger: 'blur' }],
  visitDate: [{ required: true, message: '请选择回访日期', trigger: 'change' }]
}

const consultTypeMap = { ONLINE: '线上咨询', OFFLINE: '线下咨询' }
const consultChannelMap = { QQ: 'QQ', DINGTALK: '钉钉', WEB: 'WEB', PHONE: '电话', VISIT: '来访登记' }
const returnStatusMap = { PENDING_RETURN: '待回访', RETURNED: '已回访' }
const customerStatusMap = { POTENTIAL: '未签约', RESERVED: '预定中', ADMITTED: '已入院' }

function fmtDateTime(val) {
  if (!val) return '-'
  // 已是格式化字符串直接返回
  if (typeof val === 'string') return val
  return '-'
}

async function loadCustomer() {
  try {
    const res = await getPotentialCustomer(customerId)
    customer.value = res.data || {}
    console.log('[咨询页-客户信息] 数据加载完成：', JSON.stringify(customer.value))
  } catch (e) {
    console.error('[咨询页-客户信息] 加载失败', e)
  }
}

function resetVisitForm() {
  Object.assign(visitForm, { visitContent: '', visitDate: '', planNextDate: '' })
}

async function loadConsultDetail() {
  try {
    // customerId 即列表页传入的潜在客户ID，查询该客户的咨询列表，取最新一条
    const listRes = await listConsults(customerId)
    const consults = listRes.data || []
    if (consults.length > 0) {
      const latest = consults[0] // 已按 consult_date DESC 排序
      consultDetail.value = latest
      activeConsultId = latest.id
      console.log('[咨询详情] 数据加载完成（最新咨询）：', JSON.stringify(consultDetail.value))
    } else {
      console.warn('[咨询详情] 该客户暂无咨询记录')
      consultDetail.value = {}
      activeConsultId = null
    }
  } catch (e) {
    console.error('[咨询详情] 加载失败', e)
  }
}

async function loadReturnVisits() {
  if (!activeConsultId) { visitList.value = []; return }
  try {
    const res = await listReturnVisits(activeConsultId)
    visitList.value = res.data || []
    console.log('[回访记录] 数据加载完成：', JSON.stringify(visitList.value))
  } catch (e) {
    console.error('[回访记录] 加载失败', e)
  }
}

function handleAddVisit() {
  resetVisitForm()
  editIndex.value = -1
  visitDialogVisible.value = true
}

function handleEditVisit(row) {
  const idx = visitList.value.indexOf(row)
  editIndex.value = idx
  Object.assign(visitForm, {
    visitContent: row.visitContent,
    visitDate: row.visitDate,
    planNextDate: row.planNextDate
  })
  visitDialogVisible.value = true
}

async function confirmVisit() {
  if (!visitFormRef.value) return
  try { await visitFormRef.value.validate() } catch { return }
  try {
    if (editIndex.value >= 0) {
      await updateReturnVisit(visitList.value[editIndex.value].id, visitForm)
      ElMessage.success('更新成功')
    } else {
      await createReturnVisit(activeConsultId, visitForm)
      ElMessage.success('新增成功')
    }
    visitDialogVisible.value = false
    loadReturnVisits()
    loadConsultDetail() // 回访后刷新咨询状态
  } catch (e) {
    ElMessage.error(editIndex.value >= 0 ? '更新失败' : '新增失败')
  }
}

onMounted(async () => {
  await loadCustomer()
  await loadConsultDetail()
  await loadReturnVisits()
  loading.value = false
})
</script>

<style scoped>
.consult-page { padding: 0; }

/* 客户信息卡片 */
.customer-card {
  background: #fff; padding: 20px 24px; margin-bottom: 16px;
  border-radius: 4px;
}
.customer-card .section-title {
  font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 18px;
  display: flex; align-items: center;
}
.customer-card .title-bar {
  display: inline-block; width: 4px; height: 16px; background: #409eff;
  border-radius: 2px; margin-right: 8px;
}

/* 咨询详情卡片 */
.consult-detail-card {
  background: #fff; padding: 20px 24px; margin-bottom: 16px;
  border-radius: 4px;
}
.detail-row {
  display: flex; flex-wrap: wrap; line-height: 36px;
}
.detail-item {
  width: 50%; min-width: 280px;
  font-size: 14px;
}
.detail-item .label { color: #606266; }
.detail-item .value { color: #303133; font-weight: 500; }

/* 回访记录区域 */
.return-visit-section {
  background: #fff; padding: 20px 24px; border-radius: 4px;
  min-height: 200px;
}
.section-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 16px;
}
.section-title {
  display: flex; align-items: center; font-size: 15px; font-weight: 600; color: #303133;
}
.title-bar {
  display: inline-block; width: 4px; height: 16px; background: #409eff;
  border-radius: 2px; margin-right: 8px;
}

/* 黄色提示条 */
.tip-banner {
  background: #fdf6ec; color: #e6a23c; padding: 10px 16px;
  border-radius: 4px; font-size: 13px; margin-bottom: 16px;
}

/* 时间线 */
.timeline { padding-left: 8px; }
.timeline-item {
  display: flex; position: relative; padding-bottom: 28px;
}
.timeline-item:last-child { padding-bottom: 0; }
.timeline-dot-wrapper {
  display: flex; flex-direction: column; align-items: center;
  width: 36px; flex-shrink: 0;
}
.timeline-dot {
  width: 32px; height: 32px; border-radius: 50%;
  background: #e8f3ff; border: 2px solid #409eff;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0; z-index: 1;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%23409eff'%3E%3Cpath d='M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z'/%3E%3C/svg%3E");
  background-size: 18px; background-repeat: no-repeat; background-position: center;
}
.timeline-line {
  width: 2px; flex: 1; min-height: 20px;
  background: repeating-linear-gradient(to bottom, #dcdfe6 0, #dcdfe6 6px, transparent 6px, transparent 10px);
  margin-top: 4px;
}
.timeline-content {
  flex: 1; padding-left: 12px; padding-top: 2px;
}
.visit-time {
  font-size: 14px; font-weight: 600; color: #303133; margin-bottom: 6px;
}
.visit-text {
  font-size: 14px; color: #606266; line-height: 22px; margin-bottom: 4px;
}
.visit-plan-date {
  font-size: 13px; color: #909399;
}

/* 底部返回按钮 */
.footer-btns { text-align: center; padding: 24px 0; }
</style>
