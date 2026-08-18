<template>
  <CommonPage :breadcrumb="breadcrumb" :show-search="false" :show-table="false">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">{{ isEdit ? '编辑老人' : '新增老人' }}</h2>
    </div>

    <!-- 表单 Tabs -->
    <el-tabs v-model="activeFormTab" type="border-card" class="form-tabs">
      <!-- ========== 基本信息 ========== -->
      <el-tab-pane label="基本信息" name="basic">
        <div class="form-body">
          <div class="form-left">
            <el-form ref="basicFormRef" :model="form" :rules="basicRules" label-width="110px" class="elder-form">
              <el-form-item label="老人姓名：" prop="elderlyName">
                <el-input v-model="form.elderlyName" placeholder="请输入" />
              </el-form-item>
              <el-form-item label="性别：" prop="gender">
                <el-radio-group v-model="form.gender">
                  <el-radio value="男">男</el-radio>
                  <el-radio value="女">女</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="出生年月：" prop="birthDate">
                <el-date-picker v-model="form.birthDate" type="month" placeholder="请选择" style="width: 100%" value-format="YYYY-MM" />
              </el-form-item>
              <el-form-item label="籍贯：" prop="nativePlace">
                <el-select v-model="form.nativePlace" placeholder="请选择" style="width: 100%">
                  <el-option v-for="p in provinceOptions" :key="p" :label="p" :value="p" />
                </el-select>
              </el-form-item>
              <el-form-item label="民族：" prop="ethnicity">
                <el-select v-model="form.ethnicity" placeholder="请选择" style="width: 100%">
                  <el-option v-for="e in ethnicityOptions" :key="e" :label="e" :value="e" />
                </el-select>
              </el-form-item>
              <el-form-item label="身份证号：" prop="idCard">
                <el-input v-model="form.idCard" placeholder="请输入" />
              </el-form-item>
              <el-form-item label="政治面貌：" prop="politicalStatus">
                <el-select v-model="form.politicalStatus" placeholder="请选择" style="width: 100%">
                  <el-option label="群众" value="群众" />
                  <el-option label="团员" value="团员" />
                  <el-option label="党员" value="党员" />
                  <el-option label="民主党派" value="民主党派" />
                </el-select>
              </el-form-item>
              <el-form-item label="社保卡号：" prop="socialSecurityNo">
                <el-input v-model="form.socialSecurityNo" placeholder="请输入" />
              </el-form-item>
              <el-form-item label="婚姻状况：" prop="maritalStatus">
                <el-radio-group v-model="form.maritalStatus">
                  <el-radio value="已婚">已婚</el-radio>
                  <el-radio value="离异">离异</el-radio>
                  <el-radio value="丧偶">丧偶</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="受教育程度：" prop="educationLevel">
                <el-select v-model="form.educationLevel" placeholder="请选择" style="width: 100%">
                  <el-option label="文盲" value="文盲" />
                  <el-option label="略识字" value="略识字" />
                  <el-option label="能读写" value="能读写" />
                  <el-option label="小学" value="小学" />
                  <el-option label="初中" value="初中" />
                  <el-option label="高中" value="高中" />
                  <el-option label="中专" value="中专" />
                  <el-option label="大专" value="大专" />
                  <el-option label="本科" value="本科" />
                  <el-option label="硕士及以上" value="硕士及以上" />
                </el-select>
              </el-form-item>
              <el-form-item label="最高学历：" prop="highestDegree">
                <el-select v-model="form.highestDegree" placeholder="请选择" style="width: 100%">
                  <el-option label="无" value="无" />
                  <el-option label="小学" value="小学" />
                  <el-option label="初中" value="初中" />
                  <el-option label="高中/中专" value="高中/中专" />
                  <el-option label="大专" value="大专" />
                  <el-option label="本科" value="本科" />
                  <el-option label="硕士及以上" value="硕士及以上" />
                </el-select>
              </el-form-item>
              <el-form-item label="户口所在地：" prop="registeredResidence">
                <el-input v-model="form.registeredResidence" placeholder="区/省（市）/市/号/座" />
              </el-form-item>
              <el-form-item label="现居住地址：" prop="currentAddress">
                <el-input v-model="form.currentAddress" placeholder="区/省（市）/市/号/座" />
              </el-form-item>
            </el-form>
          </div>
          <div class="form-right">
            <div class="avatar-upload-area" @click="triggerAvatarUpload">
              <img v-if="form.avatar" :src="form.avatar" class="avatar-preview" alt="头像" />
              <template v-else>
                <el-icon :size="28" color="#c0c4cc"><Plus /></el-icon>
                <div class="upload-text">上传头像</div>
              </template>
            </div>
            <input ref="avatarInputRef" type="file" accept="image/*" style="display:none" @change="onAvatarChange" />
          </div>
        </div>
      </el-tab-pane>

      <!-- ========== 健康信息 ========== -->
      <el-tab-pane label="健康信息" name="health">
        <div class="health-section">
          <div class="section-title"><span class="title-dot"></span>既往病史</div>
          <div class="checkbox-grid">
            <el-checkbox-group v-model="form.pastHistory">
              <el-checkbox label="高血压" value="高血压" /> <el-checkbox label="高血脂" value="高血脂" /> <el-checkbox label="心脏病" value="心脏病" /> <el-checkbox label="冠心病" value="冠心病" /> <el-checkbox label="骨质疏松" value="骨质疏松" /> <el-checkbox label="糖尿病" value="糖尿病" /> <el-checkbox label="老年性痴呆" value="老年性痴呆" />
            </el-checkbox-group>
          </div>
          <div class="checkbox-row"><strong>脑血管：</strong>
            <el-checkbox-group v-model="form.cerebrovascular">
              <el-checkbox label="脑出血" value="脑出血" /><el-checkbox label="脑梗死" value="脑梗死" /><el-checkbox label="慢性化脓性中耳炎" value="慢性化脓性中耳炎" /><el-checkbox label="泌尿系结石" value="泌尿系结石" /><el-checkbox label="癫痫病" value="癫痫病" /><el-checkbox label="老年性痴呆" value="老年性痴呆2" /><el-checkbox label="老塞病" value="老塞病" />
            </el-checkbox-group>
          </div>
          <div class="checkbox-row"><strong>呼吸：</strong>
            <el-checkbox-group v-model="form.respiratory">
              <el-checkbox label="肺气肿" value="肺气肿" /><el-checkbox label="慢支后背" value="慢支后背" /><el-checkbox label="润肌肽" value="润肌肽" /><el-checkbox label="青光眼" value="青光眼" /><el-checkbox label="癌症" value="癌症" /><el-checkbox label="失眠" value="失眠" />
            </el-checkbox-group>
          </div>
          <div class="checkbox-row"><strong>方向感/听力：</strong>
            <el-checkbox-group v-model="form.sensory">
              <el-checkbox label="行方觉差（瞎）" value="行方觉差（瞎）" /><el-checkbox label="失聪" value="失聪" />
            </el-checkbox-group>
          </div>

          <div class="section-title" style="margin-top:16px"><span class="title-dot"></span>过敏史</div>
          <div class="checkbox-grid">
            <el-checkbox-group v-model="form.allergies">
              <el-checkbox label="高血压药" value="高血压药" /><el-checkbox label="肺部管养" value="肺部管养" /><el-checkbox label="心脏病疾" value="心脏病疾" /><el-checkbox label="治血栓药" value="治血栓药" /><el-checkbox label="防钙的药" value="防钙的药" /><el-checkbox label="老年性痴呆" value="老年性痴呆3" />
            </el-checkbox-group>
          </div>
          <div class="checkbox-row"><strong>药物：</strong>
            <el-checkbox-group v-model="form.drugAllergies">
              <el-checkbox label="肺炎气" value="肺炎气" /><el-checkbox label="慢性化脓性中耳膜炎" value="慢性化脓性中耳膜炎" /><el-checkbox label="过该系统" value="过该系统" /><el-checkbox label="腰腿痛" value="腰腿痛" /><el-checkbox label="直疾病" value="直疾病" />
            </el-checkbox-group>
          </div>
          <div class="checkbox-row"><strong>接触：</strong>
            <el-checkbox-group v-model="form.contactAllergies">
              <el-checkbox label="肠身教有" value="肠身教有" /><el-checkbox label="青麻疯抗" value="青麻疯抗" /><el-checkbox label="白内障" value="白内障" /><el-checkbox label="青光眼2" value="青光眼2" /><el-checkbox label="癌症2" value="癌症2" /><el-checkbox label="失眠2" value="失眠2" />
            </el-checkbox-group>
          </div>
          <div class="checkbox-row"><strong>方向感/视力：</strong>
            <el-checkbox-group v-model="form.visionAllergies">
              <el-checkbox label="行方觉差（瞎）2" value="行方觉差（瞎）2" /><el-checkbox label="失聪2" value="失聪2" />
            </el-checkbox-group>
          </div>

          <div class="section-title" style="margin-top:16px"><span class="title-dot"></span>其他疾病</div>
          <el-input v-model="form.otherDiseases" type="textarea" :rows="3" placeholder="" style="width:100%" />

          <!-- 老人用药情况 -->
          <div class="section-title" style="margin-top:20px"><span class="title-dot blue"></span>老人用药情况</div>
          <el-table :data="form.medicationList" border size="small" max-height="240" class="sub-table">
            <el-table-column type="index" label="序号" width="50" align="center" />
            <el-table-column prop="type" label="类型" width="80" align="center" />
            <el-table-column label="副作用" min-width="260">
              <template #default="{ row }">
                <el-checkbox-group v-model="row.sideEffects">
                  <el-checkbox label="正常" value="正常" /><el-checkbox label="轻度体胖" value="轻度体胖" /><el-checkbox label="重度体胖" value="重度体胖" /><el-checkbox label="重度体胖缺" value="重度体胖缺" />
                </el-checkbox-group>
              </template>
            </el-table-column>
          </el-table>

          <div class="section-title" style="margin-top:16px">其他特殊情况说明</div>
          <el-input v-model="form.specialNotes" type="textarea" :rows="3" placeholder="" style="width:100%" />

          <!-- 健康检查 -->
          <div class="section-title" style="margin-top:20px"><span class="title-dot blue"></span>健康检查</div>
          <el-table :data="form.healthCheckList" border size="small" max-height="240" class="sub-table">
            <el-table-column prop="checkItem" label="检查项目" min-width="140" />
            <el-table-column label="资料" min-width="280">
              <template #default="{ row }">
                <div class="doc-chips">
                  <el-tag v-for="(d, i) in (row.documents || [])" :key="i" size="small" closable @close="removeDoc(row, i)">{{ d }}</el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="90" align="center">
              <template #default>
                <el-button link type="primary" size="small">上传资料</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- ========== 家属信息 ========== -->
      <el-tab-pane label="家属信息" name="family">
        <div class="family-section">
          <el-button type="primary" class="add-family-btn" @click="openFamilyDialog(null)">
            <el-icon><Plus /></el-icon>&nbsp;新增家属
          </el-button>
          <el-table :data="form.familyList" border stripe class="family-table">
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="name" label="姓名" min-width="90" />
            <el-table-column label="性别" width="70" align="center">
              <template #default="{ row }">{{ row.gender || '-' }}</template>
            </el-table-column>
            <el-table-column prop="idCard" label="身份证号码" min-width="170" />
            <el-table-column prop="phone" label="联系电话" width="130" />
            <el-table-column prop="address" label="联系地址" min-width="150" />
            <el-table-column prop="relationship" label="与老人关系" width="110" align="center" />
            <el-table-column label="操作" fixed="right" width="120" align="center">
              <template #default="{ row, $index }">
                <OpButtons :row="row" :actions="[
                  { key: 'edit-fam', label: '编辑', onClick: () => openFamilyDialog(row, $index) },
                  { key: 'del-fam', label: '删除', type: 'danger', onClick: () => handleDeleteFamily($index) }
                ]" />
              </template>
            </el-table-column>
            <template #empty>
              <EmptyState description="暂无家属信息" />
            </template>
          </el-table>
          <div class="pager" style="margin-top:12px">
            <el-pagination
              v-model:current-page="familyPage.pageNum"
              v-model:page-size="familyPage.pageSize"
              :total="form.familyList?.length || 0"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              background
              small
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 底部按钮 -->
    <div class="form-footer">
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
    </div>

    <!-- 新增/编辑家属弹窗 -->
    <el-dialog v-model="familyDialogVisible" :title="familyEditIndex !== null ? '编辑' : '新增'" width="520px" destroy-on-close append-to-body>
      <el-form ref="familyFormRef" :model="familyForm" :rules="familyRules" label-width="110px">
        <el-form-item label="姓名：" prop="name">
          <el-input v-model="familyForm.name" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="联系电话：" prop="phone">
          <el-input v-model="familyForm.phone" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="身份证号：">
          <el-input v-model="familyForm.idCard" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="与老人关系：" prop="relationship">
          <el-select v-model="familyForm.relationship" placeholder="请选择" style="width: 100%">
            <el-option label="子女" value="子女" />
            <el-option label="配偶" value="配偶" />
            <el-option label="父母" value="父母" />
            <el-option label="兄弟姐妹" value="兄弟姐妹" />
            <el-option label="孙子女" value="孙子女" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别：">
          <el-radio-group v-model="familyForm.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="联系地址：">
          <el-input v-model="familyForm.address" placeholder="请输入" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="familyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveFamily">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" title="删除确认" width="400px" append-to-body>
      <div class="delete-confirm-content">
        <p class="delete-confirm-title">{{ deleteDialogTitle }}</p>
        <p class="delete-confirm-sub">删除后将不可恢复</p>
      </div>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { saveElderly, updateElderly, getElderlyDetail } from '@/api/institution'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const route = useRoute()
