<template>
  <div class="login-page">
    <section class="login-hero">
      <div class="hero-brand">
        <div class="hero-mark">荣</div>
        <div>
          <div class="hero-title">荣华企业管理平台</div>
          <div class="hero-subtitle">企业统一身份与权限中心</div>
        </div>
      </div>
      <h1>让企业一次完成<br />开户与能力开通</h1>
      <p class="hero-desc">
        提交企业信息与超管账号，平台运营审核通过后即可登录已开通的应用。
      </p>
      <ul class="hero-points">
        <li><el-icon><OfficeBuilding /></el-icon> 企业租户与组织架构</li>
        <li><el-icon><User /></el-icon> 超级管理员账号</li>
        <li><el-icon><Lock /></el-icon> 应用准入与角色授权</li>
      </ul>
    </section>

    <section class="login-panel">
      <div class="panel-head">
        <h2>企业入驻</h2>
        <p>已提交申请？可在「审核进度」查询结果</p>
      </div>

      <el-tabs v-model="activeTab" class="apply-tabs">
        <el-tab-pane label="申请入驻" name="apply">
          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="apply-form">
            <el-row :gutter="14">
              <el-col :span="12">
                <el-form-item label="租户编码" prop="tenantCode">
                  <el-input v-model="form.tenantCode" maxlength="32" placeholder="全局唯一，登录时识别企业" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="企业名称" prop="tenantName">
                  <el-input v-model="form.tenantName" maxlength="64" placeholder="如 荣华科技有限公司" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系人" prop="contactName">
                  <el-input v-model="form.contactName" maxlength="32" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系电话" prop="contactPhone">
                  <el-input v-model="form.contactPhone" maxlength="20" placeholder="用于审核通知" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="超管登录名" prop="adminUsername">
                  <el-input v-model="form.adminUsername" maxlength="64" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="初始密码" prop="adminPassword">
                  <el-input v-model="form.adminPassword" type="password" show-password autocomplete="new-password" placeholder="至少 6 位" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="根部门名称" prop="deptName">
                  <el-input v-model="form.deptName" maxlength="64" placeholder="默认使用企业名称" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="超管岗位" prop="position">
                  <el-input v-model="form.position" maxlength="64" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-alert
              title="提交后租户与超管账号处于「待审核」状态；审核通过后自动启用。"
              type="info"
              :closable="false"
              show-icon
              style="margin-bottom: 16px"
            />
            <el-button type="primary" class="submit-btn" :loading="submitting" @click="handleApply">
              提交申请
            </el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="审核进度" name="progress">
          <el-form label-position="top" @submit.prevent>
            <el-form-item label="租户编码">
              <el-input v-model="progressCode" placeholder="请输入提交申请时的租户编码" @keyup.enter="handleProgress" />
            </el-form-item>
            <el-button type="primary" class="submit-btn" :loading="progressLoading" @click="handleProgress">
              查询进度
            </el-button>
          </el-form>

          <transition name="fade">
            <div v-if="progress" class="progress-card">
              <div class="progress-head">
                <span class="progress-name">{{ progress.tenantName }}</span>
                <el-tag :type="optionTagType(TENANT_STATUS_OPTIONS, progress.status)">
                  {{ optionLabel(TENANT_STATUS_OPTIONS, progress.status, progress.statusText) }}
                </el-tag>
              </div>
              <div class="progress-code">租户编码：{{ progress.tenantCode }}</div>
              <div class="progress-text">{{ progress.statusText }}</div>
              <div class="progress-time">申请时间：{{ progress.createTime || '-' }}</div>
            </div>
          </transition>
        </el-tab-pane>
      </el-tabs>

      <div class="panel-foot">
        <router-link to="/login">管理端登录</router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, reactive, ref } from 'vue'
