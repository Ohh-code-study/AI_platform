<template>
  <div class="login-page">
    <section class="login-hero">
      <div class="hero-brand">
        <div class="hero-mark">HR</div>
        <div>
          <div class="hero-title">荣华 HR</div>
          <div class="hero-subtitle">人力资源一体化管理</div>
        </div>
      </div>

      <div class="hero-copy">
        <div class="hero-eyebrow">HUMAN RESOURCES</div>
        <h1>让组织与人，<br />更有序地成长。</h1>
        <p>
          统一维护组织架构、员工档案、考勤假期与招聘全流程。
          与平台共享 B 域会话，一次登录即可进入 HR 工作台。
        </p>

        <div class="hero-features">
          <div class="feature-item" v-for="item in features" :key="item.title">
            <div class="feature-icon">
              <el-icon><component :is="item.icon" /></el-icon>
            </div>
            <div>
              <div class="feature-title">{{ item.title }}</div>
              <div class="feature-desc">{{ item.desc }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="hero-realm">
        <span class="realm-dot"></span>
        当前登录域：{{ REALM }}
        <span class="realm-divider"></span>
        租户：test1
      </div>
    </section>

    <section class="login-panel">
      <div class="panel-head">
        <div class="panel-eyebrow">HR 人力资源</div>
        <h2>欢迎登录</h2>
        <p>使用企业账号进入 HR 工作台</p>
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
          登录 HR 工作台
        </el-button>
      </el-form>

      <div class="panel-foot">
        <span class="foot-dot"></span>
        HR 工作台 · {{ REALM }} 域安全登录
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import {
  Lock,
  User,
  OfficeBuilding,
  Grid,
  UserFilled,
  Clock,
  Lock as LockIcon
} from '@element-plus/icons-vue'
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

const features = [
  { title: '组织架构', desc: '部门 / 岗位 / 职级', icon: OfficeBuilding },
  { title: '员工档案', desc: '入职 / 异动 / 离职', icon: UserFilled },
  { title: '考勤假期', desc: '打卡 / 请假 / 余额', icon: Clock },
  { title: '招聘闭环', desc: '需求 / 面试 / Offer', icon: LockIcon }
]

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
    ElMessage.success('登录成功，正在进入 HR 工作台')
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
  document.title = `${APP_NAME} · 登录`
})

onUnmounted(() => {
  document.title = APP_NAME
})
</script>

<style scoped>
.login-page {
  display: grid;
  grid-template-columns: minmax(400px, 1.05fr) minmax(440px, 0.95fr);
  width: 100%;
  min-height: 100vh;
  overflow: auto;
  background:
    radial-gradient(circle at 12% 8%, rgba(56, 189, 248, 0.2), transparent 34%),
    radial-gradient(circle at 88% 92%, rgba(37, 99, 235, 0.22), transparent 38%),
    linear-gradient(135deg, #0b1220 0%, #111827 55%, #0f172a 100%);
}

.login-hero {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 56px 6vw 48px 7vw;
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
  font-size: 26px;
  font-weight: 700;
  line-height: 1;
}

.hero-title {
  color: #f8fafc;
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.3px;
}

.hero-subtitle {
  margin-top: 5px;
  color: #7c8ca3;
  font-size: 12px;
}

.hero-copy {
  max-width: 540px;
  padding: 40px 0;
}

.hero-copy h1 {
  margin: 0 0 20px;
  color: #f8fafc;
  font-size: 44px;
  font-weight: 650;
  line-height: 1.28;
  letter-spacing: -1px;
}

.hero-copy > p {
  margin: 0;
  color: #94a3b8;
  font-size: 14px;
  line-height: 1.95;
}

.hero-eyebrow {
  margin-bottom: 16px;
  color: #38bdf8;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2.4px;
}

.hero-features {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-top: 34px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border: 1px solid rgba(148, 163, 184, 0.16);
  border-radius: 14px;
  background: rgba(15, 23, 42, 0.45);
  backdrop-filter: blur(6px);
}

.feature-icon {
  display: grid;
  width: 34px;
  height: 34px;
  flex: 0 0 34px;
  place-items: center;
  border-radius: 10px;
  background: rgba(56, 189, 248, 0.12);
  color: #38bdf8;
  font-size: 17px;
}

.feature-title {
  color: #e2e8f0;
  font-size: 13px;
  font-weight: 600;
}

.feature-desc {
  margin-top: 3px;
  color: #7c8ca3;
  font-size: 11px;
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

.realm-divider {
  width: 1px;
  height: 12px;
  margin: 0 2px;
  background: rgba(148, 163, 184, 0.3);
}

.login-panel {
  display: flex;
  flex-direction: column;
  justify-content: center;
  width: min(440px, 90%);
  margin: 7vh auto;
  padding: 42px 38px 34px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 30px 80px rgba(2, 6, 23, 0.35);
}

.panel-eyebrow {
  display: inline-block;
  margin-bottom: 10px;
  padding: 4px 10px;
  border-radius: 999px;
  background: #eff6ff;
  color: #2563eb;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.4px;
}

.panel-head h2 {
  margin: 0 0 8px;
  color: #0f172a;
  font-size: 26px;
  font-weight: 650;
}

.panel-head p {
  margin: 0 0 26px;
  color: #8a99ad;
  font-size: 13px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  margin-top: 8px;
  font-size: 15px;
  letter-spacing: 0.5px;
}

.panel-foot {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 7px;
  margin-top: 24px;
  color: #94a3b8;
  font-size: 12px;
}

.foot-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #22c55e;
}

@media (max-width: 1080px) {
  .hero-copy h1 {
    font-size: 38px;
  }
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
