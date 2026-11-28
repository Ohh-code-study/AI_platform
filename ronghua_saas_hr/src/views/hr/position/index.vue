<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">岗位管理<small>岗位与编制</small></div>
        <el-button v-perm="'hr:position:create'" type="primary" :icon="Plus" @click="openCreate">新增岗位</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="positionName" label="岗位名称" min-width="180" />
        <el-table-column prop="positionCode" label="编码" width="160" />
        <el-table-column prop="positionLevel" label="职级" width="90" />
        <el-table-column prop="jobFamily" label="序列" width="120" />
        <el-table-column prop="headcount" label="编制" width="80" />
        <el-table-column prop="status" label="状态" width="90"><template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="140" fixed="right"><template #default="{ row }"><el-button v-perm="'hr:position:update'" link type="primary" @click="openEdit(row)">编辑</el-button><el-button v-perm="'hr:position:delete'" link type="danger" @click="remove(row)">删除</el-button></template></el-table-column>
      </el-table>
    </section>
  </div>
  <el-dialog v-model="visible" :title="form.id ? '编辑岗位' : '新增岗位'" width="560px">
    <el-form :model="form" label-width="92px">
      <el-form-item label="岗位名称"><el-input v-model="form.positionName" /></el-form-item>
      <el-form-item label="编码"><el-input v-model="form.positionCode" /></el-form-item>
      <el-form-item label="职级"><el-input v-model="form.positionLevel" /></el-form-item>
      <el-form-item label="序列"><el-input v-model="form.jobFamily" /></el-form-item>
      <el-form-item label="编制"><el-input-number v-model="form.headcount" :min="0" /></el-form-item>
      <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
    </el-form>
    <template #footer><el-button @click="visible = false">取消</el-button><el-button type="primary" @click="submit">保存</el-button></template>
  </el-dialog>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { positionApi } from '../../../api/hr'
const loading = ref(false); const rows = ref([]); const visible = ref(false)
const form = reactive({ id: null, positionName: '', positionCode: '', positionLevel: '', jobFamily: '', headcount: 0, status: 1 })
async function load() { loading.value = true; try { rows.value = (await positionApi.page({ pageNum: 1, pageSize: 200 }))?.list || [] } finally { loading.value = false } }
function openCreate() { Object.assign(form, { id: null, positionName: '', positionCode: '', positionLevel: '', jobFamily: '', headcount: 0, status: 1 }); visible.value = true }
function openEdit(row) { Object.assign(form, row); visible.value = true }
async function submit() {
  const payload = { ...form }; delete payload.id
  if (form.id) { await positionApi.update(form.id, payload); ElMessage.success('已更新') } else { await positionApi.create(payload); ElMessage.success('已创建') }
  visible.value = false; await load()
}
async function remove(row) { await ElMessageBox.confirm(`确定删除岗位“${row.positionName}”吗？`, '删除确认', { type: 'warning' }); await positionApi.remove(row.id); ElMessage.success('已删除'); await load() }
onMounted(load)
</script>
<style scoped>.hr-page { display: flex; flex-direction: column; gap: 16px; }</style>
