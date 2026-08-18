<template>
  <div class="potential-customer-page">
    <!-- 老人信息 -->
    <div class="section-card">
      <div class="section-title"><span class="title-bar"></span>老人信息</div>
      <el-form :model="form" label-width="100px" style="max-width:700px">
        <el-form-item label="老人姓名：" required>
          <el-input v-model="form.elderlyName" placeholder="请输入老人姓名" style="width:300px" />
        </el-form-item>
        <el-form-item label="老人性别：" required>
          <el-select v-model="form.gender" placeholder="请选择" style="width:300px">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="身份证号：" required>
          <el-input v-model="form.idCardNo" placeholder="请输入老人身份证号" style="width:300px" />
        </el-form-item>
        <el-form-item label="老人状况：">
          <el-input v-model="form.elderlyCondition" type="textarea" :rows="3" placeholder="请输入老人状况" style="width:500px" />
        </el-form-item>
      </el-form>
    </div>

    <!-- 家属信息 -->
    <div class="section-card">
      <div class="section-title"><span class="title-bar"></span>家属信息</div>
      <el-button type="primary" @click="handleAddFamily" style="margin-bottom:12px">新增家属</el-button>
      <el-table :data="form.family" border stripe style="width:100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="name" label="姓名" min-width="90" align="center" />
        <el-table-column prop="gender" label="性别" width="70" align="center" />
        <el-table-column prop="idCardNo" label="身份证号码" min-width="160" align="center" />
        <el-table-column prop="phone" label="联系电话" min-width="120" align="center" />
        <el-table-column prop="address" label="联系地址" min-width="150" align="center" />
        <el-table-column prop="relationship" label="与老人关系" min-width="100" align="center" />
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ $index }">
            <el-button link type="primary" @click="editFamily($index)">编辑</el-button>
            <el-button link type="danger" @click="removeFamily($index)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 需求信息 -->
    <div class="section-card">
      <div class="section-title"><span class="title-bar"></span>需求信息</div>
      <el-form :model="form" label-width="100px" style="max-width:700px">
        <el-form-item label="房间需求：">
          <el-input v-model="form.roomRequirement" type="textarea" :rows="3" placeholder="请输入房间需求" style="width:500px" />
        </el-form-item>
        <el-form-item label="意向需求：">
          <el-input v-model="form.intentionRequirement" type="textarea" :rows="3" placeholder="请输入意向需求" style="width:500px" />
        </el-form-item>
      </el-form>
    </div>

    <!-- 底部按钮 -->
    <div class="footer-btns">
      <el-button @click="router.back()">取消</el-button>
      <el-button type="primary" @click="handleSubmit">保存</el-button>
    </div>

    <!-- 新增/编辑家属弹窗 -->
    <el-dialog v-model="familyDialogVisible" :title="familyEditIndex >= 0 ? '编辑家属' : '新增家属'" width="520px" :close-on-click-modal="false">
      <el-form :model="familyForm" label-width="100px" :rules="familyRules" ref="familyFormRef">
        <el-form-item label="姓名：" prop="name">
          <el-input v-model="familyForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="联系电话：" prop="phone">
          <el-input v-model="familyForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="身份证号：">
          <el-input v-model="familyForm.idCardNo" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="与老人关系：" prop="relationship">
          <el-select v-model="familyForm.relationship" placeholder="请选择" style="width:100%">
            <el-option label="父子" value="父子" /><el-option label="父女" value="父女" />
            <el-option label="母子" value="母子" /><el-option label="母女" value="母女" />
            <el-option label="配偶" value="配偶" /><el-option label="兄弟姐妹" value="兄弟姐妹" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别：">
          <el-radio-group v-model="familyForm.gender">
            <el-radio value="男">男</el-radio><el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="联系地址：">
          <el-input v-model="familyForm.address" placeholder="请输入联系地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="familyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmFamily">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除家属确认弹窗 -->
    <el-dialog v-model="deleteFamilyDialogVisible" title="删除确认" width="400px">
      <p>是否确认删除家属</p>
      <p class="delete-hint">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteFamilyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDeleteFamily">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getPotentialCustomer, createPotentialCustomer, updatePotentialCustomer } from '@/api/institution'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const isEdit = !!route.params.id

