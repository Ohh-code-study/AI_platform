<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="租户">
          <TenantSelect v-model="queryForm.tenantId" placeholder="全部租户" style="width: 200px" />
        </el-form-item>
        <el-form-item label="部门">
          <el-tree-select
            v-model="queryForm.deptId"
            :data="queryDeptTree"
            :props="{ label: 'deptName', value: 'id', children: 'children' }"
            node-key="id"
            check-strictly
            clearable
            default-expand-all
            :render-after-expand="false"
            placeholder="全部部门"
            style="width: 190px"
          />
        </el-form-item>
        <el-form-item label="工号">
          <el-input v-model="queryForm.empNo" clearable placeholder="员工工号" style="width: 150px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="岗位">
          <el-input v-model="queryForm.position" clearable placeholder="岗位名称" style="width: 150px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="在职状态">
          <el-select v-model="queryForm.employStatus" clearable placeholder="全部状态" style="width: 130px">
            <el-option v-for="item in EMPLOY_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="来源">
          <el-select v-model="queryForm.source" clearable placeholder="全部来源" style="width: 130px">
            <el-option v-for="item in EMPLOYEE_SOURCE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
        <div class="table-title">员工档案<small>维护员工工号、部门归属、岗位职级与在职状态</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增员工</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="150" show-overflow-tooltip />
        <el-table-column label="租户" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column prop="empNo" label="工号" width="120" />
        <el-table-column label="员工" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">{{ userName(row.userId) }}</template>
        </el-table-column>
        <el-table-column label="部门" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ deptName(row.deptId) }}</template>
        </el-table-column>
        <el-table-column prop="position" label="岗位" width="120" />
        <el-table-column prop="jobLevel" label="职级" width="90" />
        <el-table-column label="直属上级" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ userName(row.leaderId) }}</template>
        </el-table-column>
        <el-table-column prop="hireDate" label="入职日期" width="120" />
        <el-table-column prop="leaveDate" label="离职日期" width="120" />
        <el-table-column prop="employStatus" label="在职状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(EMPLOY_STATUS_OPTIONS, row.employStatus)">
              {{ optionLabel(EMPLOY_STATUS_OPTIONS, row.employStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="来源" width="110">
          <template #default="{ row }">{{ optionLabel(EMPLOYEE_SOURCE_OPTIONS, row.source) }}</template>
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
    :title="isEdit ? '编辑员工档案' : '新增员工档案'"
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
          <el-form-item label="关联用户" prop="userId">
            <UserSelect v-model="form.userId" :tenant-id="form.tenantId" placeholder="请选择账号用户" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="员工工号" prop="empNo">
            <el-input v-model="form.empNo" maxlength="64" placeholder="租户内唯一" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所属部门" prop="deptId">
            <el-tree-select
              v-model="form.deptId"
              :data="formDeptTree"
              :props="{ label: 'deptName', value: 'id', children: 'children' }"
              node-key="id"
              check-strictly
              default-expand-all
              :render-after-expand="false"
              placeholder="请选择部门"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="岗位" prop="position">
            <el-input v-model="form.position" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="职级" prop="jobLevel">
            <el-input v-model="form.jobLevel" maxlength="32" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="直属上级" prop="leaderId">
            <UserSelect v-model="form.leaderId" :tenant-id="form.tenantId" placeholder="可留空" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="入职日期" prop="hireDate">
            <el-date-picker v-model="form.hireDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择入职日期" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="离职日期" prop="leaveDate">
            <el-date-picker v-model="form.leaveDate" type="date" value-format="YYYY-MM-DD" placeholder="离职时填写" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="在职状态" prop="employStatus">
            <el-select v-model="form.employStatus" style="width: 100%">
              <el-option v-for="item in EMPLOY_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="数据来源" prop="source">
            <el-select v-model="form.source" style="width: 100%">
              <el-option v-for="item in EMPLOYEE_SOURCE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="外部成员编号" prop="sourceId">
            <el-input v-model="form.sourceId" maxlength="64" placeholder="同步/导入来源可留空" />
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
  createEmployee,
  deleteEmployee,
  getEmployeePage,
  updateEmployee
} from '../../../api/system/employee'
import { getDeptTree } from '../../../api/system/dept'
import TenantSelect from '../../../components/TenantSelect.vue'
import UserSelect from '../../../components/UserSelect.vue'
import {
  EMPLOYEE_SOURCE_OPTIONS,
  EMPLOY_STATUS_OPTIONS,
  optionLabel,
  optionTagType
} from '../../../constants'
import { buildTree, normalizePage, toIdString } from '../../../utils/data'
import { fetchTenantOptions, fetchUserOptions, userLabel } from '../../../utils/options'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const deptList = ref([])
const tenants = ref([])
const users = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)

const queryForm = reactive({
  tenantId: undefined,
  deptId: undefined,
  empNo: '',
  position: '',
  employStatus: undefined,
  source: undefined
})

const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    tenantId: '0',
    userId: undefined,
    empNo: '',
    deptId: undefined,
    position: '',
    jobLevel: '',
    leaderId: undefined,
    hireDate: '',
    leaveDate: '',
    employStatus: 2,
    source: 'local',
    sourceId: ''
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  userId: [{ required: true, message: '请选择关联用户', trigger: 'change' }],
  empNo: [{ required: true, message: '请输入员工工号', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属部门', trigger: 'change' }],
  employStatus: [{ required: true, message: '请选择在职状态', trigger: 'change' }],
  source: [{ required: true, message: '请选择数据来源', trigger: 'change' }]
}

const queryDeptTree = computed(() => buildTree(deptList.value))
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

async function loadOptions() {
  const [deptResult, tenantResult, userResult] = await Promise.all([
    getDeptTree(),
    fetchTenantOptions(),
    fetchUserOptions(undefined)
  ])
  deptList.value = Array.isArray(deptResult) ? deptResult : []
  tenants.value = tenantResult
  users.value = userResult
}

async function loadData() {
  loading.value = true
  try {
    const result = await getEmployeePage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      deptId: queryForm.deptId,
      empNo: queryForm.empNo || undefined,
      position: queryForm.position || undefined,
      employStatus: queryForm.employStatus,
      source: queryForm.source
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
    deptId: undefined,
    empNo: '',
    position: '',
    employStatus: undefined,
    source: undefined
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
    empNo: row.empNo ?? '',
    deptId: row.deptId ?? undefined,
    position: row.position ?? '',
    jobLevel: row.jobLevel ?? '',
    leaderId: row.leaderId ?? undefined,
    hireDate: row.hireDate ?? '',
    leaveDate: row.leaveDate ?? '',
    employStatus: row.employStatus ?? 2,
    source: row.source ?? 'local',
    sourceId: row.sourceId ?? ''
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function handleTenantChange() {
  form.userId = undefined
  form.leaderId = undefined
  form.deptId = undefined
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      tenantId: form.tenantId,
      userId: form.userId,
      empNo: form.empNo.trim(),
      deptId: form.deptId,
      position: form.position || null,
      jobLevel: form.jobLevel || null,
      leaderId: form.leaderId || null,
      hireDate: form.hireDate || null,
      leaveDate: form.leaveDate || null,
      employStatus: form.employStatus,
      source: form.source,
      sourceId: form.sourceId || null
    }
    if (isEdit.value) {
      await updateEmployee(editingId.value, payload)
      ElMessage.success('员工档案已更新')
    } else {
      await createEmployee(payload)
      ElMessage.success('员工档案已创建')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定删除工号为“${row.empNo}”的员工档案吗？`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteEmployee(row.id)
  ElMessage.success('员工档案已删除')
  if (rows.value.length === 1 && pagination.current > 1) pagination.current -= 1
  loadData()
}

onMounted(async () => {
  await loadOptions()
  loadData()
})
</script>
