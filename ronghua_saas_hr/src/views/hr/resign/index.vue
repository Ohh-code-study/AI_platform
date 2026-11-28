<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar"><div class="table-title">离职管理<small>审批通过后员工状态置为 LEFT</small></div></div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column label="员工" width="120"><template #default="{ row }">{{ employeeName(row.employeeId) }}</template></el-table-column>
        <el-table-column prop="resignType" label="类型" width="110" />
        <el-table-column prop="applyDate" label="申请日期" width="120" />
        <el-table-column prop="lastWorkDate" label="最后工作日" width="120" />
        <el-table-column prop="reason" label="原因" min-width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }"><template v-if="row.status === 'PENDING'"><el-button v-perm="'hr:resign:approve'" link type="success" @click="approve(row, 'APPROVED')">通过</el-button><el-button v-perm="'hr:resign:approve'" link type="danger" @click="approve(row, 'REJECTED')">驳回</el-button></template></template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { employeeApi, resignApi } from '../../../api/hr'
const loading = ref(false); const rows = ref([]); const employees = ref([])
function employeeName(id) { return employees.value.find((e) => e.id === id)?.name || '-' }
async function load() { loading.value = true; try { rows.value = (await resignApi.page({ pageNum: 1, pageSize: 100 }))?.list || [] } finally { loading.value = false } }
async function approve(row, status) {
  await ElMessageBox.confirm(`确定${status === 'APPROVED' ? '通过' : '驳回'}该离职吗？`, '审批确认', { type: 'warning' })
  await resignApi.approve(row.id, status, 'HR 审批'); ElMessage.success('审批完成'); await load()
}
onMounted(async () => { employees.value = (await employeeApi.page({ pageNum: 1, pageSize: 200 }))?.list || []; await load() })
</script>
<style scoped>.hr-page { display: flex; flex-direction: column; gap: 16px; }</style>
