<template>
  <div class="hr-page">
    <section class="page-card">
      <el-form :model="query" inline @submit.prevent>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" clearable placeholder="工号 / 姓名 / 手机号" style="width: 220px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.employStatus" clearable placeholder="全部" style="width: 140px">
            <el-option label="在职" value="ACTIVE" /><el-option label="试用" value="PROBATION" /><el-option label="离职" value="LEFT" />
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
        <div class="table-title">员工档案<small>入职自动生成工号，手机号/身份证列表脱敏</small></div>
        <el-button v-perm="'hr:employee:create'" type="primary" :icon="Plus" @click="openCreate">办理入职</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="empNo" label="工号" width="145" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column label="部门" min-width="130">
          <template #default="{ row }">{{ deptName(row.deptId) }}</template>
        </el-table-column>
        <el-table-column label="岗位" min-width="140">
          <template #default="{ row }">{{ positionName(row.positionId) }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="hireDate" label="入职日期" width="115" />
        <el-table-column prop="employStatus" label="状态" width="95">
          <template #default="{ row }">
            <el-tag :type="row.employStatus === 'LEFT' ? 'info' : row.employStatus === 'PROBATION' ? 'warning' : 'success'">
              {{ STATUS[row.employStatus] || row.employStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'hr:employee:update'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'hr:employee:delete'" link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize" :total="pagination.total" layout="total, sizes, prev, pager, next" :page-sizes="[10, 20, 50]" @size-change="load" @current-change="load" />
      </div>
    </section>
  </div>

  <el-dialog v-model="dialogVisible" :title="form.id ? '编辑员工' : '办理入职'" width="720px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
      <el-row :gutter="18">
        <el-col :span="12"><el-form-item label="姓名" prop="name"><el-input v-model="form.name" maxlength="32" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="工号"><el-input v-model="form.empNo" placeholder="留空自动生成" /></el-form-item></el-col>
        <el-col :span="12">
          <el-form-item label="性别">
            <el-select v-model="form.gender" style="width: 100%"><el-option label="男" value="M" /><el-option label="女" value="F" /></el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12"><el-form-item label="手机号"><el-input v-model="form.phone" maxlength="20" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="邮箱"><el-input v-model="form.email" maxlength="64" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="身份证"><el-input v-model="form.idCard" maxlength="32" /></el-form-item></el-col>
        <el-col :span="12">
          <el-form-item label="部门" prop="deptId">
            <el-tree-select v-model="form.deptId" :data="deptTree" :props="{ label: 'deptName', children: 'children' }" node-key="id" check-strictly style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="岗位">
            <el-select v-model="form.positionId" clearable filterable style="width: 100%">
              <el-option v-for="p in positions" :key="p.id" :label="p.positionName" :value="p.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="入职日期">
            <el-date-picker v-model="form.hireDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="用工状态">
            <el-select v-model="form.employStatus" style="width: 100%">
              <el-option label="试用" value="PROBATION" /><el-option label="在职" value="ACTIVE" /><el-option label="离职" value="LEFT" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12"><el-form-item label="基本工资"><el-input v-model="form.baseSalary" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="学历"><el-input v-model="form.education" /></el-form-item></el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { departmentApi, employeeApi, positionApi } from '../../../api/hr'

const STATUS = { ACTIVE: '在职', PROBATION: '试用', LEFT: '离职' }
const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const deptTree = ref([])
const positions = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const query = reactive({ keyword: '', employStatus: undefined })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

function emptyForm() {
  return { id: null, empNo: '', name: '', gender: 'M', phone: '', email: '', idCard: '', deptId: null, positionId: null, hireDate: '', employStatus: 'PROBATION', baseSalary: '', education: '' }
}
const form = reactive(emptyForm())
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择部门', trigger: 'change' }]
}

function flatten(nodes, map = {}) { nodes.forEach((n) => { map[n.id] = n.deptName; if (n.children) flatten(n.children, map) }); return map }
const deptMap = ref({})
const positionMap = ref({})
function deptName(id) { return deptMap.value[id] || '-' }
function positionName(id) { return positionMap.value[id] || '-' }

async function load() {
  loading.value = true
  try {
    const result = await employeeApi.page({ pageNum: pagination.pageNum, pageSize: pagination.pageSize, keyword: query.keyword || undefined, employStatus: query.employStatus })
    rows.value = result?.list || []
    pagination.total = result?.total || 0
  } finally { loading.value = false }
}
async function loadOptions() {
  deptTree.value = (await departmentApi.tree()) || []
  deptMap.value = flatten(deptTree.value)
  const pos = await positionApi.page({ pageNum: 1, pageSize: 200 })
  positions.value = pos?.list || []
  positionMap.value = Object.fromEntries(positions.value.map((p) => [p.id, p.positionName]))
}
function handleSearch() { pagination.pageNum = 1; load() }
function handleReset() { query.keyword = ''; query.employStatus = undefined; pagination.pageNum = 1; load() }
function openCreate() { Object.assign(form, emptyForm()); dialogVisible.value = true; formRef.value?.clearValidate() }
function openEdit(row) {
  Object.assign(form, emptyForm(), {
    id: row.id, empNo: row.empNo, name: row.name, gender: row.gender || 'M', phone: row.phone, email: row.email, idCard: row.idCard,
    deptId: row.deptId, positionId: row.positionId, hireDate: row.hireDate, employStatus: row.employStatus,
    baseSalary: row.baseSalary ?? '', education: row.education
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = { ...form, baseSalary: form.baseSalary === '' ? null : form.baseSalary, hireDate: form.hireDate || null, idCard: form.idCard || null }
    delete payload.id
    if (form.id) {
      await employeeApi.update(form.id, payload)
      ElMessage.success('员工已更新')
    } else {
      await employeeApi.create(payload)
      ElMessage.success('入职已办理')
    }
    dialogVisible.value = false
    await load()
  } finally { submitting.value = false }
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除员工“${row.name}”吗？`, '删除确认', { type: 'warning' })
  await employeeApi.remove(row.id)
  ElMessage.success('员工已删除')
  await load()
}
onMounted(async () => { await loadOptions(); await load() })
</script>

<style scoped>
.hr-page { display: flex; flex-direction: column; gap: 16px; }
</style>
