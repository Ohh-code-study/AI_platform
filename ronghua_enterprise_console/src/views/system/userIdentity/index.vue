<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="租户">
          <TenantSelect v-model="queryForm.tenantId" placeholder="全部租户" style="width: 200px" />
        </el-form-item>
        <el-form-item label="用户编号">
          <el-input v-model="queryForm.userId" clearable placeholder="用户 ID" style="width: 150px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="身份来源">
          <el-select v-model="queryForm.provider" clearable placeholder="全部来源" style="width: 140px">
            <el-option v-for="item in IDENTITY_PROVIDER_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="OpenID">
          <el-input v-model="queryForm.openId" clearable placeholder="第三方唯一标识" style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">身份绑定<small>维护本地账号与企业微信、钉钉、飞书、OIDC 等第三方身份映射</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增身份绑定</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="150" show-overflow-tooltip />
        <el-table-column label="租户" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column label="本地用户" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ userName(row.userId) }}</template>
        </el-table-column>
        <el-table-column label="身份来源" width="110">
          <template #default="{ row }">
            <el-tag :type="providerTagType(row.provider)">
              {{ optionLabel(IDENTITY_PROVIDER_OPTIONS, row.provider) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="openId" label="OpenID" min-width="200" show-overflow-tooltip>
          <template #default="{ row }"><span class="mono-text">{{ row.openId }}</span></template>
        </el-table-column>
        <el-table-column prop="unionId" label="UnionID" min-width="180" show-overflow-tooltip>
          <template #default="{ row }"><span class="mono-text">{{ row.unionId || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="扩展信息" width="110" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :disabled="!row.extra" @click="openExtra(row)">查看 JSON</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="绑定时间" width="170" />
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
    :title="isEdit ? '编辑身份绑定' : '新增身份绑定'"
    width="760px"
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
          <el-form-item label="本地用户" prop="userId">
            <UserSelect v-model="form.userId" :tenant-id="form.tenantId" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="身份来源" prop="provider">
            <el-select v-model="form.provider" style="width: 100%">
              <el-option v-for="item in IDENTITY_PROVIDER_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="OpenID" prop="openId">
            <el-input v-model="form.openId" maxlength="128" placeholder="第三方用户唯一标识" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="UnionID" prop="unionId">
            <el-input v-model="form.unionId" maxlength="128" placeholder="跨应用统一标识，可留空" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="扩展信息" prop="extra">
            <el-input v-model="form.extra" type="textarea" :rows="5" placeholder='JSON 格式，如 {"nickname":"张三","avatar":"https://..."}' />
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

  <el-dialog v-model="extraVisible" title="扩展信息（JSON）" width="640px">
    <pre class="json-block">{{ formatJsonText(extraRow.extra) || '无扩展信息' }}</pre>
  </el-dialog>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createUserIdentity,
  deleteUserIdentity,
  getUserIdentityPage,
  updateUserIdentity
} from '../../../api/system/userIdentity'
import TenantSelect from '../../../components/TenantSelect.vue'
import UserSelect from '../../../components/UserSelect.vue'
import { IDENTITY_PROVIDER_OPTIONS, optionLabel } from '../../../constants'
import { formatJsonText, isValidJson, normalizePage, toIdString } from '../../../utils/data'
import { fetchTenantOptions, fetchUserOptions, userLabel } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const tenants = ref([])
const users = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const extraVisible = ref(false)
const extraRow = ref({})
const editingId = ref(null)

const queryForm = reactive({
  tenantId: undefined,
  userId: '',
  provider: undefined,
  openId: ''
})
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    tenantId: '0',
    userId: undefined,
    provider: 'wecom',
    openId: '',
    unionId: '',
    extra: ''
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  userId: [{ required: true, message: '请选择本地用户', trigger: 'change' }],
  provider: [{ required: true, message: '请选择身份来源', trigger: 'change' }],
  openId: [{ required: true, message: '请输入 OpenID', trigger: 'blur' }],
  extra: [
    {
      validator: (_rule, value, callback) => {
        if (!isValidJson(value)) {
          callback(new Error('扩展信息必须是合法 JSON'))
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
function providerTagType(provider) {
  if (provider === 'wecom') return 'success'
  if (provider === 'dingtalk') return 'primary'
  if (provider === 'feishu') return 'warning'
  if (provider === 'local') return 'info'
  return 'info'
}

async function loadData() {
  loading.value = true
  try {
    const result = await getUserIdentityPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      userId: queryForm.userId || undefined,
      provider: queryForm.provider,
      openId: queryForm.openId || undefined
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
  Object.assign(queryForm, { tenantId: undefined, userId: '', provider: undefined, openId: '' })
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
    userId: row.userId ?? undefined,
    provider: row.provider ?? 'wecom',
    openId: row.openId ?? '',
    unionId: row.unionId ?? '',
    extra: row.extra ?? ''
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}
function openExtra(row) {
  extraRow.value = row
  extraVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      tenantId: form.tenantId,
      userId: form.userId,
      provider: form.provider,
      openId: form.openId.trim(),
      unionId: form.unionId || null,
      extra: form.extra || null
    }
    if (isEdit.value) {
      await updateUserIdentity(editingId.value, payload)
      ElMessage.success('身份绑定已更新')
    } else {
      await createUserIdentity(payload)
      ElMessage.success('身份绑定已创建')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定删除用户“${userName(row.userId)}”的 ${optionLabel(IDENTITY_PROVIDER_OPTIONS, row.provider)} 身份绑定吗？`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteUserIdentity(row.id)
  ElMessage.success('身份绑定已删除')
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
