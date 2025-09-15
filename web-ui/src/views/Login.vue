<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <h2>微商系统登录</h2>
        </div>
      </template>

      <el-form
        :model="loginForm"
        :rules="rules"
        ref="loginFormRef"
        label-width="80px"
        @submit.prevent="handleLogin"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleLogin" 
            :loading="loading"
            style="width: 100%;"
          >
            登录
          </el-button>
        </el-form-item>

        <el-form-item>
          <div style="text-align: center; width: 100%;">
            <span>还没有账户？</span>
            <el-link type="primary" @click="$router.push('/register')">
              立即注册
            </el-link>
          </div>
        </el-form-item>
      </el-form>

      <!-- 测试账户提示 -->
      <el-divider>测试账户</el-divider>
      <div class="test-accounts">
        <el-tag type="danger" size="small" @click="fillAdmin" style="cursor: pointer; margin: 2px;">
          管理员: admin / admin123
        </el-tag>
        <el-tag type="warning" size="small" @click="fillManager" style="cursor: pointer; margin: 2px;">
          经理: manager1 / manager123
        </el-tag>
        <el-tag type="info" size="small" @click="fillUser" style="cursor: pointer; margin: 2px;">
          用户: zhangsan / password123
        </el-tag>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const loginFormRef = ref(null)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  try {
    await loginFormRef.value.validate()
    
    loading.value = true
    const result = await userStore.login(loginForm.username, loginForm.password)
    
    if (result.success) {
      ElMessage.success('登录成功')
      router.push('/home')
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    console.error('登录错误:', error)
  } finally {
    loading.value = false
  }
}

// 快速填充测试账户
const fillAdmin = () => {
  loginForm.username = 'admin'
  loginForm.password = 'admin123'
}

const fillManager = () => {
  loginForm.username = 'manager1'
  loginForm.password = 'manager123'
}

const fillUser = () => {
  loginForm.username = 'zhangsan'
  loginForm.password = 'password123'
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 400px;
  border-radius: 12px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.2);
}

.card-header {
  text-align: center;
}

.card-header h2 {
  margin: 0;
  color: #333;
}

.test-accounts {
  text-align: center;
  margin-top: 10px;
}

.test-accounts .el-tag {
  margin: 2px;
  cursor: pointer;
  transition: all 0.3s;
}

.test-accounts .el-tag:hover {
  transform: scale(1.05);
}
</style>