import { Lock, OfficeBuilding, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { applyTenant, getApplyProgress } from '../../api/system/tenant'
import { TENANT_STATUS_OPTIONS, optionLabel, optionTagType } from '../../constants'

const activeTab = ref('apply')
const formRef = ref()
const submitting = ref(false)
const progressLoading = ref(false)
const progressCode = ref('')
const progress = ref(null)

function emptyForm() {
  return {
    tenantCode: '',
    tenantName: '',
    contactName: '',
    contactPhone: '',
    adminUsername: '',
    adminPassword: '',
    deptName: '',
    position: '超级管理员'
  }
}

const form = reactive(emptyForm())

const rules = {
  tenantCode: [{ required: true, message: '请输入租户编码', trigger: 'blur' }],
  tenantName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  adminUsername: [{ required: true, message: '请输入超管登录名', trigger: 'blur' }],
  adminPassword: [
    { required: true, message: '请输入初始密码', trigger: 'blur' },
    { min: 6, message: '初始密码至少 6 位', trigger: 'blur' }
  ]
}

async function handleApply() {
  await formRef.value.validate()
  submitting.value = true
  try {
    await applyTenant({
      tenantCode: form.tenantCode.trim(),
      tenantName: form.tenantName.trim(),
      contactName: form.contactName || null,
      contactPhone: form.contactPhone || null,
      adminUsername: form.adminUsername.trim(),
      adminPassword: form.adminPassword,
      deptName: form.deptName || null,
      position: form.position || null
    })
    ElMessage.success('申请已提交，等待平台审核')
    progressCode.value = form.tenantCode.trim()
    activeTab.value = 'progress'
    await handleProgress()
    Object.assign(form, emptyForm())
    formRef.value?.clearValidate()
  } finally {
    submitting.value = false
  }
}

async function handleProgress() {
  if (!progressCode.value.trim()) {
    ElMessage.warning('请输入租户编码')
    return
  }
  progressLoading.value = true
  try {
    progress.value = await getApplyProgress({ tenantCode: progressCode.value.trim() })
  } catch {
    progress.value = null
  } finally {
    progressLoading.value = false
  }
}

onMounted(() => {
  document.title = '企业入驻 - 荣华企业管理平台'
})

onUnmounted(() => {
  document.title = '荣华管理后台'
})
</script>

<style scoped>
.login-page {
  display: grid;
  grid-template-columns: minmax(360px, 0.95fr) minmax(480px, 1.05fr);
  width: 100%;
  min-height: 100vh;
  background:
    radial-gradient(circle at 8% 12%, rgba(56, 189, 248, 0.28), transparent 32%),
    radial-gradient(circle at 92% 88%, rgba(37, 99, 235, 0.22), transparent 34%),
    linear-gradient(135deg, #0b1220 0%, #111827 52%, #0f172a 100%);
  overflow: auto;
}

.login-hero {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 64px 8vw 64px 9vw;
  color: #e2e8f0;
}

.hero-brand {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 54px;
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

.login-hero h1 {
  margin: 0 0 20px;
  color: #f8fafc;
  font-size: 38px;
  line-height: 1.3;
  letter-spacing: -0.6px;
}

.hero-desc {
  max-width: 460px;
  margin: 0 0 30px;
  color: #9fb0c7;
  font-size: 14px;
  line-height: 1.9;
}

.hero-points {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin: 0;
  padding: 0;
  list-style: none;
  color: #c5d0df;
  font-size: 14px;
}

.hero-points li {
  display: flex;
  align-items: center;
  gap: 10px;
}

.hero-points .el-icon {
  color: #38bdf8;
  font-size: 18px;
}

.login-panel {
  align-self: center;
  width: min(560px, calc(100% - 64px));
  margin: 48px auto;
  padding: 34px 36px 26px;
  border: 1px solid rgba(226, 232, 240, 0.75);
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.97);
  box-shadow: 0 30px 80px rgba(2, 6, 23, 0.35);
  backdrop-filter: blur(16px);
}

.panel-head h2 {
  margin: 0;
  color: #0f172a;
  font-size: 26px;
  letter-spacing: -0.4px;
}

.panel-head p {
  margin: 8px 0 20px;
  color: #8a99ad;
  font-size: 13px;
}

.apply-tabs :deep(.el-tabs__item) {
  font-size: 14px;
  font-weight: 600;
}

.apply-form :deep(.el-form-item__label) {
  padding-bottom: 4px;
  color: #52637a;
  font-size: 12px;
  font-weight: 600;
}

.submit-btn {
  width: 100%;
  height: 42px;
  margin-top: 4px;
  font-size: 15px;
}

.progress-card {
  margin-top: 18px;
  padding: 18px 20px;
  border: 1px solid #dbeafe;
  border-radius: 14px;
  background: linear-gradient(180deg, #f8fbff 0%, #f1f7ff 100%);
}

.progress-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.progress-name {
  color: #172033;
  font-size: 16px;
  font-weight: 650;
}

.progress-code,
.progress-time {
  margin-top: 10px;
  color: #8a99ad;
  font-size: 12px;
}

.progress-text {
  margin-top: 12px;
  color: #2563eb;
  font-size: 14px;
  font-weight: 600;
}

.panel-foot {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #edf1f6;
  text-align: center;
}

.panel-foot a {
  color: #64748b;
  font-size: 12px;
  text-decoration: none;
}

.panel-foot a:hover {
  color: #2563eb;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.22s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 980px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .login-hero {
    display: none;
  }

  .login-panel {
    width: min(560px, calc(100% - 32px));
    margin: 32px auto;
  }
}
</style>
