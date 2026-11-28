<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="租户">
          <TenantSelect v-model="queryForm.tenantId" placeholder="全部租户" style="width: 200px" />
        </el-form-item>
        <el-form-item label="同步来源">
          <el-select v-model="queryForm.provider" clearable placeholder="全部来源" style="width: 140px">
            <el-option v-for="item in SYNC_PROVIDER_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="同步方式">
          <el-select v-model="queryForm.syncType" clearable placeholder="全部方式" style="width: 130px">
            <el-option v-for="item in SYNC_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="执行状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 130px">
            <el-option v-for="item in SYNC_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
        <div class="table-title">同步日志<small>查看通讯录同步批次、变更数量与失败明细</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">补录同步日志</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="110" />
        <el-table-column label="租户" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column label="同步来源" width="110">
          <template #default="{ row }">{{ optionLabel(SYNC_PROVIDER_OPTIONS, row.provider) }}</template>
        </el-table-column>
        <el-table-column label="同步方式" width="105">
          <template #default="{ row }">{{ optionLabel(SYNC_TYPE_OPTIONS, row.syncType) }}</template>
        </el-table-column>
        <el-table-column prop="totalCount" label="总数" width="80" align="right" />
        <el-table-column prop="createCount" label="新增" width="80" align="right" />
        <el-table-column prop="updateCount" label="更新" width="80" align="right" />
        <el-table-column prop="disableCount" label="停用" width="80" align="right" />
        <el-table-column prop="failCount" label="失败" width="80" align="right">
          <template #default="{ row }">
            <span :class="{ 'danger-text': Number(row.failCount) > 0 }">{{ row.failCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(SYNC_STATUS_OPTIONS, row.status)">
              {{ optionLabel(SYNC_STATUS_OPTIONS, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="170" />
        <el-table-column prop="endTime" label="结束时间" width="170" />
        <el-table-column label="耗时" width="100">
          <template #default="{ row }">{{ formatDuration(row.startTime, row.endTime) }}</template>
        </el-table-column>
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
    :title="isEdit ? '编辑同步日志' : '补录同步日志'"
    width="820px"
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
          <el-form-item label="同步来源" prop="provider">
            <el-select v-model="form.provider" style="width: 100%">
              <el-option v-for="item in SYNC_PROVIDER_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="同步方式" prop="syncType">
            <el-select v-model="form.syncType" style="width: 100%">
              <el-option v-for="item in SYNC_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="执行状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option v-for="item in SYNC_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="总数" prop="totalCount">
            <el-input-number v-model="form.totalCount" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="新增数" prop="createCount">
            <el-input-number v-model="form.createCount" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="更新数" prop="updateCount">
            <el-input-number v-model="form.updateCount" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="失败数" prop="failCount">
            <el-input-number v-model="form.failCount" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="停用数" prop="disableCount">
            <el-input-number v-model="form.disableCount" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="开始时间" prop="startTime">
            <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择开始时间" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="结束时间" prop="endTime">
            <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="可留空" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="错误信息" prop="errorMsg">
            <el-input v-model="form.errorMsg" type="textarea" :rows="2" maxlength="1000" placeholder="失败原因摘要，可留空" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="失败明细" prop="detail">
            <el-input v-model="form.detail" type="textarea" :rows="4" placeholder='JSON 格式，如 {"failed":[{"empNo":"P001","reason":"部门不存在"}]}' />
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

  <el-dialog v-model="detailVisible" title="同步日志详情" width="720px">
    <el-descriptions :column="2" border>
      <el-descriptions-item label="日志编号">{{ detailRow.id }}</el-descriptions-item>
      <el-descriptions-item label="租户">{{ tenantName(detailRow.tenantId) }}</el-descriptions-item>
      <el-descriptions-item label="同步来源">{{ optionLabel(SYNC_PROVIDER_OPTIONS, detailRow.provider) }}</el-descriptions-item>
      <el-descriptions-item label="同步方式">{{ optionLabel(SYNC_TYPE_OPTIONS, detailRow.syncType) }}</el-descriptions-item>
      <el-descriptions-item label="执行状态">
        <el-tag :type="optionTagType(SYNC_STATUS_OPTIONS, detailRow.status)">
          {{ optionLabel(SYNC_STATUS_OPTIONS, detailRow.status) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="耗时">{{ formatDuration(detailRow.startTime, detailRow.endTime) }}</el-descriptions-item>
      <el-descriptions-item label="开始时间">{{ detailRow.startTime || '-' }}</el-descriptions-item>
      <el-descriptions-item label="结束时间">{{ detailRow.endTime || '-' }}</el-descriptions-item>
      <el-descriptions-item label="数量汇总" :span="2">
        总数 {{ detailRow.totalCount ?? 0 }}，新增 {{ detailRow.createCount ?? 0 }}，更新 {{ detailRow.updateCount ?? 0 }}，停用 {{ detailRow.disableCount ?? 0 }}，失败 {{ detailRow.failCount ?? 0 }}
      </el-descriptions-item>
      <el-descriptions-item label="错误信息" :span="2">{{ detailRow.errorMsg || '-' }}</el-descriptions-item>
    </el-descriptions>
    <div class="json-section">
      <div class="json-section-title">失败明细（JSON）</div>
      <pre class="json-block">{{ formatJsonText(detailRow.detail) || '无失败明细' }}</pre>
    </div>
  </el-dialog>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { Delete, Edit, Plus, Refresh, Search, View } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createSyncLog,
  deleteSyncLog,
  getSyncLogPage,
  updateSyncLog
} from '../../../api/system/syncLog'
import TenantSelect from '../../../components/TenantSelect.vue'
import {
  SYNC_PROVIDER_OPTIONS,
  SYNC_STATUS_OPTIONS,
  SYNC_TYPE_OPTIONS,
  optionLabel,
  optionTagType
} from '../../../constants'
import {
  formatDuration,
  formatJsonText,
  isValidJson,
  normalizePage,
  toIdString
} from '../../../utils/data'
import { fetchTenantOptions } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const tenants = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailRow = ref({})
const editingId = ref(null)

const queryForm = reactive({
  tenantId: undefined,
  provider: undefined,
  syncType: undefined,
  status: undefined
})
const pagination = reactive({ current: 1, size: 10, total: 0 })

function nowText() {
  const now = new Date()
  const pad = (v) => String(v).padStart(2, '0')
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
}

function emptyForm() {
  return {
    tenantId: '0',
    provider: 'wecom',
    syncType: 1,
    totalCount: 0,
    createCount: 0,
    updateCount: 0,
    disableCount: 0,
    failCount: 0,
    status: 1,
    errorMsg: '',
    detail: '',
    startTime: nowText(),
    endTime: ''
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  provider: [{ required: true, message: '请选择同步来源', trigger: 'change' }],
  syncType: [{ required: true, message: '请选择同步方式', trigger: 'change' }],
  status: [{ required: true, message: '请选择执行状态', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  detail: [
    {
      validator: (_rule, value, callback) => {
        if (!isValidJson(value)) {
          callback(new Error('失败明细必须是合法 JSON'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ]
}

const tenantMap = computed(() => new Map(tenants.value.map((item) => [toIdString(item.id), item])))
function tenantName(id) {
  const tenant = tenantMap.value.get(toIdString(id))
  return tenant ? tenant.tenantName || tenant.tenantCode : id || '-'
}

async function loadData() {
  loading.value = true
  try {
    const result = await getSyncLogPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      provider: queryForm.provider,
      syncType: queryForm.syncType,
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
  Object.assign(queryForm, { tenantId: undefined, provider: undefined, syncType: undefined, status: undefined })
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
    provider: row.provider ?? 'wecom',
    syncType: row.syncType ?? 1,
    totalCount: row.totalCount ?? 0,
    createCount: row.createCount ?? 0,
    updateCount: row.updateCount ?? 0,
    disableCount: row.disableCount ?? 0,
    failCount: row.failCount ?? 0,
    status: row.status ?? 1,
    errorMsg: row.errorMsg ?? '',
    detail: row.detail ?? '',
    startTime: row.startTime ?? nowText(),
    endTime: row.endTime ?? ''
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
      provider: form.provider,
      syncType: form.syncType,
      totalCount: form.totalCount,
      createCount: form.createCount,
      updateCount: form.updateCount,
      disableCount: form.disableCount,
      failCount: form.failCount,
      status: form.status,
      errorMsg: form.errorMsg || null,
      detail: form.detail || null,
      startTime: form.startTime,
      endTime: form.endTime || null
    }
    if (isEdit.value) {
      await updateSyncLog(editingId.value, payload)
      ElMessage.success('同步日志已更新')
    } else {
      await createSyncLog(payload)
      ElMessage.success('同步日志已补录')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该条同步日志吗？删除后不可恢复。', '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
  await deleteSyncLog(row.id)
  ElMessage.success('同步日志已删除')
  if (rows.value.length === 1 && pagination.current > 1) pagination.current -= 1
  loadData()
}

onMounted(async () => {
  tenants.value = await fetchTenantOptions()
  loadData()
})
</script>
