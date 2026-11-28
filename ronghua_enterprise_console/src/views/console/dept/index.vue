<template>
  <div class="console-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">本企业部门<small>组织树维护</small></div>
        <el-button v-perm="'console:dept:create'" type="primary" :icon="Plus" @click="openCreate()">新增部门</el-button>
      </div>
      <el-table v-loading="loading" :data="tree" row-key="id" border default-expand-all :tree-props="{ children: 'children' }">
        <el-table-column prop="deptName" label="部门名称" min-width="220" />
        <el-table-column prop="deptCode" label="编码" width="150" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="90"><template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'console:dept:create'" link type="primary" @click="openCreate(row)">新增下级</el-button>
            <el-button v-perm="'console:dept:update'" link type="warning" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'console:dept:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
  <el-dialog v-model="visible" :title="form.id ? '编辑部门' : '新增部门'" width="560px">
    <el-form :model="form" label-width="92px">
      <el-form-item label="上级部门"><el-tree-select v-model="form.parentId" :data="parentOptions" :props="{ label: 'deptName', children: 'children' }" node-key="id" check-strictly clearable style="width: 100%" /></el-form-item>
      <el-form-item label="部门名称"><el-input v-model="form.deptName" /></el-form-item>
      <el-form-item label="部门编码"><el-input v-model="form.deptCode" /></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
    </el-form>
    <template #footer><el-button @click="visible = false">取消</el-button><el-button type="primary" @click="submit">保存</el-button></template>
  </el-dialog>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deptApi } from '../../../api/console'
const loading = ref(false); const tree = ref([]); const visible = ref(false); const parentOptions = ref([])
const form = reactive({ id: null, parentId: 0, deptName: '', deptCode: '', sort: 0, status: 1 })
async function load() { loading.value = true; try { tree.value = await buildTree((await deptApi.tree()) || []) } finally { loading.value = false } }
function buildTree(flat) {
  const map = {}; flat.forEach((d) => { map[d.id] = { ...d, children: [] } })
  const roots = []; flat.forEach((d) => { const node = map[d.id]; const parent = map[d.parentId]; if (parent) parent.children.push(node); else roots.push(node) })
  return roots
}
function openCreate(row) { Object.assign(form, { id: null, parentId: row?.id || 0, deptName: '', deptCode: '', sort: 0, status: 1 }); parentOptions.value = [{ id: 0, deptName: '（根部门）', children: tree.value }]; visible.value = true }
function openEdit(row) { Object.assign(form, { id: row.id, parentId: row.parentId, deptName: row.deptName, deptCode: row.deptCode, sort: row.sort, status: row.status }); parentOptions.value = [{ id: 0, deptName: '（根部门）', children: tree.value }]; visible.value = true }
async function submit() {
  const payload = { parentId: form.parentId || 0, deptName: form.deptName, deptCode: form.deptCode, sort: form.sort, status: form.status }
  if (form.id) { await deptApi.update(form.id, payload); ElMessage.success('已更新') } else { await deptApi.create(payload); ElMessage.success('已创建') }
  visible.value = false; await load()
}
async function remove(row) { await ElMessageBox.confirm(`确定删除部门“${row.deptName}”吗？`, '删除确认', { type: 'warning' }); await deptApi.remove(row.id); ElMessage.success('已删除'); await load() }
onMounted(load)
</script>
<style scoped>.console-page { display: flex; flex-direction: column; gap: 16px; }</style>