const router = useRouter()
const submitting = ref(false)

// ===== 模式判断 =====
const elderlyId = computed(() => route.query.elderlyId)
const isEdit = computed(() => !!elderlyId.value)

// ===== 面包屑 =====
const breadcrumb = computed(() => [
  { title: '老人管理', link: '/institution/elderly' },
  { title: isEdit.value ? '编辑老人' : '新增老人' }
])

// ===== Tab =====
const activeFormTab = ref('basic')
const basicFormRef = ref()
const avatarInputRef = ref()

// ===== 表单数据 =====
const defaultForm = () => ({
  ...(userStore.orgId ? { orgId: userStore.orgId } : {}),
  elderlyName: '', gender: '', birthDate: '', nativePlace: '', ethnicity: '',
  idCard: '', politicalStatus: '', socialSecurityNo: '', maritalStatus: '',
  educationLevel: '', highestDegree: '', registeredResidence: '', currentAddress: '',
  avatar: '',
  // 健康
  pastHistory: [], cerebrovascular: [], respiratory: [], sensory: [],
  allergies: [], drugAllergies: [], contactAllergies: [], visionAllergies: [],
  otherDiseases: '', specialNotes: '',
  medicationList: [],
  healthCheckList: [],
  // 家属
  familyList: []
})
const form = reactive(defaultForm())

