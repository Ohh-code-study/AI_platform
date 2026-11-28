<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="租户">
          <TenantSelect v-model="queryForm.tenantId" placeholder="全部租户" style="width: 200px" />
        </el-form-item>
        <el-form-item label="应用">
          <AppSelect v-model="queryForm.appId" placeholder="全部应用" style="width: 200px" />
        </el-form-item>
        <el-form-item label="开通来源">
          <el-select v-model="queryForm.grantSource" clearable placeholder="全部来源" style="width: 130px">
            <el-option v-for="item in GRANT_SOURCE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部" style="width: 110px">
            <el-option v-for="item in ENABLE_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
        <div class="table-title">租户应用授权<small>管理租户可访问的应用、开通来源与到期时间</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增授权</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="150" show-overflow-tooltip />
        <el-table-column label="租户" min-width="170" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column label="应用" min-width="170" show-overflow-tooltip>
          <template #default="{ row }">{{ appName(row.appId) }}</template>
        </el-table-column>
        <el-table-column label="授权状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="grantState(row).type">{{ grantState(row).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="开通来源" width="110">
          <template #default="{ row }">{{ optionLabel(GRANT_SOURCE_OPTIONS, row.grantSource) }}</template>
        </el-table-column>
        <el-table-column label="到期时间" width="180">
          <template #default="{ row }">{{ row.expireTime || '不限' }}</template>
        </el-table-column>
        <el-table-column label="开通人" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ userName(row.createBy) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="开通时间" width="170" />
        <el-table-column prop="updateTime" label="更新时间" width="170" />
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
    :title="isEdit ? '编辑租户应用授权' : '新增租户应用授权'"
    width="760px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="106px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="所属租户" prop="tenantId">
            <TenantSelect v-model="form.tenantId" status="1" @change="form.appId = undefined" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="授权应用" prop="appId">
            <AppSelect v-model="form.appId" status="1" placeholder="请选择启用中的应用" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="开通状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option v-for="item in ENABLE_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="开通来源" prop="grantSource">
            <el-select v-model="form.grantSource" style="width: 100%">
              <el-option v-for="item in GRANT_SOURCE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="到期时间" prop="expireTime">
            <el-date-picker
              v-model="form.expireTime"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="不填写表示不限"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <div class="muted-text">开通人由系统写入（day2 固定为平台管理员）。</div>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createTenantApp,
  deleteTenantApp,
  getTenantAppPage,
  updateTenantApp
} from '../../../api/system/tenantApp'
import TenantSelect from '../../../components/TenantSelect.vue'
import AppSelect from '../../../components/AppSelect.vue'
import {
  ENABLE_STATUS_OPTIONS,
  GRANT_SOURCE_OPTIONS,
  optionLabel
} from '../../../constants'
import { normalizePage, toIdString } from '../../../utils/data'
import { fetchAppOptions, fetchTenantOptions, fetchUserOptions, userLabel } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const tenants = ref([])
const apps = ref([])
const users = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)

const queryForm = reactive({
  tenantId: undefined,
  appId: undefined,
  grantSource: undefined,
  status: undefined
})
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    tenantId: undefined,
    appId: undefined,
    status: 1,
    grantSource: 'PLATFORM',
    expireTime: ''
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  appId: [{ required: true, message: '请选择授权应用', trigger: 'change' }],
  status: [{ required: true, message: '请选择开通状态', trigger: 'change' }],
  grantSource: [{ required: true, message: '请选择开通来源', trigger: 'change' }]
}

const tenantMap = computed(() => new Map(tenants.value.map((item) => [toIdString(item.id), item])))
const appMap = computed(() => new Map(apps.value.map((item) => [toIdString(item.id), item])))
const userMap = computed(() => new Map(users.value.map((item) => [toIdString(item.id), item])))

function tenantName(id) {
  const tenant = tenantMap.value.get(toIdString(id))
  return tenant ? tenant.tenantName || tenant.tenantCode : id || '-'
}
function appName(id) {
  if (!id) return '-'
  return appMap.value.get(toIdString(id))?.appName || `应用 #${id}`
}
function userName(id) {
  if (!id) return '-'
  const user = userMap.value.get(toIdString(id))
  return user ? userLabel(user) : `用户 #${id}`
}
function grantState(row) {
  if (Number(row.status) !== 1) return { label: '已停用', type: 'info' }
  if (row.expireTime && new Date(String(row.expireTime).replace(/-/g, '/')).getTime() < Date.now()) {
    return { label: '已过期', type: 'danger' }
  }
  return { label: '已开通', type: 'success' }
}

async function loadData() {
  loading.value = true
  try {
    const result = await getTenantAppPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      appId: queryForm.appId,
      grantSource: queryForm.grantSource,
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
    appId: undefined,
    grantSource: undefined,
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
    appId: row.appId ?? undefined,
    status: row.status ?? 1,
    grantSource: row.grantSource ?? 'PLATFORM',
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
      tenantId: form.tenantId,
      appId: form.appId,
      status: form.status,
      grantSource: form.grantSource,
      expireTime: form.expireTime || null
    }
    if (isEdit.value) {
      await updateTenantApp(editingId.value, payload)
      ElMessage.success('租户应用授权已更新')
    } else {
      await createTenantApp(payload)
      ElMessage.success('租户应用授权已创建')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定撤销“${tenantName(row.tenantId)}”对“${appName(row.appId)}”的授权吗？`,
    '撤销确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteTenantApp(row.id)
  ElMessage.success('授权已删除')
  if (rows.value.length === 1 && pagination.current > 1) pagination.current -= 1
  loadData()
}

onMounted(async () => {
  const [tenantResult, appResult, userResult] = await Promise.all([
    fetchTenantOptions(),
    fetchAppOptions(undefined),
    fetchUserOptions(undefined)
  ])
  tenants.value = tenantResult
  apps.value = appResult
  users.value = userResult
  loadData()
})
</script>
