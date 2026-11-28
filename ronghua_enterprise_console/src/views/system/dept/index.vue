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
            placeholder="部门名称 / 编码"
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 140px">
            <el-option
              v-for="item in DEPT_STATUS_OPTIONS"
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
        <div class="table-title">部门列表<small>维护企业组织架构与部门层级关系</small></div>
        <el-button v-perm="'system:dept:create'" type="primary" :icon="Plus" @click="openCreate">新增部门</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="90" />
        <el-table-column prop="tenantId" label="租户编号" width="100" align="center" />
        <el-table-column prop="deptName" label="部门名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="deptCode" label="部门编码" min-width="150" show-overflow-tooltip />
        <el-table-column prop="parentId" label="上级编号" width="100" align="center" />
        <el-table-column prop="leaderId" label="负责人编号" width="110" align="center" />
        <el-table-column prop="source" label="来源" width="110">
          <template #default="{ row }">{{ optionLabel(DEPT_SOURCE_OPTIONS, row.source) }}</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(DEPT_STATUS_OPTIONS, row.status)">
              {{ optionLabel(DEPT_STATUS_OPTIONS, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button v-perm="'system:dept:update'" link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button v-perm="'system:dept:delete'" link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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
    :title="isEdit ? '编辑部门' : '新增部门'"
    width="760px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="106px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="租户编号" prop="tenantId">
            <el-input v-model="form.tenantId" placeholder="0 表示平台租户" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="上级部门" prop="parentId">
            <el-tree-select
              v-model="form.parentId"
              :data="parentTreeOptions"
              :props="{ label: 'deptName', value: 'id', children: 'children' }"
              node-key="id"
              check-strictly
              default-expand-all
              :render-after-expand="false"
              placeholder="请选择上级部门"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="部门名称" prop="deptName">
            <el-input v-model="form.deptName" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="部门编码" prop="deptCode">
            <el-input v-model="form.deptCode" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="负责人编号" prop="leaderId">
            <el-input
              v-model="form.leaderId"
              placeholder="可留空"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="数据来源" prop="source">
            <el-select v-model="form.source" style="width: 100%">
              <el-option
                v-for="item in DEPT_SOURCE_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="外部部门编号" prop="sourceId">
            <el-input v-model="form.sourceId" maxlength="64" placeholder="非同步部门可留空" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="排序" prop="sort">
            <el-input-number v-model="form.sort" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option
                v-for="item in DEPT_STATUS_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createDept,
  deleteDept,
  getDeptPage,
  getDeptTree,
  updateDept
} from '../../../api/system/dept'
import {
  DEPT_SOURCE_OPTIONS,
  DEPT_STATUS_OPTIONS,
  optionLabel,
  optionTagType
} from '../../../constants'
import { ensureTree, normalizePage } from '../../../utils/data'

const loading = ref(false)
const submitting = ref(false)
const treeLoading = ref(false)
const rows = ref([])
const deptTree = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)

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
    parentId: '0',
    deptName: '',
    deptCode: '',
    leaderId: undefined,
    source: 'local',
    sourceId: '',
    sort: 0,
    status: 1
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请输入租户编号', trigger: 'change' }],
  parentId: [{ required: true, message: '请选择上级部门', trigger: 'change' }],
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
  source: [{ required: true, message: '请选择数据来源', trigger: 'change' }],
  sort: [{ required: true, message: '请输入排序值', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

function collectSubtreeIds(nodes, targetId, matched = false) {
  const ids = new Set()
  nodes.forEach((node) => {
    const isTarget = matched || node.id === targetId
    if (isTarget) ids.add(node.id)
    const childIds = collectSubtreeIds(node.children || [], targetId, isTarget)
    childIds.forEach((id) => ids.add(id))
  })
  return ids
}

function excludeSubtree(nodes, excludedIds) {
  return nodes
    .filter((node) => !excludedIds.has(node.id))
    .map((node) => ({
      ...node,
      children: excludeSubtree(node.children || [], excludedIds)
    }))
}

const parentTreeOptions = computed(() => {
  let data = deptTree.value
  if (isEdit.value) {
    data = excludeSubtree(data, collectSubtreeIds(data, editingId.value))
  }
  return [{ id: '0', deptName: '无上级部门（顶级）', children: data }]
})

async function loadTree() {
  treeLoading.value = true
  try {
    const result = await getDeptTree()
    deptTree.value = ensureTree(result, { idKey: 'id', parentKey: 'parentId' })
  } finally {
    treeLoading.value = false
  }
}

async function loadData() {
  loading.value = true
  try {
    const result = await getDeptPage({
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
    parentId: row.parentId ?? '0',
    deptName: row.deptName ?? '',
    deptCode: row.deptCode ?? '',
    leaderId: row.leaderId ?? undefined,
    source: row.source ?? 'local',
    sourceId: row.sourceId ?? '',
    sort: row.sort ?? 0,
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
      parentId: form.parentId ?? '0',
      deptName: form.deptName.trim(),
      deptCode: form.deptCode || null,
      leaderId: form.leaderId || null,
      source: form.source,
      sourceId: form.sourceId || null,
      sort: form.sort,
      status: form.status
    }

    if (isEdit.value) {
      await updateDept(editingId.value, payload)
      ElMessage.success('部门已更新')
    } else {
      await createDept(payload)
      ElMessage.success('部门已创建')
    }

    dialogVisible.value = false
    await Promise.all([loadData(), loadTree()])
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定删除部门“${row.deptName}”吗？请确认其下没有子部门或用户。`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteDept(row.id)
  ElMessage.success('部门已删除')
  if (rows.value.length === 1 && pagination.current > 1) {
    pagination.current -= 1
  }
  await Promise.all([loadData(), loadTree()])
}

onMounted(() => {
  loadData()
  loadTree()
})
</script>