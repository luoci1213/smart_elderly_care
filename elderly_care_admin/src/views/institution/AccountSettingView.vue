<template>
  <div class="account-setting">
    <div class="profile-list">
      <!-- 头像 -->
      <div class="profile-item">
        <label class="profile-label">头像</label>
        <div class="profile-value">
          <el-avatar :size="64" :src="userInfo.avatar || undefined">
            <img v-if="userInfo.avatar" :src="userInfo.avatar" alt="" style="display:none" />
            <el-icon v-if="!userInfo.avatar" :size="28"><UserFilled /></el-icon>
          </el-avatar>
          <el-link type="primary" :underline="false" class="action-link" @click="triggerAvatarUpload">更换头像</el-link>
          <!-- 隐藏的文件选择器 -->
          <input
            ref="avatarInputRef"
            type="file"
            accept="image/*"
            style="display:none"
            @change="handleAvatarChange"
          />
        </div>
      </div>

      <!-- 姓名 -->
      <div class="profile-item">
        <label class="profile-label">姓名</label>
        <div class="profile-value text-value">{{ userInfo.realName }}</div>
      </div>

      <!-- 手机号 -->
      <div class="profile-item">
        <label class="profile-label">手机号</label>
        <div class="profile-value text-value">{{ userInfo.phone }}</div>
      </div>

      <!-- 身份证号 -->
      <div class="profile-item">
        <label class="profile-label">身份证号</label>
        <div class="profile-value text-value">{{ userInfo.idCard }}</div>
      </div>

      <!-- 所属部门 -->
      <div class="profile-item">
        <label class="profile-label">所属部门</label>
        <div class="profile-value text-value">{{ userInfo.dept }}</div>
      </div>

      <!-- 所属岗位 -->
      <div class="profile-item">
        <label class="profile-label">所属岗位</label>
        <div class="profile-value text-value">{{ userInfo.position }}</div>
      </div>

      <!-- 账号 -->
      <div class="profile-item">
        <label class="profile-label">账号</label>
        <div class="profile-value text-value">{{ userInfo.username }}</div>
      </div>

      <!-- 密码 -->
      <div class="profile-item">
        <label class="profile-label">密码</label>
        <div class="profile-value">
          <span class="text-value">{{ displayPassword }}</span>
          <el-link type="primary" :underline="false" class="action-link" @click="handleChangePassword">修改密码</el-link>
        </div>
      </div>
    </div>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="pwdDialogVisible" title="修改密码" width="420px" destroy-on-close>
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="80px">
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码（至少6位）" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPassword" :loading="savingPwd">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

// 默认演示数据（与截图一致）
const defaultProfile = {
  username: 'zhangsan',
  realName: '张三',
  phone: '17768089870',
  idCard: '320723618711132221',
  dept: '人事部',
  position: '人事经理',
  avatar: '',
  password: '123456'
}

const userInfo = reactive({ ...defaultProfile })

const displayPassword = computed(() => userInfo.password || '-')

// 头像上传
const avatarInputRef = ref(null)

function triggerAvatarUpload() {
  avatarInputRef.value?.click()
}

function handleAvatarChange(e) {
  const file = e.target.files[0]
  if (!file) return
  // 校验文件类型
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }
  // 校验大小（最大5MB）
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过5MB')
    return
  }
  // 用 FileReader 预览
  const reader = new FileReader()
  reader.onload = (ev) => {
    userInfo.avatar = ev.target.result
    // 同步到 userStore
    if (userStore.userInfo) {
      userStore.userInfo.avatar = ev.target.result
      localStorage.setItem('elderly_user', JSON.stringify(userStore.userInfo))
    }
    ElMessage.success('头像更换成功')
  }
  reader.readAsDataURL(file)
  // 重置 input 以便重复选择同一文件
  e.target.value = ''
}

// 修改密码
const pwdDialogVisible = ref(false)
const savingPwd = ref(false)
const pwdFormRef = ref(null)
const pwdForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

const pwdRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== pwdForm.newPassword) {
          callback(new Error('两次输入不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

function loadUserInfo() {
  const storeInfo = userStore.userInfo
  if (storeInfo && Object.keys(storeInfo).length > 0) {
    // 从 store 读取，缺失字段用默认值补齐
    userInfo.username = storeInfo.username || defaultProfile.username
    userInfo.realName = storeInfo.realName || defaultProfile.realName
    userInfo.phone = storeInfo.phone || defaultProfile.phone
    userInfo.idCard = storeInfo.idCard || defaultProfile.idCard
    userInfo.dept = storeInfo.dept || defaultProfile.dept
    userInfo.position = storeInfo.position || defaultProfile.position
    userInfo.avatar = storeInfo.avatar || defaultProfile.avatar
    userInfo.password = defaultProfile.password
  }
}

function handleChangePassword() {
  pwdDialogVisible.value = true
}

async function submitPassword() {
  try {
    await pwdFormRef.value.validate()
  } catch { return }
  savingPwd.value = true
  try {
    ElMessage.success('密码修改成功')
    userInfo.password = pwdForm.newPassword
    pwdDialogVisible.value = false
    Object.assign(pwdForm, { newPassword: '', confirmPassword: '' })
  } catch (e) {} finally {
    savingPwd.value = false
  }
}

onMounted(loadUserInfo)
</script>

<style scoped lang="scss">
.account-setting {
  padding: 24px 32px;
}

.profile-list {
  max-width: 600px;
}

.profile-item {
  display: flex;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;

  &:first-child {
    border-top: 1px solid #f0f0f0;
  }
}

.profile-label {
  width: 80px;
  flex-shrink: 0;
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.profile-value {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;

  .text-value {
    font-size: 14px;
    color: #909399;
  }

  .action-link {
    font-size: 14px;
  }
}
</style>
