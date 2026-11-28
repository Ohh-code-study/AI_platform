<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">候选人<small>状态流转：NEW → SCREENING → INTERVIEW → OFFER → HIRED</small></div>
        <el-button v-perm="'hr:candidate:create'" type="primary" :icon="Plus" @click="openCreate">新增候选人</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column label="应聘职位" min-width="160"><template #default="{ row }">{{ reqTitle(row.requisitionId) }}</template></el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="education" label="学历" width="90" />
        <el-table-column prop="workYears" label="工作年限" width="95" />
        <el-table-column prop="expectedSalary" label="期望薪资" width="110" />
        <el-table-column prop="stage" label="阶段" width="110"><template #default="{ row }"><el-tag :type="STAGE[row.stage]?.type">{{ STAGE[row.stage]?.label || row.stage }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.stage !== 'HIRED'" v-perm="'hr:candidate:update'" link type="success" @click="openOnboard(row)">入职</el-button>
            <el-button v-perm="'hr:candidate:update'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'hr:candidate:delete'" link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>

  <el-dialog v-model="dialogVisible" :title="form.id ? '编辑候选人' : '新增候选人'" width="680px">
    <el-form :model="form" label-width="92px">
      <el-row :gutter="18">
        <el-col :span="12"><el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="应聘需求"><el-select v-model="form.requisitionId" filterable style="width: 100%"><el-option v-for="r in reqs" :key="r.id" :label="`${r.reqNo} ${r.jobTitle}`" :value="r.id" /></el-select></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="学历"><el-input v-model="form.education" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="工作年限"><el-input v-model="form.workYears" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="期望薪资"><el-input v-model="form.expectedSalary" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="来源"><el-input v-model="form.source" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="阶段"><el-select v-model="form.stage" style="width: 100%"><el-option v-for="(v,k) in STAGE" :key="k" :label="v.label" :value="k" /></el-select></el-form-item></el-col>
        <el-col :span="24"><el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item></el-col>
      </el-row>
    </el-form>
    <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitting" @click="submit">保存</el-button></template>
  </el-dialog>

  <el-dialog v-model="onboardVisible" title="候选人入职" width="520px">
    <el-form :model="onboardForm" label-width="92px">
      <el-form-item label="部门"><el-tree-select v-model="onboardForm.deptId" :data="depts" :props="{ label: 'deptName', children: 'children' }" node-key="id" check-strictly style="width: 100%" /></el-form-item>
      <el-form-item label="岗位"><el-select v-model="onboardForm.positionId" clearable filterable style="width: 100%"><el-option v-for="p in positions" :key="p.id" :label="p.positionName" :value="p.id" /></el-select></el-form-item>
      <el-form-item label="入职日期"><el-date-picker v-model="onboardForm.entryDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
      <el-form-item label="薪资"><el-input v-model="onboardForm.salary" /></el-form-item>
    </el-form>
    <template #footer><el-button @click="onboardVisible = false">取消</el-button><el-button type="primary" :loading="submitting" @click="submitOnboard">确认入职</el-button></template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { candidateApi, departmentApi, positionApi, requisitionApi } from '../../../api/hr'

const STAGE = {
  NEW: { label: '新简历', type: 'info' }, SCREENING: { label: '筛选中', type: 'warning' },
  INTERVIEW: { label: '面试中', type: 'primary' }, OFFER: { label: 'Offer', type: 'warning' },
  HIRED: { label: '已入职', type: 'success' }, REJECTED: { label: '已淘汰', type: 'danger' }
}
const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const reqs = ref([])
const depts = ref([])
const positions = ref([])
const dialogVisible = ref(false)
const onboardVisible = ref(false)
const form = reactive({ id: null, name: '', requisitionId: null, phone: '', email: '', education: '', workYears: '', expectedSalary: '', source: '', stage: 'NEW', remark: '' })
const onboardForm = reactive({ id: null, deptId: null, positionId: null, entryDate: '', salary: '' })

function reqTitle(id) { return reqs.value.find((r) => r.id === id)?.jobTitle || '-' }
async function load() {
  loading.value = true
  try {
    const r = await candidateApi.page({ pageNum: 1, pageSize: 100 })
    rows.value = r?.list || []
  } finally { loading.value = false }
}
async function loadOptions() {
  reqs.value = (await requisitionApi.page({ pageNum: 1, pageSize: 200 }))?.list || []
  depts.value = (await departmentApi.tree()) || []
  positions.value = (await positionApi.page({ pageNum: 1, pageSize: 200 }))?.list || []
}
function openCreate() { Object.assign(form, { id: null, name: '', requisitionId: null, phone: '', email: '', education: '', workYears: '', expectedSalary: '', source: '', stage: 'NEW', remark: '' }); dialogVisible.value = true }
function openEdit(row) { Object.assign(form, { ...row, workYears: row.workYears ?? '', expectedSalary: row.expectedSalary ?? '' }); dialogVisible.value = true }
async function submit() {
  submitting.value = true
  try {
    const payload = { ...form, workYears: form.workYears === '' ? null : form.workYears, expectedSalary: form.expectedSalary === '' ? null : form.expectedSalary }
    delete payload.id
    if (form.id) { await candidateApi.update(form.id, payload); ElMessage.success('候选人已更新') }
    else { await candidateApi.create(payload); ElMessage.success('候选人已创建') }
    dialogVisible.value = false
    await load()
  } finally { submitting.value = false }
}
function openOnboard(row) {
  Object.assign(onboardForm, { id: row.id, deptId: null, positionId: null, entryDate: '', salary: row.expectedSalary ?? '' })
  onboardVisible.value = true
}
async function submitOnboard() {
  submitting.value = true
  try {
    const employeeId = await candidateApi.onboard(onboardForm.id, {
      deptId: onboardForm.deptId, positionId: onboardForm.positionId,
      entryDate: onboardForm.entryDate || undefined, salary: onboardForm.salary || undefined
    })
    ElMessage.success(`入职成功，员工 ID：${employeeId}`)
    onboardVisible.value = false
    await load()
  } finally { submitting.value = false }
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除候选人“${row.name}”吗？`, '删除确认', { type: 'warning' })
  await candidateApi.remove(row.id)
  ElMessage.success('已删除')
  await load()
}
onMounted(async () => { await loadOptions(); await load() })
</script>

<style scoped>
.hr-page { display: flex; flex-direction: column; gap: 16px; }
</style>
