<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">招聘需求<small>需求 → 候选人 → 面试 → Offer / 入职</small></div>
        <el-button v-perm="'hr:recruitment:create'" type="primary" :icon="Plus" @click="openCreate">新增需求</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="reqNo" label="需求编号" width="165" />
        <el-table-column prop="jobTitle" label="职位" min-width="160" />
        <el-table-column label="部门" width="130"><template #default="{ row }">{{ deptName(row.deptId) }}</template></el-table-column>
        <el-table-column prop="headcount" label="编制" width="70" />
        <el-table-column prop="hiredCount" label="已入职" width="80" />
        <el-table-column label="薪资范围" width="150"><template #default="{ row }">{{ row.salaryMin || '-' }} ~ {{ row.salaryMax || '-' }}</template></el-table-column>
        <el-table-column prop="deadline" label="截止" width="110" />
        <el-table-column prop="status" label="状态" width="90"><template #default="{ row }"><el-tag :type="row.status === 'OPEN' ? 'success' : 'info'">{{ row.status }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'hr:recruitment:update'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'hr:recruitment:delete'" link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize" :total="pagination.total" layout="total, prev, pager, next" @current-change="load" />
      </div>
    </section>
  </div>

  <el-dialog v-model="dialogVisible" :title="form.id ? '编辑招聘需求' : '新增招聘需求'" width="720px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
      <el-row :gutter="18">
        <el-col :span="12"><el-form-item label="职位" prop="jobTitle"><el-input v-model="form.jobTitle" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="部门"><el-tree-select v-model="form.deptId" :data="depts" :props="{ label: 'deptName', children: 'children' }" node-key="id" check-strictly style="width: 100%" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="编制人数"><el-input-number v-model="form.headcount" :min="1" style="width: 100%" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="职级"><el-input v-model="form.jobLevel" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="薪资下限"><el-input v-model="form.salaryMin" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="薪资上限"><el-input v-model="form.salaryMax" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="学历要求"><el-input v-model="form.educationReq" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="经验要求"><el-input v-model="form.experienceReq" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="紧急程度"><el-select v-model="form.urgency" style="width: 100%"><el-option label="高" value="HIGH" /><el-option label="中" value="NORMAL" /><el-option label="低" value="LOW" /></el-select></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="截止日期"><el-date-picker v-model="form.deadline" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="状态"><el-select v-model="form.status" style="width: 100%"><el-option label="开放" value="OPEN" /><el-option label="暂停" value="PAUSED" /><el-option label="关闭" value="CLOSED" /></el-select></el-form-item></el-col>
        <el-col :span="24"><el-form-item label="职位描述"><el-input v-model="form.jobDesc" type="textarea" :rows="2" /></el-form-item></el-col>
        <el-col :span="24"><el-form-item label="任职要求"><el-input v-model="form.requirement" type="textarea" :rows="2" /></el-form-item></el-col>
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
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { departmentApi, requisitionApi } from '../../../api/hr'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const depts = ref([])
const deptMap = ref({})
const formRef = ref()
const dialogVisible = ref(false)
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
function emptyForm() {
  return { id: null, jobTitle: '', deptId: null, headcount: 1, jobLevel: '', salaryMin: '', salaryMax: '', educationReq: '', experienceReq: '', urgency: 'NORMAL', deadline: '', status: 'OPEN', jobDesc: '', requirement: '' }
}
const form = reactive(emptyForm())
const rules = { jobTitle: [{ required: true, message: '请输入职位名称', trigger: 'blur' }] }
function flatten(nodes, map = {}) { nodes.forEach((n) => { map[n.id] = n.deptName; if (n.children) flatten(n.children, map) }); return map }
function deptName(id) { return deptMap.value[id] || '-' }
async function load() {
  loading.value = true
  try {
    const r = await requisitionApi.page({ pageNum: pagination.pageNum, pageSize: pagination.pageSize })
    rows.value = r?.list || []
    pagination.total = r?.total || 0
  } finally { loading.value = false }
}
async function loadDepts() { depts.value = (await departmentApi.tree()) || []; deptMap.value = flatten(depts.value) }
function openCreate() { Object.assign(form, emptyForm()); dialogVisible.value = true }
function openEdit(row) { Object.assign(form, emptyForm(), { ...row, salaryMin: row.salaryMin ?? '', salaryMax: row.salaryMax ?? '', deadline: row.deadline || '' }); dialogVisible.value = true }
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = { ...form, salaryMin: form.salaryMin === '' ? null : form.salaryMin, salaryMax: form.salaryMax === '' ? null : form.salaryMax, deadline: form.deadline || null }
    delete payload.id
    if (form.id) { await requisitionApi.update(form.id, payload); ElMessage.success('需求已更新') }
    else { await requisitionApi.create(payload); ElMessage.success('需求已创建') }
    dialogVisible.value = false
    await load()
  } finally { submitting.value = false }
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除需求“${row.jobTitle}”吗？`, '删除确认', { type: 'warning' })
  await requisitionApi.remove(row.id)
  ElMessage.success('已删除')
  await load()
}
onMounted(async () => { await loadDepts(); await load() })
</script>

<style scoped>
.hr-page { display: flex; flex-direction: column; gap: 16px; }
</style>
