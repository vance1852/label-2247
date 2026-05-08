<template>
  <div class="login-page">
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <div class="login-wrapper">
      <div class="login-brand">
        <div class="brand-content">
          <div class="brand-logo">
            <img src="/favicon.svg" alt="Logo" />
          </div>
          <h1 class="brand-title">OA电子政务学习通</h1>
          <p class="brand-slogan">智慧办公 · 高效学习 · 便捷服务</p>
          
          <div class="brand-features">
            <div class="feature-item">
              <div class="feature-icon">
                <CheckCircleOutlined />
              </div>
              <div class="feature-text">
                <h4>高效办公</h4>
                <p>一站式OA办公平台</p>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon">
                <ReadOutlined />
              </div>
              <div class="feature-text">
                <h4>在线学习</h4>
                <p>丰富的培训课程资源</p>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon">
                <SafetyOutlined />
              </div>
              <div class="feature-text">
                <h4>安全可靠</h4>
                <p>企业级数据安全保障</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="login-form-wrapper">
        <div class="login-form-container">
          <div class="form-header">
            <h2>用户注册</h2>
            <p>请填写您的账号信息</p>
          </div>

          <a-form 
            ref="formRef"
            :model="formState" 
            :rules="rules"
            class="login-form" 
            @finish="handleRegister"
            layout="vertical"
          >
            <a-row :gutter="16">
              <a-col :span="12">
                <a-form-item name="username" label="用户名">
                  <a-input 
                    v-model:value="formState.username" 
                    size="large" 
                    placeholder="请输入用户名"
                    class="custom-input"
                  >
                    <template #prefix>
                      <UserOutlined class="input-icon" />
                    </template>
                  </a-input>
                </a-form-item>
              </a-col>
              <a-col :span="12">
                <a-form-item name="realName" label="真实姓名">
                  <a-input 
                    v-model:value="formState.realName" 
                    size="large" 
                    placeholder="请输入真实姓名"
                    class="custom-input"
                  >
                    <template #prefix>
                      <UserOutlined class="input-icon" />
                    </template>
                  </a-input>
                </a-form-item>
              </a-col>
            </a-row>

            <a-row :gutter="16">
              <a-col :span="12">
                <a-form-item name="password" label="密码">
                  <a-input-password 
                    v-model:value="formState.password" 
                    size="large" 
                    placeholder="请输入密码"
                    class="custom-input"
                  >
                    <template #prefix>
                      <LockOutlined class="input-icon" />
                    </template>
                  </a-input-password>
                </a-form-item>
              </a-col>
              <a-col :span="12">
                <a-form-item name="confirmPassword" label="确认密码">
                  <a-input-password 
                    v-model:value="formState.confirmPassword" 
                    size="large" 
                    placeholder="请再次输入密码"
                    class="custom-input"
                  >
                    <template #prefix>
                      <LockOutlined class="input-icon" />
                    </template>
                  </a-input-password>
                </a-form-item>
              </a-col>
            </a-row>

            <a-row :gutter="16">
              <a-col :span="12">
                <a-form-item name="email" label="邮箱">
                  <a-input 
                    v-model:value="formState.email" 
                    size="large" 
                    placeholder="请输入邮箱"
                    class="custom-input"
                  >
                    <template #prefix>
                      <MailOutlined class="input-icon" />
                    </template>
                  </a-input>
                </a-form-item>
              </a-col>
              <a-col :span="12">
                <a-form-item name="phone" label="手机号">
                  <a-input 
                    v-model:value="formState.phone" 
                    size="large" 
                    placeholder="请输入手机号"
                    class="custom-input"
                  >
                    <template #prefix>
                      <PhoneOutlined class="input-icon" />
                    </template>
                  </a-input>
                </a-form-item>
              </a-col>
            </a-row>

            <a-form-item name="department" label="所属部门">
              <a-input 
                v-model:value="formState.department" 
                size="large" 
                placeholder="请输入所属部门"
                class="custom-input"
              >
                <template #prefix>
                  <TeamOutlined class="input-icon" />
                </template>
              </a-input>
            </a-form-item>

            <a-form-item>
              <a-button 
                type="primary" 
                html-type="submit" 
                size="large" 
                block 
                :loading="loading"
                class="login-btn"
              >
                <span v-if="!loading">注 册</span>
                <span v-else>注册中...</span>
              </a-button>
            </a-form-item>

            <a-form-item>
              <a-button 
                type="default" 
                size="large" 
                block 
                @click="handleBackToLogin"
              >
                返回登录
              </a-button>
            </a-form-item>
          </a-form>

          <div class="form-footer">
            <p>注册即表示同意 <a @click="handleTerms">服务条款</a> 和 <a @click="handlePrivacy">隐私政策</a></p>
          </div>
        </div>
      </div>
    </div>

    <div class="login-copyright">
      <p>Copyright © {{ currentYear }} OA电子政务学习通 版权所有</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { 
  UserOutlined, 
  LockOutlined,
  MailOutlined,
  PhoneOutlined,
  TeamOutlined,
  CheckCircleOutlined,
  ReadOutlined,
  SafetyOutlined
} from '@ant-design/icons-vue'
import { useUserStore } from '@/store'
import { register } from '@/api/auth'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)

const loading = ref(false)
const currentYear = computed(() => new Date().getFullYear())

