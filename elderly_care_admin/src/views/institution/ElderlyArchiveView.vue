<template>
  <CommonPage title="档案管理">
    <!-- 老人基本信息卡片 -->
    <div class="elderly-info-card">
      <div class="info-avatar">
        <el-avatar :size="64" :src="getElderlyAvatar(elderlyInfo)">
          {{ (elderlyInfo.elderlyName || '?').charAt(0) }}
        </el-avatar>
      </div>
      <div class="info-fields">
        <div class="info-row"><span class="label">老人姓名：</span><span class="value">{{ elderlyInfo.elderlyName || '-' }}</span></div>
        <div class="info-row"><span class="label">身份证/护照号：</span><span class="value">{{ formatIdCard(elderlyInfo.idCard) }}</span></div>
        <div class="info-row"><span class="label">床位号：</span><span class="value">{{ elderlyInfo.bedNo || '-' }}</span></div>
      </div>
    </div>

    <!-- 文档列表 -->
    <div class="doc-table-wrap">
      <el-table :data="docList" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="docName" label="文件名" min-width="180" />
        <el-table-column label="文件" min-width="260">
          <template #default="{ row }">
            <div class="file-list">
              <div v-for="(f, i) in (row.files || [])" :key="i"
                   class="file-item clickable"
                   @click="previewFile(f)"
                   :title="f.name || '点击预览'">
                <img v-if="isImage(f)" :src="resolveUrl(f)" class="file-thumb" alt="" @error="$event.target.style.display='none'" />
                <el-icon v-else :size="28" color="#409eff"><Document /></el-icon>
              </div>
              <div v-if="!row.files?.length" class="no-file">-</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="center">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleUpload(row)">上传文件</el-button>
            <el-button link type="primary" size="small" @click="handleDownload(row)">下载</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="back-bar">
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <!-- 上传文件弹窗 -->
    <el-dialog v-model="uploadDialogVisible" title="上传文件" width="480px" destroy-on-close append-to-body>
      <el-alert :title="`当前老人：${elderlyInfo.elderlyName || '未知'}（${elderlyInfo.idCard || '-'}）`" type="info" :closable="false" show-icon style="margin-bottom: 16px;" />
      <el-form label-width="100px">
        <el-form-item label="文件类型：">
          <span>{{ currentDoc?.docName }}</span>
        </el-form-item>
        <el-form-item label="选择文件：">
          <el-upload
            ref="uploadRef"
            action="#"
            :auto-upload="false"
            v-model:file-list="uploadFileList"
            multiple
            accept=".jpg,.jpeg,.png,.pdf,.doc,.docx"
          >
            <el-button type="primary">选择文件</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="confirmUpload">确定</el-button>
      </template>
    </el-dialog>

    <!-- 文件预览弹窗 -->
    <el-dialog v-model="previewVisible" :title="previewFileName" width="700px" destroy-on-close append-to-body>
      <div style="text-align: center;" v-loading="imgLoading">
        <img v-if="isImage(previewFileObj)"
             :src="resolveUrl(previewFileObj)"
             style="max-width: 100%; max-height: 70vh; border-radius: 4px;"
             alt=""
             @load="imgLoading = false"
             @error="onImgError" />
        <div v-else-if="imgError" style="padding: 40px; color: #f56c6c;">
          <el-icon :size="48" color="#f56c6c"><WarningFilled /></el-icon>
          <p style="margin-top: 12px;">图片加载失败</p>
          <el-button type="primary" size="small" @click="doDownload(previewFileObj)" style="margin-top: 8px;">下载文件</el-button>
        </div>
        <div v-else style="padding: 40px; color: #606266;">
          <el-icon :size="56" color="#409eff"><Document /></el-icon>
          <p style="margin-top: 16px; font-size: 15px;">{{ previewFileObj.name || '文件' }}</p>
          <p style="margin-top: 4px; font-size: 12px; color: #909399;">点击下方按钮下载</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button type="primary" @click="doDownload(previewFileObj)">下载文件</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Document, WarningFilled } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import request from '@/utils/request'
