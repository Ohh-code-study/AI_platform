<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="租户">
          <TenantSelect v-model="queryForm.tenantId" placeholder="全部租户" style="width: 190px" />
        </el-form-item>
        <el-form-item label="登录账号">
          <el-input v-model="queryForm.username" clearable placeholder="登录名" style="width: 160px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="用户编号">
          <el-input v-model="queryForm.userId" clearable placeholder="用户 ID" style="width: 140px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="登录方式">
          <el-select v-model="queryForm.loginType" clearable placeholder="全部方式" style="width: 130px">
            <el-option v-for="item in LOGIN_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="登录结果">
          <el-select v-model="queryForm.result" clearable placeholder="全部" style="width: 110px">
            <el-option v-for="item in LOGIN_RESULT_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
        <div class="table-title">登录日志<small>记录账号登录方式、结果、失败原因与客户端环境</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">补录登录日志</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="110" />
        <el-table-column label="租户" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column prop="username" label="登录账号" min-width="130" show-overflow-tooltip />
        <el-table-column label="关联用户" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">{{ userName(row.userId) }}</template>
        </el-table-column>
        <el-table-column label="登录方式" width="110">
          <template #default="{ row }">{{ optionLabel(LOGIN_TYPE_OPTIONS, row.loginType) }}</template>
        </el-table-column>
        <el-table-column label="结果" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(LOGIN_RESULT_OPTIONS, row.result)" size="small">
              {{ optionLabel(LOGIN_RESULT_OPTIONS, row.result) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="failReason" label="失败原因" min-width="160" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP 地址" width="140" />
        <el-table-column prop="userAgent" label="客户端" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="登录时间" width="170" />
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
    :title="isEdit ? '编辑登录日志' : '补录登录日志'"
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
          <el-form-item label="登录账号" prop="username">
            <el-input v-model="form.username" maxlength="64" placeholder="登录使用的账号" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="关联用户" prop="userId">
            <UserSelect v-model="form.userId" :tenant-id="form.tenantId" placeholder="失败登录可留空" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="登录方式" prop="loginType">
            <el-select v-model="form.loginType" style="width: 100%">
              <el-option v-for="item in LOGIN_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="登录结果" prop="result">
            <el-select v-model="form.result" style="width: 100%">
              <el-option v-for="item in LOGIN_RESULT_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="IP 地址" prop="ip">
            <el-input v-model="form.ip" maxlength="64" placeholder="客户端 IP" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="失败原因" prop="failReason">
            <el-input v-model="form.failReason" maxlength="255" placeholder="登录成功时留空" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="客户端信息" prop="userAgent">
            <el-input v-model="form.userAgent" type="textarea" :rows="3" maxlength="512" placeholder="User-Agent" />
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
  createLoginLog,
  deleteLoginLog,
  getLoginLogPage,
  updateLoginLog
} from '../../../api/system/loginLog'
import TenantSelect from '../../../components/TenantSelect.vue'
import UserSelect from '../../../components/UserSelect.vue'
import { LOGIN_RESULT_OPTIONS, LOGIN_TYPE_OPTIONS, optionLabel, optionTagType } from '../../../constants'
import { normalizePage, toIdString } from '../../../utils/data'
import { fetchTenantOptions, fetchUserOptions, userLabel } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const tenants = ref([])
const users = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)

const queryForm = reactive({
  tenantId: undefined,
  username: '',
  userId: '',
  loginType: undefined,
  result: undefined
})
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    tenantId: '0',
    username: '',
    userId: undefined,
    loginType: 'password',
    result: 1,
    failReason: '',
    ip: '',
    userAgent: ''
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  loginType: [{ required: true, message: '请选择登录方式', trigger: 'change' }],
  result: [{ required: true, message: '请选择登录结果', trigger: 'change' }]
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

async function loadData() {
  loading.value = true
  try {
    const result = await getLoginLogPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      username: queryForm.username || undefined,
      userId: queryForm.userId || undefined,
      loginType: queryForm.loginType,
      result: queryForm.result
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
    userId: '',
    loginType: undefined,
    result: undefined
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
    loginType: row.loginType ?? 'password',
    result: row.result ?? 1,
    failReason: row.failReason ?? '',
    ip: row.ip ?? '',
    userAgent: row.userAgent ?? ''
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
      username: form.username || null,
      userId: form.userId || null,
      loginType: form.loginType,
      result: form.result,
      failReason: form.failReason || null,
      ip: form.ip || null,
      userAgent: form.userAgent || null
    }
    if (isEdit.value) {
      await updateLoginLog(editingId.value, payload)
      ElMessage.success('登录日志已更新')
    } else {
      await createLoginLog(payload)
      ElMessage.success('登录日志已补录')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该条登录日志吗？', '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
  await deleteLoginLog(row.id)
  ElMessage.success('登录日志已删除')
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