const form = reactive({
  elderlyName: '',
  gender: '',
  idCardNo: '',
  elderlyCondition: '',
  roomRequirement: '',
  intentionRequirement: '',
  family: []
})

// 家属弹窗
const familyDialogVisible = ref(false)
const familyEditIndex = ref(-1)
const familyFormRef = ref(null)
const familyForm = reactive({ name: '', gender: '男', idCardNo: '', phone: '', address: '', relationship: '' })
const familyRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  relationship: [{ required: true, message: '请选择与老人关系', trigger: 'change' }]
}

function resetFamilyForm() {
  Object.assign(familyForm, { name: '', gender: '男', idCardNo: '', phone: '', address: '', relationship: '' })
}

function handleAddFamily() {
  resetFamilyForm()
  familyEditIndex.value = -1
  familyDialogVisible.value = true
}

function editFamily(index) {
  const item = form.family[index]
  Object.assign(familyForm, { ...item })
  familyEditIndex.value = index
  familyDialogVisible.value = true
}

async function confirmFamily() {
  if (!familyFormRef.value) return
  try {
    await familyFormRef.value.validate()
  } catch { return }
  const data = { ...familyForm }
  if (familyEditIndex.value >= 0) {
    form.family[familyEditIndex.value] = data
  } else {
    form.family.push(data)
  }
  familyDialogVisible.value = false
}

// 删除家属
const deleteFamilyDialogVisible = ref(false)
const deleteFamilyIndex = ref(-1)

function removeFamily(index) {
  deleteFamilyIndex.value = index
  deleteFamilyDialogVisible.value = true
}

function confirmDeleteFamily() {
  if (deleteFamilyIndex.value >= 0) {
    form.family.splice(deleteFamilyIndex.value, 1)
  }
  deleteFamilyDialogVisible.value = false
}

async function handleSubmit() {
  if (!form.elderlyName) return ElMessage.warning('请填写老人姓名')
  if (!form.gender) return ElMessage.warning('请选择老人性别')
  if (!form.idCardNo) return ElMessage.warning('请填写身份证号')

  const data = {
    orgId: userStore.orgId,
    elderlyName: form.elderlyName,
    gender: form.gender,
    idCardNo: form.idCardNo,
    sourceChannel: '在线咨询',
    status: isEdit ? (route.query.status || 'POTENTIAL') : 'POTENTIAL',
    elderlyCondition: form.elderlyCondition,
    roomRequirement: form.roomRequirement,
    intentionRequirement: form.intentionRequirement,
    family: form.family
  }

  try {
    if (isEdit) {
      await updatePotentialCustomer(route.params.id, data)
      ElMessage.success('更新成功')
    } else {
      await createPotentialCustomer(data)
      ElMessage.success('创建成功')
    }
    router.back()
  } catch (e) {
    ElMessage.error(isEdit ? '更新失败' : '创建失败')
  }
}

onMounted(async () => {
  if (isEdit) {
    try {
      const res = await getPotentialCustomer(route.params.id)
      const d = res.data
      form.elderlyName = d.elderlyName || ''
      form.gender = d.gender || ''
      form.idCardNo = d.idCardNo || ''
      form.elderlyCondition = d.elderlyCondition || ''
      form.roomRequirement = d.roomRequirement || ''
      form.intentionRequirement = d.intentionRequirement || ''
      form.family = d.family || []
      console.log('[潜在客户-编辑] 数据加载完成：', JSON.stringify(d))
    } catch (e) {
      console.error('[潜在客户-编辑] 加载失败', e)
    }
  }
})
</script>

<style scoped>
.potential-customer-page { padding: 0; }
.section-card {
  background: #fff; padding: 20px; margin-bottom: 16px; border-radius: 4px;
}
.section-title {
  font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 18px;
  display: flex; align-items: center;
}
.title-bar {
  display: inline-block; width: 4px; height: 16px; background: #409eff;
  border-radius: 2px; margin-right: 8px;
}
.footer-btns {
  text-align: center; padding: 24px 0;
}
.delete-hint { color: #999; font-size: 13px; margin-top: 6px; }
</style>
