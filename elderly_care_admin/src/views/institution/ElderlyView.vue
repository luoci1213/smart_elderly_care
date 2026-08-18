<template>
  <CommonPage title="老人档案管理">
    <!-- 搜索工具栏 -->
    <template #search>
      <SearchToolbar>
        <template #left>
          <el-input v-model="query.elderlyName" placeholder="老人姓名" clearable style="width: 160px" @keyup.enter="handleSearch" />
          <el-input v-model="query.idCard" placeholder="身份证号码" clearable style="width: 180px" @keyup.enter="handleSearch" />
          <el-select v-model="query.bedNo" placeholder="请选择床" clearable style="width: 130px">
            <el-option v-for="b in bedOptions" :key="b" :label="b" :value="b" />
          </el-select>
          <el-select v-model="query.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="未签约" value="未签约" />
            <el-option label="预约中" value="预约中" />
            <el-option label="已入院" value="已入院" />
            <el-option label="已出院" value="已出院" />
          </el-select>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </template>
        <template #right>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>&nbsp;新增老人
          </el-button>
        </template>
      </SearchToolbar>
    </template>

    <!-- 数据表格 -->
    <div class="table-wrap">
      <el-table v-loading="loading" :data="tableData" border stripe class="elderly-table" header-cell-class-name="elderly-th">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column label="头像" width="70" align="center">
          <template #default="{ row }">
            <el-avatar :size="32" :src="getElderlyAvatar(row)">
              {{ (row.elderlyName || '?').charAt(0) }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="elderlyName" label="老人姓名" min-width="100" />
        <el-table-column label="性别" width="80" align="center">
          <template #default="{ row }">
            <span>{{ genderText(row.gender) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号码" min-width="180" />
        <el-table-column prop="bedNo" label="床位" width="90" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.checkInStatus)" size="small">
              {{ statusLabel(row.checkInStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" min-width="200" align="center">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="getRowActions(row)" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无老人档案" />
        </template>
      </el-table>

      <!-- 分页 -->
      <div class="pager">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @change="loadData"
        />
      </div>
    </div>

    <!-- 新增 / 编辑老人弹窗（多 Tab） -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑老人' : '新增老人'"
      width="900px"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <el-tabs v-model="activeFormTab" type="border-card">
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
                  <el-radio-group v-model="form.educationLevel">
                    <el-radio value="文盲">文盲</el-radio>
                    <el-radio value="略识字">略识字</el-radio>
                    <el-radio value="能读写">能读写</el-radio>
                  </el-radio-group>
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

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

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
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Document } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { listElderly, saveElderly, updateElderly, deleteElderly } from '@/api/institution'
import { listBeds } from '@/api/institution'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)

// ===== 搜索 =====
const query = reactive({
  elderlyName: '',
  idCard: '',
  bedNo: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})
const bedOptions = ref([])

// ===== 弹窗 =====
const dialogVisible = ref(false)
const isEdit = ref(false)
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

// ===== 状态标签映射 =====
const STATUS_MAP = {
  CHECKED_IN: '已入院',
  PENDING: '预约中',
  SIGNED: '已签约',
  DISCHARGED: '已出院',
  CANCELLED: '已取消'
}
const STATUS_TAG_TYPE = {
  CHECKED_IN: 'success',   // 绿色
  PENDING: 'warning',     // 橙色
  SIGNED: '',             // 默认
  DISCHARGED: 'info',     // 灰色
  CANCELLED: 'danger'     // 红色
}
const statusLabel = (val) => STATUS_MAP[val] || val || '-'
const statusTagType = (val) => STATUS_TAG_TYPE[val] || ''

// ===== 操作列配置 =====
const baseRowActions = [
  { key: 'edit', label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { key: 'archive', label: '档案管理', icon: Document, onClick: (row) => handleArchive(row) },
  { key: 'delete', label: '删除', icon: Delete, type: 'danger', onClick: (row) => handleDelete(row) }
]

// 已入院的老人：显示排班管理和计划任务，但隐藏删除
const getRowActions = (row) => {
  const actions = [...baseRowActions]
  if (row.checkInStatus === 'CHECKED_IN') {
    // 在档案管理后面插入排班和计划任务
    actions.splice(2, 0,
      { key: 'schedule', label: '排班管理', onClick: (row) => handleSchedule(row) },
      { key: 'task', label: '计划任务', onClick: (row) => handleTask(row) }
    )
    // 已入院的不能直接删除，移除删除按钮
    return actions.filter(a => a.key !== 'delete')
  }
  return actions
}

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
const deleteTarget = ref(null)   // { type: 'elderly'|'family', payload }
const deleteDialogTitle = ref('')

// ===== 下拉选项 =====
const provinceOptions = ['北京','天津','上海','重庆','河北','山西','辽宁','吉林','黑龙江','江苏','浙江','安徽','福建','江西','山东','河南','湖北','湖南','广东','海南','四川','贵州','云南','陕西','甘肃','青海','台湾','内蒙古','广西','西藏','宁夏','新疆','香港','澳门']
const ethnicityOptions = ['汉族','蒙古族','回族','藏族','维吾尔族','苗族','彝族','壮族','布依族','朝鲜族','满族','侗族','瑶族','白族','土家族','哈尼族','傣族','黎族','傈僳族','佤族','畲族','高山族','拉祜族','水族','东乡族','纳西族','景颇族','柯尔克孜族','土族','达斡尔族','仫佬族羌族','布朗族','撒拉族','毛南族','仡佬族','锡伯族','阿昌族','普米族','塔吉克族','怒族','乌孜别克族','俄罗斯族','鄂温克族','德昂族','保安族','裕固族','京族','塔塔尔族','独龙族','鄂伦春族','赫哲族','门巴族','珞巴族','基诺族']

// ===== 方法 =====

const genderText = (g) => {
  if (g === 'M' || g === '男') return '男'
  if (g === 'F' || g === '女') return '女'
  return g || '-'
}

// 头像：优先后端真实头像，fallback 随机头像
const getElderlyAvatar = (row) => {
  if (row.avatar || row.elderlyAvatar) {
    const path = row.avatar || row.elderlyAvatar
    if (!path) return ''
    if (path.startsWith('http')) return path
    // 拼接后端 API 静态资源前缀，经 Vite /api 代理到后端
    return 'http://localhost:8080/api' + path
  }
  const seed = row.elderlyId || 1
  const isFemale = row.gender === 'F' || row.gender === '女'
  return `https://randomuser.me/api/portraits/${isFemale ? 'women' : 'men'}/${seed % 70}.jpg`
}

const loadData = async () => {
  loading.value = true
  try {
    // 有 orgId 时才传，避免过滤掉数据
    const params = { ...query }
    if (userStore.orgId) params.orgId = userStore.orgId
    console.log('[ElderlyView] 请求参数:', JSON.stringify(params))
    console.log('[ElderlyView] userStore.orgId =', userStore.orgId)
    let res = await listElderly(params)
    console.log('[ElderlyView] 接口原始返回:', JSON.stringify(res))
    // 兜底：带 orgId 查询为空时，回退到不带 orgId（查全部）避免页面空白
    const d0 = res.data || {}
    const arr0 = Array.isArray(d0) ? d0 : (d0.list || d0.records || [])
    if (userStore.orgId && arr0.length === 0 && (d0.total ?? 0) === 0) {
      console.warn('[ElderlyView] orgId 无数据，回退查询全部')
      const fallback = { ...query }
      delete fallback.orgId
      res = await listElderly(fallback)
      console.log('[ElderlyView] 回退返回:', JSON.stringify(res))
    }
    const data = res.data || {}
    const arr = Array.isArray(data) ? data : (data.list || data.records || [])
    tableData.value = arr
    total.value = data.total ?? arr.length
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadBedOptions = async () => {
  try {
    const res = await listBeds({ ...(userStore.orgId ? { orgId: userStore.orgId } : {}), pageSize: 200 })
    const data = res.data || {}
    const arr = Array.isArray(data) ? data : (data.list || data.records || [])
    bedOptions.value = [...new Set(arr.map(b => b.bedNo).filter(Boolean))].sort()
  } catch (e) { /* ignore */ }
}

const handleSearch = () => { query.pageNum = 1; loadData() }

const resetQuery = () => {
  query.elderlyName = ''
  query.idCard = ''
  query.bedNo = ''
  query.status = ''
  query.pageNum = 1
  query.pageSize = 10
  loadData()
}

// ---- 新增 / 编辑（跳转独立表单页）----
const handleAdd = () => {
  router.push({ path: '/institution/elderly/form' })
}

const handleEdit = (row) => {
  router.push({
    path: '/institution/elderly/form',
    query: { elderlyId: row.elderlyId }
  })
}

// ---- 档案管理（跳转档案详情页）----
const handleArchive = (row) => {
  const query = {}
  if (row.elderlyId) query.elderlyId = row.elderlyId
  if (row.elderlyName) query.elderlyName = row.elderlyName
  if (row.idCard) query.idCard = row.idCard
  if (row.bedNo) query.bedNo = row.bedNo
  if (row.gender) query.gender = row.gender
  if (row.avatar || row.elderlyAvatar) query.avatar = row.avatar || row.elderlyAvatar
  router.push({ path: '/institution/elderly/archive', query })
}

// ---- 排班管理（跳转排班页）----
const handleSchedule = (row) => {
  const query = {}
  if (row.elderlyId) query.elderlyId = row.elderlyId
  if (row.elderlyName) query.elderlyName = row.elderlyName
  if (row.idCard) query.idCard = row.idCard
  if (row.bedNo) query.bedNo = row.bedNo
  router.push({ path: '/institution/elderly/schedule', query })
}

// ---- 计划任务（跳转计划任务页）----
const handleTask = (row) => {
  const query = {}
  if (row.elderlyId) query.elderlyId = row.elderlyId
  if (row.elderlyName) query.elderlyName = row.elderlyName
  router.push({ path: '/institution/elderly/task-plan', query })
}

// ---- 删除老人 ----
const handleDelete = (row) => {
  deleteTarget.value = { type: 'elderly', payload: row }
  deleteDialogTitle.value = `是否删除${row.elderlyName || '该老人'}？`
  deleteDialogVisible.value = true
}

const confirmDelete = async () => {
  const t = deleteTarget.value
  if (!t) return
  if (t.type === 'elderly') {
    try {
      await deleteElderly(t.payload.elderlyId)
      ElMessage.success('删除成功')
      loadData()
    } catch (e) { /* error handled by interceptor */ }
  } else if (t.type === 'family') {
    form.familyList.splice(t.payload, 1)
    ElMessage.success('已删除')
  }
  deleteDialogVisible.value = false
  deleteTarget.value = null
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
    if (isEdit.value) {
      await updateElderly(form.elderlyId, submitData)
      ElMessage.success('更新成功')
    } else {
      await saveElderly(submitData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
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
  e.target.value = '' // 允许重复选同一文件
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

// ---- 健康检查附件 ----
const removeDoc = (row, docIndex) => {
  if (row.documents) row.documents.splice(docIndex, 1)
}

onMounted(() => {
  loadData()
  loadBedOptions()
})
</script>

<style scoped lang="scss">
.table-wrap { margin-top: 4px; }
.elderly-table { border-radius: 10px; overflow: hidden; }
.elderly-th { background: #f5f7fa !important; color: #303133; font-weight: 600; }
.pager { margin-top: 16px; display: flex; justify-content: flex-end; }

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

/* 删除确认 */
.delete-confirm-content { text-align: center; padding: 10px 0; }
.delete-confirm-title { font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 6px; }
.delete-confirm-sub { font-size: 13px; color: #909399; }
</style>
