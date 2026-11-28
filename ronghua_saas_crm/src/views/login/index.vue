<template>
  <div class="login-page">
    <section class="login-hero">
      <div class="hero-brand">
        <div class="hero-mark">CRM</div>
        <div>
          <div class="hero-title">荣华 CRM</div>
          <div class="hero-subtitle">线索 · 客户 · 商机 · 合同 · 回款</div>
        </div>
      </div>

      <div class="hero-copy">
        <div class="hero-eyebrow">BUSINESS CRM</div>
        <h1>企业销售管理</h1>
        <p>使用企业账号登录；CRM 与工作台共用 B 域会话，不另建一套认证。</p>
      </div>

      <div class="hero-realm">
        <span class="realm-dot"></span>
        当前登录域：{{ REALM }}
      </div>
    </section>

    <section class="login-panel">
      <div class="panel-head">
        <h2>{{ APP_NAME }}</h2>
        <p>企业账号登录</p>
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
            placeholder="请输入企业账号"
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
        <span>企业 CRM · {{ REALM }} 域</span>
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
    if (data?.accessToken) {
      setTokens(data)
    }
    sessionStorage.removeItem('sso_attempted')
    ElMessage.success('登录成功，正在进入 CRM')
    // 整页跳转认证域，带 SID_B Cookie 换取一次性 code
    window.location.href = buildSsoUrlWith(
      clientId.value,
      redirectUri.value,
      state.value
    )
  } catch {
    // request.js 已统一提示
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  document.title = 'CRM 登录 - 荣华 CRM'
})

onUnmounted(() => {
  document.title = '荣华 CRM'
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
  width: 56px;
  height: 56px;
  place-items: center;
  border-radius: 16px;
  background: linear-gradient(135deg, #2563eb, #06b6d4);
  box-shadow: 0 14px 32px rgba(37, 99, 235, 0.35);
  color: #fff;
  font-size: 17px;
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

.hero-copy h1 {
  margin: 0 0 18px;
  color: #f8fafc;
  font-size: 42px;
  font-weight: 650;
  letter-spacing: -1px;
}

.hero-copy p {
  margin: 0;
  color: #94a3b8;
  font-size: 14px;
  line-height: 2;
}

.hero-eyebrow {
  margin-bottom: 14px;
  color: #38bdf8;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2px;
}

.hero-realm {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  width: fit-content;
  padding: 8px 14px;
  border: 1px solid rgba(148, 163, 184, 0.22);
  border-radius: 999px;
  color: #aebed2;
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
  display: flex;
  flex-direction: column;
  justify-content: center;
  width: min(460px, 90%);
  margin: 7vh auto;
  padding: 40px 38px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 30px 80px rgba(2, 6, 23, 0.35);
}

.panel-head h2 {
  margin: 0 0 6px;
  color: #0f172a;
  font-size: 23px;
}

.panel-head p {
  margin: 0 0 26px;
  color: #8a99ad;
  font-size: 13px;
}

.submit-btn {
  width: 100%;
  margin-top: 6px;
}

.panel-foot {
  margin-top: 22px;
  color: #94a3b8;
  font-size: 12px;
  text-align: center;
}

@media (max-width: 960px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .login-hero {
    display: none;
  }
}
</style>
