<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="关键字">
          <el-input
            v-model="queryForm.keyword"
            clearable
            placeholder="租户名称 / 编码 / 联系人"
            style="width: 240px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 150px">
            <el-option
              v-for="item in TENANT_STATUS_OPTIONS"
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
        <div class="table-title">租户列表<small>管理企业租户；「入住」会一次建好部门、超管、员工与身份</small></div>
        <div class="toolbar-actions">
          <el-button v-perm="'system:tenant:create'" :icon="OfficeBuilding" @click="openOnboard">入住</el-button>
          <el-button v-perm="'system:tenant:create'" type="primary" :icon="Plus" @click="openCreate">新增租户</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="150" show-overflow-tooltip />
        <el-table-column prop="tenantCode" label="租户编码" min-width="150" show-overflow-tooltip />
        <el-table-column prop="tenantName" label="企业名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="contactName" label="联系人" width="110" />
        <el-table-column prop="contactPhone" label="联系电话" width="140" />
        <el-table-column prop="packageCode" label="套餐" width="110">
          <template #default="{ row }">{{ optionLabel(PACKAGE_OPTIONS, row.packageCode, row.packageCode || '-') }}</template>
        </el-table-column>
        <el-table-column prop="userLimit" label="账号上限" width="100" align="center">
          <template #default="{ row }">{{ row.userLimit === -1 ? '不限' : row.userLimit }}</template>
        </el-table-column>
        <el-table-column prop="aiQuota" label="智能额度" width="110" align="right" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(TENANT_STATUS_OPTIONS, row.status)" effect="light">
              {{ optionLabel(TENANT_STATUS_OPTIONS, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="expireTime" label="到期时间" width="170" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <template v-if="Number(row.status) === 2">
                <el-button v-perm="'system:tenant:audit'" link type="success" :icon="Check" @click="openAudit(row, true)">通过</el-button>
                <el-button v-perm="'system:tenant:audit'" link type="danger" :icon="Close" @click="openAudit(row, false)">驳回</el-button>
              </template>
              <el-button v-perm="'system:tenant:update'" link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button v-perm="'system:tenant:delete'" link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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

  <!-- 普通新增/编辑 -->
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑租户' : '新增租户'"
    width="760px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="106px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="租户编码" prop="tenantCode">
            <el-input v-model="form.tenantCode" maxlength="32" placeholder="请输入唯一租户编码" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="企业名称" prop="tenantName">
            <el-input v-model="form.tenantName" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系人" prop="contactName">
            <el-input v-model="form.contactName" maxlength="32" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="form.contactPhone" maxlength="20" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="企业微信标识" prop="corpId">
            <el-input v-model="form.corpId" maxlength="64" placeholder="填写企业微信企业标识" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="套餐方案" prop="packageCode">
            <el-select v-model="form.packageCode" filterable style="width: 100%">
              <el-option
                v-for="item in PACKAGE_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="账号上限" prop="userLimit">
            <el-input-number v-model="form.userLimit" :min="-1" :precision="0" style="width: 100%" />
            <div class="muted-text">-1 表示不限</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="智能额度" prop="aiQuota">
            <el-input-number v-model="form.aiQuota" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option
                v-for="item in TENANT_STATUS_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="到期时间" prop="expireTime">
            <el-date-picker
              v-model="form.expireTime"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="不填写表示长期有效"
              style="width: 100%"
            />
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

  <!-- 平台代开：租户入住 -->
  <el-dialog
    v-model="onboardVisible"
    title="租户入住（平台代开）"
    width="960px"
    destroy-on-close
    @closed="resetOnboardForm"
  >
    <el-alert
      title="一次提交会写入租户、根部门、超管账号、员工档案、本地身份，并按勾选项开通应用、绑定角色。"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 14px"
    />
    <el-form ref="onboardFormRef" :model="onboardForm" :rules="onboardRules" label-width="110px">
      <el-divider content-position="left">企业信息</el-divider>
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="租户编码" prop="tenantCode">
            <el-input v-model="onboardForm.tenantCode" maxlength="32" placeholder="全局唯一，登录时识别企业" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="企业名称" prop="tenantName">
            <el-input v-model="onboardForm.tenantName" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系人" prop="contactName">
            <el-input v-model="onboardForm.contactName" maxlength="32" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="onboardForm.contactPhone" maxlength="20" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="套餐方案" prop="packageCode">
            <el-select v-model="onboardForm.packageCode" filterable style="width: 100%">
              <el-option v-for="item in PACKAGE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="到期时间" prop="expireTime">
            <el-date-picker
              v-model="onboardForm.expireTime"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="不填写表示长期有效"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="账号上限" prop="userLimit">
            <el-input-number v-model="onboardForm.userLimit" :min="-1" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="智能额度" prop="aiQuota">
            <el-input-number v-model="onboardForm.aiQuota" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-divider content-position="left">超级管理员</el-divider>
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="登录名" prop="adminUsername">
            <el-input v-model="onboardForm.adminUsername" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="初始密码" prop="adminPassword">
            <el-input v-model="onboardForm.adminPassword" type="password" show-password autocomplete="new-password" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="根部门名称" prop="deptName">
            <el-input v-model="onboardForm.deptName" maxlength="64" placeholder="默认使用企业名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="工号" prop="empNo">
            <el-input v-model="onboardForm.empNo" maxlength="64" placeholder="默认使用登录名" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="岗位" prop="position">
            <el-input v-model="onboardForm.position" maxlength="64" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-divider content-position="left">开通应用与绑定角色</el-divider>
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="开通应用" prop="appIds">
            <el-select
              v-model="onboardForm.appIds"
              multiple
              filterable
              collapse-tags
              collapse-tags-tooltip
              :loading="optionLoading"
              placeholder="可留空，后续在租户应用授权中开通"
              style="width: 100%"
            >
              <el-option v-for="app in appOptions" :key="app.id" :label="app.appName" :value="app.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="超管角色" prop="roleIds">
            <el-select
              v-model="onboardForm.roleIds"
              multiple
              filterable
              collapse-tags
              collapse-tags-tooltip
              :loading="optionLoading"
              placeholder="可留空，后续在用户管理中分配"
              style="width: 100%"
            >
              <el-option v-for="role in roleOptions" :key="role.id" :label="role.roleName" :value="role.id" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="onboardVisible = false">取消</el-button>
        <el-button type="primary" :loading="onboardSubmitting" @click="handleOnboardSubmit">确认入住</el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 审核 -->
  <el-dialog
    v-model="auditVisible"
    :title="auditForm.approved ? '审核通过' : '驳回入驻申请'"
    width="560px"
    destroy-on-close
  >
    <el-descriptions :column="1" border style="margin-bottom: 16px">
      <el-descriptions-item label="企业名称">{{ auditRow.tenantName }}</el-descriptions-item>
      <el-descriptions-item label="租户编码">{{ auditRow.tenantCode }}</el-descriptions-item>
      <el-descriptions-item label="联系人">{{ auditRow.contactName || '-' }} / {{ auditRow.contactPhone || '-' }}</el-descriptions-item>
    </el-descriptions>
    <el-alert
      v-if="auditForm.approved"
      title="通过后租户状态变为「正常」，其超管账号同步启用。"
      type="success"
      :closable="false"
      show-icon
      style="margin-bottom: 14px"
    />
    <el-alert
      v-else
      title="驳回后租户状态变为「已驳回」，不会启用超管账号。"
      type="warning"
      :closable="false"
      show-icon
      style="margin-bottom: 14px"
    />
    <el-form :model="auditForm" label-width="86px">
      <el-form-item label="审核备注">
        <el-input v-model="auditForm.remark" type="textarea" :rows="3" maxlength="500" placeholder="可选" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button :type="auditForm.approved ? 'success' : 'danger'" :loading="auditSubmitting" @click="handleAuditSubmit">
          {{ auditForm.approved ? '确认通过' : '确认驳回' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { Check, Close, Delete, Edit, OfficeBuilding, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  auditTenant,
  createTenant,
  deleteTenant,
  getTenantPage,
  onboardTenant,
  updateTenant
} from '../../../api/system/tenant'
import { getAppList } from '../../../api/system/app'
import { getRoleList } from '../../../api/system/role'
import {
  PACKAGE_OPTIONS,
  TENANT_STATUS_OPTIONS,
  optionLabel,
  optionTagType
} from '../../../constants'
import { normalizeList, normalizePage } from '../../../utils/data'
import { invalidateTenantOptions } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)

const onboardVisible = ref(false)
const onboardSubmitting = ref(false)
const onboardFormRef = ref()
const optionLoading = ref(false)
const appOptions = ref([])
const roleOptions = ref([])

const auditVisible = ref(false)
const auditSubmitting = ref(false)
const auditRow = ref({})
const auditForm = reactive({ approved: true, remark: '' })

const queryForm = reactive({
  keyword: '',
  status: undefined
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

function emptyForm() {
  return {
    tenantCode: '',
    tenantName: '',
    contactName: '',
    contactPhone: '',
    corpId: '',
    packageCode: 'basic',
    userLimit: 50,
    aiQuota: 0,
    status: 1,
    expireTime: ''
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantCode: [{ required: true, message: '请输入租户编码', trigger: 'blur' }],
  tenantName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  packageCode: [{ required: true, message: '请选择套餐方案', trigger: 'blur' }],
  userLimit: [{ required: true, message: '请输入账号上限', trigger: 'change' }],
  aiQuota: [{ required: true, message: '请输入智能额度', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

function emptyOnboardForm() {
  return {
    tenantCode: '',
    tenantName: '',
    contactName: '',
    contactPhone: '',
    packageCode: 'basic',
    userLimit: 50,
    aiQuota: 0,
    expireTime: '',
    adminUsername: '',
    adminPassword: '',
    deptName: '',
    empNo: '',
    position: '超级管理员',
    appIds: [],
    roleIds: []
  }
}

const onboardForm = reactive(emptyOnboardForm())

const onboardRules = {
  tenantCode: [{ required: true, message: '请输入租户编码', trigger: 'blur' }],
  tenantName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  adminUsername: [{ required: true, message: '请输入超管登录名', trigger: 'blur' }],
  adminPassword: [
    { required: true, message: '请输入超管初始密码', trigger: 'blur' },
    { min: 6, message: '初始密码至少 6 位', trigger: 'blur' }
  ]
}

async function loadData() {
  loading.value = true
  try {
    const result = await getTenantPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      keyword: queryForm.keyword || undefined,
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
  queryForm.keyword = ''
  queryForm.status = undefined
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
    tenantCode: row.tenantCode,
    tenantName: row.tenantName,
    contactName: row.contactName ?? '',
    contactPhone: row.contactPhone ?? '',
    corpId: row.corpId ?? '',
    packageCode: row.packageCode ?? 'basic',
    userLimit: row.userLimit ?? 50,
    aiQuota: row.aiQuota ?? 0,
    status: row.status ?? 1,
    expireTime: row.expireTime ?? ''
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      tenantCode: form.tenantCode.trim(),
      tenantName: form.tenantName.trim(),
      contactName: form.contactName || null,
      contactPhone: form.contactPhone || null,
      corpId: form.corpId || null,
      packageCode: form.packageCode,
      userLimit: form.userLimit,
      aiQuota: form.aiQuota,
      status: form.status,
      expireTime: form.expireTime || null
    }

    if (isEdit.value) {
      await updateTenant(editingId.value, payload)
      ElMessage.success('租户已更新')
    } else {
      await createTenant(payload)
      ElMessage.success('租户已创建')
    }

    dialogVisible.value = false
    invalidateTenantOptions()
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定删除租户“${row.tenantName}”吗？删除后不可恢复。`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteTenant(row.id)
  ElMessage.success('租户已删除')
  if (rows.value.length === 1 && pagination.current > 1) {
    pagination.current -= 1
  }
  invalidateTenantOptions()
  loadData()
}

function resetOnboardForm() {
  Object.assign(onboardForm, emptyOnboardForm())
  nextTick(() => onboardFormRef.value?.clearValidate())
}

async function loadOnboardOptions() {
  optionLoading.value = true
  try {
    const [apps, roles] = await Promise.all([
      getAppList({ status: 1 }),
      getRoleList({ status: 1 })
    ])
    appOptions.value = normalizeList(apps)
    roleOptions.value = normalizeList(roles)
  } finally {
    optionLoading.value = false
  }
}

async function openOnboard() {
  resetOnboardForm()
  onboardVisible.value = true
  await loadOnboardOptions()
}

async function handleOnboardSubmit() {
  await onboardFormRef.value.validate()
  onboardSubmitting.value = true
  try {
    const payload = {
      tenantCode: onboardForm.tenantCode.trim(),
      tenantName: onboardForm.tenantName.trim(),
      contactName: onboardForm.contactName || null,
      contactPhone: onboardForm.contactPhone || null,
      packageCode: onboardForm.packageCode,
      userLimit: onboardForm.userLimit,
      aiQuota: onboardForm.aiQuota,
      expireTime: onboardForm.expireTime || null,
      adminUsername: onboardForm.adminUsername.trim(),
      adminPassword: onboardForm.adminPassword,
      deptName: onboardForm.deptName || null,
      empNo: onboardForm.empNo || null,
      position: onboardForm.position || null,
      appIds: onboardForm.appIds,
      roleIds: onboardForm.roleIds
    }
    await onboardTenant(payload)
    ElMessage.success('租户已入住，组织数据与授权已写入')
    onboardVisible.value = false
    invalidateTenantOptions()
    loadData()
  } finally {
    onboardSubmitting.value = false
  }
}

function openAudit(row, approved) {
  auditRow.value = row
  auditForm.approved = approved
  auditForm.remark = ''
  auditVisible.value = true
}

async function handleAuditSubmit() {
  auditSubmitting.value = true
  try {
    await auditTenant(auditRow.value.id, {
      approved: auditForm.approved,
      remark: auditForm.remark || null
    })
    ElMessage.success(auditForm.approved ? '审核通过，租户已启用' : '申请已驳回')
    auditVisible.value = false
    invalidateTenantOptions()
    loadData()
  } finally {
    auditSubmitting.value = false
  }
}

onMounted(loadData)
</script>
