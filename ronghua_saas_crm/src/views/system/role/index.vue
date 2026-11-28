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
        <el-form-item label="关键字">
          <el-input
            v-model="queryForm.keyword"
            clearable
            placeholder="角色名称 / 编码"
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 140px">
            <el-option
              v-for="item in ENABLE_STATUS_OPTIONS"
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
        <div class="table-title">角色列表<small>配置角色数据范围、菜单权限与操作权限</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增角色</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="90" />
        <el-table-column prop="tenantId" label="租户编号" width="95" align="center" />
        <el-table-column prop="roleName" label="角色名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="roleCode" label="角色编码" min-width="170" show-overflow-tooltip />
        <el-table-column label="所属应用" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ appName(row.appId) }}</template>
        </el-table-column>
        <el-table-column prop="roleType" label="角色类型" width="110">
          <template #default="{ row }">{{ optionLabel(ROLE_TYPE_OPTIONS, row.roleType) }}</template>
        </el-table-column>
        <el-table-column prop="dataScope" label="数据范围" width="135">
          <template #default="{ row }">{{ optionLabel(DATA_SCOPE_OPTIONS, row.dataScope) }}</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(ENABLE_STATUS_OPTIONS, row.status)">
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
    :title="isEdit ? '编辑角色与权限' : '新增角色与权限'"
    width="1040px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="106px">
      <el-row :gutter="18">
        <el-col :span="8">
          <el-form-item label="租户编号" prop="tenantId">
            <el-input v-model="form.tenantId" placeholder="0 表示平台租户" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="所属应用" prop="appId">
            <el-select v-model="form.appId" filterable style="width: 100%">
              <el-option label="租户内全部应用" :value="'0'" />
              <el-option
                v-for="app in appOptions"
                :key="app.id"
                :label="app.appName"
                :value="app.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="角色类型" prop="roleType">
            <el-select v-model="form.roleType" style="width: 100%">
              <el-option
                v-for="item in ROLE_TYPE_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="角色名称" prop="roleName">
            <el-input v-model="form.roleName" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="角色编码" prop="roleCode">
            <el-input v-model="form.roleCode" maxlength="64" placeholder="请输入角色编码" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="数据范围" prop="dataScope">
            <el-select v-model="form.dataScope" style="width: 100%">
              <el-option
                v-for="item in DATA_SCOPE_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="排序" prop="sort">
            <el-input-number v-model="form.sort" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option
                v-for="item in ENABLE_STATUS_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-divider content-position="left">菜单与权限配置</el-divider>

      <el-alert
        title="父子节点分别授权，保存时会同步更新菜单权限与操作权限。"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 12px"
      />

      <el-input
        v-model="treeKeyword"
        clearable
        :prefix-icon="Search"
        placeholder="搜索菜单名称、权限名称或权限编码"
        style="width: 360px; margin-bottom: 10px"
      />

      <div v-loading="treeLoading" class="rbac-tree-panel">
        <el-tree
          ref="rbacTreeRef"
          :data="rbacTreeData"
          node-key="id"
          show-checkbox
          check-strictly
          default-expand-all
          :props="{ label: 'label', children: 'children', class: treeNodeClass }"
          :filter-node-method="filterTreeNode"
          empty-text="暂无菜单或权限点数据"
        >
          <template #default="{ data }">
            <span class="rbac-tree-node">
              <span>{{ data.label }}</span>
              <el-tag v-if="data.nodeType === 'menu'" size="small" :type="menuTagType(data.menuType)">
                {{ menuTypeLabel(data.menuType) }}
              </el-tag>
              <el-tag v-else-if="data.nodeType === 'permission'" size="small" type="info">
                权限点
              </el-tag>
            </span>
          </template>
        </el-tree>
      </div>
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
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createRole,
  deleteRole,
  getMenuTree,
  getPermissionList,
  getRoleDetail,
  getRolePage,
  updateRole
} from '../../../api/system/role'
import { getAppList } from '../../../api/system/app'
import {
  DATA_SCOPE_OPTIONS,
  ENABLE_STATUS_OPTIONS,
  MENU_TYPE_OPTIONS,
  ROLE_TYPE_OPTIONS,
  optionLabel,
  optionTagType
} from '../../../constants'
import {
  ensureTree,
  normalizeList,
  normalizePage,
  toIdArray,
  toIdString
} from '../../../utils/data'

const loading = ref(false)
const submitting = ref(false)
const treeLoading = ref(false)
const rows = ref([])
const appOptions = ref([])
const rbacTreeData = ref([])
const rbacTreeRef = ref()
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)
const treeKeyword = ref('')
const rbacLoaded = ref(false)

