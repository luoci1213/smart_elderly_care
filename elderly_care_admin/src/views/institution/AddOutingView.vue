<template>
  <div class="add-outing-page">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="110px" class="outing-form">
      <el-form-item label="老人姓名：" prop="elderlyId">
        <el-select
          v-model="formData.elderlyId"
          placeholder="请选择"
          filterable
          style="width: 360px"
          @change="onElderlyChange"
        >
          <el-option
            v-for="e in elderlyOptions"
            :key="e.elderlyId"
            :label="e.elderlyName + (e.bedNo ? (' - ' + e.bedNo) : '')"
            :value="e.elderlyId"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="外出时间：" prop="dateRange">
        <el-date-picker
          v-model="formData.dateRange"
          type="daterange"
          range-separator="-"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          value-format="YYYY-MM-DD"
          style="width: 360px"
        />
      </el-form-item>

      <el-form-item label="陪同人员类型：">
        <el-select v-model="formData.accompanyType" placeholder="请选择" style="width: 360px">
          <el-option label="家属" value="FAMILY" />
          <el-option label="护工" value="STAFF" />
          <el-option label="其他" value="OTHER" />
        </el-select>
      </el-form-item>

      <el-form-item label="陪同人员姓名：">
        <el-input v-model="formData.accompanyName" placeholder="请输入" maxlength="50" style="width: 360px" />
      </el-form-item>

      <el-form-item label="陪同人员电话：">
        <el-input v-model="formData.accompanyPhone" placeholder="请输入" maxlength="20" style="width: 360px" />
      </el-form-item>

      <el-form-item label="陪同人员地址：">
        <el-input v-model="formData.accompanyAddress" placeholder="请输入" maxlength="200" style="width: 360px" />
      </el-form-item>

      <el-form-item label="外出原因：">
        <el-input
          v-model="formData.outingReason"
          type="textarea"
          :rows="4"
          placeholder="请输入原因"
          maxlength="300"
          show-word-limit
          style="width: 500px"
        />
      </el-form-item>
    </el-form>

    <!-- 底部按钮 -->
    <div class="form-footer">
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import axios from '@/utils/request'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

// 老人下拉选项
const elderlyOptions = ref([])

// 表单数据
const formData = reactive({
  elderlyId: '',
  dateRange: [],
  outingDate: '',
  endDate: '',
  accompanyType: '',
  accompanyName: '',
  accompanyPhone: '',
  accompanyAddress: '',
  outingReason: ''
})

const formRules = {
  elderlyId: [{ required: true, message: '请选择老人', trigger: 'change' }],
  dateRange: [{ required: true, validator: (rule, value, callback) => {
    if (!value || value.length !== 2) {
      callback(new Error('请选择外出时间'))
    } else {
      callback()
    }
  }, trigger: 'change' }]
}

// 加载老人下拉列表
async function loadElderlyOptions() {
  try {
    const res = await axios.get('/web/institution/outing/elderly-options')
    elderlyOptions.value = res.data || []
  } catch (e) {
    console.error('加载老人列表失败:', e)
  }
}

// 老人选中时自动带出陪同人信息（紧急联系人）
function onElderlyChange(val) {
  if (!val) {
    formData.accompanyType = ''
    formData.accompanyName = ''
    formData.accompanyPhone = ''
    formData.accompanyAddress = ''
    return
  }
  const elder = elderlyOptions.value.find(e => e.elderlyId === val)
  if (elder && elder.emergencyContact) {
    formData.accompanyType = 'FAMILY'
    formData.accompanyName = elder.emergencyContact
    formData.accompanyPhone = elder.emergencyPhone || ''
    formData.accompanyAddress = elder.addressBefore || ''
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return

    // 从日期范围取值
    if (formData.dateRange && formData.dateRange.length === 2) {
      formData.outingDate = formData.dateRange[0]
      formData.endDate = formData.dateRange[1]
    }

    submitting.value = true
    try {
      const payload = {
        elderlyId: formData.elderlyId,
        outingDate: formData.outingDate,
        endDate: formData.endDate,
        accompanyType: formData.accompanyType,
        accompanyName: formData.accompanyName,
        accompanyPhone: formData.accompanyPhone,
        accompanyAddress: formData.accompanyAddress,
        outingReason: formData.outingReason,
        status: 'PENDING'
      }
      await axios.post('/web/institution/outing', payload)
      ElMessage.success('新增成功')
      router.push('/institution/outing-apply')
    } catch (e) {
      ElMessage.error('操作失败: ' + (e.response?.data?.message || e.message))
    } finally {
      submitting.value = false
    }
  })
}

function handleCancel() {
  router.push('/institution/outing-apply')
}

onMounted(() => {
  loadElderlyOptions()
})
</script>

<style scoped lang="scss">
.add-outing-page {
  padding: 24px 32px;
  background: #fff;
  min-height: calc(100vh - 120px);
}
.outing-form {
  max-width: 700px;
  padding-top: 16px;
}
.form-footer {
  margin-top: 40px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 12px;
}
</style>
