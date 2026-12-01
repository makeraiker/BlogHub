<template>
  <div class="auth-page">
    <!-- Brand panel -->
    <section class="brand-panel">
      <div class="brand-header">
        <span class="brand-mark">B</span>
        <span class="brand-name">BlogHub</span>
      </div>

      <div class="brand-body">
        <h1 class="brand-slogan">让想法<br />随之成形。</h1>
        <p class="brand-desc">
          一个简洁、现代的发布平台，为写作者与开发者打造。
          创作、分享，见证你的影响力不断成长。
        </p>
        <ul class="brand-features">
          <li>随时随地发布内容</li>
          <li>触达更广泛的读者</li>
          <li>追踪你的成长轨迹</li>
        </ul>
      </div>

      <footer class="brand-footer">© 2026 BlogHub. 保留所有权利。</footer>
    </section>

    <!-- Form panel -->
    <section class="form-panel">
      <div class="form-box">
        <header class="form-header">
          <h2>{{ isLogin ? '登录' : '注册账号' }}</h2>
          <p class="form-subtitle">
            {{
              isLogin
                ? '欢迎回来，请输入你的账号信息。'
                : '加入我们，只需片刻即可完成。'
            }}
          </p>
        </header>

        <el-tabs v-model="activeTab" class="auth-tabs" stretch>
          <el-tab-pane label="登录" name="login" />
          <el-tab-pane label="注册" name="register" />
        </el-tabs>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
          @submit.prevent="handleSubmit"
        >
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              clearable
              autocomplete="username"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              show-password
              autocomplete="current-password"
            />
          </el-form-item>

          <el-form-item
            v-if="!isLogin"
            label="确认密码"
            prop="confirmPassword"
          >
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              show-password
              autocomplete="new-password"
            />
          </el-form-item>

          <el-button
            type="primary"
            class="submit-btn"
            size="large"
            :loading="loading"
            native-type="submit"
          >
            {{ isLogin ? '登录' : '注册' }}
          </el-button>
        </el-form>

        <p class="switch-tip">
          <template v-if="isLogin">
            还没有账号？
            <el-link type="primary" :underline="false" @click="activeTab = 'register'">
              立即注册
            </el-link>
          </template>
          <template v-else>
            已有账号？
            <el-link type="primary" :underline="false" @click="activeTab = 'login'">
              去登录
            </el-link>
          </template>
        </p>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import router from '@/router'
import { useUserStore } from '@/stores/user'
import { request } from '@/utils/request'

type Mode = 'login' | 'register'

const activeTab = ref<Mode>('login')
const isLogin = computed(() => activeTab.value === 'login')
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
})

const rules = computed<FormRules>(() => ({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需为 3-20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需为 6-20 个字符', trigger: 'blur' },
  ],
  ...(isLogin.value
    ? {}
    : {
        confirmPassword: [
          { required: true, message: '请再次输入密码', trigger: 'blur' },
          {
            validator: (
              _rule: unknown,
              value: string,
              callback: (error?: Error) => void,
            ) => {
              if (value !== form.password) {
                callback(new Error('两次输入的密码不一致'))
              } else {
                callback()
              }
            },
            trigger: 'blur',
          },
        ],
      }),
}))

watch(activeTab, () => {
  formRef.value?.clearValidate()
})

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    if (isLogin.value) {
      // 后端统一响应：{ statusCode, message, data }，登录成功时 data 即 token 字符串
      const res = await request<string>('/login', {
        body: { username: form.username, password: form.password },
      })
      if (res.statusCode === 200) {
        ElMessage.success('登录成功，欢迎回来！')
        useUserStore().setToken(res.data)
        router.push({ name: 'home' })
      } else {
        ElMessage.error(res.message)
      }
    } else {
      const res = await request('/register', {
        body: { username: form.username, password: form.password },
      })
      if (res.statusCode === 200) {
        ElMessage.success('注册成功，请登录。')
        activeTab.value = 'login'
      } else {
        ElMessage.error(res.message)
      }
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  display: flex;
  min-height: 100vh;
  font-family: 'Inter', 'Helvetica Neue', Arial, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* ---------- Brand panel ---------- */
.brand-panel {
  flex: 0 0 42%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 48px 56px;
  color: #fff;
  background: linear-gradient(160deg, #0b1f3a 0%, #14365c 55%, #1d4e89 100%);
}

.brand-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-mark {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  font-size: 20px;
  font-weight: 700;
  background: rgba(255, 255, 255, 0.14);
}

.brand-name {
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.brand-slogan {
  margin: 0 0 16px;
  font-size: 40px;
  line-height: 1.25;
  font-weight: 700;
}

.brand-desc {
  max-width: 400px;
  font-size: 15px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.75);
}

.brand-features {
  margin: 28px 0 0;
  padding: 0;
  list-style: none;
}

.brand-features li {
  position: relative;
  margin-bottom: 12px;
  padding-left: 22px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
}

.brand-features li::before {
  content: '';
  position: absolute;
  left: 0;
  top: 6px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #5b9bf5;
}

.brand-footer {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.45);
}

/* ---------- Form panel ---------- */
.form-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
  background: #f5f7fa;
}

.form-box {
  width: 100%;
  max-width: 400px;
  padding: 40px 36px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(15, 42, 67, 0.08);
}

.form-header h2 {
  margin: 0 0 6px;
  font-size: 26px;
  font-weight: 700;
  color: #1f2d3d;
}

.form-subtitle {
  margin: 0 0 12px;
  font-size: 14px;
  color: #8492a6;
}

.auth-tabs {
  margin-bottom: 8px;
}

.auth-tabs :deep(.el-tabs__item) {
  font-size: 15px;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
  letter-spacing: 0.3px;
}

.switch-tip {
  margin: 18px 0 0;
  text-align: center;
  font-size: 14px;
  color: #8492a6;
}

/* ---------- Responsive ---------- */
@media (max-width: 860px) {
  .brand-panel {
    display: none;
  }
}
</style>
