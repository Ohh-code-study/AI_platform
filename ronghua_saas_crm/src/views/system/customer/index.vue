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
        <el-form-item label="城市">
          <el-input v-model="queryForm.city" clearable placeholder="所在城市" style="width: 130px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="注册渠道">
          <el-select v-model="queryForm.registerChannel" clearable placeholder="全部渠道" style="width: 125px">
            <el-option v-for="item in REGISTER_CHANNEL_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="会员等级">
          <el-select v-model="queryForm.memberLevel" clearable placeholder="全部等级" style="width: 125px">
            <el-option v-for="item in MEMBER_LEVEL_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="实名状态">
          <el-select v-model="queryForm.realNameStatus" clearable placeholder="全部" style="width: 110px">
            <el-option v-for="item in REAL_NAME_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="注销状态">
          <el-select v-model="queryForm.cancelStatus" clearable placeholder="全部" style="width: 110px">
            <el-option v-for="item in CANCEL_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
        <div class="table-title">客户资料<small>管理 2C 用户资料、会员等级、实名与注销状态</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增客户资料</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="150" show-overflow-tooltip />
        <el-table-column label="租户" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column label="用户" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ userName(row.userId) }}</template>
        </el-table-column>
        <el-table-column label="性别" width="80" align="center">
          <template #default="{ row }">{{ optionLabel(GENDER_OPTIONS, row.gender) }}</template>
        </el-table-column>
        <el-table-column prop="birthday" label="生日" width="120" />
        <el-table-column prop="city" label="城市" width="110" />
        <el-table-column label="注册渠道" width="110">
          <template #default="{ row }">{{ optionLabel(REGISTER_CHANNEL_OPTIONS, row.registerChannel) }}</template>
        </el-table-column>
        <el-table-column label="会员等级" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(MEMBER_LEVEL_OPTIONS, row.memberLevel)">
              {{ optionLabel(MEMBER_LEVEL_OPTIONS, row.memberLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="实名状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(REAL_NAME_STATUS_OPTIONS, row.realNameStatus)">
              {{ optionLabel(REAL_NAME_STATUS_OPTIONS, row.realNameStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注销状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(CANCEL_STATUS_OPTIONS, row.cancelStatus)">
              {{ optionLabel(CANCEL_STATUS_OPTIONS, row.cancelStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cancelApplyTime" label="注销申请时间" width="170" />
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
    :title="isEdit ? '编辑客户资料' : '新增客户资料'"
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
          <el-form-item label="关联用户" prop="userId">
            <UserSelect v-model="form.userId" :tenant-id="form.tenantId" placeholder="请选择账号用户" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别" prop="gender">
            <el-select v-model="form.gender" clearable style="width: 100%">
              <el-option v-for="item in GENDER_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="生日" prop="birthday">
            <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" placeholder="请选择生日" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="城市" prop="city">
            <el-input v-model="form.city" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="注册渠道" prop="registerChannel">
            <el-select v-model="form.registerChannel" clearable style="width: 100%">
              <el-option v-for="item in REGISTER_CHANNEL_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="会员等级" prop="memberLevel">
            <el-select v-model="form.memberLevel" style="width: 100%">
              <el-option v-for="item in MEMBER_LEVEL_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="实名状态" prop="realNameStatus">
            <el-select v-model="form.realNameStatus" style="width: 100%">
              <el-option v-for="item in REAL_NAME_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="注销状态" prop="cancelStatus">
            <el-select v-model="form.cancelStatus" style="width: 100%">
              <el-option v-for="item in CANCEL_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="注销申请时间" prop="cancelApplyTime">
            <el-date-picker
              v-model="form.cancelApplyTime"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="注销时填写"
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
  createCustomer,
  deleteCustomer,
  getCustomerPage,
  updateCustomer
} from '../../../api/system/customer'
import TenantSelect from '../../../components/TenantSelect.vue'
import UserSelect from '../../../components/UserSelect.vue'
import {
  CANCEL_STATUS_OPTIONS,
  GENDER_OPTIONS,
  MEMBER_LEVEL_OPTIONS,
  REAL_NAME_STATUS_OPTIONS,
  REGISTER_CHANNEL_OPTIONS,
  optionLabel,
  optionTagType
} from '../../../constants'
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
  userId: '',
  city: '',
  registerChannel: undefined,
  memberLevel: undefined,
  realNameStatus: undefined,
  cancelStatus: undefined
})

const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    tenantId: '0',
    userId: undefined,
    gender: undefined,
    birthday: '',
    city: '',
    registerChannel: 'h5',
    memberLevel: 0,
    realNameStatus: 0,
    cancelStatus: 0,
    cancelApplyTime: ''
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  userId: [{ required: true, message: '请选择关联用户', trigger: 'change' }],
  memberLevel: [{ required: true, message: '请选择会员等级', trigger: 'change' }],
  realNameStatus: [{ required: true, message: '请选择实名状态', trigger: 'change' }],
  cancelStatus: [{ required: true, message: '请选择注销状态', trigger: 'change' }]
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

async function loadOptions() {
  const [tenantResult, userResult] = await Promise.all([
    fetchTenantOptions(),
    fetchUserOptions(undefined)
  ])
  tenants.value = tenantResult
  users.value = userResult
}

async function loadData() {
  loading.value = true
  try {
    const result = await getCustomerPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      userId: queryForm.userId || undefined,
      city: queryForm.city || undefined,
      registerChannel: queryForm.registerChannel,
      memberLevel: queryForm.memberLevel,
      realNameStatus: queryForm.realNameStatus,
      cancelStatus: queryForm.cancelStatus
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
    userId: '',
    city: '',
    registerChannel: undefined,
    memberLevel: undefined,
    realNameStatus: undefined,
    cancelStatus: undefined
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
    userId: row.userId ?? undefined,
    gender: row.gender ?? undefined,
    birthday: row.birthday ?? '',
    city: row.city ?? '',
    registerChannel: row.registerChannel ?? 'h5',
    memberLevel: row.memberLevel ?? 0,
    realNameStatus: row.realNameStatus ?? 0,
    cancelStatus: row.cancelStatus ?? 0,
    cancelApplyTime: row.cancelApplyTime ?? ''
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
      userId: form.userId,
      gender: form.gender ?? null,
      birthday: form.birthday || null,
      city: form.city || null,
      registerChannel: form.registerChannel || null,
      memberLevel: form.memberLevel,
      realNameStatus: form.realNameStatus,
      cancelStatus: form.cancelStatus,
      cancelApplyTime: form.cancelApplyTime || null
    }
    if (isEdit.value) {
      await updateCustomer(editingId.value, payload)
      ElMessage.success('客户资料已更新')
    } else {
      await createCustomer(payload)
      ElMessage.success('客户资料已创建')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定删除用户“${userName(row.userId)}”的客户资料吗？`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteCustomer(row.id)
  ElMessage.success('客户资料已删除')
  if (rows.value.length === 1 && pagination.current > 1) pagination.current -= 1
  loadData()
}

onMounted(async () => {
  await loadOptions()
  loadData()
})
</script>
