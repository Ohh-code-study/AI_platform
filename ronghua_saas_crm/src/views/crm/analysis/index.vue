<template>
  <div class="crm-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">销售分析<small>线索、商机、合同、订单、回款、逾期总览</small></div>
        <el-button :icon="Refresh" @click="loadData">刷新</el-button>
      </div>
      <el-row :gutter="16" v-loading="loading">
        <el-col :span="6" v-for="card in cards" :key="card.label">
          <div class="stat-card">
            <div class="stat-label">{{ card.label }}</div>
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-sub">{{ card.sub }}</div>
          </div>
        </el-col>
      </el-row>
    </section>

    <section class="page-card">
      <el-table :data="rows" border>
        <el-table-column prop="name" label="指标" />
        <el-table-column prop="primary" label="数量 / 金额" />
        <el-table-column prop="secondary" label="补充" />
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getAnalysisOverview } from '../../../api/analysis'

const loading = ref(false)
const data = ref(null)
const rows = computed(() => {
  const d = data.value
  if (!d) return []
  return [
    { name: '线索', primary: `${d.leads?.total ?? 0} 条`, secondary: `已转化 ${d.leads?.converted ?? 0} 条` },
    { name: '商机', primary: `${d.opportunities?.total ?? 0} 个`, secondary: `赢单 ${d.opportunities?.won ?? 0} 个，赢单金额 ${d.opportunities?.wonAmount ?? 0}` },
    { name: '合同', primary: `${d.contracts?.total ?? 0} 份`, secondary: `已生效 ${d.contracts?.signed ?? 0} 份，金额 ${d.contracts?.signedAmount ?? 0}` },
    { name: '销售订单', primary: `${d.orders?.total ?? 0} 个`, secondary: `订单金额 ${d.orders?.totalAmount ?? 0}` },
    { name: '回款', primary: `${d.payments?.totalAmount ?? 0}`, secondary: '累计已回款' },
    { name: '逾期回款', primary: `${d.overdue?.total ?? 0} 期`, secondary: `逾期金额 ${d.overdue?.totalAmount ?? 0}` }
  ]
})
const cards = computed(() => {
  const d = data.value
  if (!d) return []
  return [
    { label: '线索总数', value: d.leads?.total ?? 0, sub: `已转化 ${d.leads?.converted ?? 0}` },
    { label: '商机赢单金额', value: d.opportunities?.wonAmount ?? 0, sub: `赢单 ${d.opportunities?.won ?? 0} 个` },
    { label: '合同生效金额', value: d.contracts?.signedAmount ?? 0, sub: `生效 ${d.contracts?.signed ?? 0} 份` },
    { label: '累计回款', value: d.payments?.totalAmount ?? 0, sub: `逾期 ${d.overdue?.total ?? 0} 期` }
  ]
})
async function loadData() {
  loading.value = true
  try {
    data.value = await getAnalysisOverview()
  } finally { loading.value = false }
}
onMounted(loadData)
</script>

<style scoped>
.crm-page { display: flex; flex-direction: column; gap: 16px; }
.stat-card { border: 1px solid #ebeef5; border-radius: 10px; padding: 18px 20px; background: #fff; }
.stat-label { color: #909399; font-size: 13px; }
.stat-value { font-size: 26px; font-weight: 700; color: #303133; margin: 8px 0 4px; }
.stat-sub { color: #909399; font-size: 12px; }
</style>