import { listElderArchive, uploadElderArchive } from '@/api/institution'

const route = useRoute()
const loading = ref(false)
const uploading = ref(false)
const uploadDialogVisible = ref(false)
const uploadRef = ref()
const uploadFileList = ref([])
const currentDoc = ref(null)

// 图片/文件预览
const previewVisible = ref(false)
const previewFileObj = ref({})
const previewFileName = ref('')
const imgLoading = ref(false)
const imgError = ref(false)

// 解析文件 URL（后端 context-path=/api，上传返回 /uploads/xxx 需转为 /api/uploads/xxx）
const resolveUrl = (f) => {
  const url = f?.url || f || ''
  // 已经是完整 URL（http/blob/data）直接返回
  if (/^(https?:|blob|data):/i.test(url)) return url
  // /uploads/xxx → 开发环境由 vite proxy 转发到 /api/uploads/xxx
  return url
}

// 老人信息
const elderlyInfo = ref({})

// 文档列表（固定模板）
const docList = ref([
  { docKey: 'application_form', docName: '申请表', files: [] },
  { docKey: 'visit_form', docName: '签访表', files: [] },
  { docKey: 'approval_form', docName: '审批表', files: [] },
  { docKey: 'care_level_notice', docName: '照护等级评估告知表', files: [] },
  { docKey: 'care_level_assess', docName: '照顾等级评估表', files: [] },
  { docKey: 'service_contract', docName: '养老服务合同', files: [] },
  { docKey: 'health_check', docName: '老人体检表', files: [] },
  { docKey: 'id_card_copy', docName: '老人身份证复印件', files: [] },
  { docKey: 'household_copy', docName: '老人户口簿复印件', files: [] },
  { docKey: 'guarantor_id_copy', docName: '担保人身份证复印件', files: [] },
  { docKey: 'guarantor_household_copy', docName: '担保人户口簿复印件', files: [] }
])

const getElderlyAvatar = (row) => {
  if (row.avatar || row.elderlyAvatar) return row.avatar || row.elderlyAvatar
  const seed = row.elderlyId || 1
  const isFemale = row.gender === 'F' || row.gender === '女'
  return `https://randomuser.me/api/portraits/${isFemale ? 'women' : 'men'}/${seed % 70}.jpg`
}

const formatIdCard = (id) => {
  if (!id) return '-'
  const s = String(id)
  return s.length >= 10 ? s.replace(/^(.{6}).*(.{4})$/, '$1********$2') : s
}

const isImage = (f) => {
  // 检查 URL 后缀、文件名、MIME 类型三种方式
  const url = f.url || f || ''
  const name = f.name || ''
  const type = f.type || ''
  return /\.(jpg|jpeg|png|gif|webp|bmp)$/i.test(url)
    || /\.(jpg|jpeg|png|gif|webp|bmp)$/i.test(name)
    || /^image\//i.test(type)
}

// 从后端加载该老人已上传的全部档案文件，按 docKey 归类填充
const loadArchiveFiles = async (elderlyId) => {
  if (!elderlyId) return
  try {
    const res = await listElderArchive(elderlyId)
    const list = res.data || []
    const map = {}
    list.forEach(f => {
      ;(map[f.docKey] = map[f.docKey] || []).push({
        id: f.id,
        name: f.fileName,
        url: f.fileUrl
      })
    })
    docList.value.forEach(d => {
      d.files = map[d.docKey] || []
    })
    console.log('[ElderlyArchive] 已从后端加载档案文件:', list.length)
  } catch (e) {
    console.error('[ElderlyArchive] 加载档案文件失败:', e)
  }
}

