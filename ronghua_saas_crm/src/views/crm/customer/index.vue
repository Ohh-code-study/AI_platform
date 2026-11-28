<template>
  <div class="crm-page">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="关键字">
          <el-input v-model="queryForm.keyword" clearable placeholder="客户名称 / 电话 / 邮箱" style="width: 240px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">客户管理<small>客户主数据与 CRM 扩展信息</small></div>
        <el-button v-perm="'crm:customer:create'" type="primary" :icon="Plus" @click="openCreate">新增客户</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="name" label="客户名称" min-width="190" show-overflow-tooltip />
        <el-table-column prop="phone" label="电话" width="140" />
        <el-table-column prop="email" label="邮箱" min-width="190" show-overflow-tooltip />
        <el-table-column prop="city" label="城市" width="100" />
        <el-table-column prop="tags" label="标签" min-width="160" show-overflow-tooltip />
        <el-table-column prop="ownerName" label="负责人" width="110" />
        <el-table-column prop="deptName" label="部门" width="100" />
        <el-table-column prop="creditLimit" label="信用额度" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button v-perm="'crm:customer:update'" link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button v-perm="'crm:customer:delete'" link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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

  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑客户' : '新增客户'" width="760px" destroy-on-close @closed="resetForm">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="102px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="客户名称" prop="name">
            <el-input v-model="form.name" maxlength="128" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="电话" prop="phone">
            <el-input v-model="form.phone" maxlength="32" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" maxlength="128" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="城市" prop="city">
            <el-input v-model="form.city" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别" prop="gender">
            <el-select v-model="form.gender" style="width: 100%">
              <el-option label="未知" :value="0" />
              <el-option label="男" :value="1" />
              <el-option label="女" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="负责人" prop="ownerId">
            <el-select v-model="form.ownerId" clearable filterable placeholder="默认本人" style="width: 100%">
              <el-option v-for="u in users" :key="u.id" :label="u.nickname || u.username" :value="u.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="信用额度" prop="creditLimit">
            <el-input v-model="form.creditLimit" placeholder="可选" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="账期" prop="paymentTerms">
            <el-input v-model="form.paymentTerms" maxlength="32" placeholder="如 月结30天" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="标签" prop="tags">
            <el-input v-model="form.tags" maxlength="255" placeholder="逗号分隔" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注" prop="remark">
            <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="500" />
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
import { createCustomer, deleteCustomer, getCustomerPage, updateCustomer } from '../../../api/customer'
import { getCrmUsers } from '../../../api/portal'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const users = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const editingId = ref(null)
const queryForm = reactive({ keyword: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return { name: '', phone: '', email: '', city: '', gender: 0, ownerId: null, creditLimit: '', paymentTerms: '', tags: '', remark: '' }
}
const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))
const rules = { name: [{ required: true, message: '请输入客户名称', trigger: 'blur' }] }

async function loadData() {
  loading.value = true
  try {
    const result = await getCustomerPage({ pageNum: pagination.current, pageSize: pagination.size, keyword: queryForm.keyword || undefined })
    rows.value = result?.list || []
    pagination.total = result?.total || 0
  } finally {
    loading.value = false
  }
}

async function loadUsers() {
  if (!users.value.length) users.value = (await getCrmUsers()) || []
}

function handleSearch() { pagination.current = 1; loadData() }
function handleReset() { queryForm.keyword = ''; pagination.current = 1; loadData() }
function resetForm() { editingId.value = null; Object.assign(form, emptyForm()); nextTick(() => formRef.value?.clearValidate()) }
function openCreate() { resetForm(); dialogVisible.value = true; loadUsers() }
function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, emptyForm(), {
    name: row.name || '', phone: row.phone || '', email: row.email || '', city: row.city || '',
    gender: row.gender ?? 0, ownerId: row.ownerId || null,
    creditLimit: row.creditLimit ?? '', paymentTerms: row.paymentTerms || '',
    tags: row.tags || '', remark: row.remark || ''
  })
  dialogVisible.value = true
  loadUsers()
  nextTick(() => formRef.value?.clearValidate())
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      name: form.name.trim(), phone: form.phone || null, email: form.email || null,
      city: form.city || null, gender: form.gender, ownerId: form.ownerId || null,
      creditLimit: form.creditLimit === '' ? null : form.creditLimit,
      paymentTerms: form.paymentTerms || null, tags: form.tags || null, remark: form.remark || null
    }
    if (isEdit.value) {
      await updateCustomer(editingId.value, payload)
      ElMessage.success('客户已更新')
    } else {
      await createCustomer(payload)
      ElMessage.success('客户已创建')
    }
    dialogVisible.value = false
    await loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除客户“${row.name}”吗？`, '删除确认', { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' })
  await deleteCustomer(row.id)
  ElMessage.success('客户已删除')
  await loadData()
}

onMounted(loadData)
</script>

<style scoped>
.crm-page { display: flex; flex-direction: column; gap: 16px; }
.table-actions { display: flex; gap: 2px; }
</style>
