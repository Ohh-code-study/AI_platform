<template>
  <div class="callback-page">
    <div class="callback-card">
      <div class="callback-mark">荣</div>
      <template v-if="!failed">
        <el-icon class="loading-icon" :size="26"><Loading /></el-icon>
        <h2>{{ status }}</h2>
        <p>正在校验一次性授权码，请稍候…</p>
      </template>
      <template v-else>
        <el-icon class="error-icon" :size="28"><CircleClose /></el-icon>
        <h2>{{ status }}</h2>
        <p>授权码可能已过期或已被使用，请重新登录。</p>
        <el-button type="primary" @click="goLogin">重新登录</el-button>
      </template>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { CircleClose, Loading } from '@element-plus/icons-vue'
import { exchangeCode } from '../../api/auth'
import { setTokens } from '../../utils/auth'
import {
  CLIENT_ID,
  LOGIN_ROUTE,
  defaultHome,
  getCallbackUri,
  safeRedirect
} from '../../config/sso'

const route = useRoute()
const router = useRouter()
const status = ref('正在完成登录…')
const failed = ref(false)

onMounted(async () => {
  document.title = '登录回调 - 荣华 CRM'
  const code = String(route.query.code || '')
  const state = route.query.state
  if (!code) {
    failed.value = true
    status.value = '缺少授权码'
    return
  }
  try {
    const data = await exchangeCode({
      code,
      clientId: CLIENT_ID,
      redirectUri: getCallbackUri()
    })
    setTokens(data)
    sessionStorage.removeItem('sso_attempted')
    await router.replace(safeRedirect(state, defaultHome()))
  } catch (error) {
    console.error('[crm-sso] callback failed', error)
    failed.value = true
    status.value = '登录回调失败'
    sessionStorage.removeItem('sso_attempted')
  }
})

function goLogin() {
  router.replace(LOGIN_ROUTE)
}

onUnmounted(() => {
  document.title = '荣华 CRM'
})
</script>

<style scoped>
.callback-page {
  display: grid;
  width: 100%;
  min-height: 100vh;
  place-items: center;
  background:
    radial-gradient(circle at 12% 10%, rgba(56, 189, 248, 0.2), transparent 34%),
    linear-gradient(135deg, #0b1220 0%, #111827 55%, #0f172a 100%);
}

.callback-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: min(420px, calc(100% - 40px));
  padding: 46px 38px;
  border: 1px solid rgba(226, 232, 240, 0.75);
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 30px 80px rgba(2, 6, 23, 0.35);
  text-align: center;
}

.callback-mark {
  display: grid;
  width: 54px;
  height: 54px;
  margin-bottom: 20px;
  place-items: center;
  border-radius: 16px;
  background: linear-gradient(135deg, #3b82f6, #06b6d4);
  box-shadow: 0 14px 30px rgba(37, 99, 235, 0.28);
  color: #fff;
  font-size: 24px;
  font-weight: 700;
}

.loading-icon {
  color: #2563eb;
  animation: spin 1.1s linear infinite;
}

.error-icon {
  color: #ef4444;
}

.callback-card h2 {
  margin: 16px 0 8px;
  color: #0f172a;
  font-size: 20px;
}

.callback-card p {
  margin: 0 0 20px;
  color: #8a99ad;
  font-size: 13px;
  line-height: 1.8;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
