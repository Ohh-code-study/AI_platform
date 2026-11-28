<template>
  <div class="login-page">
    <section class="login-hero">
      <div class="hero-brand">
        <div class="hero-mark">荣</div>
        <div>
          <div class="hero-title">荣华企业管理平台</div>
          <div class="hero-subtitle">统一身份 · 应用准入 · 权限中心</div>
        </div>
      </div>

      <div class="hero-copy">
        <div class="hero-eyebrow">{{ B_MODE ? 'BUSINESS WORKBENCH' : 'PLATFORM CONSOLE' }}</div>
        <h1>{{ B_MODE ? '企业工作台' : '平台运营台' }}</h1>
        <p>
          {{ B_MODE
            ? '使用企业超管账号登录；同一企业域内的应用可免登，跨域需重新登录。'
            : '使用平台运营账号登录；登录后可管理租户、应用、权限与日志。' }}
        </p>
      </div>

      <div class="hero-realm">
        <span class="realm-dot"></span>
        当前登录域：{{ REALM }}
      </div>
    </section>

    <section class="login-panel">
      <div class="panel-head">
        <h2>{{ APP_NAME }}</h2>
        <p>{{ B_MODE ? '企业账号登录' : '平台运营账号登录' }}</p>
      </div>

      <el-alert
        v-if="ssoError"
        title="上次登录失败，请重新输入账号密码。"
        type="error"
        :closable="false"
        show-icon
        style="margin-bottom: 16px"
      />

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="登录名" prop="username">
          <el-input
            v-model="form.username"
            size="large"
            clearable
            autocomplete="username"
            placeholder="请输入登录名"
            :prefix-icon="User"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            size="large"
            type="password"
            show-password
            autocomplete="current-password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-button
          type="primary"
          size="large"
          class="submit-btn"
          :loading="loading"
          @click="handleLogin"
        >
          登录
        </el-button>
      </el-form>

      <div class="panel-foot">
        <router-link v-if="!B_MODE" :to="APPLY_PATH">企业申请入驻</router-link>
        <span v-else>企业工作台 · {{ REALM }} 域</span>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { Lock, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { login } from '../../api/auth'
import { setTokens } from '../../utils/auth'
import {
  APP_NAME,
  APPLY_PATH,
  B_MODE,
  CLIENT_ID,
  REALM,
  buildSsoUrlWith,
  defaultHome,
  getCallbackUri
} from '../../config/sso'

const route = useRoute()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入登录名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const ssoError = computed(() => route.query.error === '1')
const clientId = computed(() => String(route.query.clientId || CLIENT_ID))
const redirectUri = computed(() => String(route.query.redirectUri || getCallbackUri()))
const state = computed(() =>
  String(route.query.state || route.query.redirect || defaultHome())
)

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = await login({
      username: form.username.trim(),
      password: form.password,
      clientId: clientId.value,
      realm: REALM
    })
    // 登录接口会 Set-Cookie（SID_{realm}）；这里再保留一份 Token 便于调试
    if (data?.accessToken) {
      setTokens(data)
    }
    sessionStorage.removeItem('sso_attempted')
    ElMessage.success('登录成功，正在进入系统')
    // 必须整页跳回认证域，浏览器才会带上 SID Cookie 并跟随 302
    window.location.href = buildSsoUrlWith(
      clientId.value,
      redirectUri.value,
      state.value
    )
  } catch {
    // request.js 已统一提示错误
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  document.title = `${B_MODE ? '企业工作台' : '管理端登录'} - 荣华企业管理平台`
})

onUnmounted(() => {
  document.title = '荣华管理后台'
})
</script>

<style scoped>
.login-page {
  display: grid;
  grid-template-columns: minmax(380px, 1fr) minmax(460px, 0.9fr);
  width: 100%;
  min-height: 100vh;
  overflow: auto;
  background:
    radial-gradient(circle at 10% 10%, rgba(56, 189, 248, 0.24), transparent 34%),
    radial-gradient(circle at 90% 90%, rgba(37, 99, 235, 0.2), transparent 36%),
    linear-gradient(135deg, #0b1220 0%, #111827 55%, #0f172a 100%);
}

.login-hero {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 64px 8vw 56px 9vw;
  color: #e2e8f0;
}

.hero-brand {
  display: flex;
  align-items: center;
  gap: 14px;
}

.hero-mark {
  display: grid;
  width: 52px;
  height: 52px;
  place-items: center;
  border-radius: 16px;
  background: linear-gradient(135deg, #3b82f6, #06b6d4);
  box-shadow: 0 14px 32px rgba(37, 99, 235, 0.35);
  color: #fff;
  font-size: 24px;
  font-weight: 700;
}

.hero-title {
  color: #f8fafc;
  font-size: 19px;
  font-weight: 650;
  letter-spacing: 0.3px;
}

.hero-subtitle {
  margin-top: 5px;
  color: #7c8ca3;
  font-size: 12px;
}

.hero-copy {
  max-width: 520px;
}

.hero-eyebrow {
  margin-bottom: 14px;
  color: #38bdf8;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2px;
}

.hero-copy h1 {
  margin: 0 0 18px;
  color: #f8fafc;
  font-size: 42px;
  letter-spacing: -0.8px;
}

.hero-copy p {
  margin: 0;
  color: #9fb0c7;
  font-size: 14px;
  line-height: 1.9;
}

.hero-realm {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  width: fit-content;
  padding: 8px 14px;
  border: 1px solid rgba(148, 163, 184, 0.22);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.04);
  color: #c5d0df;
  font-size: 12px;
}

.realm-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #22c55e;
  box-shadow: 0 0 0 4px rgba(34, 197, 94, 0.12);
}

.login-panel {
  align-self: center;
  width: min(460px, calc(100% - 56px));
  margin: 48px auto;
  padding: 38px 40px 28px;
  border: 1px solid rgba(226, 232, 240, 0.78);
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 30px 80px rgba(2, 6, 23, 0.35);
  backdrop-filter: blur(16px);
}

.panel-head h2 {
  margin: 0;
  color: #0f172a;
  font-size: 25px;
  letter-spacing: -0.4px;
}

.panel-head p {
  margin: 8px 0 26px;
  color: #8a99ad;
  font-size: 13px;
}

.login-panel :deep(.el-form-item__label) {
  padding-bottom: 5px;
  color: #52637a;
  font-size: 12px;
  font-weight: 600;
}

.submit-btn {
  width: 100%;
  height: 44px;
  margin-top: 8px;
  font-size: 15px;
}

.panel-foot {
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px solid #edf1f6;
  text-align: center;
  color: #94a3b8;
  font-size: 12px;
}

.panel-foot a {
  color: #2563eb;
  text-decoration: none;
}

.panel-foot a:hover {
  text-decoration: underline;
}

@media (max-width: 980px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .login-hero {
    display: none;
  }

  .login-panel {
    width: min(460px, calc(100% - 32px));
    margin: 32px auto;
  }
}
</style>
