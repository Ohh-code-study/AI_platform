<template>
  <div class="page-container">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="租户">
          <TenantSelect v-model="queryForm.tenantId" placeholder="全部租户" style="width: 200px" />
        </el-form-item>
        <el-form-item label="任务类型">
          <el-select v-model="queryForm.taskType" clearable placeholder="全部类型" style="width: 140px">
            <el-option v-for="item in IMPORT_TASK_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="文件名">
          <el-input v-model="queryForm.fileName" clearable placeholder="导入文件名" style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 120px">
            <el-option v-for="item in IMPORT_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
        <div class="table-title">导入任务<small>跟踪员工 / 角色批量导入进度与失败明细文件</small></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增导入任务</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="id" label="编号" width="110" />
        <el-table-column label="租户" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ tenantName(row.tenantId) }}</template>
        </el-table-column>
        <el-table-column label="任务类型" width="110">
          <template #default="{ row }">{{ optionLabel(IMPORT_TASK_TYPE_OPTIONS, row.taskType) }}</template>
        </el-table-column>
        <el-table-column prop="fileName" label="文件名" min-width="200" show-overflow-tooltip />
        <el-table-column prop="totalCount" label="总数" width="80" align="right" />
        <el-table-column prop="successCount" label="成功" width="80" align="right" />
        <el-table-column prop="failCount" label="失败" width="80" align="right">
          <template #default="{ row }">
            <span :class="{ 'danger-text': Number(row.failCount) > 0 }">{{ row.failCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="处理进度" width="170">
          <template #default="{ row }">
            <el-progress :percentage="progressOf(row)" :status="progressStatus(row)" :stroke-width="8" />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="optionTagType(IMPORT_STATUS_OPTIONS, row.status)">
              {{ optionLabel(IMPORT_STATUS_OPTIONS, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="失败文件" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <el-link v-if="row.errorFile" type="primary" :href="row.errorFile" target="_blank">{{ row.errorFile }}</el-link>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="创建人" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ userName(row.createBy) }}</template>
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
    :title="isEdit ? '编辑导入任务' : '新增导入任务'"
    width="800px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="106px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="所属租户" prop="tenantId">
            <TenantSelect v-model="form.tenantId" @change="form.createBy = undefined" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="任务类型" prop="taskType">
            <el-select v-model="form.taskType" style="width: 100%">
              <el-option v-for="item in IMPORT_TASK_TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="文件名" prop="fileName">
            <el-input v-model="form.fileName" maxlength="255" placeholder="如 员工导入_202601.xlsx" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="总条数" prop="totalCount">
            <el-input-number v-model="form.totalCount" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="成功条数" prop="successCount">
            <el-input-number v-model="form.successCount" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="失败条数" prop="failCount">
            <el-input-number v-model="form.failCount" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="任务状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option v-for="item in IMPORT_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="创建人" prop="createBy">
            <UserSelect v-model="form.createBy" :tenant-id="form.tenantId" placeholder="请选择创建人" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="失败明细文件" prop="errorFile">
            <el-input v-model="form.errorFile" maxlength="512" placeholder="失败明细文件的下载地址，可留空" />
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
  createImportTask,
  deleteImportTask,
  getImportTaskPage,
  updateImportTask
} from '../../../api/system/importTask'
import TenantSelect from '../../../components/TenantSelect.vue'
import UserSelect from '../../../components/UserSelect.vue'
import { IMPORT_STATUS_OPTIONS, IMPORT_TASK_TYPE_OPTIONS, optionLabel, optionTagType } from '../../../constants'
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
  taskType: undefined,
  fileName: '',
  status: undefined
})
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    tenantId: '0',
    taskType: 'employee',
    fileName: '',
    totalCount: 0,
    successCount: 0,
    failCount: 0,
    status: 0,
    errorFile: '',
    createBy: '1'
  }
}

const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  taskType: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  fileName: [{ required: true, message: '请输入文件名', trigger: 'blur' }],
  status: [{ required: true, message: '请选择任务状态', trigger: 'change' }],
  createBy: [{ required: true, message: '请选择创建人', trigger: 'change' }]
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
function progressOf(row) {
  const total = Number(row.totalCount || 0)
  if (!total) return Number(row.status) === 2 ? 100 : 0
  return Math.min(100, Math.round((Number(row.successCount || 0) / total) * 100))
}
function progressStatus(row) {
  if (Number(row.status) === 3) return 'exception'
  if (Number(row.status) === 2) return 'success'
  return undefined
}

async function loadData() {
  loading.value = true
  try {
    const result = await getImportTaskPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      tenantId: queryForm.tenantId,
      taskType: queryForm.taskType,
      fileName: queryForm.fileName || undefined,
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
  Object.assign(queryForm, { tenantId: undefined, taskType: undefined, fileName: '', status: undefined })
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
    taskType: row.taskType ?? 'employee',
    fileName: row.fileName ?? '',
    totalCount: row.totalCount ?? 0,
    successCount: row.successCount ?? 0,
    failCount: row.failCount ?? 0,
    status: row.status ?? 0,
    errorFile: row.errorFile ?? '',
    createBy: row.createBy ?? '1'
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
      taskType: form.taskType,
      fileName: form.fileName.trim(),
      totalCount: form.totalCount,
      successCount: form.successCount,
      failCount: form.failCount,
      status: form.status,
      errorFile: form.errorFile || null,
      createBy: form.createBy
    }
    if (isEdit.value) {
      await updateImportTask(editingId.value, payload)
      ElMessage.success('导入任务已更新')
    } else {
      await createImportTask(payload)
      ElMessage.success('导入任务已创建')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除导入任务“${row.fileName}”吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
  await deleteImportTask(row.id)
  ElMessage.success('导入任务已删除')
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
