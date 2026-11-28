<template>
  <div class="crm-page">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="关键字">
          <el-input v-model="queryForm.keyword" clearable placeholder="合同号 / 名称 / 客户" style="width: 240px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 150px">
            <el-option v-for="item in STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
        <div class="table-title">合同管理<small>生效时幂等生成销售订单与产品快照</small></div>
        <el-button v-perm="'crm:contract:create'" type="primary" :icon="Plus" @click="openCreate">新增合同</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="contractNo" label="合同号" width="180" show-overflow-tooltip />
        <el-table-column prop="name" label="合同名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="customerName" label="客户" min-width="160" show-overflow-tooltip />
        <el-table-column prop="amount" label="金额" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="optionTagType(STATUS_OPTIONS, row.status)">{{ optionLabel(STATUS_OPTIONS, row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="signDate" label="签订日期" width="120" />
        <el-table-column prop="ownerName" label="负责人" width="110" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button v-perm="'crm:contract:update'" link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button
                v-if="row.status === 'DRAFT'"
                v-perm="'crm:contract:sign'"
                link
                type="success"
                @click="handleSign(row)"
              >生效</el-button>
              <el-button v-perm="'crm:contract:delete'" link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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

  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑合同' : '新增合同'" width="720px" destroy-on-close @closed="resetForm">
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
          <el-form-item label="合同名称" prop="name"><el-input v-model="form.name" maxlength="128" /></el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="合同金额" prop="amount"><el-input v-model="form.amount" /></el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="币种" prop="currency">
            <el-input v-model="form.currency" maxlength="3" placeholder="CNY" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="开始日期" prop="startDate">
            <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="结束日期" prop="endDate">
            <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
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
import { createContract, deleteContract, getContractPage, signContract, updateContract } from '../../../api/contract'
import { getCustomerOptions } from '../../../api/customer'

const STATUS_OPTIONS = [
  { value: 'DRAFT', label: '草稿', type: 'info' },
  { value: 'APPROVING', label: '审批中', type: 'warning' },
  { value: 'SIGNED', label: '已生效', type: 'success' },
  { value: 'VOID', label: '已作废', type: 'danger' }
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
const queryForm = reactive({ keyword: '', status: undefined })
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return { customerId: null, name: '', amount: '', currency: 'CNY', startDate: '', endDate: '', remark: '' }
}
const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))
const rules = {
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  name: [{ required: true, message: '请输入合同名称', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const result = await getContractPage({ pageNum: pagination.current, pageSize: pagination.size, keyword: queryForm.keyword || undefined, status: queryForm.status })
    rows.value = result?.list || []
    pagination.total = result?.total || 0
  } finally { loading.value = false }
}
async function loadCustomers() { if (!customers.value.length) customers.value = (await getCustomerOptions()) || [] }
function handleSearch() { pagination.current = 1; loadData() }
function handleReset() { queryForm.keyword = ''; queryForm.status = undefined; pagination.current = 1; loadData() }
function resetForm() { editingId.value = null; Object.assign(form, emptyForm()); nextTick(() => formRef.value?.clearValidate()) }
function openCreate() { resetForm(); dialogVisible.value = true; loadCustomers() }
function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, emptyForm(), {
    customerId: row.customerId, name: row.name || '', amount: row.amount ?? '',
    currency: row.currency || 'CNY', startDate: row.startDate || '', endDate: row.endDate || '',
    remark: row.remark || ''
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
      amount: form.amount === '' ? 0 : form.amount, currency: form.currency || 'CNY',
      startDate: form.startDate || null, endDate: form.endDate || null, remark: form.remark || null
    }
    if (isEdit.value) {
      await updateContract(editingId.value, payload)
      ElMessage.success('合同已更新')
    } else {
      await createContract(payload)
      ElMessage.success('合同已创建')
    }
    dialogVisible.value = false
    await loadData()
  } finally { submitting.value = false }
}
async function handleSign(row) {
  await ElMessageBox.confirm(`确定让合同“${row.contractNo}”生效吗？将幂等生成销售订单。`, '合同生效', { type: 'warning', confirmButtonText: '生效', cancelButtonText: '取消' })
  const orderId = await signContract(row.id)
  ElMessage.success(`合同已生效，订单 ID：${orderId}`)
  await loadData()
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除合同“${row.name}”吗？`, '删除确认', { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' })
  await deleteContract(row.id)
  ElMessage.success('合同已删除')
  await loadData()
}
onMounted(loadData)
</script>

<style scoped>
.crm-page { display: flex; flex-direction: column; gap: 16px; }
.table-actions { display: flex; gap: 2px; }
</style>
