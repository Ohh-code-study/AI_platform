<template>
  <div class="workbench-page">
    <header class="workbench-header">
      <div class="brand">
        <div class="brand-mark">荣</div>
        <div>
          <div class="brand-title">荣华企业工作台</div>
          <div class="brand-subtitle">Business Workbench · {{ REALM }} 域</div>
        </div>
      </div>
      <div class="header-right">
        <el-tag type="success" effect="light">已登录</el-tag>
        <el-button link type="primary" @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <main class="workbench-main">
      <section class="welcome-card">
        <div class="welcome-eyebrow">WORKBENCH</div>
        <h1>欢迎回来，{{ user.username || '企业用户' }}</h1>
        <p>
          这是企业工作台演示页（B 域）。同一登录域内的应用可共享 SID 免登；
          跨域访问平台 <code>/api/**</code> 会被网关 403 拦截。
        </p>
        <div class="meta-grid">
          <div class="meta-item">
            <span class="meta-label">登录域</span>
            <span class="meta-value">{{ user.realm || REALM }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">用户 ID</span>
            <span class="meta-value mono">{{ user.userId || '-' }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">租户 ID</span>
            <span class="meta-value mono">{{ user.tenantId || '-' }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">客户端</span>
            <span class="meta-value mono">{{ user.aud || '-' }}</span>
          </div>
        </div>
      </section>

      <section class="note-card">
        <div class="note-title">这里能演示什么</div>
        <ul>
          <li>已登录：本地有 B 域 accessToken，页面不再跳登录。</li>
          <li>同域免登：5173/5175 两个 PLATFORM 应用共享 <code>SID_PLATFORM</code>。</li>
          <li>跨域重登：5173 登录后打开 5174 B 工作台，需要重新登录。</li>
          <li>权限边界：B 票不能调平台 <code>/api/org/**</code>，网关返回 403。</li>
        </ul>
      </section>
    </main>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { logout } from '../../api/auth'
import { clearTokens, decodeToken, getAccessToken } from '../../utils/auth'
import { LOGIN_PATH, REALM } from '../../config/sso'

const user = ref({})

onMounted(() => {
  document.title = '企业工作台 - 荣华企业管理平台'
  user.value = decodeToken(getAccessToken()) || {}
})

async function handleLogout() {
  try {
    await logout({ realm: REALM })
  } catch {
    // 即使网关/业务异常，本地也要退出
  }
  clearTokens()
  sessionStorage.removeItem('sso_attempted')
  ElMessage.success('已退出当前登录域')
  window.location.href = LOGIN_PATH
}
</script>

<style scoped>
.workbench-page {
  min-height: 100vh;
  background:
    radial-gradient(circle at 92% 4%, rgba(37, 99, 235, 0.08), transparent 26%),
    #f4f7fb;
}

.workbench-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 84px;
  padding: 0 34px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.9);
  background: rgba(255, 255, 255, 0.94);
  backdrop-filter: blur(14px);
}

.brand {
  display: flex;
  align-items: center;
  gap: 13px;
}

.brand-mark {
  display: grid;
  width: 44px;
  height: 44px;
  place-items: center;
  border-radius: 13px;
  background: linear-gradient(135deg, #3b82f6, #06b6d4);
  box-shadow: 0 10px 24px rgba(37, 99, 235, 0.28);
  color: #fff;
  font-size: 20px;
  font-weight: 700;
}

.brand-title {
  color: #0f172a;
  font-size: 17px;
  font-weight: 650;
}

.brand-subtitle {
  margin-top: 4px;
  color: #8a99ad;
  font-size: 11px;
  letter-spacing: 0.4px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.workbench-main {
  width: min(1080px, calc(100% - 48px));
  margin: 0 auto;
  padding: 34px 0 60px;
}

.welcome-card,
.note-card {
  padding: 30px 32px;
  border: 1px solid rgba(226, 232, 240, 0.92);
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 12px 34px rgba(15, 23, 42, 0.05);
}

.note-card {
  margin-top: 20px;
}

.welcome-eyebrow {
  color: #2563eb;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 1.6px;
}

.welcome-card h1 {
  margin: 10px 0 12px;
  color: #0f172a;
  font-size: 30px;
  letter-spacing: -0.5px;
}

.welcome-card p {
  max-width: 760px;
  margin: 0;
  color: #64748b;
  font-size: 14px;
  line-height: 1.9;
}

.meta-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-top: 26px;
}

.meta-item {
  padding: 14px 16px;
  border: 1px solid #edf1f6;
  border-radius: 12px;
  background: #fafcff;
}

.meta-label {
  display: block;
  color: #94a3b8;
  font-size: 11px;
}

.meta-value {
  display: block;
  margin-top: 7px;
  color: #1e293b;
  font-size: 14px;
  font-weight: 600;
  word-break: break-all;
}

.mono {
  font-family: Consolas, "Courier New", monospace;
  font-size: 12px;
}

.note-title {
  color: #172033;
  font-size: 15px;
  font-weight: 650;
}

.note-card ul {
  margin: 14px 0 0;
  padding-left: 20px;
  color: #64748b;
  font-size: 13px;
  line-height: 2;
}

code {
  padding: 1px 5px;
  border-radius: 5px;
  background: #f1f5f9;
  color: #2563eb;
  font-family: Consolas, "Courier New", monospace;
  font-size: 12px;
}

@media (max-width: 860px) {
  .meta-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