const formState = reactive({
  username: '',
  realName: '',
  password: '',
  confirmPassword: '',
  email: '',
  phone: '',
  department: ''
})

const validateConfirmPassword = (rule, value) => {
  if (!value) {
    return Promise.reject('请再次输入密码')
  }
  if (value !== formState.password) {
    return Promise.reject('两次输入的密码不一致')
  }
  return Promise.resolve()
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const handleTerms = () => {
  message.warning('该功能暂未实现')
}

const handlePrivacy = () => {
  message.warning('该功能暂未实现')
}

const handleBackToLogin = () => {
  router.push('/login')
}

const handleRegister = async () => {
  loading.value = true
  
  try {
    const data = await register({
      username: formState.username,
      password: formState.password,
      realName: formState.realName,
      email: formState.email,
      phone: formState.phone,
      department: formState.department
    })
    
    userStore.setUserInfo(data.userInfo)
    localStorage.setItem('token', data.token)
    
    message.success('注册成功，欢迎加入！')
    router.push('/')
  } catch (error) {
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  position: relative;
  overflow: hidden;
}

.bg-decoration {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;

  .circle {
    position: absolute;
    border-radius: 50%;
    background: linear-gradient(135deg, rgba(99, 102, 241, 0.1), rgba(139, 92, 246, 0.05));
    animation: float 20s ease-in-out infinite;
  }

  .circle-1 {
    width: 600px;
    height: 600px;
    top: -200px;
    right: -100px;
    animation-delay: 0s;
  }

  .circle-2 {
    width: 400px;
    height: 400px;
    bottom: -100px;
    left: -100px;
    animation-delay: -5s;
  }

  .circle-3 {
    width: 300px;
    height: 300px;
    top: 50%;
    left: 30%;
    animation-delay: -10s;
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-30px) rotate(5deg);
  }
}

.login-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  z-index: 1;
}

.login-brand {
  flex: 1;
  max-width: 500px;
  padding-right: 80px;
  display: none;

  @media (min-width: 1200px) {
    display: block;
  }

  .brand-content {
    color: #fff;
  }

  .brand-logo {
    width: 80px;
    height: 80px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 24px;
    backdrop-filter: blur(10px);

    img {
      width: 50px;
      height: 50px;
    }
  }

  .brand-title {
    font-size: 36px;
    font-weight: 700;
    margin: 0 0 12px;
    background: linear-gradient(135deg, #fff 0%, #a5b4fc 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }

  .brand-slogan {
    font-size: 16px;
    color: rgba(255, 255, 255, 0.7);
    margin: 0 0 48px;
    letter-spacing: 2px;
  }

  .brand-features {
    display: flex;
    flex-direction: column;
    gap: 24px;
  }

  .feature-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px 20px;
    background: rgba(255, 255, 255, 0.05);
    border-radius: 12px;
    border: 1px solid rgba(255, 255, 255, 0.1);
    backdrop-filter: blur(10px);
    transition: all 0.3s ease;

    &:hover {
      background: rgba(255, 255, 255, 0.1);
      transform: translateX(8px);
    }

    .feature-icon {
      width: 48px;
      height: 48px;
      background: linear-gradient(135deg, #6366f1, #8b5cf6);
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 22px;
      color: #fff;
    }

    .feature-text {
      h4 {
        font-size: 16px;
        font-weight: 600;
        margin: 0 0 4px;
        color: #fff;
      }

      p {
        font-size: 13px;
        color: rgba(255, 255, 255, 0.6);
        margin: 0;
      }
    }
  }
}

.login-form-wrapper {
  width: 100%;
  max-width: 520px;
}

.login-form-container {
  background: #fff;
  border-radius: 24px;
  padding: 40px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  max-height: 90vh;
  overflow-y: auto;

  .form-header {
    text-align: center;
    margin-bottom: 28px;

    h2 {
      font-size: 28px;
      font-weight: 700;
      color: #1a1a2e;
      margin: 0 0 8px;
    }

    p {
      font-size: 14px;
      color: #6b7280;
      margin: 0;
    }
  }
}

.login-form {
  :deep(.ant-form-item-label > label) {
    font-weight: 500;
    color: #374151;
  }

  .custom-input {
    height: 48px;
    border-radius: 12px;
    border: 2px solid #e5e7eb;
    transition: all 0.3s ease;

    &:hover, &:focus-within {
      border-color: #6366f1;
    }

    :deep(.ant-input) {
      font-size: 15px;
    }

    .input-icon {
      font-size: 18px;
      color: #9ca3af;
    }
  }

  :deep(.ant-input-affix-wrapper-focused) {
    box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
  }
}

.login-btn {
  height: 50px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border: none;
  box-shadow: 0 4px 14px rgba(99, 102, 241, 0.4);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(99, 102, 241, 0.5);
  }

  &:active {
    transform: translateY(0);
  }
}

.form-footer {
  margin-top: 20px;
  text-align: center;

  p {
    font-size: 12px;
    color: #9ca3af;
    margin: 0;

    a {
      color: #6366f1;
      cursor: pointer;

      &:hover {
        text-decoration: underline;
      }
    }
  }
}

.login-copyright {
  text-align: center;
  padding: 20px;
  position: relative;
  z-index: 1;

  p {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.5);
    margin: 0;
  }
}
</style>
