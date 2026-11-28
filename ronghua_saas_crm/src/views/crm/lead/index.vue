<template>
  <div class="crm-page">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="关键字">
          <el-input
            v-model="queryForm.keyword"
            clearable
            placeholder="名称 / 联系人 / 邮箱"
            style="width: 230px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 150px">
            <el-option v-for="item in STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="来源">
          <el-select v-model="queryForm.source" clearable placeholder="全部来源" style="width: 150px">
            <el-option v-for="item in SOURCE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
        <div class="table-title">
          {{ scopeTitle }}
          <small>{{ scopeHint }}</small>
        </div>
        <el-button
          v-perm="'crm:lead:create'"
          type="primary"
          :icon="Plus"
          @click="openCreate"
        >新增线索</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="name" label="线索名称" min-width="170" show-overflow-tooltip />
        <el-table-column prop="contactName" label="联系人" width="110" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="source" label="来源" width="100">
          <template #default="{ row }">{{ optionLabel(SOURCE_OPTIONS, row.source) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="optionTagType(STATUS_OPTIONS, row.status)">
              {{ optionLabel(STATUS_OPTIONS, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="grade" label="分级" width="75" align="center" />
        <el-table-column prop="ownerName" label="负责人" width="110">
          <template #default="{ row }">{{ row.ownerName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="deptName" label="部门" width="110">
          <template #default="{ row }">{{ row.deptName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="290" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button v-perm="'crm:lead:update'" link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button
                v-if="scope !== 'pool'"
                v-perm="'crm:lead:assign'"
                link
                type="warning"
                @click="openAssign(row)"
              >指派</el-button>
              <el-button
                v-if="scope !== 'pool' && row.status !== 'CONVERTED'"
                v-perm="'crm:lead:convert'"
                link
                type="success"
                @click="handleConvert(row)"
              >转化</el-button>
              <el-button
                v-if="scope === 'pool'"
                v-perm="'crm:lead:claim'"
                link
                type="success"
                @click="handleClaim(row)"
              >领取</el-button>
              <el-button
                v-if="scope !== 'pool'"
                v-perm="'crm:lead:update'"
                link
                type="info"
                @click="handleToPool(row)"
              >退回公海</el-button>
              <el-button v-perm="'crm:lead:delete'" link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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
    :title="isEdit ? '编辑线索' : '新增线索'"
    width="760px"
    destroy-on-close
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="102px">
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="线索名称" prop="name">
            <el-input v-model="form.name" maxlength="128" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系人" prop="contactName">
            <el-input v-model="form.contactName" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="关键决策人" prop="decisionMaker">
            <el-input v-model="form.decisionMaker" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" maxlength="20" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" maxlength="128" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="来源" prop="source">
            <el-select v-model="form.source" style="width: 100%">
              <el-option v-for="item in SOURCE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="预算金额" prop="budgetAmount">
            <el-input v-model="form.budgetAmount" placeholder="可选" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="区域" prop="region">
            <el-input v-model="form.region" maxlength="64" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分级" prop="grade">
            <el-select v-model="form.grade" clearable style="width: 100%">
              <el-option label="A" value="A" />
              <el-option label="B" value="B" />
              <el-option label="C" value="C" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="标签" prop="tags">
            <el-input v-model="form.tags" maxlength="255" placeholder="逗号分隔" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="需求描述" prop="demandDesc">
            <el-input v-model="form.demandDesc" type="textarea" :rows="3" maxlength="500" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注" prop="remark">
            <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="500" />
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

  <el-dialog v-model="assignVisible" title="指派线索" width="420px">
    <el-form label-width="90px">
      <el-form-item label="负责人">
        <el-select v-model="assignOwnerId" filterable placeholder="请选择负责人" style="width: 100%">
          <el-option
            v-for="user in users"
            :key="user.id"
            :label="user.nickname || user.username"
            :value="user.id"
          />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" :loading="assigning" @click="handleAssign">确定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  assignLead,
  claimLead,
  convertLead,
  createLead,
  deleteLead,
  getLeadPage,
  toPoolLead,
  updateLead
} from '../../../api/lead'
import { getCrmUsers } from '../../../api/portal'

const route = useRoute()

const STATUS_OPTIONS = [
  { value: 'NEW', label: '新线索', type: 'info' },
  { value: 'ASSIGNED', label: '已分配', type: 'warning' },
  { value: 'FOLLOWING', label: '跟进中', type: 'primary' },
  { value: 'CONVERTED', label: '已转化', type: 'success' },
  { value: 'INVALID', label: '无效', type: 'danger' }
]
const SOURCE_OPTIONS = [
  { value: 'MANUAL', label: '手工录入', type: 'info' },
  { value: 'IMPORT', label: '批量导入', type: 'warning' },
  { value: 'API', label: '接口接入', type: 'primary' },
  { value: 'WEB', label: '官网留资', type: 'success' }
]

function optionLabel(options, value) {
  return options.find((item) => item.value === value)?.label || value || '-'
}
function optionTagType(options, value) {
  return options.find((item) => item.value === value)?.type || 'info'
}

const scope = computed(() => {
  if (route.path.endsWith('/pool')) return 'pool'
  if (route.path.endsWith('/unassigned')) return 'unassigned'
  if (route.path.endsWith('/all')) return 'all'
  return 'my'
})
const scopeTitle = computed(() => ({
  my: '我的线索',
  pool: '公海线索',
  unassigned: '待分配线索',
  all: '全部线索'
}[scope.value]))
const scopeHint = computed(() => ({
  my: '只显示本人负责、不在公海的线索',
  pool: '未分配负责人的公海线索，可领取',
  unassigned: '还没有负责人的线索',
  all: '按角色数据范围查看'
}[scope.value]))

const loading = ref(false)
const submitting = ref(false)
const assigning = ref(false)
const rows = ref([])
const users = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const assignVisible = ref(false)
const editingId = ref(null)
const assignRow = ref(null)
const assignOwnerId = ref(null)

const queryForm = reactive({
  keyword: '',
  status: undefined,
  source: undefined
})
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return {
    name: '',
    contactName: '',
    decisionMaker: '',
    phone: '',
    email: '',
    source: 'MANUAL',
    budgetAmount: '',
    region: '',
    grade: '',
    tags: '',
    demandDesc: '',
    remark: ''
  }
}
const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))

