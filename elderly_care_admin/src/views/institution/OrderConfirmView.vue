<template>
  <div class="order-confirm-page">
    <!-- 面包屑 -->
    <div class="breadcrumb-row">
      <span>入住管理</span>
      <span class="sep">/</span>
      <span class="current">新增入住</span>
    </div>

    <!-- 步骤条 -->
    <el-steps :active="activeStep" align-center class="step-bar">
      <el-step title="选择服务" />
      <el-step title="订单确认" />
    </el-steps>

    <!-- 第一步：选择服务 -->
    <template v-if="activeStep === 1">
      <!-- 老人信息 + 家属信息 -->
      <div class="info-card">
        <div class="info-left">
          <div class="avatar-wrap">
            <img v-if="admission.avatar" :src="resolveUrl(admission.avatar)" class="avatar-img" />
            <div v-else class="avatar-placeholder">{{ admission.elderlyName?.charAt(0) || '?' }}</div>
          </div>
          <div class="info-fields">
            <div class="info-item"><label>老人姓名：</label><span>{{ admission.elderlyName || '-' }}</span></div>
            <div class="info-item"><label>身份证号：</label><span>{{ admission.idCard || '-' }}</span></div>
            <div class="info-item"><label>护理等级：</label><span>{{ careLevelLabel }}</span></div>
          </div>
        </div>
        <div class="info-right">
          <table class="family-table">
            <thead>
              <tr>
                <th>家属姓名</th>
                <th>与老人关系</th>
                <th>联系方式</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(f, i) in familyList" :key="i">
                <td>{{ f.name }}</td>
                <td>{{ f.relationship }}</td>
                <td>{{ f.phone }}</td>
              </tr>
              <tr v-if="!familyList.length">
                <td colspan="3" style="text-align:center;color:#999">暂无家属信息</td>
              </tr>
              <tr>
                <td>{{ admission.bookerName || '-' }}</td>
                <td>{{ admission.relationship || '-' }}</td>
                <td>{{ admission.bookerPhone || '-' }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- 床位费 -->
      <div class="fee-section">
        <div class="section-title"><span class="dot blue"></span>床位费<span class="total">床位费合计：{{ bedTotal.toFixed(2) }}</span></div>
        <div class="form-row">
          <label class="required">选择床位</label>
          <el-select v-model="form.bedId" placeholder="请选择" style="width:240px" @change="onBedChange">
            <el-option v-for="b in bedOptions" :key="b.bedId" :label="b.bedNo" :value="b.bedId" />
          </el-select>
        </div>
      </div>

      <!-- 膳食费 -->
      <div class="fee-section">
        <div class="form-row">
          <label class="required">选择套餐</label>
          <el-select v-model="form.mealPlan" placeholder="请选择" style="width:240px">
            <el-option label="普通餐" value="NORMAL" />
            <el-option label="营养餐" value="NUTRITION" />
            <el-option label="糖尿病餐" value="DIABETES" />
          </el-select>
        </div>
        <div class="form-row">
          <label class="required">住宿单价</label>
          <el-input v-model="form.roomPrice" placeholder="200元/天" style="width:200px" />
        </div>
        <div class="form-row">
          <label class="required">入住天数</label>
          <el-input-number v-model="form.days" :min="1" :max="9999" style="width:160px" @change="calcTotals" />
        </div>
        <div class="form-row">
          <label class="required">入住日期</label>
          <el-date-picker v-model="form.checkInDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width:200px" />
        </div>

        <div class="sub-section">
          <div class="section-title"><span class="dot blue"></span>餐饮膳食<span class="total">收费费合计：{{ mealTotal.toFixed(2) }}</span></div>
          <div class="form-row">
            <label class="required">套餐单价</label>
            <el-input v-model="form.mealUnitPrice" placeholder="25元/天" style="width:200px" @change="calcTotals" />
          </div>
        </div>
      </div>

      <!-- 护理服务 -->
      <div class="fee-section">
        <div class="section-title"><span class="dot blue"></span>护理服务<span class="total">护理费合计：{{ careTotal.toFixed(2) }}</span></div>
        <div class="form-row">
          <label class="required">护理费</label>
          <el-input v-model="form.careUnitPrice" placeholder="100元/天" style="width:200px" @change="calcTotals" />
        </div>

        <table class="service-table">
          <thead>
            <tr>
              <th>服务项目</th>
              <th>服务内容</th>
              <th>合计</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(s, i) in services" :key="i">
              <td>{{ s.name }}</td>
              <td>{{ s.content }}</td>
              <td>{{ s.qty }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 其他收费 -->
      <div class="fee-section">
        <div class="section-title"><span class="dot blue"></span>其他收费</div>
        <div class="form-row">
          <label class="required">押金</label>
          <el-input v-model="form.deposit" placeholder="请输入" style="width:200px" @change="calcTotals" />
        </div>
        <div class="form-row">
          <label class="required">一次性生活费</label>
          <el-input v-model="form.oneTimeFee" placeholder="请输入" style="width:200px" @change="calcTotals" />
        </div>
      </div>

      <!-- 备注 -->
      <div class="fee-section">
        <div class="section-title"><span class="dot blue"></span>入院费用核定期限信息</div>
        <div class="form-row">
          <label class="required">入院费用核定天数</label>
          <el-input v-model="form.remark" placeholder="请输入" style="width:300px" />
        </div>
      </div>

      <div class="footer-btns">
        <el-button @click="goBack">返回</el-button>
        <el-button type="primary" @click="goNext">下一步</el-button>
      </div>
    </template>

    <!-- 第二步：订单确认 -->
    <template v-else>
      <div class="confirm-card">
        <!-- 老人信息 -->
        <div class="confirm-block">
          <div class="block-head"><span class="dot blue"></span>老人信息</div>
          <div class="confirm-row"><span>老人姓名：</span><b>{{ admission.elderlyName }}</b></div>
          <div class="confirm-row"><span>身份证号：</span><b>{{ admission.idCard }}</b></div>
          <div class="confirm-row"><span>护理等级：</span><b>{{ careLevelLabel }}</b></div>
          <div class="confirm-row"><span>床位号：</span><b>{{ selectedBedNo }}</b></div>
          <div class="confirm-row"><span>套餐：</span><b>{{ mealPlanLabel }}</b></div>
          <div class="confirm-row"><span>入住日期：</span><b>{{ form.checkInDate }}</b></div>
          <div class="confirm-row"><span>入住天数：</span><b>{{ form.days }} 天</b></div>
        </div>

        <!-- 费用明细 -->
        <div class="confirm-block">
          <div class="block-head"><span class="dot blue"></span>费用明细</div>
          <table class="confirm-fee-table">
            <thead>
              <tr><th>费用项目</th><th>计算方式</th><th>金额（元）</th></tr>
            </thead>
            <tbody>
              <tr>
                <td>床位费</td>
                <td>{{ roomPriceLabel }} × {{ bedMonths }} 月</td>
                <td class="amt">{{ bedTotal.toFixed(2) }}</td>
              </tr>
              <tr>
                <td>餐饮膳食费</td>
                <td>{{ form.mealUnitPrice }}元/天 × {{ form.days }} 天</td>
                <td class="amt">{{ mealTotal.toFixed(2) }}</td>
              </tr>
              <tr>
                <td>护理服务费</td>
                <td>{{ form.careUnitPrice }}元/天 × {{ form.days }} 天</td>
                <td class="amt">{{ careTotal.toFixed(2) }}</td>
              </tr>
              <tr>
                <td>押金</td>
                <td>一次性</td>
                <td class="amt">{{ Number(form.deposit || 0).toFixed(2) }}</td>
              </tr>
              <tr>
                <td>一次性生活费</td>
                <td>一次性</td>
                <td class="amt">{{ Number(form.oneTimeFee || 0).toFixed(2) }}</td>
              </tr>
            </tbody>
            <tfoot>
              <tr>
                <td colspan="2" class="total-label">合计</td>
                <td class="amt total-amt">{{ grandTotal.toFixed(2) }}</td>
              </tr>
            </tfoot>
          </table>
        </div>

        <div class="confirm-remark" v-if="form.remark">
          入院费用核定期限信息：{{ form.remark }}
        </div>
      </div>

      <div class="footer-btns">
        <el-button @click="activeStep = 1">上一步</el-button>
        <el-button type="primary" @click="handleConfirm">确认下单</el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAdmissionDetail, updateAdmission, listBeds, listAdmissions } from '@/api/institution'

const route = useRoute()
const router = useRouter()

const activeStep = ref(1)
const admission = ref({})
const bedOptions = ref([])
const familyList = ref([])

const form = reactive({
  bedId: null,
  mealPlan: 'NORMAL',
  roomPrice: '200',
  days: 180,
  checkInDate: '',
  mealUnitPrice: '25',
  careUnitPrice: '100',
  deposit: '3000',
  oneTimeFee: '500',
  remark: ''
})

const services = ref([
  { name: '静脉洗浴', content: '喂食、饮水', qty: 2 },
  { name: '穿衣衣', content: '口腔清洁、梳头、洗脚', qty: 2 },
  { name: '配膳料理', content: '居室整理、铺贴床铺', qty: 2 },
  { name: '移动', content: '协助站立', qty: 1 }
])

const careLevelLabel = computed(() => {
  const map = { BASIC: '基础护理', MEDIUM: '重度护理', HIGH: '高级护理' }
  return map[admission.value.careLevel] || admission.value.careLevel || '-'
})

const mealPlanLabel = computed(() => {
  const map = { NORMAL: '普通餐', NUTRITION: '营养餐', DIABETES: '糖尿病餐' }
  return map[form.mealPlan] || form.mealPlan
})

const roomPriceLabel = computed(() => {
  const bed = bedOptions.value.find(b => b.bedId === form.bedId)
  return bed ? `¥${Number(bed.monthlyRate || 0)}/月` : '¥0/月'
})

const selectedBedNo = computed(() => {
  const bed = bedOptions.value.find(b => b.bedId === form.bedId)
  return bed ? bed.bedNo : '-'
})

const bedMonths = computed(() => Math.ceil(form.days / 30))

const bedTotal = computed(() => {
  if (!form.bedId) return 0
  const bed = bedOptions.value.find(b => b.bedId === form.bedId)
  return bed ? Number(bed.monthlyRate || 0) * bedMonths.value : 0
})

const mealTotal = computed(() => Number(form.mealUnitPrice || 0) * form.days)
const careTotal = computed(() => Number(form.careUnitPrice || 0) * form.days)

const grandTotal = computed(() =>
  bedTotal.value + mealTotal.value + careTotal.value +
  Number(form.deposit || 0) + Number(form.oneTimeFee || 0)
)

const calcTotals = () => {}
const onBedChange = () => {}

const resolveUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return '/uploads' + url
}

