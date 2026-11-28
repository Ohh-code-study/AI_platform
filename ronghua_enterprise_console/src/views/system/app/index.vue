<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="租户">
          <TenantSelect v-model="queryForm.tenantId" placeholder="全部租户" style="width: 220px" />
        </el-form-item>
        <el-form-item label="关键字">
          <el-input
            v-model="queryForm.keyword"
            clearable
            placeholder="应用名称 / 应用标识"
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="应用类型">
          <el-select v-model="queryForm.appType" clearable placeholder="全部类型" style="width: 145px">
            <el-option
              v-for="item in APP_TYPE_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 140px">
            <el-option
              v-for="item in ENABLE_STATUS_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">应用列表<small>登记平台可开通入口，系统自动生成 app_key / app_secret</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增应用</el-button>
      </div>

      <el-alert
        title="推荐先创建平台级应用（租户留空），再通过「租户应用授权」或「租户入住」给企业开通。"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 8px"
      />
      <div class="muted-text" style="margin-bottom: 14px">
        day3 的 SSO 登录客户端以 <span class="mono-text">application.yml → auth.sso.clients</span> 为准；
        本页维护应用目录与准入关系。
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="150" show-overflow-tooltip />
        <el-table-column label="租户" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column prop="appName" label="应用名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="appKey" label="应用标识" min-width="230" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="mono-text">{{ row.appKey }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="appType" label="类型" width="105">
          <template #default="{ row }">{{ optionLabel(APP_TYPE_OPTIONS, row.appType) }}</template>
        </el-table-column>
        <el-table-column prop="redirectUri" label="回调地址" min-width="220" show-overflow-tooltip />
        <el-table-column prop="grantTypes" label="授权模式" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ joinOptionLabels(GRANT_TYPE_OPTIONS, row.grantTypes) }}</template>
        </el-table-column>
        <el-table-column prop="scopes" label="授权范围" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ joinOptionLabels(SCOPE_OPTIONS, row.scopes) }}</template>
        </el-table-column>
        <el-table-column label="令牌有效期" width="180">
          <template #default="{ row }">{{ formatTtl(row.accessTokenTtl) }} / {{ formatTtl(row.refreshTokenTtl) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(ENABLE_STATUS_OPTIONS, row.status)">
              {{ optionLabel(ENABLE_STATUS_OPTIONS, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </section>
  </div>

  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑应用' : '新增应用'"
    width="820px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="118px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="归属租户" prop="tenantId">
            <TenantSelect v-model="form.tenantId" placeholder="留空表示平台级应用" />
            <div class="muted-text">推荐留空，创建后在「租户应用授权」或入住时开通；选择租户只是顺带开通。</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="应用类型" prop="appType">
            <el-select v-model="form.appType" style="width: 100%">
              <el-option
                v-for="item in APP_TYPE_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="应用名称" prop="appName">
            <el-input v-model="form.appName" maxlength="64" placeholder="如 租户工作台" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option
                v-for="item in ENABLE_STATUS_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
            <div class="muted-text">新建后默认启用，停用请保存后编辑。</div>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="回调地址" prop="redirectUri">
            <el-input
              v-model="form.redirectUri"
              type="textarea"
              :rows="2"
              maxlength="512"
              placeholder="多个地址使用英文逗号分隔，如 http://localhost:5173/admin/sso/callback"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="授权模式" prop="grantTypes">
            <el-select v-model="form.grantTypes" multiple filterable style="width: 100%">
              <el-option
                v-for="item in GRANT_TYPE_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="授权范围" prop="scopes">
            <el-select v-model="form.scopes" multiple filterable style="width: 100%">
              <el-option
                v-for="item in SCOPE_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="访问令牌有效期" prop="accessTokenTtl">
            <el-input-number v-model="form.accessTokenTtl" :min="60" :step="60" :precision="0" style="width: 100%" />
            <div class="muted-text">单位：秒，默认 1800</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="刷新令牌有效期" prop="refreshTokenTtl">
            <el-input-number v-model="form.refreshTokenTtl" :min="60" :step="60" :precision="0" style="width: 100%" />
            <div class="muted-text">单位：秒，默认 604800</div>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </div>
    </template>
  </el-dialog>

  <el-dialog v-model="createdVisible" title="应用创建成功（密钥仅展示一次）" width="620px">
    <el-alert
      class="secret-alert"
      type="warning"
      :closable="false"
      show-icon
      title="请立即保存应用密钥，关闭后无法再次查看明文。平台级应用可通过「租户应用授权」给企业开通。"
    />
    <el-form label-width="96px" style="margin-top: 18px">
      <el-form-item label="应用标识">
        <el-input v-model="created.appKey" readonly>
          <template #append>
            <el-button @click="copyText(created.appKey)">复制</el-button>
          </template>
        </el-input>
      </el-form-item>
      <el-form-item label="应用密钥">
        <el-input v-model="created.appSecret" readonly>
          <template #append>
            <el-button @click="copyText(created.appSecret)">复制</el-button>
          </template>
        </el-input>
      </el-form-item>
    </el-form>
  </el-dialog>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createAppWithSecret,
  deleteApp,
  getAppPage,
  updateApp
} from '../../../api/system/app'
import TenantSelect from '../../../components/TenantSelect.vue'
import {
  APP_TYPE_OPTIONS,
  ENABLE_STATUS_OPTIONS,
  GRANT_TYPE_OPTIONS,
  SCOPE_OPTIONS,
  joinOptionLabels,
  optionLabel,
  optionTagType
} from '../../../constants'
import { joinCsv, normalizePage, splitCsv, toIdString } from '../../../utils/data'
import {
  fetchTenantOptions,
  invalidateAppOptions,
  tenantLabel
} from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const tenants = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const createdVisible = ref(false)
const editingId = ref(null)
const created = reactive({ appKey: '', appSecret: '' })

const queryForm = reactive({
  tenantId: undefined,
  keyword: '',
  appType: undefined,
  status: undefined
})

const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    tenantId: undefined,
    appName: '',
    appType: 1,
    redirectUri: '',
    grantTypes: ['authorization_code', 'refresh_token'],
    scopes: ['openid', 'profile'],
    accessTokenTtl: 1800,
    refreshTokenTtl: 604800,
    status: 1
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  appName: [{ required: true, message: '请输入应用名称', trigger: 'blur' }],
  appType: [{ required: true, message: '请选择应用类型', trigger: 'change' }],
  grantTypes: [{ required: true, message: '请选择授权模式', trigger: 'change' }],
  scopes: [{ required: true, message: '请选择授权范围', trigger: 'change' }],
  accessTokenTtl: [{ required: true, message: '请输入访问令牌有效期', trigger: 'change' }],
  refreshTokenTtl: [{ required: true, message: '请输入刷新令牌有效期', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const tenantMap = computed(() => new Map(tenants.value.map((item) => [toIdString(item.id), item])))

function tenantName(id) {
  const key = toIdString(id)
  if (key === '0') return '平台级应用'
  const tenant = tenantMap.value.get(key)
  return tenant ? tenantLabel(tenant) : key || '-'
}

async function loadTenants() {
  tenants.value = await fetchTenantOptions()
}

async function loadData() {
  loading.value = true
  try {
    const result = await getAppPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      keyword: queryForm.keyword || undefined,
      appType: queryForm.appType,
      status: queryForm.status
    })
    const page = normalizePage(result)
    rows.value = page.records
    pagination.total = page.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  loadData()
}

function handleReset() {
  Object.assign(queryForm, {
    tenantId: undefined,
    keyword: '',
    appType: undefined,
    status: undefined
  })
  pagination.current = 1
  loadData()
}

function resetForm() {
  editingId.value = null
  Object.assign(form, emptyForm())
  nextTick(() => formRef.value?.clearValidate())
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, emptyForm(), {
    tenantId: row.tenantId ?? undefined,
    appName: row.appName ?? '',
    appType: row.appType ?? 1,
    redirectUri: row.redirectUri ?? '',
    grantTypes: splitCsv(row.grantTypes),
    scopes: splitCsv(row.scopes),
    accessTokenTtl: row.accessTokenTtl ?? 1800,
    refreshTokenTtl: row.refreshTokenTtl ?? 604800,
    status: row.status ?? 1
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function formatTtl(seconds) {
  if (seconds === null || seconds === undefined) return '未设置'
  if (seconds % 86400 === 0) return `${seconds / 86400} 天`
  if (seconds % 3600 === 0) return `${seconds / 3600} 小时`
  if (seconds % 60 === 0) return `${seconds / 60} 分钟`
  return `${seconds} 秒`
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      tenantId: form.tenantId || null,
      appName: form.appName.trim(),
      appType: form.appType,
      redirectUri: form.redirectUri || null,
      grantTypes: joinCsv(form.grantTypes),
      scopes: joinCsv(form.scopes),
      accessTokenTtl: form.accessTokenTtl,
      refreshTokenTtl: form.refreshTokenTtl,
      status: form.status
    }

    if (isEdit.value) {
      await updateApp(editingId.value, payload)
      ElMessage.success('应用已更新')
      dialogVisible.value = false
    } else {
      const result = await createAppWithSecret(payload)
      created.appKey = result?.appKey || ''
      created.appSecret = result?.appSecret || ''
      dialogVisible.value = false
      createdVisible.value = Boolean(created.appKey || created.appSecret)
      ElMessage.success(form.tenantId ? '应用已创建，并为所选租户开通' : '平台级应用已创建')
    }

    invalidateAppOptions()
    await Promise.all([loadData(), loadTenants()])
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定删除应用“${row.appName}”吗？删除后相关授权将不可用。`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteApp(row.id)
  ElMessage.success('应用已删除')
  if (rows.value.length === 1 && pagination.current > 1) pagination.current -= 1
  invalidateAppOptions()
  loadData()
}

async function copyText(text) {
  if (!text) return
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制到剪贴板')
  } catch {
    ElMessage.warning('复制失败，请手动选择文本复制')
  }
}

onMounted(async () => {
  await loadTenants()
  loadData()
})
</script>