const basicRules = {
  elderlyName: [{ required: true, message: '请输入老人姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }]
}

// ===== 下拉选项 =====
const provinceOptions = ['北京','天津','上海','重庆','河北','山西','辽宁','吉林','黑龙江','江苏','浙江','安徽','福建','江西','山东','河南','湖北','湖南','广东','海南','四川','贵州','云南','陕西','甘肃','青海','台湾','内蒙古','广西','西藏','宁夏','新疆','香港','澳门']
const ethnicityOptions = ['汉族','蒙古族','回族','藏族','维吾尔族','苗族','彝族','壮族','布依族','朝鲜族','满族','侗族','瑶族','白族','土家族','哈尼族','傣族','黎族','傈僳族','佤族','畲族','高山族','拉祜族','水族','东乡族','纳西族','景颇族','柯尔克孜族','土族','达斡尔族','仫佬族羌族','布朗族','撒拉族','毛南族','仡佬族','锡伯族','阿昌族','普米族','塔吉克族','怒族','乌孜别克族','俄罗斯族','鄂温克族','德昂族','保安族','裕固族','京族','塔塔尔族','独龙族','鄂伦春族','赫哲族','门巴族','珞巴族','基诺族']

// ===== 家属子表 =====
const familyDialogVisible = ref(false)
const familyFormRef = ref()
const familyEditIndex = ref(null)
const familyPage = reactive({ pageNum: 1, pageSize: 10 })
const familyForm = reactive({ name: '', phone: '', idCard: '', relationship: '', gender: '男', address: '' })
const familyRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  relationship: [{ required: true, message: '请选择与老人关系', trigger: 'change' }]
}

// ===== 删除确认 =====
const deleteDialogVisible = ref(false)
const deleteTarget = ref(null)
const deleteDialogTitle = ref('')

// ===== 方法 =====

// 编辑模式：加载老人数据（用详情接口，返回完整字段）
const loadElderlyData = async () => {
  if (!isEdit.value) return
  try {
    const res = await getElderlyDetail(elderlyId.value)
    if (res.code === 200 && res.data?.elderly) {
      Object.assign(form, defaultForm())
      Object.assign(form, JSON.parse(JSON.stringify(res.data.elderly)))
      // birthday(LocalDate) → birthDate(YYYY-MM month picker)
      if (form.birthday) {
        form.birthDate = String(form.birthday).substring(0, 7)
      }
      // maritalStatus 英文→中文映射
      const maritalMap = { MARRIED: '已婚', DIVORCED: '离异', WIDOWED: '丧偶' }
      if (form.maritalStatus && maritalMap[form.maritalStatus]) {
        form.maritalStatus = maritalMap[form.maritalStatus]
      }
      // 确保数组字段有默认值
      if (!Array.isArray(form.pastHistory)) form.pastHistory = []
      if (!Array.isArray(form.familyList)) form.familyList = []
      if (!Array.isArray(form.medicationList)) form.medicationList = []
      if (!Array.isArray(form.healthCheckList)) form.healthCheckList = []
    }
  } catch (e) {
    console.error('加载老人数据失败', e)
  }
}

// ---- 取消 ----
const handleCancel = () => {
  router.back()
}

// ---- 提交保存 ----
const handleSubmit = async () => {
  if (!basicFormRef.value) return
  try {
    await basicFormRef.value.validate()
  } catch { return }

  submitting.value = true
  try {
    const submitData = { ...form }
    // birthDate(YYYY-MM) → birthday(YYYY-MM-DD) for DB
    if (submitData.birthDate && !submitData.birthday) {
      submitData.birthday = submitData.birthDate + '-01'
    }
    // maritalStatus 中文→英文 for DB
    const maritalReverse = { '已婚': 'MARRIED', '离异': 'DIVORCED', '丧偶': 'WIDOWED' }
    if (submitData.maritalStatus && maritalReverse[submitData.maritalStatus]) {
      submitData.maritalStatus = maritalReverse[submitData.maritalStatus]
    }
    if (isEdit.value) {
      // 编辑不覆盖机构归属字段，避免 updateById 改写 org_id 导致
      // 列表按 org 过滤时其他老人"消失"
      delete submitData.orgId
      await updateElderly(form.elderlyId, submitData)
      ElMessage.success('更新成功')
    } else {
      await saveElderly(submitData)
      ElMessage.success('新增成功')
    }
    router.back()
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

// ---- 头像上传 ----
const triggerAvatarUpload = () => avatarInputRef.value?.click()

const onAvatarChange = (e) => {
  const file = e.target.files[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = (ev) => { form.avatar = ev.target.result }
  reader.readAsDataURL(file)
  e.target.value = ''
}

// ---- 家属操作 ----
const openFamilyDialog = (row, index) => {
  familyEditIndex.value = index ?? null
  if (row) {
    Object.assign(familyForm, { name: row.name || '', phone: row.phone || '', idCard: row.idCard || '', relationship: row.relationship || '', gender: row.gender || '男', address: row.address || '' })
  } else {
    Object.assign(familyForm, { name: '', phone: '', idCard: '', relationship: '', gender: '男', address: '' })
  }
  familyDialogVisible.value = true
}

const saveFamily = async () => {
  if (!familyFormRef.value) return
  try {
    await familyFormRef.value.validate()
  } catch { return }

  const entry = { ...familyForm }
  if (familyEditIndex.value !== null) {
    form.familyList[familyEditIndex.value] = entry
  } else {
    form.familyList.push(entry)
  }
  familyDialogVisible.value = false
}

const handleDeleteFamily = (index) => {
  deleteTarget.value = { type: 'family', payload: index }
  deleteDialogTitle.value = '是否确认删除该家属'
  deleteDialogVisible.value = true
}

const confirmDelete = async () => {
  const t = deleteTarget.value
  if (!t) return
  if (t.type === 'family') {
    form.familyList.splice(t.payload, 1)
    ElMessage.success('已删除')
  }
  deleteDialogVisible.value = false
  deleteTarget.value = null
}

// ---- 健康检查附件 ----
const removeDoc = (row, docIndex) => {
  if (row.documents) row.documents.splice(docIndex, 1)
}

onMounted(() => {
  loadElderlyData()
})
</script>

<style scoped lang="scss">
.page-header {
  margin-bottom: 16px;
}
.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.form-tabs {
  :deep(.el-tabs__content) {
    padding: 16px 20px;
  }
}

/* 表单布局 */
.form-body { display: flex; gap: 24px; }
.form-left { flex: 1; min-width: 0; }
.form-right { width: 160px; flex-shrink: 0; display: flex; flex-direction: column; align-items: center; }
.elder-form { padding: 8px 4px; }

/* 头像上传 */
.avatar-upload-area {
  width: 130px; height: 160px;
  border: 1px dashed #dcdfe6; border-radius: 6px;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  cursor: pointer; transition: border-color .2s;
  &:hover { border-color: #409eff; }
}
.avatar-preview { width: 100%; height: 100%; object-fit: cover; border-radius: 6px; }
.upload-text { margin-top: 8px; font-size: 13px; color: #909399; }

/* 健康信息 */
.health-section { padding: 8px 4px; }
.section-title { font-size: 14px; font-weight: 600; color: #303133; margin-bottom: 10px; display: flex; align-items: center; gap: 6px; }
.title-dot { width: 4px; height: 14px; background: #409eff; border-radius: 2px; flex-shrink: 0; }
.title-dot.blue { background: #409eff; }

.checkbox-grid { display: flex; flex-wrap: wrap; gap: 4px 18px; margin-bottom: 6px; }
.checkbox-row { margin-bottom: 6px; display: flex; align-items: flex-start; gap: 4px; strong { white-space: nowrap; flex-shrink: 0; font-weight: 600; color: #606266; font-size: 13px; } }

.sub-table { margin-top: 6px; }
.doc-chips { display: flex; flex-wrap: wrap; gap: 4px; }

/* 家属 */
.family-section { padding: 8px 4px; }
.add-family-btn { margin-bottom: 12px; }
.family-table { margin-bottom: 0; }

/* 底部按钮 */
.form-footer {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 16px 0 8px;
  border-top: 1px solid #ebeef5;
}

/* 删除确认 */
.delete-confirm-content { text-align: center; padding: 10px 0; }
.delete-confirm-title { font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 6px; }
.delete-confirm-sub { font-size: 13px; color: #909399; }
</style>
