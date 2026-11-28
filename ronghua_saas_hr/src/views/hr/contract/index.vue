<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar"><div class="table-title">劳动合同<small>合同到期预警</small></div><el-button v-perm="'hr:contract:create'" type="primary" :icon="Plus" @click="openCreate">新增合同</el-button></div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column label="员工" width="120"><template #default="{ row }">{{ employeeName(row.employeeId) }}</template></el-table-column>
        <el-table-column prop="contractNo" label="合同编号" width="160" />
        <el-table-column prop="contractType" label="类型" width="110" />
        <el-table-column prop="startDate" label="开始" width="115" />
        <el-table-column prop="endDate" label="结束" width="115" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="remark" label="备注" min-width="150" />
      </el-table>
    </section>
  </div>
  <el-dialog v-model="visible" title="新增合同" width="540px">
    <el-form :model="form" label-width="92px">
      <el-form-item label="员工"><el-select v-model="form.employeeId" filterable style="width: 100%"><el-option v-for="e in employees" :key="e.id" :label="`${e.empNo} ${e.name}`" :value="e.id" /></el-select></el-form-item>
      <el-form-item label="合同编号"><el-input v-model="form.contractNo" /></el-form-item>
      <el-form-item label="合同类型"><el-select v-model="form.contractType" style="width: 100%"><el-option label="全职" value="FULLTIME" /><el-option label="实习" value="INTERN" /><el-option label="派遣" value="DISPATCH" /></el-select></el-form-item>
      <el-form-item label="开始日期"><el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
      <el-form-item label="结束日期"><el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
    </el-form>
    <template #footer><el-button @click="visible = false">取消</el-button><el-button type="primary" @click="submit">保存</el-button></template>
  </el-dialog>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { contractApi, employeeApi } from '../../../api/hr'
const loading = ref(false); const rows = ref([]); const employees = ref([]); const visible = ref(false)
const form = reactive({ employeeId: null, contractNo: '', contractType: 'FULLTIME', startDate: '', endDate: '' })
function employeeName(id) { return employees.value.find((e) => e.id === id)?.name || '-' }
async function load() { loading.value = true; try { rows.value = (await contractApi.page({ pageNum: 1, pageSize: 200 }))?.list || [] } finally { loading.value = false } }
function openCreate() { Object.assign(form, { employeeId: null, contractNo: '', contractType: 'FULLTIME', startDate: '', endDate: '' }); visible.value = true }
async function submit() {
  await contractApi.create({ ...form, startDate: form.startDate || null, endDate: form.endDate || null, status: 'ACTIVE' })
  ElMessage.success('合同已创建'); visible.value = false; await load()
}
onMounted(async () => { employees.value = (await employeeApi.page({ pageNum: 1, pageSize: 200 }))?.list || []; await load() })
</script>
<style scoped>.hr-page { display: flex; flex-direction: column; gap: 16px; }</style>
