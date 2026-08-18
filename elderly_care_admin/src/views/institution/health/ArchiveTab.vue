<template>
  <div class="archive-tab">
    <!-- 老人信息卡片 -->
    <div class="info-card" v-if="elderlyInfo.elderlyName">
      <el-row :gutter="20" align="middle">
        <el-col :span="4">
          <el-avatar :size="64" :src="elderlyInfo.avatar">{{ elderlyInfo.elderlyName?.charAt(0) }}</el-avatar>
        </el-col>
        <el-col :span="20">
          <div class="info-row"><span class="label">姓名：</span>{{ elderlyInfo.elderlyName }}</div>
          <div class="info-row"><span class="label">性别：</span>{{ elderlyInfo.gender === 'M' ? '男' : elderlyInfo.gender === 'F' ? '女' : (elderlyInfo.gender || '--') }}</div>
          <div class="info-row"><span class="label">床位：</span>{{ elderlyInfo.bedNo || '--' }}</div>
        </el-col>
      </el-row>
    </div>

    <el-form :model="form" label-width="100px" v-loading="saving">
      <!-- 基本信息 -->
      <div class="section-title">基本信息</div>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="性别">
            <el-select v-model="form.gender" style="width:100%">
              <el-option label="男" value="M" />
              <el-option label="女" value="F" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="民族"><el-input v-model="form.ethnicity" placeholder="请输入" /></el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="年龄"><el-input-number v-model="form.age" :min="0" :max="150" style="width:100%" /></el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="出生日期">
            <el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="联系电话"><el-input v-model="form.phone" placeholder="请输入" /></el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="婚姻状况">
            <el-select v-model="form.maritalStatus" style="width:100%">
              <el-option label="未婚" value="UNMARRIED" />
              <el-option label="已婚" value="MARRIED" />
              <el-option label="离异" value="DIVORCED" />
              <el-option label="丧偶" value="WIDOWED" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="文化程度">
            <el-select v-model="form.education" style="width:100%">
              <el-option label="小学及以下" value="PRIMARY" />
              <el-option label="初中" value="JUNIOR" />
              <el-option label="高中/中专" value="SENIOR" />
              <el-option label="大专" value="COLLEGE" />
              <el-option label="本科及以上" value="BACHELOR" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="身高(cm)"><el-input-number v-model="form.height" :min="0" :max="300" :precision="1" style="width:100%" /></el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="体重(kg)"><el-input-number v-model="form.weight" :min="0" :max="300" :precision="1" style="width:100%" /></el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="血型">
            <el-select v-model="form.bloodType" style="width:100%">
              <el-option label="A型" value="A" /><el-option label="B型" value="B" />
              <el-option label="AB型" value="AB" /><el-option label="O型" value="O" />
              <el-option label="不详" value="UNKNOWN" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="身份证号"><el-input v-model="form.idCard" placeholder="请输入" /></el-form-item>
        </el-col>
      </el-row>

      <!-- 病史情况 -->
      <div class="section-title">病史情况</div>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="疾病史">
            <el-checkbox-group v-model="diseaseHistoryList">
              <el-checkbox label="高血压" value="高血压" />
              <el-checkbox label="糖尿病" value="糖尿病" />
              <el-checkbox label="心脏病" value="心脏病" />
              <el-checkbox label="脑血管病" value="脑血管病" />
              <el-checkbox label="呼吸系统疾病" value="呼吸系统疾病" />
              <el-checkbox label="消化系统疾病" value="消化系统疾病" />
              <el-checkbox label="肿瘤" value="肿瘤" />
              <el-checkbox label="其他" value="其他" />
            </el-checkbox-group>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="用药史">
            <el-checkbox-group v-model="medicationHistoryList">
              <el-checkbox label="降压药" value="降压药" />
              <el-checkbox label="降糖药" value="降糖药" />
              <el-checkbox label="降脂药" value="降脂药" />
              <el-checkbox label="抗凝药" value="抗凝药" />
              <el-checkbox label="激素类药物" value="激素类药物" />
              <el-checkbox label="免疫抑制剂" value="免疫抑制剂" />
              <el-checkbox label="中成药" value="中成药" />
              <el-checkbox label="其他" value="其他" />
            </el-checkbox-group>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="家族病史">
            <el-checkbox-group v-model="familyDiseaseHistoryList">
              <el-checkbox label="高血压" value="高血压" />
              <el-checkbox label="糖尿病" value="糖尿病" />
              <el-checkbox label="心脏病" value="心脏病" />
              <el-checkbox label="肿瘤" value="肿瘤" />
              <el-checkbox label="精神疾病" value="精神疾病" />
              <el-checkbox label="遗传性疾病" value="遗传性疾病" />
              <el-checkbox label="其他" value="其他" />
            </el-checkbox-group>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 过敏情况 -->
      <div class="section-title">过敏情况</div>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="">
            <el-checkbox-group v-model="allergyList">
              <el-checkbox label="青霉素" value="青霉素" />
              <el-checkbox label="磺胺类" value="磺胺类" />
              <el-checkbox label="头孢类" value="头孢类" />
              <el-checkbox label="海鲜" value="海鲜" />
              <el-checkbox label="花粉" value="花粉" />
              <el-checkbox label="尘螨" value="尘螨" />
              <el-checkbox label="食物过敏（具体）" value="食物过敏" />
              <el-checkbox label="药物过敏（具体）" value="药物过敏" />
              <el-checkbox label="其他" value="其他" />
            </el-checkbox-group>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 生活习惯 -->
      <div class="section-title">生活习惯</div>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="吸烟">
            <el-radio-group v-model="form.smoking">
              <el-radio label="从不" /><el-radio label="偶尔" /><el-radio label="经常" /><el-radio label="已戒烟" />
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="饮酒">
            <el-radio-group v-model="form.drinking">
              <el-radio label="从不" /><el-radio label="偶尔" /><el-radio label="经常" /><el-radio label="已戒酒" />
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="运动习惯">
            <el-radio-group v-model="form.exercise">
              <el-radio label="无" /><el-radio label="偶尔" /><el-radio label="经常" /><el-radio label="每日" />
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 体格检查 -->
      <div class="section-title">体格检查</div>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="T："><el-input v-model="form.temperature" placeholder="℃" /></el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="P："><el-input v-model="form.pulse" placeholder="次/分" /></el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="R："><el-input v-model="form.respiration" placeholder="次/分" /></el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="BP："><el-input v-model="form.bloodPressure" placeholder="mmHg" /></el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="身高"><el-input v-model="form.heightExam" placeholder="cm" /></el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="体重"><el-input v-model="form.weightExam" placeholder="kg" /></el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="BMI"><el-input v-model="form.bmi" disabled /></el-form-item>
        </el-col>
      </el-row>

      <!-- 既往疾病 -->
      <div class="section-title">既往疾病</div>
      <el-form-item>
        <el-input v-model="form.pastDiseases" type="textarea" :rows="4" placeholder="" />
      </el-form-item>

      <!-- 目前症状 -->
      <div class="section-title">目前症状</div>
      <el-form-item>
        <el-input v-model="form.currentSymptoms" type="textarea" :rows="4" placeholder="" />
      </el-form-item>

      <!-- 诊断结论 -->
      <div class="section-title">诊断结论</div>
      <el-form-item>
        <el-input v-model="form.diagnosis" type="textarea" :rows="4" placeholder="" />
      </el-form-item>

      <!-- 医生建议 -->
      <div class="section-title">医生建议</div>
      <el-form-item>
        <el-input v-model="form.doctorAdvice" type="textarea" :rows="4" placeholder="" />
      </el-form-item>

      <!-- 附件上传 -->
      <div class="section-title">附件上传</div>
      <el-form-item>
        <el-input v-model="form.attachments" type="textarea" :rows="3" placeholder="" />
      </el-form-item>

      <div class="btn-center">
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

