<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">HR 工作台<small>组织、招聘、考勤与薪酬总览</small></div>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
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
      <div class="table-title">招聘闭环</div>
      <el-steps :active="4" align-center style="margin-top: 18px">
        <el-step title="招聘需求" description="编制校验 / 审批" />
        <el-step title="候选人" description="NEW → SCREENING" />
        <el-step title="面试" description="安排 / 评分 / 结果" />
        <el-step title="Offer / 入职" description="Offer → 员工档案" />
      </el-steps>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getDashboardSummary } from '../../../api/hr'

const loading = ref(false)
const data = ref({})
const cards = computed(() => [
  { label: '在职员工', value: data.value.employeeCount ?? 0, sub: '全部员工档案' },
  { label: '部门', value: data.value.departmentCount ?? 0, sub: '组织树节点' },
  { label: '开放招聘需求', value: data.value.openRequisitionCount ?? 0, sub: '状态 OPEN' },
  { label: '候选人', value: data.value.candidateCount ?? 0, sub: `待审批请假 ${data.value.pendingLeaveCount ?? 0}` }
])
async function load() {
  loading.value = true
  try {
    data.value = (await getDashboardSummary()) || {}
  } finally {
    loading.value = false
  }
}
onMounted(load)
</script>

<style scoped>
.hr-page { display: flex; flex-direction: column; gap: 16px; }
.stat-card { border: 1px solid #ebeef5; border-radius: 10px; padding: 18px 20px; background: #fff; }
.stat-label { color: #909399; font-size: 13px; }
.stat-value { font-size: 26px; font-weight: 700; color: #303133; margin: 8px 0 4px; }
.stat-sub { color: #909399; font-size: 12px; }
</style>
