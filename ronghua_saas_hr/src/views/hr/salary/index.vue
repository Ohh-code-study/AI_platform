<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">工资单<small>按月核算，确认后发放</small></div>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column label="员工" width="120"><template #default="{ row }">{{ employeeName(row.employeeId) }}</template></el-table-column>
        <el-table-column prop="salaryMonth" label="月份" width="100" />
        <el-table-column prop="baseSalary" label="基本工资" width="110" />
        <el-table-column prop="performanceSalary" label="绩效" width="100" />
        <el-table-column prop="allowance" label="补贴" width="90" />
        <el-table-column prop="socialInsurance" label="社保" width="90" />
        <el-table-column prop="tax" label="个税" width="90" />
        <el-table-column prop="netSalary" label="实发" width="110" />
        <el-table-column prop="status" label="状态" width="90"><template #default="{ row }"><el-tag :type="row.status === 'PAID' ? 'success' : 'info'">{{ row.status === 'PAID' ? '已发放' : '草稿' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }"><el-button v-if="row.status !== 'PAID'" v-perm="'hr:salary:pay'" link type="success" @click="pay(row)">发放</el-button></template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { employeeApi, salaryApi } from '../../../api/hr'

const loading = ref(false)
const rows = ref([])
const employees = ref([])
function employeeName(id) { return employees.value.find((e) => e.id === id)?.name || '-' }
async function load() {
  loading.value = true
  try { rows.value = (await salaryApi.page({ pageNum: 1, pageSize: 100 }))?.list || [] } finally { loading.value = false }
}
async function pay(row) {
  await ElMessageBox.confirm(`确定发放 ${row.salaryMonth} 工资吗？`, '发放确认', { type: 'warning' })
  await salaryApi.pay(row.id)
  ElMessage.success('已发放')
  await load()
}
onMounted(async () => { employees.value = (await employeeApi.page({ pageNum: 1, pageSize: 200 }))?.list || []; await load() })
</script>

<style scoped>
.hr-page { display: flex; flex-direction: column; gap: 16px; }
</style>
