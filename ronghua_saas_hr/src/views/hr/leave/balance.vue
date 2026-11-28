<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar"><div class="table-title">假期余额<small>审批通过后自动扣减</small></div></div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column label="员工" width="130"><template #default="{ row }">{{ employeeName(row.employeeId) }}</template></el-table-column>
        <el-table-column prop="leaveType" label="假期类型" width="110" />
        <el-table-column prop="year" label="年度" width="90" />
        <el-table-column prop="totalDays" label="总天数" width="100" />
        <el-table-column prop="usedDays" label="已用" width="100" />
        <el-table-column prop="remainingDays" label="剩余" width="100" />
      </el-table>
    </section>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { employeeApi, leaveApi } from '../../../api/hr'
const loading = ref(false); const rows = ref([]); const employees = ref([])
function employeeName(id) { return employees.value.find((e) => e.id === id)?.name || '-' }
async function load() { loading.value = true; try { rows.value = (await leaveApi.balancePage({ pageNum: 1, pageSize: 200 }))?.list || [] } finally { loading.value = false } }
onMounted(async () => { employees.value = (await employeeApi.page({ pageNum: 1, pageSize: 200 }))?.list || []; await load() })
</script>
<style scoped>.hr-page { display: flex; flex-direction: column; gap: 16px; }</style>
