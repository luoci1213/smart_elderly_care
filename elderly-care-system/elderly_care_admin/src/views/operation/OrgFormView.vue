<template>
  <div class="org-form-page">
    <div class="form-card">
      <!-- 基础信息 -->
      <div class="section-title"><span class="section-bar"></span>基础信息</div>
      <el-form ref="formRef" :model="form" :rules="formRules" label-position="top">
        <el-row :gutter="24">
          <el-col :span="8">
            <el-form-item label="机构名称" prop="orgName">
              <el-input v-model="form.orgName" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="地址" required>
              <el-cascader
                v-model="form.regionPath"
                :options="regionOptions"
                :props="{ expandTrigger: 'hover' }"
                placeholder="请选择省/市"
                style="width:100%"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="对外服务电话" prop="servicePhone">
              <el-input v-model="form.servicePhone" placeholder="请输入" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="8">
            <el-form-item label="管理员姓名" prop="contactPerson">
              <el-input v-model="form.contactPerson" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="联系方式" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="账号" prop="adminAccount">
              <el-input v-model="form.adminAccount" placeholder="请输入" :disabled="isEdit" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="8">
            <el-form-item label="密码" prop="adminPassword">
              <el-input v-model="form.adminPassword" placeholder="请输入" show-password />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="开业时间" prop="openingDate">
              <el-date-picker v-model="form.openingDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 经营信息 -->
        <div class="section-title" style="margin-top:28px"><span class="section-bar"></span>经营信息</div>
        <el-row :gutter="24">
          <el-col :span="8">
            <el-form-item label="法人代表">
              <el-input v-model="form.legalRepresentative" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="法人代表联系电话">
              <el-input v-model="form.legalRepPhone" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="统一社会信用代码">
              <el-input v-model="form.creditCode" placeholder="请输入" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="8">
            <el-form-item label="卫生许可证：">
              <el-radio-group v-model="form.healthLicense">
                <el-radio :label="1">是</el-radio>
                <el-radio :label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="是否具备医疗定点资格：">
              <el-radio-group v-model="form.medicalQualification">
                <el-radio :label="1">是</el-radio>
                <el-radio :label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="附属性质：">
              <el-radio-group v-model="form.propertyType">
                <el-radio label="自有产权">自有产权</el-radio>
                <el-radio label="租赁">租赁</el-radio>
                <el-radio label="合作使用">合作使用</el-radio>
                <el-radio label="其他">其他</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="营业执照：">
              <el-upload
                class="upload-single"
                action=""
                :http-request="handleLicenseUpload"
                :show-file-list="false"
                accept="image/*"
              >
                <template v-if="form.businessLicense">
                  <div class="preview-img">
                    <img :src="getFullUrl(form.businessLicense)" alt="" />
                    <div class="img-mask"><el-icon><ZoomIn /></el-icon></div>
                    <el-icon class="remove-icon" @click.stop="form.businessLicense = ''"><Close /></el-icon>
                  </div>
                </template>
                <el-button v-else type="primary" plain>添加图片</el-button>
              </el-upload>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="机构图片：">
              <el-upload
                class="upload-multi"
                action=""
                :http-request="handleOrgImageUpload"
                :show-file-list="false"
                accept="image/*"
                multiple
              >
                <el-button type="primary" plain>添加图片</el-button>
              </el-upload>
              <div v-if="form.orgImagesPreview && form.orgImagesPreview.length" class="preview-list">
                <div v-for="(url, idx) in form.orgImagesPreview" :key="idx" class="preview-img">
                  <img :src="getFullUrl(url)" alt="" />
                  <div class="img-mask"><el-icon><ZoomIn /></el-icon></div>
                  <el-icon class="remove-icon" @click="removeOrgImage(idx)"><Close /></el-icon>
                </div>
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <!-- 底部操作栏 -->
    <div class="form-footer">
      <el-button @click="goBack">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Close, ZoomIn } from '@element-plus/icons-vue'
import { saveOrg, updateOrg, regionTree, uploadFile } from '@/api/operation'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.query.id)
const submitting = ref(false)
const formRef = ref(null)
const regionOptions = ref([])

const form = reactive({
  orgId: null,
  orgName: '',
  province: '',
  city: '',
  regionPath: [],
  servicePhone: '',
  contactPerson: '',
  contactPhone: '',
  adminAccount: '',
  adminPassword: '',
  openingDate: '',
  legalRepresentative: '',
  legalRepPhone: '',
  creditCode: '',
  healthLicense: 0,
  medicalQualification: 0,
  propertyType: '其他',
  businessLicense: '',
  orgImages: '',
  orgImagesPreview: []
})

