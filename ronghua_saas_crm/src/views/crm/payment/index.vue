<template>
  <div class="crm-page">
    <section v-if="!overdueMode" class="page-card">
      <el-form inline class="query-form" @submit.prevent>
        <el-form-item label="合同">
          <el-select v-model="contractId" filterable placeholder="请选择合同" style="width: 320px" @change="loadByContract">
            <el-option v-for="c in contracts" :key="c.id" :label="`${c.contractNo} ${c.name}`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Refresh" @click="loadByContract">刷新</el-button>
        </el-form-item>
      </el-form>
      <el-descriptions v-if="summary" :column="3" border style="margin-top: 8px">
        <el-descriptions-item label="合同金额">{{ summary.contractAmount }}</el-descriptions-item>
        <el-descriptions-item label="已回款">{{ summary.paidAmount }}</el-descriptions-item>
        <el-descriptions-item label="剩余应收">{{ summary.remainingAmount }}</el-descriptions-item>
      </el-descriptions>
    </section>

    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">{{ overdueMode ? '逾期回款' : '回款计划' }}<small>{{ overdueMode ? '已过计划日期仍未完成的回款计划' : '签约时自动生成，可登记回款' }}</small></div>
        <el-button v-if="!overdueMode" v-perm="'crm:payment:create'" type="primary" :icon="Plus" @click="openRegister">登记回款</el-button>
      </div>
      <el-table v-loading="loading" :data="plans" border>
        <el-table-column prop="contractNo" label="合同号" width="190" show-overflow-tooltip />
        <el-table-column prop="contractName" label="合同名称" min-width="170" show-overflow-tooltip />
        <el-table-column prop="periodNo" label="期次" width="80" />
        <el-table-column prop="planAmount" label="计划金额" width="120" />
        <el-table-column prop="planDate" label="计划日期" width="120" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="PLAN_STATUS[row.status]?.type">{{ PLAN_STATUS[row.status]?.label || row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section v-if="!overdueMode" class="page-card">
      <div class="table-toolbar">
        <div class="table-title">回款记录<small>当前合同的回款流水</small></div>
      </div>
      <el-table :data="payments" border>
        <el-table-column prop="paymentNo" label="回款单号" width="200" show-overflow-tooltip />
        <el-table-column prop="amount" label="回款金额" width="120" />
        <el-table-column prop="paymentDate" label="回款日期" width="120" />
        <el-table-column prop="method" label="方式" width="100" />
        <el-table-column prop="paymentStatus" label="状态" width="110" />
        <el-table-column prop="remark" label="备注" min-width="160" />
      </el-table>
    </section>
  </div>

  <el-dialog v-model="registerVisible" title="登记回款" width="520px">
    <el-form :model="form" label-width="92px">
      <el-form-item label="回款计划">
        <el-select v-model="form.planId" clearable placeholder="可关联计划" style="width: 100%">
          <el-option v-for="p in plans" :key="p.id" :label="`第${p.periodNo}期 ${p.planAmount} / ${p.planDate}`" :value="p.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="回款金额"><el-input v-model="form.amount" /></el-form-item>
      <el-form-item label="回款日期">
        <el-date-picker v-model="form.paymentDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="回款方式">
        <el-select v-model="form.method" style="width: 100%">
          <el-option label="银行转账" value="BANK" />
          <el-option label="支付宝" value="ALIPAY" />
          <el-option label="微信" value="WECHAT" />
          <el-option label="现金" value="CASH" />
          <el-option label="其他" value="OTHER" />
        </el-select>
      </el-form-item>
      <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleRegister">确定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { Plus, Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getPaymentPage, getPaymentPlans, getPaymentSummary, getOverduePlans, registerPayment } from '../../../api/payment'
import { getContractPage } from '../../../api/contract'

const PLAN_STATUS = {
  0: { label: '未到期', type: 'info' },
  1: { label: '已到期', type: 'warning' },
  2: { label: '已完成', type: 'success' },
  3: { label: '逾期', type: 'danger' }
}

const route = useRoute()
const overdueMode = computed(() => route.path.endsWith('/overdue'))
const loading = ref(false)
const submitting = ref(false)
const plans = ref([])
const payments = ref([])
const contracts = ref([])
const summary = ref(null)
const contractId = ref(null)
const registerVisible = ref(false)
const form = reactive({ planId: null, amount: '', paymentDate: '', method: 'BANK', remark: '' })

async function loadContracts() {
  if (contracts.value.length) return
  const result = await getContractPage({ pageNum: 1, pageSize: 200 })
  contracts.value = result?.list || []
}
async function loadOverdue() {
  loading.value = true
  try {
    plans.value = (await getOverduePlans()) || []
  } finally { loading.value = false }
}
async function loadByContract() {
  if (!contractId.value) return
  loading.value = true
  try {
    const [planList, payPage, sum] = await Promise.all([
      getPaymentPlans(contractId.value),
      getPaymentPage({ contractId: contractId.value, pageNum: 1, pageSize: 100 }),
      getPaymentSummary(contractId.value)
    ])
    plans.value = planList || []
    payments.value = payPage?.list || []
    summary.value = sum
  } finally { loading.value = false }
}
function openRegister() {
  if (!contractId.value) {
    ElMessage.warning('请先选择合同')
    return
  }
  form.planId = plans.value.find((p) => p.status !== 2)?.id || null
  form.amount = summary.value?.remainingAmount || ''
  form.paymentDate = ''
  form.method = 'BANK'
  form.remark = ''
  registerVisible.value = true
}
async function handleRegister() {
  if (!form.amount) {
    ElMessage.warning('请输入回款金额')
    return
  }
  submitting.value = true
  try {
    await registerPayment({ contractId: contractId.value, planId: form.planId, amount: form.amount, paymentDate: form.paymentDate || null, method: form.method, remark: form.remark || null })
    ElMessage.success('回款已登记')
    registerVisible.value = false
    await loadByContract()
  } finally { submitting.value = false }
}
onMounted(async () => {
  if (overdueMode.value) {
    await loadOverdue()
  } else {
    await loadContracts()
  }
})
</script>

<style scoped>
.crm-page { display: flex; flex-direction: column; gap: 16px; }
</style>