const queryForm = reactive({
  tenantId: undefined,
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
    appId: '0',
    roleCode: '',
    roleName: '',
    roleType: 2,
    dataScope: 4,
    sort: 0,
    status: 1
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请输入租户编号', trigger: 'change' }],
  appId: [{ required: true, message: '请选择所属应用', trigger: 'change' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleType: [{ required: true, message: '请选择角色类型', trigger: 'change' }],
  dataScope: [{ required: true, message: '请选择数据范围', trigger: 'change' }],
  sort: [{ required: true, message: '请输入排序值', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const appNameMap = computed(() => {
  return new Map(appOptions.value.map((app) => [toIdString(app.id), app.appName]))
})

function appName(appId) {
  if (!appId || toIdString(appId) === '0') return '租户内全部应用'
  return appNameMap.value.get(toIdString(appId)) || `应用 #${appId}`
}

function menuTypeLabel(type) {
  return optionLabel(MENU_TYPE_OPTIONS, type)
}

function treeNodeClass(data) {
  return data.nodeType === 'group' ? 'rbac-group-row' : ''
}
function menuTagType(type) {
  return optionTagType(MENU_TYPE_OPTIONS, type)
}

function mapMenuNodes(nodes) {
  return nodes.map((node) => ({
    id: `menu:${node.id}`,
    rawId: node.id,
    label: node.menuName || node.label || `菜单 #${node.id}`,
    nodeType: 'menu',
    menuType: node.menuType,
    children: mapMenuNodes(node.children || [])
  }))
}

function mapPermissionNodes(list) {
  return list.map((item) => ({
    id: `permission:${item.id}`,
    rawId: item.id,
    label: item.permName || item.permCode || `权限点 #${item.id}`,
    nodeType: 'permission',
    permCode: item.permCode || '',
    children: []
  }))
}

async function loadRbacData() {
  treeLoading.value = true
  try {
    const [menuResult, permissionResult] = await Promise.all([
      getMenuTree(),
      getPermissionList()
    ])
    const menuTree = ensureTree(menuResult, {
      idKey: 'id',
      parentKey: 'parentId',
      childrenKey: 'children'
    })
    const permissions = normalizeList(permissionResult)

    rbacTreeData.value = [
      {
        id: 'group:menu',
        label: '菜单权限',
        nodeType: 'group',
        children: mapMenuNodes(menuTree)
      },
      {
        id: 'group:permission',
        label: '接口与操作权限点',
        nodeType: 'group',
        children: mapPermissionNodes(permissions)
      }
    ]
    rbacLoaded.value = true
  } finally {
    treeLoading.value = false
  }
}

async function ensureRbacData() {
  if (!rbacLoaded.value) {
    await loadRbacData()
  }
}

async function loadApps() {
  const result = await getAppList()
  appOptions.value = normalizeList(result)
}

async function loadData() {
  loading.value = true
  try {
    const result = await getRolePage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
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

function handleSearch() {
  pagination.current = 1
  loadData()
}

function handleReset() {
  queryForm.tenantId = undefined
  queryForm.keyword = ''
  queryForm.status = undefined
  pagination.current = 1
  loadData()
}

function resetForm() {
  editingId.value = null
  treeKeyword.value = ''
  Object.assign(form, emptyForm())
  nextTick(() => {
    formRef.value?.clearValidate()
    rbacTreeRef.value?.setCheckedKeys([])
  })
}

function applyRole(source) {
  const role = source?.role ?? source ?? {}
  Object.assign(form, emptyForm(), {
    tenantId: role.tenantId ?? '0',
    appId: role.appId ?? '0',
    roleCode: role.roleCode ?? '',
    roleName: role.roleName ?? '',
    roleType: role.roleType ?? 2,
    dataScope: role.dataScope ?? 4,
    sort: role.sort ?? 0,
    status: role.status ?? 1
  })
}

function extractCheckedKeys(detail, fallback) {
  const menuIds = toIdArray(detail?.menuIds ?? detail?.role?.menuIds ?? fallback?.menuIds)
  const permissionIds = toIdArray(
    detail?.permissionIds ?? detail?.role?.permissionIds ?? fallback?.permissionIds
  )
  return [
    ...menuIds.map((id) => `menu:${id}`),
    ...permissionIds.map((id) => `permission:${id}`)
  ]
}

async function openCreate() {
  resetForm()
  dialogVisible.value = true
  await ensureRbacData()
  await nextTick()
  rbacTreeRef.value?.setCheckedKeys([])
}

async function openEdit(row) {
  editingId.value = row.id
  applyRole(row)
  dialogVisible.value = true
  await ensureRbacData()

  let detail = row
  try {
    detail = await getRoleDetail(row.id)
    applyRole(detail)
  } catch {
    // 后端未提供详情接口时，退回分页行数据并保留已有菜单/权限 ID。
  }

  await nextTick()
  rbacTreeRef.value?.setCheckedKeys(extractCheckedKeys(detail, row), false)
}

async function handleSubmit() {
  await formRef.value.validate()
  const checkedKeys = rbacTreeRef.value?.getCheckedKeys(false) || []
  const menuIds = checkedKeys
    .filter((key) => key.startsWith('menu:'))
    .map((key) => key.slice(5))
  const permissionIds = checkedKeys
    .filter((key) => key.startsWith('permission:'))
    .map((key) => key.slice(11))

  submitting.value = true
  try {
    const payload = {
      tenantId: form.tenantId,
      appId: form.appId,
      roleCode: form.roleCode.trim(),
      roleName: form.roleName.trim(),
      roleType: form.roleType,
      dataScope: form.dataScope,
      sort: form.sort,
      status: form.status,
      menuIds,
      permissionIds
    }

    if (isEdit.value) {
      await updateRole(editingId.value, payload)
      ElMessage.success('角色及权限已更新')
    } else {
      await createRole(payload)
      ElMessage.success('角色及权限已创建')
    }

    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定删除角色“${row.roleName}”吗？角色关联的菜单和权限关系将一并清理。`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteRole(row.id)
  ElMessage.success('角色已删除')
  if (rows.value.length === 1 && pagination.current > 1) {
    pagination.current -= 1
  }
  loadData()
}

function filterTreeNode(value, data) {
  if (!value) return true
  const keyword = String(value).toLowerCase()
  return [data.label, data.permCode].some((text) =>
    String(text || '').toLowerCase().includes(keyword)
  )
}

watch(treeKeyword, (value) => {
  rbacTreeRef.value?.filter(value)
})

onMounted(() => {
  loadData()
  loadApps()
  loadRbacData()
})
</script>