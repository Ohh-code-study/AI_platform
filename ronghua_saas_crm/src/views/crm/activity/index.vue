<template>
  <div class="crm-page">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="关键字">
          <el-input v-model="queryForm.keyword" clearable placeholder="活动名称 / 编号" style="width: 220px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 150px">
            <el-option v-for="item in STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">市场活动<small>线索归因与 ROI 分析</small></div>
        <el-button v-perm="'crm:activity:create'" type="primary" :icon="Plus" @click="openCreate">新增活动</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="activityNo" label="活动编号" width="180" />
        <el-table-column prop="name" label="活动名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="channel" label="渠道" width="120" />
        <el-table-column prop="budgetAmount" label="预算" width="110" />
        <el-table-column prop="startDate" label="开始" width="110" />
        <el-table-column prop="endDate" label="结束" width="110" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="optionTagType(STATUS_OPTIONS, row.status)">{{ optionLabel(STATUS_OPTIONS, row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button v-perm="'crm:activity:stats'" link type="success" @click="openStats(row)">ROI</el-button>
              <el-button v-perm="'crm:activity:update'" link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
              <el-button v-perm="'crm:activity:delete'" link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </section>
  </div>

  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑活动' : '新增活动'" width="640px" destroy-on-close @closed="resetForm">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
      <el-row :gutter="18">
        <el-col :span="12"><el-form-item label="活动名称" prop="name"><el-input v-model="form.name" /></el-form-item></el-col>
        <el-col :span="12">
          <el-form-item label="渠道">
            <el-select v-model="form.channel" style="width: 100%">
              <el-option label="线上广告" value="ONLINE" />
              <el-option label="线下会议" value="CONFERENCE" />
              <el-option label="展会" value="EXHIBITION" />
              <el-option label="老客户转介绍" value="REFERRAL" />
              <el-option label="其他" value="OTHER" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12"><el-form-item label="预算"><el-input v-model="form.budgetAmount" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="目标线索数"><el-input v-model="form.targetCount" /></el-form-item></el-col>
        <el-col :span="12">
          <el-form-item label="开始日期">
            <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="结束日期">
            <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态">
            <el-select v-model="form.status" style="width: 100%">
              <el-option label="计划中" value="PLANNED" />
              <el-option label="进行中" value="ONGOING" />
              <el-option label="已结束" value="FINISHED" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </div>
    </template>
  </el-dialog>

  <el-dialog v-model="statsVisible" title="活动 ROI" width="520px">
    <el-descriptions v-if="stats" :column="2" border>
      <el-descriptions-item label="活动">{{ stats.name }}</el-descriptions-item>
      <el-descriptions-item label="线索数">{{ stats.leadCount }}</el-descriptions-item>
      <el-descriptions-item label="转化数">{{ stats.convertedCount }}</el-descriptions-item>
      <el-descriptions-item label="转化率">{{ stats.conversionRate }}%</el-descriptions-item>
      <el-descriptions-item label="活动预算">{{ stats.budgetAmount }}</el-descriptions-item>
      <el-descriptions-item label="商机金额">{{ stats.pipelineAmount }}</el-descriptions-item>
      <el-descriptions-item label="ROI">{{ stats.roi }}</el-descriptions-item>
    </el-descriptions>
  </el-dialog>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createActivity, deleteActivity, getActivityPage, getActivityStats, updateActivity } from '../../../api/activity'

const STATUS_OPTIONS = [
  { value: 'PLANNED', label: '计划中', type: 'info' },
  { value: 'ONGOING', label: '进行中', type: 'warning' },
  { value: 'FINISHED', label: '已结束', type: 'success' }
]
function optionLabel(options, value) { return options.find((i) => i.value === value)?.label || value || '-' }
function optionTagType(options, value) { return options.find((i) => i.value === value)?.type || 'info' }

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const statsVisible = ref(false)
const stats = ref(null)
const editingId = ref(null)
const queryForm = reactive({ keyword: '', status: undefined })
const pagination = reactive({ current: 1, size: 10, total: 0 })

function emptyForm() {
  return { name: '', channel: 'ONLINE', budgetAmount: '', startDate: '', endDate: '', status: 'PLANNED', targetCount: '', remark: '' }
}
const form = reactive(emptyForm())
const isEdit = computed(() => Boolean(editingId.value))
const rules = { name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }] }

async function loadData() {
  loading.value = true
  try {
    const result = await getActivityPage({ pageNum: pagination.current, pageSize: pagination.size, keyword: queryForm.keyword || undefined, status: queryForm.status })
    rows.value = result?.list || []
    pagination.total = result?.total || 0
  } finally { loading.value = false }
}
function handleSearch() { pagination.current = 1; loadData() }
function handleReset() { queryForm.keyword = ''; queryForm.status = undefined; pagination.current = 1; loadData() }
function resetForm() { editingId.value = null; Object.assign(form, emptyForm()); nextTick(() => formRef.value?.clearValidate()) }
function openCreate() { resetForm(); dialogVisible.value = true }
function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, emptyForm(), {
    name: row.name, channel: row.channel, budgetAmount: row.budgetAmount ?? '',
    startDate: row.startDate || '', endDate: row.endDate || '', status: row.status,
    targetCount: row.targetCount ?? '', remark: row.remark || ''
  })
  dialogVisible.value = true
}
async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = { ...form, budgetAmount: form.budgetAmount === '' ? 0 : form.budgetAmount, targetCount: form.targetCount === '' ? null : form.targetCount, startDate: form.startDate || null, endDate: form.endDate || null }
    if (isEdit.value) {
      await updateActivity(editingId.value, payload)
      ElMessage.success('活动已更新')
    } else {
      await createActivity(payload)
      ElMessage.success('活动已创建')
    }
    dialogVisible.value = false
    await loadData()
  } finally { submitting.value = false }
}
async function openStats(row) {
  stats.value = await getActivityStats(row.id)
  statsVisible.value = true
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除活动“${row.name}”吗？`, '删除确认', { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' })
  await deleteActivity(row.id)
  ElMessage.success('活动已删除')
  await loadData()
}
onMounted(loadData)
</script>

<style scoped>
.crm-page { display: flex; flex-direction: column; gap: 16px; }
.table-actions { display: flex; gap: 2px; }
</style>
