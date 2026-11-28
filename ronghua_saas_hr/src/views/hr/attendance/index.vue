<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar"><div class="table-title">考勤记录<small>打卡与异常状态</small></div></div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column label="员工" width="130"><template #default="{ row }">{{ employeeName(row.employeeId) }}</template></el-table-column>
        <el-table-column prop="attendanceDate" label="日期" width="120" />
        <el-table-column prop="checkInTime" label="上班打卡" width="170" />
        <el-table-column prop="checkOutTime" label="下班打卡" width="170" />
        <el-table-column prop="workHours" label="工时" width="90" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="remark" label="备注" min-width="160" />
      </el-table>
    </section>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { attendanceApi, employeeApi } from '../../../api/hr'
const loading = ref(false); const rows = ref([]); const employees = ref([])
function employeeName(id) { return employees.value.find((e) => e.id === id)?.name || '-' }
async function load() { loading.value = true; try { rows.value = (await attendanceApi.page({ pageNum: 1, pageSize: 200 }))?.list || [] } finally { loading.value = false } }
onMounted(async () => { employees.value = (await employeeApi.page({ pageNum: 1, pageSize: 200 }))?.list || []; await load() })
</script>
<style scoped>.hr-page { display: flex; flex-direction: column; gap: 16px; }</style>
