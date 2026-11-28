<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar"><div class="table-title">薪酬批次<small>确认 → 发放</small></div></div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="batchNo" label="批次号" width="180" />
        <el-table-column prop="salaryMonth" label="月份" width="100" />
        <el-table-column prop="employeeCount" label="人数" width="80" />
        <el-table-column prop="totalAmount" label="总金额" width="120" />
        <el-table-column prop="status" label="状态" width="110"><template #default="{ row }"><el-tag :type="row.status === 'PAID' ? 'success' : row.status === 'CONFIRMED' ? 'warning' : 'info'">{{ row.status }}</el-tag></template></el-table-column>
        <el-table-column prop="confirmTime" label="确认时间" width="170" />
        <el-table-column prop="payTime" label="发放时间" width="170" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'DRAFT'" v-perm="'hr:payroll:confirm'" link type="warning" @click="confirm(row)">确认</el-button>
            <el-button v-if="row.status === 'CONFIRMED'" v-perm="'hr:payroll:pay'" link type="success" @click="pay(row)">发放</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { payrollApi } from '../../../api/hr'
const loading = ref(false); const rows = ref([])
async function load() { loading.value = true; try { rows.value = (await payrollApi.page({ pageNum: 1, pageSize: 100 }))?.list || [] } finally { loading.value = false } }
async function confirm(row) { await ElMessageBox.confirm('确认该薪酬批次？', '确认批次', { type: 'warning' }); await payrollApi.confirm(row.id); ElMessage.success('已确认'); await load() }
async function pay(row) { await ElMessageBox.confirm('确定发放该批次？', '发放确认', { type: 'warning' }); await payrollApi.pay(row.id); ElMessage.success('已发放'); await load() }
onMounted(load)
</script>
<style scoped>.hr-page { display: flex; flex-direction: column; gap: 16px; }</style>
