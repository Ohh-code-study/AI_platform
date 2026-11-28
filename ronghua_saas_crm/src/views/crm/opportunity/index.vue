<template>
  <div class="crm-page">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="关键字">
          <el-input v-model="queryForm.keyword" clearable placeholder="商机 / 客户" style="width: 220px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="阶段">
          <el-select v-model="queryForm.stage" clearable placeholder="全部阶段" style="width: 150px">
            <el-option v-for="item in STAGE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
        <div class="table-title">商机管理<small>赢单后自动生成合同与回款计划</small></div>
        <el-button v-perm="'crm:opportunity:create'" type="primary" :icon="Plus" @click="openCreate">新增商机</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="name" label="商机名称" min-width="190" show-overflow-tooltip />
        <el-table-column prop="customerName" label="客户" min-width="170" show-overflow-tooltip />
        <el-table-column prop="stage" label="阶段" width="105">
          <template #default="{ row }">
            <el-tag :type="optionTagType(STAGE_OPTIONS, row.stage)">{{ optionLabel(STAGE_OPTIONS, row.stage) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="预计金额" width="120" />
        <el-table-column prop="winRate" label="赢率" width="80" />
        <el-table-column prop="expectedCloseDate" label="预计成交" width="120" />
        <el-table-column prop="ownerName" label="负责人" width="110" />
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button v-perm="'crm:opportunity:update'" link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button
                v-if="row.stage !== 'WON' && row.stage !== 'LOST'"
                v-perm="'crm:opportunity:win'"
                link
                type="success"
                @click="handleWin(row)"
              >赢单</el-button>
              <el-button v-perm="'crm:opportunity:delete'" link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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

  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商机' : '新增商机'" width="700px" destroy-on-close @closed="resetForm">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="102px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="客户" prop="customerId">
            <el-select v-model="form.customerId" filterable placeholder="请选择客户" style="width: 100%">
              <el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="商机名称" prop="name"><el-input v-model="form.name" maxlength="128" /></el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="预计金额" prop="amount"><el-input v-model="form.amount" /></el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="阶段" prop="stage">
            <el-select v-model="form.stage" style="width: 100%">
              <el-option v-for="item in STAGE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="赢率" prop="winRate"><el-input v-model="form.winRate" /></el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="预计成交" prop="expectedCloseDate">
            <el-date-picker v-model="form.expectedCloseDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注" prop="remark"><el-input v-model="form.remark" type="textarea" :rows="2" maxlength="500" /></el-form-item>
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
import { createOpportunity, deleteOpportunity, getOpportunityPage, updateOpportunity, winOpportunity } from '../../../api/opportunity'
import { getCustomerOptions } from '../../../api/customer'

const STAGE_OPTIONS = [
  { value: 'INIT', label: '初步接触', type: 'info' },
  { value: 'NEED', label: '需求确认', type: 'warning' },
  { value: 'QUOTE', label: '方案报价', type: 'primary' },
  { value: 'NEGOTIATE', label: '商务谈判', type: 'warning' },
  { value: 'WON', label: '赢单', type: 'success' },
  { value: 'LOST', label: '输单', type: 'danger' }
]
function optionLabel(options, value) { return options.find((i) => i.value === value)?.label || value || '-' }
function optionTagType(options, value) { return options.find((i) => i.value === value)?.type || 'info' }

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const customers = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)
const queryForm = reactive({ keyword: '', stage: undefined })
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return { customerId: null, name: '', amount: '', stage: 'INIT', winRate: 0, expectedCloseDate: '', remark: '' }
}
const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))
const rules = {
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  name: [{ required: true, message: '请输入商机名称', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const result = await getOpportunityPage({ pageNum: pagination.current, pageSize: pagination.size, keyword: queryForm.keyword || undefined, stage: queryForm.stage })
    rows.value = result?.list || []
    pagination.total = result?.total || 0
  } finally { loading.value = false }
}
async function loadCustomers() {
  if (!customers.value.length) customers.value = (await getCustomerOptions()) || []
}
function handleSearch() { pagination.current = 1; loadData() }
function handleReset() { queryForm.keyword = ''; queryForm.stage = undefined; pagination.current = 1; loadData() }
function resetForm() { editingId.value = null; Object.assign(form, emptyForm()); nextTick(() => formRef.value?.clearValidate()) }
function openCreate() { resetForm(); dialogVisible.value = true; loadCustomers() }
function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, emptyForm(), {
    customerId: row.customerId, name: row.name || '', amount: row.amount ?? '',
    stage: row.stage || 'INIT', winRate: row.winRate ?? 0,
    expectedCloseDate: row.expectedCloseDate || '', remark: row.remark || ''
  })
  dialogVisible.value = true
  loadCustomers()
  nextTick(() => formRef.value?.clearValidate())
}
async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      customerId: form.customerId, name: form.name.trim(),
      amount: form.amount === '' ? 0 : form.amount, stage: form.stage,
      winRate: form.winRate === '' ? 0 : form.winRate,
      expectedCloseDate: form.expectedCloseDate || null, remark: form.remark || null
    }
    if (isEdit.value) {
      await updateOpportunity(editingId.value, payload)
      ElMessage.success('商机已更新')
    } else {
      await createOpportunity(payload)
      ElMessage.success('商机已创建')
    }
    dialogVisible.value = false
    await loadData()
  } finally { submitting.value = false }
}
async function handleWin(row) {
  await ElMessageBox.confirm(`确定“${row.name}”赢单吗？将生成合同与回款计划。`, '赢单确认', { type: 'warning', confirmButtonText: '赢单', cancelButtonText: '取消' })
  const contractId = await winOpportunity(row.id)
  ElMessage.success(`赢单成功，合同 ID：${contractId}`)
  await loadData()
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除商机“${row.name}”吗？`, '删除确认', { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' })
  await deleteOpportunity(row.id)
  ElMessage.success('商机已删除')
  await loadData()
}
onMounted(loadData)
</script>

<style scoped>
.crm-page { display: flex; flex-direction: column; gap: 16px; }
.table-actions { display: flex; gap: 2px; }
</style>