const props = defineProps({
  elderlyId: [Number, String],
  elderlyName: String,
  elderlyInfo: { type: Object, default: () => ({}) },
  healthRecord: { type: Object, default: () => ({}) }
})
const emit = defineEmits(['saved'])

const saving = ref(false)
const form = reactive({
  name: '', gender: '', ethnicity: '', age: null, birthDate: '',
  phone: '', maritalStatus: '', education: '',
  height: null, weight: null, bloodType: '', idCard: '',
  diseaseHistory: '', medicationHistory: '', familyDiseaseHistory: '',
  allergyInfo: '', smoking: '从不', drinking: '从不', exercise: '无', diet: '',
  temperature: '', pulse: '', respiration: '', bloodPressure: '',
  heightExam: '', weightExam: '', bmi: '',
  pastDiseases: '', currentSymptoms: '', diagnosis: '', doctorAdvice: '', attachments: ''
})

const diseaseHistoryList = ref([])
const medicationHistoryList = ref([])
const familyDiseaseHistoryList = ref([])
const allergyList = ref([])

// 回填数据
function loadForm() {
  const hr = props.healthRecord
  if (!hr || !Object.keys(hr).length) return
  Object.keys(form).forEach(k => {
    if (hr[k] !== undefined && hr[k] !== null) form[k] = hr[k]
  })
  // 解析JSON数组为checkbox列表
  try { diseaseHistoryList.value = JSON.parse(hr.diseaseHistory || '[]') } catch(e) {}
  try { medicationHistoryList.value = JSON.parse(hr.medicationHistory || '[]') } catch(e) {}
  try { familyDiseaseHistoryList.value = JSON.parse(hr.familyDiseaseHistory || '[]') } catch(e) {}
  try { allergyList.value = JSON.parse(hr.allergyInfo || '[]') } catch(e) {}
}

