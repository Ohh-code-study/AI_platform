<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="租户">
          <TenantSelect v-model="queryForm.tenantId" placeholder="全部租户" style="width: 200px" />
        </el-form-item>
        <el-form-item label="邀请令牌">
          <el-input v-model="queryForm.token" clearable placeholder="令牌内容" style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="邀请类型">
          <el-select v-model="queryForm.inviteType" clearable placeholder="全部类型" style="width: 130px">
            <el-option v-for="item in INVITE_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用人">
          <el-input v-model="queryForm.usedBy" clearable placeholder="用户 ID" style="width: 140px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">邀请入职<small>生成邀请令牌、指定入职部门与默认角色</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增邀请</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="150" show-overflow-tooltip />
        <el-table-column label="租户" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column label="邀请令牌" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="mono-text">{{ row.token }}</span>
          </template>
        </el-table-column>
        <el-table-column label="邀请类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(INVITE_TYPE_OPTIONS, row.inviteType)">
              {{ optionLabel(INVITE_TYPE_OPTIONS, row.inviteType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="入职部门" min-width="130" show-overflow-tooltip>
          <template #default="{ row }">{{ deptName(row.deptId) }}</template>
        </el-table-column>
        <el-table-column label="默认角色" min-width="170" show-overflow-tooltip>
          <template #default="{ row }">{{ roleNames(row.roleIds) }}</template>
        </el-table-column>
        <el-table-column prop="expireTime" label="过期时间" width="170" />
        <el-table-column label="邀请状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="inviteState(row).type">{{ inviteState(row).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="使用人" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ userName(row.usedBy) }}</template>
        </el-table-column>
        <el-table-column prop="usedTime" label="使用时间" width="170" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button link type="primary" :icon="CopyDocument" @click="copyToken(row.token)">复制</el-button>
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
    :title="isEdit ? '编辑邀请' : '新增邀请'"
    width="820px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="106px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="所属租户" prop="tenantId">
            <TenantSelect v-model="form.tenantId" @change="handleTenantChange" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邀请类型" prop="inviteType">
            <el-select v-model="form.inviteType" style="width: 100%">
              <el-option v-for="item in INVITE_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="18">
          <el-form-item label="邀请令牌" prop="token">
            <el-input v-model="form.token" maxlength="64" placeholder="可点击右侧生成">
              <template #append>
                <el-button @click="generateToken">生成</el-button>
              </template>
            </el-input>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label-width="10px">
            <el-button :icon="CopyDocument" @click="copyToken(form.token)">复制</el-button>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="入职部门" prop="deptId">
            <el-tree-select
              v-model="form.deptId"
              :data="formDeptTree"
              :props="{ label: 'deptName', value: 'id', children: 'children' }"
              node-key="id"
              check-strictly
              clearable
              default-expand-all
              :render-after-expand="false"
              placeholder="可留空"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="过期时间" prop="expireTime">
            <el-date-picker
              v-model="form.expireTime"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="请选择过期时间"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="默认角色" prop="roleIds">
            <el-select v-model="form.roleIds" multiple filterable collapse-tags collapse-tags-tooltip placeholder="入职后自动授予的角色" style="width: 100%">
              <el-option v-for="role in formRoleOptions" :key="role.id" :label="role.roleName" :value="role.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="创建人" prop="createBy">
            <UserSelect v-model="form.createBy" :tenant-id="form.tenantId" placeholder="请选择创建人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="使用人" prop="usedBy">
            <UserSelect v-model="form.usedBy" :tenant-id="form.tenantId" placeholder="未使用时留空" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="使用时间" prop="usedTime">
            <el-date-picker
              v-model="form.usedTime"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="未使用时留空"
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
import { CopyDocument, Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createInvite,
  deleteInvite,
  getInvitePage,
  updateInvite
} from '../../../api/system/invite'
import { getDeptTree } from '../../../api/system/dept'
import { getRoleList } from '../../../api/system/role'
import TenantSelect from '../../../components/TenantSelect.vue'
import UserSelect from '../../../components/UserSelect.vue'
import { INVITE_TYPE_OPTIONS, optionLabel, optionTagType } from '../../../constants'
import {
  buildTree,
  normalizeList,
  normalizePage,
  parseJson,
  toIdArray,
  toIdString
} from '../../../utils/data'
import { fetchTenantOptions, fetchUserOptions, userLabel } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const deptList = ref([])
const tenants = ref([])
const users = ref([])
const allRoles = ref([])
const formRoleOptions = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)

const queryForm = reactive({
  tenantId: undefined,
  token: '',
  inviteType: undefined,
  usedBy: ''
})

const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    tenantId: '0',
    token: '',
    deptId: undefined,
    roleIds: [],
    inviteType: 1,
    expireTime: '',
    usedBy: undefined,
    usedTime: '',
    createBy: '1'
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  token: [{ required: true, message: '请输入或生成邀请令牌', trigger: 'blur' }],
  inviteType: [{ required: true, message: '请选择邀请类型', trigger: 'change' }],
  expireTime: [{ required: true, message: '请选择过期时间', trigger: 'change' }],
  createBy: [{ required: true, message: '请选择创建人', trigger: 'change' }]
}

const formDeptTree = computed(() =>
  buildTree(
    deptList.value.filter(
      (item) => !form.tenantId || toIdString(item.tenantId) === toIdString(form.tenantId)
    )
  )
)
const tenantMap = computed(() => new Map(tenants.value.map((item) => [toIdString(item.id), item])))
const userMap = computed(() => new Map(users.value.map((item) => [toIdString(item.id), item])))
const deptMap = computed(() => new Map(deptList.value.map((item) => [toIdString(item.id), item])))
const roleMap = computed(() => new Map(allRoles.value.map((item) => [toIdString(item.id), item])))

function tenantName(id) {
  const tenant = tenantMap.value.get(toIdString(id))
  return tenant ? tenant.tenantName || tenant.tenantCode : id || '-'
}
function userName(id) {
  if (!id) return '-'
  const user = userMap.value.get(toIdString(id))
  return user ? userLabel(user) : `用户 #${id}`
}
function deptName(id) {
  if (!id) return '-'
  return deptMap.value.get(toIdString(id))?.deptName || `部门 #${id}`
}
function roleNames(value) {
  const ids = toIdArray(parseJson(value, []))
  if (!ids.length) return '-'
  return ids.map((id) => roleMap.value.get(id)?.roleName || `角色 #${id}`).join('、')
}
function inviteState(row) {
  if (row.usedBy) return { label: '已使用', type: 'info' }
  if (row.expireTime && new Date(String(row.expireTime).replace(/-/g, '/')).getTime() < Date.now()) {
    return { label: '已过期', type: 'danger' }
  }
  return { label: '待使用', type: 'success' }
}

async function loadOptions() {
  const [deptResult, tenantResult, userResult, roleResult] = await Promise.all([
    getDeptTree(),
    fetchTenantOptions(),
    fetchUserOptions(undefined),
    getRoleList()
  ])
  deptList.value = Array.isArray(deptResult) ? deptResult : []
  tenants.value = tenantResult
  users.value = userResult
  allRoles.value = normalizeList(roleResult)
}

async function loadFormRoles(tenantId) {
  const result = await getRoleList({ tenantId, status: 1 })
  formRoleOptions.value = normalizeList(result)
}

async function loadData() {
  loading.value = true
  try {
    const result = await getInvitePage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      token: queryForm.token || undefined,
      inviteType: queryForm.inviteType,
      usedBy: queryForm.usedBy || undefined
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
  Object.assign(queryForm, { tenantId: undefined, token: '', inviteType: undefined, usedBy: '' })
  pagination.current = 1
  loadData()
}

function resetForm() {
  editingId.value = null
  Object.assign(form, emptyForm())
  nextTick(() => formRef.value?.clearValidate())
}

function generateToken() {
  const random = Math.random().toString(36).slice(2, 12)
  form.token = `${Date.now().toString(36)}${random}${Math.random().toString(36).slice(2, 10)}`
}

async function copyToken(token) {
  if (!token) {
    ElMessage.warning('邀请令牌为空')
    return
  }
  try {
    await navigator.clipboard.writeText(token)
    ElMessage.success('邀请令牌已复制')
  } catch {
    ElMessage.warning('复制失败，请手动选择文本复制')
  }
}

async function openCreate() {
  resetForm()
  form.token = ''
  dialogVisible.value = true
  await loadFormRoles(form.tenantId)
}

async function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, emptyForm(), {
    tenantId: row.tenantId ?? '0',
    token: row.token ?? '',
    deptId: row.deptId ?? undefined,
    roleIds: toIdArray(parseJson(row.roleIds, [])),
    inviteType: row.inviteType ?? 1,
    expireTime: row.expireTime ?? '',
    usedBy: row.usedBy ?? undefined,
    usedTime: row.usedTime ?? '',
    createBy: row.createBy ?? '1'
  })
  dialogVisible.value = true
  await loadFormRoles(form.tenantId)
  nextTick(() => formRef.value?.clearValidate())
}

async function handleTenantChange() {
  form.deptId = undefined
  form.roleIds = []
  form.usedBy = undefined
  await loadFormRoles(form.tenantId)
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      tenantId: form.tenantId,
      token: form.token.trim(),
      deptId: form.deptId || null,
      roleIds: JSON.stringify(toIdArray(form.roleIds)),
      inviteType: form.inviteType,
      expireTime: form.expireTime,
      usedBy: form.usedBy || null,
      usedTime: form.usedTime || null,
      createBy: form.createBy
    }
    if (isEdit.value) {
      await updateInvite(editingId.value, payload)
      ElMessage.success('邀请已更新')
    } else {
      await createInvite(payload)
      ElMessage.success('邀请已创建')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该邀请吗？删除后邀请链接将立即失效。', '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
  await deleteInvite(row.id)
  ElMessage.success('邀请已删除')
  if (rows.value.length === 1 && pagination.current > 1) pagination.current -= 1
  loadData()
}

onMounted(async () => {
  await loadOptions()
  loadData()
})
</script>
