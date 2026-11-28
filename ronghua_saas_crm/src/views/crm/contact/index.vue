<template>
  <div class="crm-page">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="关键字">
          <el-input v-model="queryForm.keyword" clearable placeholder="姓名 / 职位 / 客户" style="width: 220px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="客户">
          <el-select v-model="queryForm.customerId" clearable filterable placeholder="全部客户" style="width: 220px">
            <el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id" />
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
        <div class="table-title">联系人<small>手机号与邮箱加密存储</small></div>
        <el-button v-perm="'crm:contact:create'" type="primary" :icon="Plus" @click="openCreate">新增联系人</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="name" label="姓名" width="110" />
        <el-table-column prop="customerName" label="客户" min-width="170" show-overflow-tooltip />
        <el-table-column prop="title" label="职位" width="120" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="wechat" label="微信" width="130" />
        <el-table-column label="主要联系人" width="110" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isPrimary === 1" type="success">是</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button v-perm="'crm:contact:update'" link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button v-perm="'crm:contact:delete'" link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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

  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑联系人' : '新增联系人'" width="640px" destroy-on-close @closed="resetForm">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="客户" prop="customerId">
            <el-select v-model="form.customerId" filterable placeholder="请选择客户" style="width: 100%">
              <el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12"><el-form-item label="姓名" prop="name"><el-input v-model="form.name" maxlength="64" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="职位"><el-input v-model="form.title" maxlength="64" /></el-form-item></el-col>
        <el-col :span="12">
          <el-form-item label="性别">
            <el-select v-model="form.gender" style="width: 100%">
              <el-option label="未知" :value="0" />
              <el-option label="男" :value="1" />
              <el-option label="女" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12"><el-form-item label="手机号"><el-input v-model="form.phone" maxlength="20" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="邮箱"><el-input v-model="form.email" maxlength="128" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="微信"><el-input v-model="form.wechat" maxlength="64" /></el-form-item></el-col>
        <el-col :span="12">
          <el-form-item label="主要联系人">
            <el-switch v-model="form.isPrimary" :active-value="1" :inactive-value="0" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" maxlength="500" /></el-form-item>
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
import { createContact, deleteContact, getContactPage, updateContact } from '../../../api/contact'
import { getCustomerOptions } from '../../../api/customer'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const customers = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)
const queryForm = reactive({ keyword: '', customerId: undefined })
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return { customerId: null, name: '', title: '', gender: 0, phone: '', email: '', wechat: '', isPrimary: 0, remark: '' }
}
const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))
const rules = {
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  name: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const result = await getContactPage({ pageNum: pagination.current, pageSize: pagination.size, keyword: queryForm.keyword || undefined, customerId: queryForm.customerId })
    rows.value = result?.list || []
    pagination.total = result?.total || 0
  } finally { loading.value = false }
}
async function loadCustomers() { if (!customers.value.length) customers.value = (await getCustomerOptions()) || [] }
function handleSearch() { pagination.current = 1; loadData() }
function handleReset() { queryForm.keyword = ''; queryForm.customerId = undefined; pagination.current = 1; loadData() }
function resetForm() { editingId.value = null; Object.assign(form, emptyForm()); nextTick(() => formRef.value?.clearValidate()) }
async function openCreate() { resetForm(); await loadCustomers(); dialogVisible.value = true }
async function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, emptyForm(), {
    customerId: row.customerId, name: row.name || '', title: row.title || '',
    gender: row.gender ?? 0, phone: row.phone || '', email: row.email || '',
    wechat: row.wechat || '', isPrimary: row.isPrimary ?? 0, remark: row.remark || ''
  })
  await loadCustomers()
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}
async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = { ...form, phone: form.phone || null, email: form.email || null, wechat: form.wechat || null, remark: form.remark || null }
    if (isEdit.value) {
      await updateContact(editingId.value, payload)
      ElMessage.success('联系人已更新')
    } else {
      await createContact(payload)
      ElMessage.success('联系人已创建')
    }
    dialogVisible.value = false
    await loadData()
  } finally { submitting.value = false }
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除联系人“${row.name}”吗？`, '删除确认', { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' })
  await deleteContact(row.id)
  ElMessage.success('联系人已删除')
  await loadData()
}
onMounted(async () => { await loadCustomers(); await loadData() })
</script>

<style scoped>
.crm-page { display: flex; flex-direction: column; gap: 16px; }
.table-actions { display: flex; gap: 2px; }
</style>
