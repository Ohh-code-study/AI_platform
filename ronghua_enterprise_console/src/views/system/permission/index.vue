<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="租户">
          <TenantSelect v-model="queryForm.tenantId" placeholder="全部租户" style="width: 190px" />
        </el-form-item>
        <el-form-item label="所属应用">
          <AppSelect v-model="queryForm.appId" placeholder="全部应用" style="width: 200px" />
        </el-form-item>
        <el-form-item label="关键字">
          <el-input v-model="queryForm.keyword" clearable placeholder="权限名称 / 编码 / 接口" style="width: 210px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="资源类型">
          <el-select v-model="queryForm.resourceType" clearable placeholder="全部类型" style="width: 130px">
            <el-option v-for="item in PERMISSION_RESOURCE_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
        <div class="table-title">权限点管理<small>维护接口、操作、数据三类权限标识与后端接口映射</small></div>
        <div class="toolbar-actions">
          <el-button :icon="Refresh" :loading="scanLoading" @click="handleScan">权限扫描</el-button>
          <el-button type="primary" :icon="Plus" @click="openCreate">新增权限点</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="110" />
        <el-table-column label="租户" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column label="应用" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">{{ appName(row.appId) }}</template>
        </el-table-column>
        <el-table-column prop="permName" label="权限名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="permCode" label="权限标识" min-width="190" show-overflow-tooltip>
          <template #default="{ row }"><span class="mono-text">{{ row.permCode }}</span></template>
        </el-table-column>
        <el-table-column label="资源类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(PERMISSION_RESOURCE_TYPE_OPTIONS, row.resourceType)" size="small">
              {{ optionLabel(PERMISSION_RESOURCE_TYPE_OPTIONS, row.resourceType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="httpMethod" label="请求方式" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="methodTagType(row.httpMethod)" size="small" effect="plain">{{ row.httpMethod || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="apiPath" label="接口路径" min-width="220" show-overflow-tooltip>
          <template #default="{ row }"><span class="mono-text">{{ row.apiPath || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(ENABLE_STATUS_OPTIONS, row.status)" size="small">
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
    :title="isEdit ? '编辑权限点' : '新增权限点'"
    width="780px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="106px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="所属租户" prop="tenantId">
            <TenantSelect v-model="form.tenantId" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所属应用" prop="appId">
            <AppSelect v-model="form.appId" placeholder="请选择应用" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="权限名称" prop="permName">
            <el-input v-model="form.permName" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="权限标识" prop="permCode">
            <el-input v-model="form.permCode" maxlength="128" placeholder="如 system:user:add" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="资源类型" prop="resourceType">
            <el-select v-model="form.resourceType" style="width: 100%">
              <el-option v-for="item in PERMISSION_RESOURCE_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="请求方式" prop="httpMethod">
            <el-select v-model="form.httpMethod" clearable style="width: 100%">
              <el-option v-for="item in HTTP_METHOD_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="接口路径" prop="apiPath">
            <el-input v-model="form.apiPath" maxlength="255" placeholder="如 /api/org/user/{id}" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option v-for="item in ENABLE_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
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
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createPermission,
  deletePermission,
  getPermissionPage,
  scanPermissions,
  updatePermission
} from '../../../api/system/permission'
import TenantSelect from '../../../components/TenantSelect.vue'
import AppSelect from '../../../components/AppSelect.vue'
import {
  ENABLE_STATUS_OPTIONS,
  HTTP_METHOD_OPTIONS,
  PERMISSION_RESOURCE_TYPE_OPTIONS,
  optionLabel,
  optionTagType
} from '../../../constants'
import { normalizePage, toIdString } from '../../../utils/data'
import { fetchAppOptions, fetchTenantOptions } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const scanLoading = ref(false)
const rows = ref([])
const tenants = ref([])
const apps = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)

const queryForm = reactive({
  tenantId: undefined,
  appId: undefined,
  keyword: '',
  resourceType: undefined,
  status: undefined
})
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    tenantId: '0',
    appId: undefined,
    permName: '',
    permCode: '',
    resourceType: 1,
    httpMethod: 'GET',
    apiPath: '',
    status: 1
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  appId: [{ required: true, message: '请选择所属应用', trigger: 'change' }],
  permName: [{ required: true, message: '请输入权限名称', trigger: 'blur' }],
  permCode: [{ required: true, message: '请输入权限标识', trigger: 'blur' }],
  resourceType: [{ required: true, message: '请选择资源类型', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const tenantMap = computed(() => new Map(tenants.value.map((item) => [toIdString(item.id), item])))
const appMap = computed(() => new Map(apps.value.map((item) => [toIdString(item.id), item])))

function tenantName(id) {
  const tenant = tenantMap.value.get(toIdString(id))
  return tenant ? tenant.tenantName || tenant.tenantCode : id || '-'
}
function appName(id) {
  if (!id || toIdString(id) === '0') return '全平台'
  return appMap.value.get(toIdString(id))?.appName || `应用 #${id}`
}
function methodTagType(method) {
  if (method === 'GET') return 'success'
  if (method === 'POST') return 'primary'
  if (method === 'PUT') return 'warning'
  if (method === 'DELETE') return 'danger'
  return 'info'
}

async function loadData() {
  loading.value = true
  try {
    const result = await getPermissionPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      appId: queryForm.appId,
      keyword: queryForm.keyword || undefined,
      resourceType: queryForm.resourceType,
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

async function handleScan() {
  scanLoading.value = true
  try {
    const count = await scanPermissions({ appId: queryForm.appId || 1 })
    ElMessage.success(`扫描完成，登记 ${count} 个权限码`)
    await loadData()
  } finally {
    scanLoading.value = false
  }
}
function handleReset() {
  Object.assign(queryForm, {
    tenantId: undefined,
    appId: undefined,
    keyword: '',
    resourceType: undefined,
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
    tenantId: row.tenantId ?? '0',
    appId: row.appId ?? undefined,
    permName: row.permName ?? '',
    permCode: row.permCode ?? '',
    resourceType: row.resourceType ?? 1,
    httpMethod: row.httpMethod ?? 'GET',
    apiPath: row.apiPath ?? '',
    status: row.status ?? 1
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
      permName: form.permName.trim(),
      permCode: form.permCode.trim(),
      resourceType: form.resourceType,
      httpMethod: form.httpMethod || null,
      apiPath: form.apiPath || null,
      status: form.status
    }
    if (isEdit.value) {
      await updatePermission(editingId.value, payload)
      ElMessage.success('权限点已更新')
    } else {
      await createPermission(payload)
      ElMessage.success('权限点已创建')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定删除权限点“${row.permName}”吗？删除后角色中的该权限将失效。`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deletePermission(row.id)
  ElMessage.success('权限点已删除')
  if (rows.value.length === 1 && pagination.current > 1) pagination.current -= 1
  loadData()
}

onMounted(async () => {
  const [tenantResult, appResult] = await Promise.all([
    fetchTenantOptions(),
    fetchAppOptions(undefined)
  ])
  tenants.value = tenantResult
  apps.value = appResult
  loadData()
})
</script>
