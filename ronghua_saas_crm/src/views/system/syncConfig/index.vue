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
        <el-form-item label="企业标识">
          <el-input v-model="queryForm.corpId" clearable placeholder="CorpID" style="width: 180px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 120px">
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
        <div class="table-title">通讯录同步配置<small>配置企微 / 钉钉 / 人事系统的通讯录同步凭证与策略</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增同步配置</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="150" show-overflow-tooltip />
        <el-table-column label="租户" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column label="同步来源" width="120">
          <template #default="{ row }">{{ optionLabel(SYNC_PROVIDER_OPTIONS, row.provider) }}</template>
        </el-table-column>
        <el-table-column prop="corpId" label="企业标识" min-width="150" show-overflow-tooltip />
        <el-table-column prop="agentId" label="应用 AgentId" width="130" show-overflow-tooltip />
        <el-table-column label="同步范围" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ scopeText(row.syncScope) }}</template>
        </el-table-column>
        <el-table-column prop="syncCron" label="定时表达式" min-width="140" show-overflow-tooltip>
          <template #default="{ row }"><span class="mono-text">{{ row.syncCron || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(ENABLE_STATUS_OPTIONS, row.status)">
              {{ optionLabel(ENABLE_STATUS_OPTIONS, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastSyncTime" label="最后同步时间" width="170" />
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
    :title="isEdit ? '编辑同步配置' : '新增同步配置'"
    width="800px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="118px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="所属租户" prop="tenantId">
            <TenantSelect v-model="form.tenantId" @change="form.scopeDeptIds = []" />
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
          <el-form-item label="企业 CorpID" prop="corpId">
            <el-input v-model="form.corpId" maxlength="64" placeholder="租户内同来源唯一" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="应用 AgentId" prop="agentId">
            <el-input v-model="form.agentId" maxlength="32" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="应用 Secret" prop="secretCipher">
            <el-input
              v-model="form.secretCipher"
              type="password"
              show-password
              maxlength="512"
              :placeholder="isEdit ? '留空表示不修改当前密钥' : '请输入应用 Secret'"
            />
            <div class="muted-text">密钥仅可写入，保存后不会在查询结果中返回。</div>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="同步范围" prop="scopeDeptIds">
            <el-tree-select
              v-model="form.scopeDeptIds"
              :data="formDeptTree"
              :props="{ label: 'deptName', value: 'id', children: 'children' }"
              node-key="id"
              multiple
              show-checkbox
              check-strictly
              clearable
              collapse-tags
              collapse-tags-tooltip
              default-expand-all
              :render-after-expand="false"
              placeholder="不选择表示全量同步"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="定时表达式" prop="syncCron">
            <el-input v-model="form.syncCron" maxlength="64" placeholder="如 0 0 2 * * ?" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option v-for="item in ENABLE_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="最后同步时间" prop="lastSyncTime">
            <el-date-picker
              v-model="form.lastSyncTime"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="可留空"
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
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createSyncConfig,
  deleteSyncConfig,
  getSyncConfigPage,
  updateSyncConfig
} from '../../../api/system/syncConfig'
import { getDeptTree } from '../../../api/system/dept'
import TenantSelect from '../../../components/TenantSelect.vue'
import { ENABLE_STATUS_OPTIONS, SYNC_PROVIDER_OPTIONS, optionLabel, optionTagType } from '../../../constants'
import { buildTree, normalizePage, parseJson, toIdArray, toIdString } from '../../../utils/data'
import { fetchTenantOptions } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const deptList = ref([])
const tenants = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)

const queryForm = reactive({
  tenantId: undefined,
  provider: undefined,
  corpId: '',
  status: undefined
})
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    tenantId: '0',
    provider: 'wecom',
    corpId: '',
    agentId: '',
    secretCipher: '',
    scopeDeptIds: [],
    syncCron: '',
    status: 1,
    lastSyncTime: ''
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  provider: [{ required: true, message: '请选择同步来源', trigger: 'change' }],
  corpId: [{ required: true, message: '请输入企业 CorpID', trigger: 'blur' }],
  secretCipher: [
    {
      validator: (_rule, value, callback) => {
        if (!isEdit.value && !value) {
          callback(new Error('请输入应用 Secret'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const formDeptTree = computed(() =>
  buildTree(
    deptList.value.filter(
      (item) => !form.tenantId || toIdString(item.tenantId) === toIdString(form.tenantId)
    )
  )
)
const tenantMap = computed(() => new Map(tenants.value.map((item) => [toIdString(item.id), item])))
const deptMap = computed(() => new Map(deptList.value.map((item) => [toIdString(item.id), item])))

function tenantName(id) {
  const tenant = tenantMap.value.get(toIdString(id))
  return tenant ? tenant.tenantName || tenant.tenantCode : id || '-'
}
function scopeText(value) {
  const ids = toIdArray(parseJson(value, []))
  if (!ids.length) return '全量同步'
  return ids.map((id) => deptMap.value.get(id)?.deptName || `部门 #${id}`).join('、')
}

async function loadOptions() {
  const [deptResult, tenantResult] = await Promise.all([getDeptTree(), fetchTenantOptions()])
  deptList.value = Array.isArray(deptResult) ? deptResult : []
  tenants.value = tenantResult
}

async function loadData() {
  loading.value = true
  try {
    const result = await getSyncConfigPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      provider: queryForm.provider,
      corpId: queryForm.corpId || undefined,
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
  Object.assign(queryForm, { tenantId: undefined, provider: undefined, corpId: '', status: undefined })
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
    corpId: row.corpId ?? '',
    agentId: row.agentId ?? '',
    secretCipher: '',
    scopeDeptIds: toIdArray(parseJson(row.syncScope, [])),
    syncCron: row.syncCron ?? '',
    status: row.status ?? 1,
    lastSyncTime: row.lastSyncTime ?? ''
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
      provider: form.provider,
      corpId: form.corpId.trim(),
      agentId: form.agentId || null,
      syncScope: JSON.stringify(toIdArray(form.scopeDeptIds)),
      syncCron: form.syncCron || null,
      status: form.status,
      lastSyncTime: form.lastSyncTime || null
    }
    if (form.secretCipher) payload.secretCipher = form.secretCipher

    if (isEdit.value) {
      await updateSyncConfig(editingId.value, payload)
      ElMessage.success('同步配置已更新')
    } else {
      await createSyncConfig(payload)
      ElMessage.success('同步配置已创建')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定删除“${optionLabel(SYNC_PROVIDER_OPTIONS, row.provider)}”同步配置吗？`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteSyncConfig(row.id)
  ElMessage.success('同步配置已删除')
  if (rows.value.length === 1 && pagination.current > 1) pagination.current -= 1
  loadData()
}

onMounted(async () => {
  await loadOptions()
  loadData()
})
</script>
