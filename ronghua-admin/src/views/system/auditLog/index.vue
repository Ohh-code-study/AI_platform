<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="租户">
          <TenantSelect v-model="queryForm.tenantId" placeholder="全部租户" style="width: 180px" />
        </el-form-item>
        <el-form-item label="操作账号">
          <el-input v-model="queryForm.username" clearable placeholder="操作人账号" style="width: 150px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="操作行为">
          <el-select v-model="queryForm.action" clearable filterable allow-create placeholder="全部行为" style="width: 150px">
            <el-option v-for="item in AUDIT_ACTION_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="资源类型">
          <el-select v-model="queryForm.resourceType" clearable placeholder="全部资源" style="width: 120px">
            <el-option v-for="item in AUDIT_RESOURCE_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="结果">
          <el-select v-model="queryForm.result" clearable placeholder="全部" style="width: 110px">
            <el-option v-for="item in AUDIT_RESULT_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="链路ID">
          <el-input v-model="queryForm.traceId" clearable placeholder="Trace ID" style="width: 180px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">审计日志<small>追踪授权、令牌、账号等关键操作及变更明细</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">补录审计日志</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="110" />
        <el-table-column label="租户" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column prop="username" label="操作账号" min-width="130" show-overflow-tooltip />
        <el-table-column label="操作行为" width="140">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ actionLabel(row.action) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="资源类型" width="100">
          <template #default="{ row }">{{ optionLabel(AUDIT_RESOURCE_TYPE_OPTIONS, row.resourceType, row.resourceType || '-') }}</template>
        </el-table-column>
        <el-table-column prop="resourceId" label="资源编号" min-width="130" show-overflow-tooltip />
        <el-table-column prop="clientId" label="客户端标识" min-width="150" show-overflow-tooltip />
        <el-table-column label="结果" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(AUDIT_RESULT_OPTIONS, row.result)" size="small">
              {{ optionLabel(AUDIT_RESULT_OPTIONS, row.result, row.result || '-') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP 地址" width="130" />
        <el-table-column prop="traceId" label="链路 ID" min-width="150" show-overflow-tooltip>
          <template #default="{ row }"><span class="mono-text">{{ row.traceId || '-' }}</span></template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="170" />
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button link type="primary" :icon="View" @click="openDetail(row)">详情</el-button>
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
    :title="isEdit ? '编辑审计日志' : '补录审计日志'"
    width="820px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="106px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="所属租户" prop="tenantId">
            <TenantSelect v-model="form.tenantId" @change="form.userId = undefined" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="操作账号" prop="username">
            <el-input v-model="form.username" maxlength="64" placeholder="操作人账号" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="操作人" prop="userId">
            <UserSelect v-model="form.userId" :tenant-id="form.tenantId" placeholder="系统事件可留空" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="操作行为" prop="action">
            <el-select v-model="form.action" filterable allow-create default-first-option style="width: 100%">
              <el-option v-for="item in AUDIT_ACTION_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="资源类型" prop="resourceType">
            <el-select v-model="form.resourceType" clearable style="width: 100%">
              <el-option v-for="item in AUDIT_RESOURCE_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="资源编号" prop="resourceId">
            <el-input v-model="form.resourceId" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户端标识" prop="clientId">
            <el-input v-model="form.clientId" maxlength="64" placeholder="OAuth2 client_id" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="操作结果" prop="result">
            <el-select v-model="form.result" style="width: 100%">
              <el-option v-for="item in AUDIT_RESULT_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="IP 地址" prop="ip">
            <el-input v-model="form.ip" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="链路 ID" prop="traceId">
            <el-input v-model="form.traceId" maxlength="64" placeholder="便于排障的 Trace ID" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="客户端信息" prop="userAgent">
            <el-input v-model="form.userAgent" type="textarea" :rows="2" maxlength="512" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="变更明细" prop="detail">
            <el-input v-model="form.detail" type="textarea" :rows="4" placeholder='JSON 格式，记录关键参数与变更前后值（脱敏）' />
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

  <el-dialog v-model="detailVisible" title="审计日志详情" width="760px">
    <el-descriptions :column="2" border>
      <el-descriptions-item label="日志编号">{{ detailRow.id }}</el-descriptions-item>
      <el-descriptions-item label="租户">{{ tenantName(detailRow.tenantId) }}</el-descriptions-item>
      <el-descriptions-item label="操作账号">{{ detailRow.username || '-' }}</el-descriptions-item>
      <el-descriptions-item label="操作人">{{ userName(detailRow.userId) }}</el-descriptions-item>
      <el-descriptions-item label="操作行为">{{ actionLabel(detailRow.action) }}</el-descriptions-item>
      <el-descriptions-item label="操作结果">
        <el-tag :type="optionTagType(AUDIT_RESULT_OPTIONS, detailRow.result)" size="small">
          {{ optionLabel(AUDIT_RESULT_OPTIONS, detailRow.result, detailRow.result || '-') }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="资源类型">{{ optionLabel(AUDIT_RESOURCE_TYPE_OPTIONS, detailRow.resourceType, detailRow.resourceType || '-') }}</el-descriptions-item>
      <el-descriptions-item label="资源编号">{{ detailRow.resourceId || '-' }}</el-descriptions-item>
      <el-descriptions-item label="客户端标识">{{ detailRow.clientId || '-' }}</el-descriptions-item>
      <el-descriptions-item label="IP 地址">{{ detailRow.ip || '-' }}</el-descriptions-item>
      <el-descriptions-item label="链路 ID" :span="2">{{ detailRow.traceId || '-' }}</el-descriptions-item>
      <el-descriptions-item label="客户端信息" :span="2">{{ detailRow.userAgent || '-' }}</el-descriptions-item>
      <el-descriptions-item label="操作时间" :span="2">{{ detailRow.createTime || '-' }}</el-descriptions-item>
    </el-descriptions>
    <div class="json-section">
      <div class="json-section-title">变更明细（JSON）</div>
      <pre class="json-block">{{ formatJsonText(detailRow.detail) || '无变更明细' }}</pre>
    </div>
  </el-dialog>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { Delete, Edit, Plus, Refresh, Search, View } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createAuditLog,
  deleteAuditLog,
  getAuditLogPage,
  updateAuditLog
} from '../../../api/system/auditLog'
import TenantSelect from '../../../components/TenantSelect.vue'
import UserSelect from '../../../components/UserSelect.vue'
import {
  AUDIT_ACTION_OPTIONS,
  AUDIT_RESOURCE_TYPE_OPTIONS,
  AUDIT_RESULT_OPTIONS,
  optionLabel,
  optionTagType
} from '../../../constants'
import { formatJsonText, isValidJson, normalizePage, toIdString } from '../../../utils/data'
import { fetchTenantOptions, fetchUserOptions, userLabel } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const tenants = ref([])
const users = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailRow = ref({})
const editingId = ref(null)

const queryForm = reactive({
  tenantId: undefined,
  username: '',
  action: undefined,
  resourceType: undefined,
  result: undefined,
  traceId: ''
})
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    tenantId: '0',
    username: '',
    userId: undefined,
    action: 'LOGIN',
    resourceType: undefined,
    resourceId: '',
    clientId: '',
    ip: '',
    userAgent: '',
    result: 'SUCCESS',
    traceId: '',
    detail: ''
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  action: [{ required: true, message: '请选择或输入操作行为', trigger: 'change' }],
  result: [{ required: true, message: '请选择操作结果', trigger: 'change' }],
  detail: [
    {
      validator: (_rule, value, callback) => {
        if (!isValidJson(value)) {
          callback(new Error('变更明细必须是合法 JSON'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ]
}

const tenantMap = computed(() => new Map(tenants.value.map((item) => [toIdString(item.id), item])))
const userMap = computed(() => new Map(users.value.map((item) => [toIdString(item.id), item])))

function tenantName(id) {
  const tenant = tenantMap.value.get(toIdString(id))
  return tenant ? tenant.tenantName || tenant.tenantCode : id || '-'
}
function userName(id) {
  if (!id) return '-'
  const user = userMap.value.get(toIdString(id))
  return user ? userLabel(user) : `用户 #${id}`
}
function actionLabel(action) {
  return optionLabel(AUDIT_ACTION_OPTIONS, action, action || '-')
}

async function loadData() {
  loading.value = true
  try {
    const result = await getAuditLogPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      username: queryForm.username || undefined,
      action: queryForm.action || undefined,
      resourceType: queryForm.resourceType,
      result: queryForm.result,
      traceId: queryForm.traceId || undefined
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
    username: '',
    action: undefined,
    resourceType: undefined,
    result: undefined,
    traceId: ''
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
    username: row.username ?? '',
    userId: row.userId ?? undefined,
    action: row.action ?? 'LOGIN',
    resourceType: row.resourceType ?? undefined,
    resourceId: row.resourceId ?? '',
    clientId: row.clientId ?? '',
    ip: row.ip ?? '',
    userAgent: row.userAgent ?? '',
    result: row.result ?? 'SUCCESS',
    traceId: row.traceId ?? '',
    detail: row.detail ?? ''
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}
function openDetail(row) {
  detailRow.value = row
  detailVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      tenantId: form.tenantId,
      username: form.username || null,
      userId: form.userId || null,
      action: form.action,
      resourceType: form.resourceType || null,
      resourceId: form.resourceId || null,
      clientId: form.clientId || null,
      ip: form.ip || null,
      userAgent: form.userAgent || null,
      result: form.result,
      traceId: form.traceId || null,
      detail: form.detail || null
    }
    if (isEdit.value) {
      await updateAuditLog(editingId.value, payload)
      ElMessage.success('审计日志已更新')
    } else {
      await createAuditLog(payload)
      ElMessage.success('审计日志已补录')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该条审计日志吗？删除后不可恢复。', '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
  await deleteAuditLog(row.id)
  ElMessage.success('审计日志已删除')
  if (rows.value.length === 1 && pagination.current > 1) pagination.current -= 1
  loadData()
}

onMounted(async () => {
  const [tenantResult, userResult] = await Promise.all([
    fetchTenantOptions(),
    fetchUserOptions(undefined)
  ])
  tenants.value = tenantResult
  users.value = userResult
  loadData()
})
</script>