const rules = {
  name: [{ required: true, message: '请输入线索名称', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const result = await getLeadPage({
      pageNum: pagination.current,
      pageSize: pagination.size,
      scope: scope.value,
      keyword: queryForm.keyword || undefined,
      status: queryForm.status,
      source: queryForm.source
    })
    rows.value = result?.list || []
    pagination.total = result?.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  loadData()
}

function handleReset() {
  queryForm.keyword = ''
  queryForm.status = undefined
  queryForm.source = undefined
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
    name: row.name || '',
    contactName: row.contactName || '',
    decisionMaker: row.decisionMaker || '',
    phone: row.phone || '',
    email: row.email || '',
    source: row.source || 'MANUAL',
    budgetAmount: row.budgetAmount ?? '',
    region: row.region || '',
    grade: row.grade || '',
    tags: row.tags || '',
    demandDesc: row.demandDesc || '',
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
      name: form.name.trim(),
      contactName: form.contactName || null,
      decisionMaker: form.decisionMaker || null,
      phone: form.phone || null,
      email: form.email || null,
      source: form.source,
      budgetAmount: form.budgetAmount === '' ? null : form.budgetAmount,
      region: form.region || null,
      grade: form.grade || null,
      tags: form.tags || null,
      demandDesc: form.demandDesc || null,
      remark: form.remark || null
    }
    if (isEdit.value) {
      await updateLead(editingId.value, payload)
      ElMessage.success('线索已更新')
    } else {
      await createLead(payload)
      ElMessage.success('线索已创建')
    }
    dialogVisible.value = false
    await loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除线索“${row.name}”吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
  await deleteLead(row.id)
  ElMessage.success('线索已删除')
  await loadData()
}

async function loadUsers() {
  if (users.value.length) return
  users.value = (await getCrmUsers()) || []
}

async function openAssign(row) {
  assignRow.value = row
  assignOwnerId.value = row.ownerId || null
  assignVisible.value = true
  await loadUsers()
}

async function handleAssign() {
  if (!assignOwnerId.value) {
    ElMessage.warning('请选择负责人')
    return
  }
  assigning.value = true
  try {
    await assignLead(assignRow.value.id, { ownerId: assignOwnerId.value })
    ElMessage.success('线索已指派')
    assignVisible.value = false
    await loadData()
  } finally {
    assigning.value = false
  }
}

async function handleToPool(row) {
  await ElMessageBox.confirm(`确定把“${row.name}”退回公海吗？`, '退回公海', {
    type: 'warning',
    confirmButtonText: '退回',
    cancelButtonText: '取消'
  })
  await toPoolLead(row.id)
  ElMessage.success('已退回公海')
  await loadData()
}

async function handleConvert(row) {
  await ElMessageBox.confirm(`确定将线索“${row.name}”转化为客户与商机吗？`, '线索转化', { type: 'warning', confirmButtonText: '转化', cancelButtonText: '取消' })
  const opportunityId = await convertLead(row.id)
  ElMessage.success(`转化成功，商机 ID：${opportunityId}`)
  await loadData()
}

async function handleClaim(row) {
  await claimLead(row.id)
  ElMessage.success('领取成功，7 天保护期')
  await loadData()
}

watch(() => route.path, () => {
  pagination.current = 1
  loadData()
})

onMounted(loadData)
</script>

<style scoped>
.crm-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.table-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 2px;
}
</style>