const formRules = {
  orgName: [{ required: true, message: '请输入机构名称', trigger: 'blur' }],
  regionPath: [{ required: true, type: 'array', message: '请选择地址', trigger: 'change' }],
  servicePhone: [{ required: true, message: '请输入对外服务电话', trigger: 'blur' }],
  contactPerson: [{ required: true, message: '请输入管理员姓名', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系方式', trigger: 'blur' }],
  adminAccount: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  adminPassword: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function goBack() {
  router.push('/operation/org')
}

// 图片上传 - 营业执照
const handleLicenseUpload = async ({ file }) => {
  try {
    const res = await uploadFile(file)
    form.businessLicense = res.data
    ElMessage.success('上传成功')
  } catch (e) {
    ElMessage.error('上传失败')
  }
}

// 图片上传 - 机构图片
const handleOrgImageUpload = async ({ file }) => {
  try {
    const res = await uploadFile(file)
    form.orgImagesPreview.push(res.data)
    ElMessage.success('上传成功')
  } catch (e) {
    ElMessage.error('上传失败')
  }
}

// 拼接完整 URL（本地开发时加后端地址前缀）
const getFullUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return 'http://localhost:8080/api' + url
}

const removeOrgImage = (idx) => {
  form.orgImagesPreview.splice(idx, 1)
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch { return }

  const submitData = { ...form }
  // 级联地址拆成省/市/完整地址
  const path = form.regionPath || []
  submitData.province = path[0] || ''
  submitData.city = path[1] || ''
  submitData.address = path.join('')
  if (Array.isArray(form.orgImagesPreview) && form.orgImagesPreview.length) {
    submitData.orgImages = form.orgImagesPreview.join(',')
  } else {
    submitData.orgImages = ''
  }
  delete submitData.orgImagesPreview
  delete submitData.regionPath

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateOrg(form.orgId, submitData)
      ElMessage.success('更新成功')
    } else {
      await saveOrg(submitData)
      ElMessage.success('新增成功')
    }
    router.push('/operation/org')
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  // 编辑模式：更新面包屑标题
  if (isEdit.value) {
    route.meta.breadcrumb = [
      { title: '机构管理', link: '/operation/org' },
      { title: '编辑机构' }
    ]
  }

  // 加载省市级联树
  try {
    const res = await regionTree()
    regionOptions.value = res.data || []
  } catch (e) { console.error('加载区域树失败', e) }

  // 编辑时回填数据
  if (isEdit.value) {
    const id = Number(route.query.id)
    try {
      const listRes = await import('@/api/operation').then(m => m.listOrgs({ pageNum: 1, pageSize: 100 }))
      const rows = listRes.data?.records || []
      const row = rows.find(r => r.orgId === id)
      if (row) {
        let imgPreviews = []
        if (row.orgImages) {
          // 兼容 JSON 数组格式和逗号分隔格式
          if (row.orgImages.startsWith('[')) {
            try { imgPreviews = JSON.parse(row.orgImages) } catch { imgPreviews = [] }
          } else {
            imgPreviews = row.orgImages.split(',').filter(s => s.trim())
          }
        }
        Object.assign(form, {
          orgId: row.orgId,
          orgName: row.orgName || '',
          province: row.province || '',
          city: row.city || '',
          regionPath: [row.province, row.city].filter(Boolean),
          servicePhone: row.servicePhone || '',
          contactPerson: row.contactPerson || '',
          contactPhone: row.contactPhone || '',
          adminAccount: row.adminAccount || '',
          adminPassword: row.adminPassword || '',
          openingDate: row.openingDate || '',
          legalRepresentative: row.legalRepresentative || '',
          legalRepPhone: row.legalRepPhone || '',
          creditCode: row.creditCode || '',
          healthLicense: row.healthLicense ?? 0,
          medicalQualification: row.medicalQualification ?? 0,
          propertyType: row.propertyType || '其他',
          businessLicense: row.businessLicense || '',
          orgImages: row.orgImages || '',
          orgImagesPreview: imgPreviews
        })
      }
    } catch (e) { console.error(e) }
  }
})
</script>

<style scoped lang="scss">
.org-form-page {
  padding: 0;
  height: 100%;
  box-sizing: border-box;
  background: #f0f2f5;
  display: flex;
  flex-direction: column;
}

/* 表单区域 */
.form-card {
  background: #fff;
  border-radius: 4px;
  padding: 24px 28px;
  margin: 16px;
  flex: 1;
  overflow-y: auto;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.section-bar {
  width: 4px;
  height: 16px;
  background: #409EFF;
  border-radius: 2px;
}

.upload-single, .upload-multi {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.preview-img {
  position: relative;
  width: 100px;
  height: 70px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  img { width: 100%; height: 100%; object-fit: cover; }
  .img-mask {
    position: absolute; inset: 0;
    background: rgba(0,0,0,.3);
    display: none; align-items: center; justify-content: center;
    color: #fff; font-size: 20px;
  }
  &:hover .img-mask { display: flex; }
  .remove-icon {
    position: absolute;
    top: 2px; right: 2px;
    color: #fff;
    background: rgba(0,0,0,.5);
    border-radius: 50%;
    cursor: pointer;
    font-size: 12px;
    padding: 1px;
    z-index: 2;
  }
}
/* 底部操作栏 */
.form-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 16px 0 24px;
  background: #f0f2f5;
  flex-shrink: 0;
}
.preview-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
</style>
