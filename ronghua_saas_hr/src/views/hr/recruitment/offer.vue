<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">Offer 管理<small>Offer 入职后自动生成员工档案</small></div>
        <el-button v-perm="'hr:offer:create'" type="primary" :icon="Plus" @click="openCreate">发起 Offer</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="offerNo" label="Offer 编号" width="180" />
        <el-table-column label="候选人" min-width="130"><template #default="{ row }">{{ candidateName(row.candidateId) }}</template></el-table-column>
        <el-table-column prop="salary" label="月薪" width="110" />
        <el-table-column prop="entryDate" label="入职日期" width="120" />
        <el-table-column prop="status" label="状态" width="110"><template #default="{ row }"><el-tag :type="row.status === 'ONBOARDED' ? 'success' : row.status === 'SENT' ? 'warning' : 'info'">{{ row.status }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status !== 'ONBOARDED'" v-perm="'hr:offer:update'" link type="success" @click="handleOnboard(row)">入职</el-button>
            <el-button v-perm="'hr:offer:update'" link type="primary" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>

  <el-dialog v-model="dialogVisible" :title="form.id ? '编辑 Offer' : '发起 Offer'" width="620px">
    <el-form :model="form" label-width="92px">
      <el-form-item label="候选人"><el-select v-model="form.candidateId" filterable style="width: 100%"><el-option v-for="c in candidates" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
      <el-form-item label="录用部门"><el-tree-select v-model="form.deptId" :data="depts" :props="{ label: 'deptName', children: 'children' }" node-key="id" check-strictly style="width: 100%" /></el-form-item>
      <el-form-item label="录用岗位"><el-select v-model="form.positionId" clearable filterable style="width: 100%"><el-option v-for="p in positions" :key="p.id" :label="p.positionName" :value="p.id" /></el-select></el-form-item>
      <el-form-item label="月薪"><el-input v-model="form.salary" /></el-form-item>
      <el-form-item label="试用期薪资"><el-input v-model="form.probationSalary" /></el-form-item>
      <el-form-item label="试用月数"><el-input-number v-model="form.probationMonths" :min="0" /></el-form-item>
      <el-form-item label="入职日期"><el-date-picker v-model="form.entryDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
      <el-form-item label="有效期"><el-date-picker v-model="form.validDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
      <el-form-item label="状态"><el-select v-model="form.status" style="width: 100%"><el-option label="草稿" value="DRAFT" /><el-option label="已发送" value="SENT" /><el-option label="已接受" value="ACCEPTED" /><el-option label="已入职" value="ONBOARDED" /></el-select></el-form-item>
    </el-form>
    <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitting" @click="submit">保存</el-button></template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { candidateApi, departmentApi, offerApi, positionApi } from '../../../api/hr'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const candidates = ref([])
const depts = ref([])
const positions = ref([])
const dialogVisible = ref(false)
const form = reactive({ id: null, candidateId: null, deptId: null, positionId: null, salary: '', probationSalary: '', probationMonths: 3, entryDate: '', validDate: '', status: 'DRAFT' })
function candidateName(id) { return candidates.value.find((c) => c.id === id)?.name || '-' }
async function load() {
  loading.value = true
  try { rows.value = (await offerApi.page({ pageNum: 1, pageSize: 100 }))?.list || [] } finally { loading.value = false }
}
async function loadOptions() {
  candidates.value = (await candidateApi.page({ pageNum: 1, pageSize: 200 }))?.list || []
  depts.value = (await departmentApi.tree()) || []
  positions.value = (await positionApi.page({ pageNum: 1, pageSize: 200 }))?.list || []
}
function openCreate() { Object.assign(form, { id: null, candidateId: null, deptId: null, positionId: null, salary: '', probationSalary: '', probationMonths: 3, entryDate: '', validDate: '', status: 'DRAFT' }); dialogVisible.value = true }
function openEdit(row) { Object.assign(form, { ...row, salary: row.salary ?? '', probationSalary: row.probationSalary ?? '', entryDate: row.entryDate || '', validDate: row.validDate || '' }); dialogVisible.value = true }
async function submit() {
  submitting.value = true
  try {
    const payload = { ...form, salary: form.salary === '' ? null : form.salary, probationSalary: form.probationSalary === '' ? null : form.probationSalary, entryDate: form.entryDate || null, validDate: form.validDate || null }
    delete payload.id
    if (form.id) { await offerApi.update(form.id, payload); ElMessage.success('Offer 已更新') }
    else { await offerApi.create(payload); ElMessage.success('Offer 已创建') }
    dialogVisible.value = false
    await load()
  } finally { submitting.value = false }
}
async function handleOnboard(row) {
  await ElMessageBox.confirm(`确定让候选人入职吗？将生成员工档案。`, 'Offer 入职', { type: 'warning' })
  const employeeId = await offerApi.onboard(row.id)
  ElMessage.success(`入职成功，员工 ID：${employeeId}`)
  await load()
}
onMounted(async () => { await loadOptions(); await load() })
</script>

<style scoped>
.hr-page { display: flex; flex-direction: column; gap: 16px; }
</style>
