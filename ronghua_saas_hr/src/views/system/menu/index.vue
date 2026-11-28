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
        <el-form-item label="菜单名称">
          <el-input v-model="queryForm.keyword" clearable placeholder="菜单 / 权限编码" style="width: 190px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="菜单类型">
          <el-select v-model="queryForm.menuType" clearable placeholder="全部类型" style="width: 120px">
            <el-option v-for="item in MENU_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="可见性">
          <el-select v-model="queryForm.visible" clearable placeholder="全部" style="width: 110px">
            <el-option v-for="item in VISIBLE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
        <div class="table-title">菜单管理<small>按应用维护目录、菜单、按钮三级导航与权限标识</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate()">新增菜单</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="treeRows"
        row-key="id"
        :tree-props="{ children: 'children' }"
        default-expand-all
        border
      >
        <el-table-column prop="menuName" label="菜单名称" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="menu-name-cell">
              <el-icon><component :is="resolveIcon(row.icon)" /></el-icon>
              <span>{{ row.menuName }}</span>
            </span>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(MENU_TYPE_OPTIONS, row.menuType)" size="small">
              {{ optionLabel(MENU_TYPE_OPTIONS, row.menuType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="租户" width="150" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column label="应用" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">{{ appName(row.appId) }}</template>
        </el-table-column>
        <el-table-column prop="path" label="路由地址" min-width="150" show-overflow-tooltip />
        <el-table-column prop="component" label="组件路径" min-width="190" show-overflow-tooltip />
        <el-table-column prop="permCode" label="权限标识" min-width="170" show-overflow-tooltip>
          <template #default="{ row }"><span class="mono-text">{{ row.permCode || '-' }}</span></template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column label="可见" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(VISIBLE_OPTIONS, row.visible)" size="small">
              {{ optionLabel(VISIBLE_OPTIONS, row.visible) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(ENABLE_STATUS_OPTIONS, row.status)" size="small">
              {{ optionLabel(ENABLE_STATUS_OPTIONS, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button link type="primary" :icon="Plus" @click="openCreate(row)">子菜单</el-button>
              <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>

  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑菜单' : '新增菜单'"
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
          <el-form-item label="所属应用" prop="appId">
            <AppSelect v-model="form.appId" placeholder="请选择应用" @change="form.parentId = '0'" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="上级菜单" prop="parentId">
            <el-tree-select
              v-model="form.parentId"
              :data="parentTreeOptions"
              :props="{ label: 'menuName', value: 'id', children: 'children' }"
              node-key="id"
              check-strictly
              default-expand-all
              :render-after-expand="false"
              placeholder="请选择上级菜单"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="菜单类型" prop="menuType">
            <el-select v-model="form.menuType" style="width: 100%">
              <el-option v-for="item in MENU_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="菜单名称" prop="menuName">
            <el-input v-model="form.menuName" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="图标" prop="icon">
            <el-input v-model="form.icon" maxlength="64" placeholder="Element Plus 图标名称，如 setting" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="路由地址" prop="path">
            <el-input v-model="form.path" maxlength="128" placeholder="如 system 或 tenant" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="组件路径" prop="component">
            <el-input v-model="form.component" maxlength="128" placeholder="如 system/tenant/index" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="权限标识" prop="permCode">
            <el-input v-model="form.permCode" maxlength="128" placeholder="按钮必填，如 system:user:add" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="排序" prop="sort">
            <el-input-number v-model="form.sort" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="是否可见" prop="visible">
            <el-select v-model="form.visible" style="width: 100%">
              <el-option v-for="item in VISIBLE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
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
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createMenu,
  deleteMenu,
  getMenuTree,
  updateMenu
} from '../../../api/system/menu'
import TenantSelect from '../../../components/TenantSelect.vue'
import AppSelect from '../../../components/AppSelect.vue'
import {
  ENABLE_STATUS_OPTIONS,
  MENU_TYPE_OPTIONS,
  VISIBLE_OPTIONS,
  optionLabel,
  optionTagType
} from '../../../constants'
import { buildTree, normalizeList, toIdString } from '../../../utils/data'
import { fetchAppOptions, fetchTenantOptions } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const treeRows = ref([])
const allMenus = ref([])
const tenants = ref([])
const apps = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)

const queryForm = reactive({
  tenantId: undefined,
  appId: undefined,
  keyword: '',
  menuType: undefined,
  visible: undefined,
  status: undefined
})

function emptyForm() {
  return {
    tenantId: '0',
    appId: undefined,
    parentId: '0',
    menuName: '',
    menuType: 1,
    path: '',
    component: '',
    icon: '',
    permCode: '',
    sort: 0,
    visible: 1,
    status: 1
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  appId: [{ required: true, message: '请选择所属应用', trigger: 'change' }],
  parentId: [{ required: true, message: '请选择上级菜单', trigger: 'change' }],
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
  sort: [{ required: true, message: '请输入排序值', trigger: 'change' }],
  visible: [{ required: true, message: '请选择是否可见', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const tenantMap = computed(() => new Map(tenants.value.map((item) => [toIdString(item.id), item])))
const appMap = computed(() => new Map(apps.value.map((item) => [toIdString(item.id), item])))

// 数据库中的图标名可能来自旧系统，做常见别名映射并对未知图标回退为 Grid。
const ICON_ALIASES = {
  tree: 'Share',
  peoples: 'UserFilled',
  component: 'Grid',
  form: 'Document',
  log: 'Tickets'
}

function resolveIcon(name) {
  if (!name) return ElementPlusIconsVue.Grid
  const normalized = ICON_ALIASES[String(name).toLowerCase()] || String(name)
  const key = normalized.charAt(0).toUpperCase() + normalized.slice(1)
  return ElementPlusIconsVue[key] || ElementPlusIconsVue.Grid
}

function tenantName(id) {
  const tenant = tenantMap.value.get(toIdString(id))
  return tenant ? tenant.tenantName || tenant.tenantCode : id || '-'
}
function appName(id) {
  if (!id) return '-'
  return appMap.value.get(toIdString(id))?.appName || `应用 #${id}`
}

function collectSubtreeIds(nodes, targetId, matched = false) {
  const ids = new Set()
  nodes.forEach((node) => {
    const isTarget = matched || node.id === targetId
    if (isTarget) ids.add(node.id)
    collectSubtreeIds(node.children || [], targetId, isTarget).forEach((id) => ids.add(id))
  })
  return ids
}
function excludeSubtree(nodes, excludedIds) {
  return nodes
    .filter((node) => !excludedIds.has(node.id))
    .map((node) => ({ ...node, children: excludeSubtree(node.children || [], excludedIds) }))
}

const parentTreeOptions = computed(() => {
  const tenantId = toIdString(form.tenantId)
  const appId = toIdString(form.appId)
  let data = buildTree(
    allMenus.value.filter(
      (item) =>
        (!tenantId || toIdString(item.tenantId) === tenantId) &&
        (!appId || toIdString(item.appId) === appId)
    )
  )
  if (isEdit.value) {
    data = excludeSubtree(data, collectSubtreeIds(data, editingId.value))
  }
  return [{ id: '0', menuName: '顶级菜单', children: data }]
})

async function loadOptions() {
  const [tenantResult, appResult] = await Promise.all([
    fetchTenantOptions(),
    fetchAppOptions(undefined)
  ])
  tenants.value = tenantResult
  apps.value = appResult
}

async function loadAllMenus() {
  const result = await getMenuTree()
  allMenus.value = normalizeList(result)
}

async function loadData() {
  loading.value = true
  try {
    const result = await getMenuTree({
      tenantId: queryForm.tenantId,
      appId: queryForm.appId,
      keyword: queryForm.keyword || undefined,
      menuType: queryForm.menuType,
      visible: queryForm.visible,
      status: queryForm.status
    })
    treeRows.value = buildTree(normalizeList(result))
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  loadData()
}
function handleReset() {
  Object.assign(queryForm, {
    tenantId: undefined,
    appId: undefined,
    keyword: '',
    menuType: undefined,
    visible: undefined,
    status: undefined
  })
  loadData()
}

function resetForm() {
  editingId.value = null
  Object.assign(form, emptyForm())
  nextTick(() => formRef.value?.clearValidate())
}

function openCreate(parent) {
  resetForm()
  if (parent) {
    form.tenantId = parent.tenantId ?? '0'
    form.appId = parent.appId ?? undefined
    form.parentId = parent.id
    form.menuType = 1
  }
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, emptyForm(), {
    tenantId: row.tenantId ?? '0',
    appId: row.appId ?? undefined,
    parentId: row.parentId ?? '0',
    menuName: row.menuName ?? '',
    menuType: row.menuType ?? 1,
    path: row.path ?? '',
    component: row.component ?? '',
    icon: row.icon ?? '',
    permCode: row.permCode ?? '',
    sort: row.sort ?? 0,
    visible: row.visible ?? 1,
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
      parentId: form.parentId || '0',
      menuName: form.menuName.trim(),
      menuType: form.menuType,
      path: form.path || null,
      component: form.component || null,
      icon: form.icon || null,
      permCode: form.permCode || null,
      sort: form.sort,
      visible: form.visible,
      status: form.status
    }
    if (isEdit.value) {
      await updateMenu(editingId.value, payload)
      ElMessage.success('菜单已更新')
    } else {
      await createMenu(payload)
      ElMessage.success('菜单已创建')
    }
    dialogVisible.value = false
    await Promise.all([loadData(), loadAllMenus()])
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定删除菜单“${row.menuName}”吗？请确认其下没有子菜单，且已从角色中解绑。`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteMenu(row.id)
  ElMessage.success('菜单已删除')
  await Promise.all([loadData(), loadAllMenus()])
}

onMounted(async () => {
  await Promise.all([loadOptions(), loadAllMenus()])
  loadData()
})
</script>