// 用老人信息回填基本字段
function loadFromElderly() {
  const ei = props.elderlyInfo
  if (ei && ei.elderlyName) {
    form.name = form.name || ei.elderlyName
    form.gender = form.gender || ei.gender
    form.idCard = form.idCard || ei.idCard
    form.phone = form.phone || ei.phone
  }
}

// 监听checkbox变化，同步到form JSON字段
watch(diseaseHistoryList, v => { form.diseaseHistory = JSON.stringify(v) }, { deep: true })
watch(medicationHistoryList, v => { form.medicationHistory = JSON.stringify(v) }, { deep: true })
watch(familyDiseaseHistoryList, v => { form.familyDiseaseHistory = JSON.stringify(v) }, { deep: true })
watch(allergyList, v => { form.allergyInfo = JSON.stringify(v) }, { deep: true })

// 自动计算BMI
watch([() => form.heightExam, () => form.weightExam], ([h, w]) => {
  if (h && w) {
    const hm = parseFloat(h), wm = parseFloat(w)
    if (hm > 0 && wm > 0) form.bmi = (wm / (hm * hm / 10000)).toFixed(2)
  }
})

async function handleSave() {
  saving.value = true
  try {
    await request.post('/web/institution/health-archive/save', {
      elderlyId: props.elderlyId,
      orgId: 1,
      ...form
    })
    ElMessage.success('保存成功')
    emit('saved')
    setTimeout(() => {
      router.push('/institution/health-archive')
    }, 800)
  } catch (e) {
    console.error(e)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadFromElderly()
  loadForm()
})
</script>

<style scoped>
.archive-tab { padding: 0 16px; }
.info-card {
  background: #f5f7fa; padding: 16px 24px; border-radius: 4px;
  margin-bottom: 20px;
}
.info-row { line-height: 2; font-size: 14px; color: #303133; }
.info-row .label { font-weight: 500; color: #606266; display: inline-block; width: 60px; }
.section-title {
  font-size: 15px; font-weight: bold; color: #409eff;
  padding: 12px 0 8px; border-left: 3px solid #409eff; padding-left: 10px;
  margin-top: 10px;
}
.btn-center { text-align: center; margin: 30px 0; }
</style>
