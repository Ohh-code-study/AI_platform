<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">面试安排<small>面试结果 PASS 后可继续 Offer</small></div>
        <el-button v-perm="'hr:interview:create'" type="primary" :icon="Plus" @click="openCreate">安排面试</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column label="候选人" width="120"><template #default="{ row }">{{ candidateName(row.candidateId) }}</template></el-table-column>
        <el-table-column prop="round" label="轮次" width="70" />
        <el-table-column prop="interviewType" label="方式" width="100" />
        <el-table-column prop="interviewTime" label="面试时间" width="170" />
        <el-table-column prop="interviewerName" label="面试官" width="120" />
        <el-table-column prop="result" label="结果" width="90"><template #default="{ row }"><el-tag :type="row.result === 'PASS' ? 'success' : row.result === 'FAIL' ? 'danger' : 'info'">{{ row.result }}</el-tag></template></el-table-column>
        <el-table-column prop="score" label="评分" width="80" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column label="操作" width="130" fixed="right"><template #default="{ row }"><el-button v-perm="'hr:interview:update'" link type="primary" @click="openEdit(row)">编辑</el-button><el-button v-perm="'hr:interview:delete'" link type="danger" @click="handleDelete(row)">删除</el-button></template></el-table-column>
      </el-table>
    </section>
  </div>

  <el-dialog v-model="dialogVisible" :title="form.id ? '编辑面试' : '安排面试'" width="600px">
    <el-form :model="form" label-width="92px">
      <el-form-item label="候选人"><el-select v-model="form.candidateId" filterable style="width: 100%"><el-option v-for="c in candidates" :key="c.id" :label="`${c.name} / ${c.phone || ''}`" :value="c.id" /></el-select></el-form-item>
      <el-form-item label="轮次"><el-input-number v-model="form.round" :min="1" /></el-form-item>
      <el-form-item label="面试方式"><el-select v-model="form.interviewType" style="width: 100%"><el-option label="电话" value="PHONE" /><el-option label="视频" value="VIDEO" /><el-option label="现场" value="ONSITE" /></el-select></el-form-item>
      <el-form-item label="面试时间"><el-date-picker v-model="form.interviewTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" /></el-form-item>
      <el-form-item label="面试官"><el-input v-model="form.interviewerName" /></el-form-item>
      <el-form-item label="地点"><el-input v-model="form.location" /></el-form-item>
      <el-form-item label="结果"><el-select v-model="form.result" style="width: 100%"><el-option label="待定" value="PENDING" /><el-option label="通过" value="PASS" /><el-option label="未通过" value="FAIL" /></el-select></el-form-item>
      <el-form-item label="评分"><el-input-number v-model="form.score" :min="0" :max="100" /></el-form-item>
      <el-form-item label="反馈"><el-input v-model="form.feedback" type="textarea" :rows="2" /></el-form-item>
    </el-form>
    <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitting" @click="submit">保存</el-button></template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { candidateApi, interviewApi } from '../../../api/hr'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const candidates = ref([])
const dialogVisible = ref(false)
const form = reactive({ id: null, candidateId: null, round: 1, interviewType: 'ONSITE', interviewTime: '', interviewerName: '', location: '', result: 'PENDING', score: null, feedback: '' })
function candidateName(id) { return candidates.value.find((c) => c.id === id)?.name || '-' }
async function load() {
  loading.value = true
  try { rows.value = (await interviewApi.page({ pageNum: 1, pageSize: 100 }))?.list || [] } finally { loading.value = false }
}
function openCreate() { Object.assign(form, { id: null, candidateId: null, round: 1, interviewType: 'ONSITE', interviewTime: '', interviewerName: '', location: '', result: 'PENDING', score: null, feedback: '' }); dialogVisible.value = true }
function openEdit(row) { Object.assign(form, { ...row, score: row.score ?? null }); dialogVisible.value = true }
async function submit() {
  submitting.value = true
  try {
    const payload = { ...form, interviewTime: form.interviewTime || null }
    delete payload.id
    if (form.id) { await interviewApi.update(form.id, payload); ElMessage.success('面试已更新') }
    else { await interviewApi.create(payload); ElMessage.success('面试已安排') }
    dialogVisible.value = false
    await load()
  } finally { submitting.value = false }
}
async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该面试记录吗？', '删除确认', { type: 'warning' })
  await interviewApi.remove(row.id)
  ElMessage.success('已删除')
  await load()
}
onMounted(async () => { candidates.value = (await candidateApi.page({ pageNum: 1, pageSize: 200 }))?.list || []; await load() })
</script>

<style scoped>
.hr-page { display: flex; flex-direction: column; gap: 16px; }
</style>
