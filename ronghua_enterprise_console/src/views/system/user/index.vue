<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="租户编号">
          <el-input
            v-model="queryForm.tenantId"
            clearable
            placeholder="全部租户"
            style="width: 135px"
          />
        </el-form-item>
        <el-form-item label="部门">
          <el-tree-select
            v-model="queryForm.deptId"
            :data="deptTree"
            :props="{ label: 'deptName', value: 'id', children: 'children' }"
            node-key="id"
            check-strictly
            clearable
            default-expand-all
            :render-after-expand="false"
            placeholder="全部部门"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="关键字">
          <el-input
            v-model="queryForm.keyword"
            clearable
            placeholder="登录名 / 姓名 / 手机号"
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 145px">
            <el-option
              v-for="item in USER_STATUS_OPTIONS"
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
        <div class="table-title">用户列表<small>统一管理账号信息、部门归属与角色授权</small></div>
        <el-button v-perm="'system:user:create'" type="primary" :icon="Plus" @click="openCreate">新增用户</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="90" />
        <el-table-column prop="tenantId" label="租户编号" width="95" align="center" />
        <el-table-column prop="username" label="登录名" min-width="130" show-overflow-tooltip />
        <el-table-column prop="nickname" label="姓名/昵称" min-width="130" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="135" />
        <el-table-column prop="email" label="邮箱" min-width="190" show-overflow-tooltip />
        <el-table-column prop="deptId" label="部门编号" width="100" align="center" />
        <el-table-column label="角色" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ formatRoleNames(row) }}</template>
        </el-table-column>
        <el-table-column prop="userType" label="用户类型" width="105">
          <template #default="{ row }">{{ optionLabel(USER_TYPE_OPTIONS, row.userType) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(USER_STATUS_OPTIONS, row.status)">
              {{ optionLabel(USER_STATUS_OPTIONS, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录" width="170" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button v-perm="'system:user:update'" link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button v-perm="'system:user:delete'" link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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
    :title="isEdit ? '编辑用户' : '新增用户'"
    width="820px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="106px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="租户编号" prop="tenantId">
            <el-input
              v-model="form.tenantId"
              placeholder="0 表示平台租户"
              style="width: 100%"
              @change="handleTenantChange"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所属部门" prop="deptId">
            <el-tree-select
              v-model="form.deptId"
              :data="deptTree"
              :props="{ label: 'deptName', value: 'id', children: 'children' }"
              node-key="id"
              check-strictly
              clearable
              default-expand-all
              :render-after-expand="false"
              placeholder="平台用户或个人用户可为空"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="登录名" prop="username">
            <el-input v-model="form.username" maxlength="64" autocomplete="off" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="姓名/昵称" prop="nickname">
            <el-input v-model="form.nickname" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" maxlength="20" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" maxlength="128" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="登录密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              autocomplete="new-password"
              :placeholder="isEdit ? '留空则不修改密码' : '请输入初始密码'"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="用户类型" prop="userType">
            <el-select v-model="form.userType" style="width: 100%">
              <el-option
                v-for="item in USER_TYPE_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="分配角色" prop="roleIds">
            <el-select
              v-model="form.roleIds"
              multiple
              filterable
              collapse-tags
              collapse-tags-tooltip
              :loading="roleLoading"
              placeholder="请选择角色"
              style="width: 100%"
            >
              <el-option
                v-for="role in roleOptions"
                :key="role.id"
                :label="role.roleName"
                :value="role.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option
                v-for="item in USER_STATUS_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="头像地址" prop="avatar">
            <el-input v-model="form.avatar" maxlength="255" placeholder="可选，填写图片地址" />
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
  createUser,
  deleteUser,
  getUserDetail,
  getUserPage,
  updateUser
} from '../../../api/system/user'
import { getDeptTree } from '../../../api/system/dept'
import { getRoleList } from '../../../api/system/role'
import {
  USER_STATUS_OPTIONS,
  USER_TYPE_OPTIONS,
  optionLabel,
  optionTagType
} from '../../../constants'
import {
  ensureTree,
  normalizeList,
  normalizePage,
  splitCsv,
  toIdArray
} from '../../../utils/data'
import { invalidateUserOptions } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const roleLoading = ref(false)
const rows = ref([])
const deptTree = ref([])
const roleOptions = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)

const queryForm = reactive({
  tenantId: undefined,
  deptId: undefined,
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
    tenantId: '0',
    deptId: undefined,
    username: '',
    nickname: '',
    phone: '',
    email: '',
    password: '',
    avatar: '',
    userType: 1,
    status: 1,
    roleIds: []
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const validatePassword = (_rule, value, callback) => {
  if (!isEdit.value && !value) {
    callback(new Error('请输入初始密码'))
    return
  }
  if (value && value.length < 6) {
    callback(new Error('密码至少 6 位'))
    return
  }
  callback()
}

const rules = {
  tenantId: [{ required: true, message: '请输入租户编号', trigger: 'change' }],
  username: [{ required: true, message: '请输入登录名', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入姓名或昵称', trigger: 'blur' }],
  password: [{ validator: validatePassword, trigger: 'blur' }],
  userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

async function loadTree() {
  const result = await getDeptTree()
  deptTree.value = ensureTree(result, { idKey: 'id', parentKey: 'parentId' })
}

async function loadRoleOptions(tenantId) {
  roleLoading.value = true
  try {
    const result = await getRoleList({ tenantId, status: 1 })
    roleOptions.value = normalizeList(result)
  } finally {
    roleLoading.value = false
  }
}

async function loadData() {
  loading.value = true
  try {
    const result = await getUserPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      deptId: queryForm.deptId,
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

function formatRoleNames(row) {
  if (Array.isArray(row.roleNames)) return row.roleNames.join('、')
  if (row.roleNames) return splitCsv(row.roleNames).join('、')
  if (Array.isArray(row.roles)) {
    return row.roles.map((role) => role.roleName || role.name).filter(Boolean).join('、')
  }
  const roleIds = toIdArray(row.roleIds)
  if (!roleIds.length) return '-'
  return roleOptions.value
    .filter((role) => roleIds.includes(role.id))
    .map((role) => role.roleName)
    .join('、') || roleIds.join('、')
}

function handleSearch() {
  pagination.current = 1
  loadData()
}

function handleReset() {
  queryForm.tenantId = undefined
  queryForm.deptId = undefined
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

async function openCreate() {
  resetForm()
  dialogVisible.value = true
  await loadRoleOptions(form.tenantId)
  nextTick(() => formRef.value?.clearValidate())
}

function applyDetail(detail, fallback) {
  const user = detail?.user ?? detail ?? fallback
  Object.assign(form, emptyForm(), {
    tenantId: user.tenantId ?? fallback.tenantId ?? '0',
    deptId: user.deptId ?? undefined,
    username: user.username ?? '',
    nickname: user.nickname ?? '',
    phone: user.phone ?? '',
    email: user.email ?? '',
    avatar: user.avatar ?? '',
    userType: user.userType ?? 1,
    status: user.status ?? 1,
    password: '',
    roleIds: toIdArray(detail?.roleIds ?? user.roleIds ?? fallback.roleIds)
  })
}

async function openEdit(row) {
  editingId.value = row.id
  applyDetail(row, row)
  dialogVisible.value = true
  await loadRoleOptions(form.tenantId)
  try {
    const detail = await getUserDetail(row.id)
    applyDetail(detail, row)
  } catch {
    // 后端暂未提供详情接口时，使用分页行中的字段继续编辑。
  }
  nextTick(() => formRef.value?.clearValidate())
}

async function handleTenantChange() {
  form.roleIds = []
  await loadRoleOptions(form.tenantId)
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      tenantId: form.tenantId,
      deptId: form.deptId ?? null,
      username: form.username.trim(),
      nickname: form.nickname.trim(),
      phone: form.phone || null,
      email: form.email || null,
      avatar: form.avatar || null,
      userType: form.userType,
      status: form.status,
      roleIds: form.roleIds
    }
    if (!isEdit.value || form.password) {
      payload.password = form.password
    }

    if (isEdit.value) {
      await updateUser(editingId.value, payload)
      ElMessage.success('用户已更新')
    } else {
      await createUser(payload)
      ElMessage.success('用户已创建')
    }

    dialogVisible.value = false
    invalidateUserOptions()
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定删除用户“${row.nickname || row.username}”吗？`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteUser(row.id)
  ElMessage.success('用户已删除')
  if (rows.value.length === 1 && pagination.current > 1) {
    pagination.current -= 1
  }
  invalidateUserOptions()
  loadData()
}

onMounted(async () => {
  await Promise.all([loadData(), loadTree(), loadRoleOptions(0)])
})
</script>