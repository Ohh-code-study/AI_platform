<template>
  <div class="crm-page">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="关键字">
          <el-input v-model="queryForm.keyword" clearable placeholder="工单号 / 标题 / 客户" style="width: 220px" @keyup.enter="handleSearch" />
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
        <div class="table-title">售后工单<small>完成工单自动触发复购商机</small></div>
        <el-button v-perm="'crm:service:create'" type="primary" :icon="Plus" @click="openCreate">新增工单</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="ticketNo" label="工单号" width="185" show-overflow-tooltip />
        <el-table-column prop="title" label="标题" min-width="170" show-overflow-tooltip />
        <el-table-column prop="customerName" label="客户" min-width="150" show-overflow-tooltip />
        <el-table-column prop="productName" label="产品" min-width="150" show-overflow-tooltip />
        <el-table-column prop="priority" label="优先级" width="95">
          <template #default="{ row }">
            <el-tag :type="optionTagType(PRIORITY_OPTIONS, row.priority)">{{ optionLabel(PRIORITY_OPTIONS, row.priority) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="optionTagType(STATUS_OPTIONS, row.status)">{{ optionLabel(STATUS_OPTIONS, row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="负责人" width="100" />
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button
                v-if="row.status !== 'COMPLETED'"
                v-perm="'crm:service:complete'"
                link
                type="success"
                @click="handleComplete(row)"
              >完成</el-button>
              <el-button v-perm="'crm:service:update'" link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button v-perm="'crm:service:update'" link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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

  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑工单' : '新增工单'" width="720px" destroy-on-close @closed="resetForm">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="客户" prop="customerId">
            <el-select v-model="form.customerId" filterable placeholder="请选择客户" style="width: 100%" :disabled="isEdit">
              <el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="销售订单" prop="salesOrderId">
            <el-select v-model="form.salesOrderId" filterable placeholder="请选择订单" style="width: 100%" :disabled="isEdit" @change="loadOrderLines">
              <el-option v-for="o in orders" :key="o.id" :label="`${o.orderNo} / ${o.customerName}`" :value="o.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="订单行" prop="salesOrderLineId">
            <el-select v-model="form.salesOrderLineId" filterable placeholder="请选择订单行" style="width: 100%" :disabled="isEdit" @change="syncProduct">
              <el-option v-for="l in orderLines" :key="l.id" :label="`${l.productName} / ${l.productCode}`" :value="l.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="工单标题" prop="title"><el-input v-model="form.title" maxlength="128" /></el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="工单类型">
            <el-select v-model="form.ticketType" style="width: 100%">
              <el-option label="故障报修" value="REPAIR" />
              <el-option label="投诉建议" value="COMPLAINT" />
              <el-option label="安装调试" value="INSTALL" />
              <el-option label="退换货" value="REFUND" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="优先级">
            <el-select v-model="form.priority" style="width: 100%">
              <el-option label="高" value="HIGH" />
              <el-option label="中" value="MEDIUM" />
              <el-option label="低" value="LOW" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="问题描述">
            <el-input v-model="form.description" type="textarea" :rows="3" maxlength="1000" />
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
import { completeTicket, createTicket, deleteTicket, getTicketPage, updateTicket } from '../../../api/serviceTicket'
import { getCustomerOptions } from '../../../api/customer'
import { getOrderLines, getOrderPage } from '../../../api/order'

const STATUS_OPTIONS = [
  { value: 'NEW', label: '待处理', type: 'warning' },
  { value: 'PROCESSING', label: '处理中', type: 'primary' },
  { value: 'COMPLETED', label: '已完成', type: 'success' },
  { value: 'CLOSED', label: '已关闭', type: 'info' }
]
const PRIORITY_OPTIONS = [
  { value: 'HIGH', label: '高', type: 'danger' },
  { value: 'MEDIUM', label: '中', type: 'warning' },
  { value: 'LOW', label: '低', type: 'info' }
]
function optionLabel(options, value) { return options.find((i) => i.value === value)?.label || value || '-' }
function optionTagType(options, value) { return options.find((i) => i.value === value)?.type || 'info' }

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const customers = ref([])
const orders = ref([])
const orderLines = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)
const queryForm = reactive({ keyword: '', status: undefined })
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return { customerId: null, salesOrderId: null, salesOrderLineId: null, title: '', ticketType: 'REPAIR', priority: 'MEDIUM', description: '' }
}
const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))
const rules = {
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  salesOrderId: [{ required: true, message: '请选择订单', trigger: 'change' }],
  salesOrderLineId: [{ required: true, message: '请选择订单行', trigger: 'change' }],
  title: [{ required: true, message: '请输入工单标题', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const result = await getTicketPage({ pageNum: pagination.current, pageSize: pagination.size, keyword: queryForm.keyword || undefined, status: queryForm.status })
    rows.value = result?.list || []
    pagination.total = result?.total || 0
  } finally { loading.value = false }
}
async function loadOptions() {
  if (!customers.value.length) customers.value = (await getCustomerOptions()) || []
  if (!orders.value.length) orders.value = (await getOrderPage({ pageNum: 1, pageSize: 200 }))?.list || []
}
async function loadOrderLines(orderId) {
  orderLines.value = orderId ? ((await getOrderLines(orderId)) || []) : []
  form.salesOrderLineId = orderLines.value[0]?.id || null
  syncProduct()
}
function syncProduct() {
  const line = orderLines.value.find((l) => l.id === form.salesOrderLineId)
  if (line) {
    form.productCode = line.productCode
    form.productName = line.productName
  }
}
function handleSearch() { pagination.current = 1; loadData() }
function handleReset() { queryForm.keyword = ''; queryForm.status = undefined; pagination.current = 1; loadData() }
function resetForm() { editingId.value = null; Object.assign(form, emptyForm()); orderLines.value = []; nextTick(() => formRef.value?.clearValidate()) }
async function openCreate() { resetForm(); await loadOptions(); dialogVisible.value = true }
async function openEdit(row) { ElMessage.info('工单创建后客户与订单行不可修改，请使用完成或删除'); }
async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const line = orderLines.value.find((l) => l.id === form.salesOrderLineId)
    await createTicket({ ...form, productCode: line?.productCode, productName: line?.productName })
    ElMessage.success('工单已创建')
    dialogVisible.value = false
    await loadData()
  } finally { submitting.value = false }
}
async function handleComplete(row) {
  await ElMessageBox.confirm(`完成工单“${row.title}”后将自动生成复购商机，确定吗？`, '完成工单', { type: 'warning', confirmButtonText: '完成', cancelButtonText: '取消' })
  const opportunityId = await completeTicket(row.id, 5)
  ElMessage.success(`工单已完成，复购商机 ID：${opportunityId}`)
  await loadData()
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除工单“${row.title}”吗？`, '删除确认', { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' })
  await deleteTicket(row.id)
  ElMessage.success('工单已删除')
  await loadData()
}
onMounted(loadData)
</script>

<style scoped>
.crm-page { display: flex; flex-direction: column; gap: 16px; }
.table-actions { display: flex; gap: 2px; }
</style>
