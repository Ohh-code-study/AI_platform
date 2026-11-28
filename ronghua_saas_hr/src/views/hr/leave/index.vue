<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">请假申请<small>审批通过后自动扣减假期余额</small></div>
        <el-button v-perm="'hr:leave:create'" type="primary" :icon="Plus" @click="openCreate">发起请假</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column label="员工" width="120"><template #default="{ row }">{{ employeeName(row.employeeId) }}</template></el-table-column>
        <el-table-column prop="leaveType" label="类型" width="100" />
        <el-table-column prop="startTime" label="开始" width="170" />
        <el-table-column prop="endTime" label="结束" width="170" />
        <el-table-column prop="duration" label="天数" width="80" />
        <el-table-column prop="reason" label="事由" min-width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100"><template #default="{ row }"><el-tag :type="row.status === 'APPROVED' ? 'success' : row.status === 'REJECTED' ? 'danger' : 'warning'">{{ row.status }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button v-perm="'hr:leave:approve'" link type="success" @click="approve(row, 'APPROVED')">通过</el-button>
              <el-button v-perm="'hr:leave:approve'" link type="danger" @click="approve(row, 'REJECTED')">驳回</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>

  <el-dialog v-model="dialogVisible" title="发起请假" width="520px">
    <el-form :model="form" label-width="92px">
      <el-form-item label="员工"><el-select v-model="form.employeeId" filterable style="width: 100%"><el-option v-for="e in employees" :key="e.id" :label="`${e.empNo} ${e.name}`" :value="e.id" /></el-select></el-form-item>
      <el-form-item label="假期类型"><el-select v-model="form.leaveType" style="width: 100%"><el-option label="年假" value="ANNUAL" /><el-option label="病假" value="SICK" /><el-option label="事假" value="PERSONAL" /><el-option label="婚假" value="MARRIAGE" /></el-select></el-form-item>
      <el-form-item label="开始时间"><el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" /></el-form-item>
      <el-form-item label="结束时间"><el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" /></el-form-item>
      <el-form-item label="请假天数"><el-input v-model="form.duration" /></el-form-item>
      <el-form-item label="事由"><el-input v-model="form.reason" type="textarea" :rows="2" /></el-form-item>
    </el-form>
    <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitting" @click="submit">提交</el-button></template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { employeeApi, leaveApi } from '../../../api/hr'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const employees = ref([])
const dialogVisible = ref(false)
const form = reactive({ employeeId: null, leaveType: 'ANNUAL', startTime: '', endTime: '', duration: 1, reason: '' })
function employeeName(id) { return employees.value.find((e) => e.id === id)?.name || '-' }
async function load() {
  loading.value = true
  try { rows.value = (await leaveApi.page({ pageNum: 1, pageSize: 100 }))?.list || [] } finally { loading.value = false }
}
function openCreate() { Object.assign(form, { employeeId: null, leaveType: 'ANNUAL', startTime: '', endTime: '', duration: 1, reason: '' }); dialogVisible.value = true }
async function submit() {
  submitting.value = true
  try {
    await leaveApi.create({ ...form, startTime: form.startTime || null, endTime: form.endTime || null, status: 'PENDING' })
    ElMessage.success('请假已提交')
    dialogVisible.value = false
    await load()
  } finally { submitting.value = false }
}
async function approve(row, status) {
  await ElMessageBox.confirm(`确定${status === 'APPROVED' ? '通过' : '驳回'}该请假吗？`, '审批确认', { type: 'warning' })
  await leaveApi.approve(row.id, status, 'HR 审批')
  ElMessage.success('审批完成')
  await load()
}
onMounted(async () => { employees.value = (await employeeApi.page({ pageNum: 1, pageSize: 200 }))?.list || []; await load() })
</script>

<style scoped>
.hr-page { display: flex; flex-direction: column; gap: 16px; }
</style>
