<template>
  <div class="console-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">本企业角色<small>角色编码 + 数据范围</small></div>
        <el-button v-perm="'console:role:create'" type="primary" :icon="Plus" @click="openCreate">新增角色</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="roleName" label="角色名称" min-width="160" />
        <el-table-column prop="roleCode" label="角色编码" width="180" />
        <el-table-column prop="appId" label="应用ID" width="100" />
        <el-table-column prop="dataScope" label="数据范围" width="110" />
        <el-table-column prop="status" label="状态" width="90"><template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'console:role:update'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'console:role:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
  <el-dialog v-model="visible" :title="form.id ? '编辑角色' : '新增角色'" width="520px">
    <el-form :model="form" label-width="92px">
      <el-form-item label="角色名称"><el-input v-model="form.roleName" /></el-form-item>
      <el-form-item label="角色编码"><el-input v-model="form.roleCode" :disabled="!!form.id" /></el-form-item>
      <el-form-item label="应用ID"><el-input v-model="form.appId" /></el-form-item>
      <el-form-item label="数据范围"><el-select v-model="form.dataScope" style="width: 100%"><el-option label="全部" :value="1" /><el-option label="本部门" :value="2" /><el-option label="本部门及以下" :value="3" /><el-option label="仅本人" :value="4" /></el-select></el-form-item>
      <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
    </el-form>
    <template #footer><el-button @click="visible = false">取消</el-button><el-button type="primary" @click="submit">保存</el-button></template>
  </el-dialog>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { roleApi } from '../../../api/console'
const loading = ref(false); const rows = ref([]); const visible = ref(false)
const form = reactive({ id: null, roleName: '', roleCode: '', appId: 8, dataScope: 4, status: 1 })
async function load() { loading.value = true; try { rows.value = (await roleApi.page({ pageNum: 1, pageSize: 100 }))?.list || [] } finally { loading.value = false } }
function openCreate() { Object.assign(form, { id: null, roleName: '', roleCode: '', appId: 8, dataScope: 4, status: 1 }); visible.value = true }
function openEdit(row) { Object.assign(form, row); visible.value = true }
async function submit() {
  const payload = { ...form }; delete payload.id
  if (form.id) { await roleApi.update(form.id, payload); ElMessage.success('已更新') } else { await roleApi.create(payload); ElMessage.success('已创建') }
  visible.value = false; await load()
}
async function remove(row) { await ElMessageBox.confirm(`确定删除角色“${row.roleName}”吗？`, '删除确认', { type: 'warning' }); await roleApi.remove(row.id); ElMessage.success('已删除'); await load() }
onMounted(load)
</script>
<style scoped>.console-page { display: flex; flex-direction: column; gap: 16px; }</style>