// 加载老人信息 + 已有文档
const fetchData = async () => {
  const id = route.query.elderlyId
  // 先从路由参数回填基本信息（确保页面一定有数据显示）
  elderlyInfo.value = {
    elderlyId: id || undefined,
    elderlyName: route.query.elderlyName || '',
    idCard: route.query.idCard || '',
    bedNo: route.query.bedNo || '',
    gender: route.query.gender || '',
    avatar: route.query.avatar || ''
  }
  loading.value = true
  try {
    // 尝试从后端加载完整老人详情（覆盖 query 中的基础数据）
    if (id) {
      const res = await request.get(`/web/institution/elderly/${id}`)
      if (res.data) Object.assign(elderlyInfo.value, res.data)
    }

     // 加载该老人已上传的档案文件（来自 res_elder_file 表）
    await loadArchiveFiles(id)
  } catch (e) {
    console.error('[ElderlyArchive] 加载老人详情失败，使用路由参数显示:', e)
  } finally {
    loading.value = false
  }
}

// ---- 上传（绑定老人ID，防止混用）----
const handleUpload = (row) => {
  if (!elderlyInfo.value.elderlyId) {
    ElMessage.warning('缺少老人ID，无法上传')
    return
  }
  currentDoc.value = row
  uploadFileList.value = []
  uploadDialogVisible.value = true
}

const confirmUpload = async () => {
  if (!currentDoc.value) return
  if (!uploadFileList.value.length) {
    ElMessage.warning('请先选择文件')
    return
  }
  const elderlyId = elderlyInfo.value.elderlyId
  uploading.value = true
  try {
    const newFiles = []
    // 逐个文件调后端上传接口
    for (const f of uploadFileList.value) {
      if (!f.raw) continue
      const res = await uploadElderArchive(f.raw, elderlyId, currentDoc.value.docKey)
      const rec = res.data || {}
      newFiles.push({ id: rec.id, name: rec.fileName || f.name, url: rec.fileUrl })
      console.log('[ElderlyArchive] 文件上传成功:', f.name, '→', rec.fileUrl)
    }

    // 写回对应文档项的 files，页面立即显示
    const target = docList.value.find(d => d.docKey === currentDoc.value.docKey)
    if (target) {
      target.files = [...(target.files || []), ...newFiles]
    }

    ElMessage.success(`成功上传 ${newFiles.length} 个文件`)
    uploadDialogVisible.value = false
  } catch (e) {
    console.error('[ElderlyArchive] 上传失败:', e)
    ElMessage.error('上传失败，请重试')
  } finally {
    uploading.value = false
  }
}

// ---- 整行下载（单个文件直接下载，多个文件提示逐个点开）----
const handleDownload = (row) => {
  if (!row.files?.length) {
    ElMessage.warning('暂无文件可下载')
    return
  }
  if (row.files.length === 1) {
    doDownload(row.files[0])
  } else {
    ElMessage.info('该档案含多个文件，请点击具体文件预览后下载')
  }
}

// ---- 点击预览/下载单个文件 ----
const previewFile = (f) => {
  previewFileObj.value = f || {}
  previewFileName.value = f.name || '文件预览'
  imgLoading.value = true
  imgError.value = false
  previewVisible.value = true
}

const onImgError = () => {
  imgLoading.value = false
  imgError.value = true
}

const doDownload = (f) => {
  const url = f.url || f || ''
  const name = f.name || 'download'
  // 本地 blob URL 或 http URL 都支持
  const a = document.createElement('a')
  a.href = url
  a.download = name
  a.target = '_blank'
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.elderly-info-card {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 20px 24px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
}
.info-fields {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.info-row {
  font-size: 14px;
  .label { color: #606266; }
  .value { color: #303133; font-weight: 500; }
}
.doc-table-wrap { margin-top: 8px; }
.file-list {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}
.file-item {
  width: 36px;
  height: 36px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  &.clickable {
    cursor: pointer;
    transition: border-color 0.2s, box-shadow 0.2s;
    &:hover {
      border-color: #409eff;
      box-shadow: 0 0 4px rgba(64, 158, 255, 0.3);
    }
  }
}
.file-thumb {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.no-file { color: #c0c4cc; }
.back-bar {
  margin-top: 20px;
  text-align: center;
}
</style>