const goBack = () => router.back()

const goNext = () => {
  if (!form.bedId) { ElMessage.warning('请选择床位'); return }
  if (!form.checkInDate) { ElMessage.warning('请选择入住日期'); return }
  activeStep.value = 2
}

const handleConfirm = async () => {
  try {
    await updateAdmission({
      id: admission.value.id,
      status: 'ASSESSING',
      bedId: form.bedId,
      bedNo: selectedBedNo.value,
      checkInDate: form.checkInDate,
      durationMonths: bedMonths.value,
      bedFee: bedTotal.value,
      careFee: careTotal.value,
      mealFee: mealTotal.value,
      deposit: Number(form.deposit || 0),
      oneTimeFee: Number(form.oneTimeFee || 0),
      totalAmount: grandTotal.value,
      remark: form.remark
    })
    ElMessage.success('确认下单成功，状态已转为评估')
    router.push('/institution/check-in')
  } catch (e) {
    console.error(e)
    ElMessage.error('下单失败')
  }
}

onMounted(async () => {
  const id = route.query.id
  if (!id) { ElMessage.error('缺少记录ID'); router.back(); return }

  try {
    const res = await getAdmissionDetail(id)
    admission.value = res.data || {}

    if (admission.value.durationMonths) form.days = admission.value.durationMonths * 30
    if (admission.value.bedId) form.bedId = admission.value.bedId
    if (admission.value.checkInDate) form.checkInDate = admission.value.checkInDate
    if (admission.value.bedFee) form.roomPrice = String(admission.value.bedFee)
    if (admission.value.careFee) form.careUnitPrice = String(Math.round(admission.value.careFee / (admission.value.durationMonths || 6) / 30))
    if (admission.value.mealFee) form.mealUnitPrice = String(Math.round(admission.value.mealFee / (admission.value.durationMonths || 6) / 30))
    if (admission.value.deposit) form.deposit = String(admission.value.deposit)
    if (admission.value.oneTimeFee) form.oneTimeFee = String(admission.value.oneTimeFee)
    if (admission.value.remark) form.remark = admission.value.remark

    if (admission.value.bookerName) {
      familyList.value.push({
        name: admission.value.bookerName,
        relationship: admission.value.relationship || '子女',
        phone: admission.value.bookerPhone || ''
      })
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('获取数据失败')
  }

  // 加载床位列表（只显示 AVAILABLE 且未被其他 admission 占用的床位）
  try {
    const bedRes = await listBeds({ pageNum: 1, pageSize: 999, status: 'AVAILABLE' })
    let beds = bedRes.data?.records || bedRes.data?.list || []

    // 获取已被其他（非取消）admission 占用的床位ID
    const admRes = await listAdmissions({ pageNum: 1, pageSize: 999 })
    const allAdms = admRes.data?.list || admRes.data?.records || []
    const occupiedIds = new Set()
    for (const a of allAdms) {
      if (a.bedId && a.id !== Number(id) && a.status !== 'CANCELLED') {
        occupiedIds.add(a.bedId)
      }
    }

    // 过滤掉已被占用的
    beds = beds.filter(b => !occupiedIds.has(b.bedId))

    // 当前记录自己的床位保留（编辑场景）
    const curBedId = admission.value.bedId
    if (curBedId && !beds.some(b => b.bedId === curBedId)) {
      const allRes = await listBeds({ pageNum: 1, pageSize: 999 })
      const all = allRes.data?.records || allRes.data?.list || []
      const cur = all.find(b => b.bedId === curBedId)
      if (cur) beds = [cur, ...beds]
    }
    bedOptions.value = beds
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped>
.order-confirm-page { padding: 20px; background: #fff; min-height: 100%; }
.breadcrumb-row { font-size: 14px; color: #666; margin-bottom: 16px; }
.breadcrumb-row .sep { margin: 0 6px; color: #ccc; }
.breadcrumb-row .current { color: #333; }
.step-bar { max-width: 500px; margin: 0 auto 24px; }

.info-card { display: flex; gap: 40px; border: 1px solid #ebeef5; border-radius: 8px; padding: 20px; margin-bottom: 20px; background: #fafafa; }
.info-left { display: flex; gap: 16px; align-items: center; }
.avatar-wrap { width: 64px; height: 64px; border-radius: 50%; overflow: hidden; flex-shrink: 0; background: #e8f4ff; display: flex; align-items: center; justify-content: center; }
.avatar-img { width: 100%; height: 100%; object-fit: cover; }
.avatar-placeholder { font-size: 28px; color: #409eff; font-weight: bold; }
.info-fields { display: flex; flex-direction: column; gap: 8px; }
.info-item { font-size: 14px; }
.info-item label { color: #909399; }
.info-right { flex: 1; }
.family-table { width: 100%; border-collapse: collapse; font-size: 13px; }
.family-table th { background: #f5f7fa; padding: 8px 12px; text-align: left; border-bottom: 1px solid #ebeef5; color: #606266; }
.family-table td { padding: 7px 12px; border-bottom: 1px solid #ebeef5; }

.fee-section { border: 1px solid #ebeef5; border-radius: 8px; padding: 18px 20px; margin-bottom: 16px; }
.section-title { font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 14px; display: flex; align-items: center; gap: 6px; }
.section-title .dot { width: 4px; height: 16px; border-radius: 2px; display: inline-block; }
.section-title .dot.blue { background: #409eff; }
.section-title .total { margin-left: auto; font-weight: normal; font-size: 14px; color: #606266; }

.form-row { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; }
.form-row > label { width: 80px; text-align: right; font-size: 14px; color: #606266; flex-shrink: 0; }
.form-row > label.required::before { content: '*'; color: #f56c6c; margin-right: 4px; }
.sub-section { margin-top: 16px; padding-top: 16px; border-top: 1px dashed #ebeef5; }

.service-table { width: 100%; border-collapse: collapse; margin-top: 10px; font-size: 13px; }
.service-table th { background: #f5f7fa; padding: 10px 14px; text-align: left; border: 1px solid #ebeef5; color: #606266; }
.service-table td { padding: 9px 14px; border: 1px solid #ebeef5; }

.footer-btns { text-align: center; padding: 30px 0 20px; gap: 12px; display: flex; justify-content: center; }

/* 第二步确认页样式 */
.confirm-card { max-width: 720px; margin: 0 auto; }
.confirm-block { border: 1px solid #ebeef5; border-radius: 8px; padding: 18px 22px; margin-bottom: 18px; }
.block-head { font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 14px; display: flex; align-items: center; gap: 6px; }
.block-head .dot { width: 4px; height: 16px; border-radius: 2px; display: inline-block; background: #409eff; }
.confirm-row { font-size: 14px; padding: 6px 0; color: #606266; }
.confirm-row span { display: inline-block; width: 90px; color: #909399; }
.confirm-row b { color: #303133; font-weight: 600; }
.confirm-fee-table { width: 100%; border-collapse: collapse; font-size: 14px; }
.confirm-fee-table th { background: #f5f7fa; padding: 11px 14px; text-align: left; border: 1px solid #ebeef5; color: #606266; font-weight: 500; }
.confirm-fee-table td { padding: 10px 14px; border: 1px solid #ebeef5; }
.confirm-fee-table .amt { text-align: right; font-variant-numeric: tabular-nums; }
.confirm-fee-table tfoot td { font-weight: 600; background: #fafafa; }
.total-label { text-align: right; }
.total-amt { color: #f56c6c; font-size: 16px; }
.confirm-remark { font-size: 13px; color: #909399; margin-bottom: 16px; padding: 10px 14px; background: #fafafa; border-radius: 6px; }
</style>
