<template>
  <div class="auth-page">
    <section class="brand-panel" aria-labelledby="auth-brand-title">
      <RouterLink class="brand-header" to="/home" aria-label="返回 BlogHub 首页">
        <span class="brand-mark" aria-hidden="true" />
        <span class="brand-name">BlogHub</span>
      </RouterLink>

      <div class="brand-body">
        <p class="brand-kicker">技术写作与阅读</p>
        <h1 id="auth-brand-title" class="brand-slogan">面向开发者的<br />技术写作博客</h1>
        <p class="brand-desc">记录软件开发中的实践与问题，把经验整理成别人能够读懂、检索和继续讨论的文章。</p>
        <ul class="brand-features">
          <li><span>01</span><span>使用 Markdown 组织技术内容</span></li>
          <li><span>02</span><span>按分类与标签整理文章</span></li>
          <li><span>03</span><span>保存草稿，继续未完成的写作</span></li>
        </ul>
      </div>

      <footer class="brand-footer">© 2026 BlogHub</footer>
    </section>

    <main id="main-content" class="form-panel">
      <div class="form-box">
        <RouterLink class="back-home" to="/home"><el-icon><ArrowLeft /></el-icon><span>返回首页</span></RouterLink>
        <Transition name="form-copy" mode="out-in">
          <header :key="activeTab" class="form-header">
            <p class="form-kicker">{{ isLogin ? '欢迎回来' : '加入 BlogHub' }}</p>
            <h2>{{ isLogin ? '登录你的账号' : '创建写作账号' }}</h2>
            <p class="form-subtitle">
              {{ isLogin ? '继续阅读、写作和管理你的文章。' : '注册后即可保存草稿并发布文章。' }}
            </p>
          </header>
        </Transition>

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
            <el-input v-model="form.username" placeholder="请输入用户名" clearable autocomplete="username" />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              show-password
              :autocomplete="isLogin ? 'current-password' : 'new-password'"
            />
          </el-form-item>

          <el-form-item v-if="!isLogin" label="确认密码" prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              show-password
              autocomplete="new-password"
            />
          </el-form-item>

          <el-button type="primary" class="submit-btn" size="large" :loading="loading" native-type="submit">
            {{ isLogin ? '登录 BlogHub' : '创建账号' }}
          </el-button>
        </el-form>

        <p class="switch-tip">
          <span>{{ isLogin ? '还没有账号？' : '已有账号？' }}</span>
          <el-link type="primary" :underline="false" @click="activeTab = isLogin ? 'register' : 'login'">
            {{ isLogin ? '创建账号' : '前往登录' }}
          </el-link>
        </p>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, reactive, ref, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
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
              if (value !== form.password) callback(new Error('两次输入的密码不一致'))
              else callback()
            },
            trigger: 'blur',
          },
        ],
      }),
}))

watch(activeTab, async () => {
  await nextTick()
  formRef.value?.clearValidate()
})

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    if (isLogin.value) {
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
  display: grid;
  grid-template-columns: minmax(400px, 0.9fr) 1.1fr;
  min-height: 100svh;
}

.brand-panel {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 48px 56px;
  color: var(--p-inv-ink);
  background: var(--p-inv-bg);
}

.brand-header {
  display: inline-flex;
  align-items: center;
  align-self: flex-start;
  gap: 12px;
  min-height: 44px;
}

.brand-mark {
  position: relative;
  width: 36px;
  height: 36px;
  border: 1px solid rgba(223, 222, 219, 0.32);
  border-radius: 50%;
}

.brand-mark::before {
  content: '';
  position: absolute;
  inset: 7px;
  border: 2px solid var(--p-inv-ink);
  border-right-color: transparent;
  border-bottom-color: transparent;
  border-radius: 50%;
  transform: rotate(45deg);
}

.brand-name {
  font-size: 22px;
  font-weight: 500;
  letter-spacing: -0.035em;
}

.brand-body {
  max-width: 520px;
  padding-block: 64px;
}

.brand-kicker,
.form-kicker {
  margin-bottom: 16px;
  font-size: 13px;
  font-weight: 500;
}

.brand-kicker {
  color: var(--p-inv-muted);
}

.brand-slogan {
  color: var(--p-inv-ink);
  font-size: clamp(40px, 4vw, 58px);
  line-height: 1.16;
}

.brand-desc {
  max-width: 36em;
  margin-top: 24px;
  color: var(--p-inv-muted);
  font-size: 16px;
  line-height: 1.85;
}

.brand-features {
  margin-top: 40px;
  padding: 0;
  list-style: none;
}

.brand-features li {
  display: flex;
  gap: 20px;
  padding-block: 16px;
  color: var(--p-inv-ink);
  border-top: 1px solid rgba(223, 222, 219, 0.16);
  font-size: 14px;
}

.brand-features li span:first-child {
  color: var(--p-inv-muted);
  font-variant-numeric: tabular-nums;
}

.brand-footer {
  color: var(--p-inv-muted);
  font-size: 13px;
}

.form-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px var(--gut);
}

.form-box {
  width: min(100%, 440px);
  padding: 36px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.back-home {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-height: 44px;
  margin-bottom: 20px;
  color: var(--color-muted);
  font-size: 14px;
}

.back-home:hover {
  color: var(--p-action);
}

.form-kicker {
  margin-bottom: 8px;
  color: var(--p-action);
}

.form-header h2 {
  font-size: 32px;
  line-height: 1.25;
}

.form-subtitle {
  margin-top: 8px;
  color: var(--color-muted);
  font-size: 14px;
}

.auth-tabs {
  margin-block: 20px 12px;
}

.auth-tabs :deep(.el-tabs__item) {
  min-height: 44px;
  font-size: 15px;
}

.auth-tabs :deep(.el-tabs__active-bar) {
  background: var(--p-action);
}

.form-box :deep(.el-form-item__label) {
  color: var(--p-ink);
  font-size: 14px;
  font-weight: 500;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
}

.switch-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-top: 20px;
  color: var(--color-muted);
  font-size: 14px;
}

.form-copy-enter-active,
.form-copy-leave-active {
  transition:
    opacity 180ms var(--ease),
    transform 180ms var(--ease);
}

.form-copy-enter-from { opacity: 0; transform: translateY(6px); }
.form-copy-leave-to { opacity: 0; transform: translateY(-6px); }

@media (max-width: 900px) {
  .auth-page {
    grid-template-columns: 1fr;
  }

  .brand-panel {
    padding: 20px var(--gut);
  }

  .brand-body,
  .brand-footer {
    display: none;
  }

  .form-panel {
    min-height: calc(100svh - 84px);
    padding-block: 32px;
  }
}

@media (max-width: 639px) {
  .form-panel {
    padding: 24px;
  }

  .form-box {
    padding: 24px 20px;
  }

  .form-header h2 {
    font-size: 28px;
  }
}
</style>
