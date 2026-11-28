<template>
  <div class="crm-page">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="关键字">
          <el-input v-model="queryForm.keyword" clearable placeholder="产品名称 / 编码" style="width: 220px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryForm.productType" clearable placeholder="全部类型" style="width: 150px">
            <el-option v-for="item in TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.enabled" clearable placeholder="全部" style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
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
        <div class="table-title">产品管理<small>产品主数据与标准价格</small></div>
        <el-button v-perm="'crm:product:create'" type="primary" :icon="Plus" @click="openCreate">新增产品</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="productCode" label="编码" width="130" />
        <el-table-column prop="name" label="产品名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="productType" label="类型" width="100">
          <template #default="{ row }">{{ optionLabel(TYPE_OPTIONS, row.productType) }}</template>
        </el-table-column>
        <el-table-column prop="spec" label="规格" min-width="130" show-overflow-tooltip />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="standardPrice" label="标准价" width="110" />
        <el-table-column prop="floorPrice" label="底价" width="110" />
        <el-table-column prop="enabled" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.enabled === 1 ? 'success' : 'info'">{{ row.enabled === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button v-perm="'crm:product:update'" link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button v-perm="'crm:product:delete'" link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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

  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑产品' : '新增产品'" width="780px" destroy-on-close @closed="resetForm">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="104px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="产品编码" prop="productCode"><el-input v-model="form.productCode" maxlength="64" /></el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="产品名称" prop="name"><el-input v-model="form.name" maxlength="128" /></el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="产品类型" prop="productType">
            <el-select v-model="form.productType" style="width: 100%">
              <el-option v-for="item in TYPE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="单位" prop="unit"><el-input v-model="form.unit" maxlength="16" /></el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="规格型号" prop="spec"><el-input v-model="form.spec" maxlength="255" /></el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="标准价" prop="standardPrice"><el-input v-model="form.standardPrice" /></el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="底价" prop="floorPrice"><el-input v-model="form.floorPrice" /></el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="成本价" prop="costPrice"><el-input v-model="form.costPrice" /></el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="税率" prop="taxRate"><el-input v-model="form.taxRate" placeholder="如 0.13" /></el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="可交付" prop="canDeliver">
            <el-select v-model="form.canDeliver" style="width: 100%">
              <el-option label="可交付" :value="1" />
              <el-option label="不可交付" :value="0" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="状态" prop="enabled">
            <el-select v-model="form.enabled" style="width: 100%">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="质保天数" prop="warrantyPeriodDays"><el-input v-model="form.warrantyPeriodDays" /></el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="交付周期" prop="deliveryCycleDays"><el-input v-model="form.deliveryCycleDays" /></el-form-item>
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
import { createProduct, deleteProduct, getProductPage, updateProduct } from '../../../api/product'

const TYPE_OPTIONS = [
  { value: 'PHYSICAL', label: '实物' },
  { value: 'SERVICE', label: '服务' },
  { value: 'BUNDLE', label: '套餐' },
  { value: 'PROJECT', label: '项目' }
]
function optionLabel(options, value) {
  return options.find((item) => item.value === value)?.label || value || '-'
}

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)
const queryForm = reactive({ keyword: '', productType: undefined, enabled: undefined })
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    productCode: '', name: '', productType: 'PHYSICAL', spec: '', unit: '',
    standardPrice: '', floorPrice: '', costPrice: '', taxRate: '',
    enabled: 1, canDeliver: 1, deliveryCycleDays: '', warrantyPeriodDays: '', remark: ''
  }
}
const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))
const rules = {
  productCode: [{ required: true, message: '请输入产品编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入产品名称', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const result = await getProductPage({
      pageNum: pagination.current, pageSize: pagination.size,
      keyword: queryForm.keyword || undefined, productType: queryForm.productType, enabled: queryForm.enabled
    })
    rows.value = result?.list || []
    pagination.total = result?.total || 0
  } finally {
    loading.value = false
  }
}
function handleSearch() { pagination.current = 1; loadData() }
function handleReset() { queryForm.keyword = ''; queryForm.productType = undefined; queryForm.enabled = undefined; pagination.current = 1; loadData() }
function resetForm() { editingId.value = null; Object.assign(form, emptyForm()); nextTick(() => formRef.value?.clearValidate()) }
function openCreate() { resetForm(); dialogVisible.value = true }
function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, emptyForm(), {
    productCode: row.productCode || '', name: row.name || '', productType: row.productType || 'PHYSICAL',
    spec: row.spec || '', unit: row.unit || '', standardPrice: row.standardPrice ?? '',
    floorPrice: row.floorPrice ?? '', costPrice: row.costPrice ?? '', taxRate: row.taxRate ?? '',
    enabled: row.enabled ?? 1, canDeliver: row.canDeliver ?? 1,
    deliveryCycleDays: row.deliveryCycleDays ?? '', warrantyPeriodDays: row.warrantyPeriodDays ?? '',
    remark: row.remark || ''
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}
async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      productCode: form.productCode.trim(), name: form.name.trim(),
      productType: form.productType, spec: form.spec || null, unit: form.unit || null,
      standardPrice: form.standardPrice === '' ? null : form.standardPrice,
      floorPrice: form.floorPrice === '' ? null : form.floorPrice,
      costPrice: form.costPrice === '' ? null : form.costPrice,
      taxRate: form.taxRate === '' ? null : form.taxRate,
      enabled: form.enabled, canDeliver: form.canDeliver,
      deliveryCycleDays: form.deliveryCycleDays === '' ? null : form.deliveryCycleDays,
      warrantyPeriodDays: form.warrantyPeriodDays === '' ? null : form.warrantyPeriodDays,
      remark: form.remark || null
    }
    if (isEdit.value) {
      await updateProduct(editingId.value, payload)
      ElMessage.success('产品已更新')
    } else {
      await createProduct(payload)
      ElMessage.success('产品已创建')
    }
    dialogVisible.value = false
    await loadData()
  } finally {
    submitting.value = false
  }
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除产品“${row.name}”吗？`, '删除确认', { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' })
  await deleteProduct(row.id)
  ElMessage.success('产品已删除')
  await loadData()
}
onMounted(loadData)
</script>

<style scoped>
.crm-page { display: flex; flex-direction: column; gap: 16px; }
.table-actions { display: flex; gap: 2px; }
</style>
