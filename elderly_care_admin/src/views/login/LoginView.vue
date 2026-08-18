<template>
  <div class="login-container">
    <el-card class="login-card" shadow="hover">
      <div class="login-title">
        <h2>智慧养老后台管理系统</h2>
        <p>Smart Elderly Care Admin</p>
      </div>

      <el-form :model="form" label-position="top" @keyup.enter="handleLogin">
        <el-form-item label="手机号">
          <el-input v-model="form.username" placeholder="请输入手机号" size="large" clearable>
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password>
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="登录角色">
          <el-radio-group v-model="form.role" size="large">
            <el-radio-button label="institution">机构端</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="handleLogin" style="width: 100%">
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-tip">
        <el-tag type="info" size="small">所属机构由账号自动绑定，无需手动选择</el-tag>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: '123456',
  role: 'institution'
})

// 机构由后端登录接口返回的 orgId 自动绑定

const handleLogin = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入手机号和密码')
    return
  }
  loading.value = true
  try {
    const res = await request({
      url: '/auth/login',
      method: 'post',
      data: {
        username: form.username,
        password: form.password,
        role: form.role
      }
    })
    const data = res.data
    userStore.setUser({
      token: 'token-' + Date.now(),
      userInfo: {
        userId: data.userId,
        username: data.username,
        realName: data.realName || data.username,
        phone: data.phone || '',
        idCard: data.idCard || '',
        avatar: data.avatarUrl || '',
        userType: data.userType || ''
      },
      role: form.role,
      orgId: data.orgId || 2
    })
    ElMessage.success('登录成功')
    router.push('/')
  } catch (err) {
    console.error('登录失败', err)
    // 允许 demo 模式：接口失败时用本地模拟
    const userProfiles = {
      admin: { realName: '管理员', orgId: 1 },
      liminghua: { realName: '李明华', orgId: 2 },
      zhangsan: { realName: '张三', orgId: 2 }
    }
    const profile = userProfiles[form.username] || userProfiles.admin
    userStore.setUser({
      token: 'demo-token-' + Date.now(),
      userInfo: {
        username: form.username,
        realName: profile.realName,
        phone: '', idCard: '', avatar: ''
      },
      role: form.role,
      orgId: profile.orgId
    })
    ElMessage.success('登录成功（演示模式）')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-container {
  width: 100%;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card {
  width: 420px;
  border-radius: 12px;
}
.login-title {
  text-align: center;
  margin-bottom: 24px;
  h2 {
    margin: 0;
    color: #303133;
  }
  p {
    margin: 8px 0 0;
    color: #909399;
    font-size: 14px;
  }
}
.login-tip {
  text-align: center;
  margin-top: 16px;
}
</style>
