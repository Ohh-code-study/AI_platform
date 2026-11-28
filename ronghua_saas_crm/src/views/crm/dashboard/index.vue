<template>
  <div class="crm-page">
    <section class="hero-card">
      <div>
        <div class="eyebrow">CRM WORKBENCH</div>
        <h1>{{ greeting }}，{{ username }}</h1>
        <p>当前租户：{{ tenantId }} · 数据范围：{{ scopeLabel }}</p>
      </div>
      <el-tag type="success" effect="plain" size="large">B 域 · CRM</el-tag>
    </section>

    <el-row :gutter="16" class="stat-row">
      <el-col v-for="card in cards" :key="card.key" :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value">{{ summary[card.key] ?? 0 }}</div>
          <div class="stat-note">{{ card.note }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :md="15">
        <el-card shadow="never" class="panel-card">
          <template #header>销售闭环</template>
          <el-steps :active="2" align-center>
            <el-step title="线索" description="获客 / 指派 / 转化" />
            <el-step title="商机" description="选品 / 报价 / 赢单" />
            <el-step title="合同" description="生效生成订单" />
            <el-step title="回款" description="计划 / 登记 / 逾期" />
          </el-steps>
          <el-alert
            type="info"
            :closable="false"
            show-icon
            style="margin-top: 22px"
            title="当前为 CRM 接入骨架：登录、菜单、权限、租户与数据范围已经打通，业务页面按模块继续补。"
          />
        </el-card>
      </el-col>
      <el-col :md="9">
        <el-card shadow="never" class="panel-card">
          <template #header>我的权限</template>
          <div class="code-list">
            <el-tag
              v-for="code in permissionStore.codes.slice(0, 18)"
              :key="code"
              type="info"
              effect="plain"
            >
              {{ code }}
            </el-tag>
          </div>
          <div class="muted">共 {{ permissionStore.codes.length }} 个权限码</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { getDashboardSummary } from '../../../api/dashboard'
import { getCrmProfile } from '../../../api/portal'
import { permissionStore } from '../../../store/permission'
import { decodeToken, getAccessToken } from '../../../utils/auth'

const summary = reactive({
  leadCount: 0,
  opportunityCount: 0,
  contractCount: 0,
  paymentAmount: 0
})
const profile = ref({})
const loading = ref(false)

const username = computed(
  () => profile.value.username || decodeToken(getAccessToken())?.username || 'CRM 用户'
)
const tenantId = computed(() => profile.value.tenantId ?? '-')
const scopeLabel = computed(() => {
  const map = { 1: '全部', 2: '本部门', 3: '本部门及以下', 4: '仅本人' }
  return map[profile.value.dataScope] || '仅本人'
})
const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 12) return '上午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const cards = [
  { key: 'leadCount', label: '我的线索', note: '待跟进线索数' },
  { key: 'opportunityCount', label: '进行中商机', note: '未结案商机' },
  { key: 'contractCount', label: '合同数', note: '已签署合同' },
  { key: 'paymentAmount', label: '回款金额', note: '累计已回款' }
]

onMounted(async () => {
  document.title = '工作台 - 荣华 CRM'
  loading.value = true
  try {
    const [summaryData, profileData] = await Promise.all([
      getDashboardSummary(),
      getCrmProfile()
    ])
    Object.assign(summary, summaryData || {})
    profile.value = profileData || {}
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.crm-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.hero-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28px 30px;
  border: 1px solid #dbe7ff;
  border-radius: 18px;
  background:
    radial-gradient(circle at 92% 16%, rgba(56, 189, 248, 0.24), transparent 32%),
    linear-gradient(120deg, #eff6ff, #ffffff 62%);
}

.eyebrow {
  color: #2563eb;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 1.6px;
}

.hero-card h1 {
  margin: 8px 0 6px;
  color: #0f172a;
  font-size: 26px;
}

.hero-card p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  border-radius: 14px;
}

.stat-label {
  color: #64748b;
  font-size: 13px;
}

.stat-value {
  margin: 10px 0 4px;
  color: #0f172a;
  font-size: 30px;
  font-weight: 700;
}

.stat-note {
  color: #94a3b8;
  font-size: 11px;
}

.panel-card {
  height: 100%;
  border-radius: 14px;
}

.code-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  max-height: 230px;
  overflow: auto;
}

.muted {
  margin-top: 12px;
  color: #94a3b8;
  font-size: 12px;
}
</style>
