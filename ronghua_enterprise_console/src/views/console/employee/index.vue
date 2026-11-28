<template>
  <div class="console-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">本企业员工<small>账号与组织归属</small></div>
        <el-button v-perm="'console:user:create'" type="primary" :icon="Plus" @click="openCreate">新增员工</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="username" label="登录账号" width="170" />
        <el-table-column prop="nickname" label="姓名" width="130" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="deptId" label="部门ID" width="160" />
        <el-table-column prop="status" label="状态" width="90"><template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '正常' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'console:user:update'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'console:user:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap"><el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :total="total" layout="total, prev, pager, next" @current-change="load" /></div>
    </section>
  </div>
  <el-dialog v-model="visible" :title="form.id ? '编辑员工' : '新增员工'" width="560px">
    <el-form :model="form" label-width="92px">
      <el-form-item label="登录账号"><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item>
      <el-form-item label="姓名"><el-input v-model="form.nickname" /></el-form-item>
      <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
      <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
      <el-form-item label="部门ID"><el-input v-model="form.deptId" /></el-form-item>
      <el-form-item v-if="!form.id" label="初始密码"><el-input v-model="form.password" type="password" /></el-form-item>
    </el-form>
    <template #footer><el-button @click="visible = false">取消</el-button><el-button type="primary" @click="submit">保存</el-button></template>
  </el-dialog>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi } from '../../../api/console'
const loading = ref(false); const rows = ref([]); const visible = ref(false); const pageNum = ref(1); const pageSize = ref(10); const total = ref(0)
const form = reactive({ id: null, username: '', nickname: '', phone: '', email: '', deptId: '', password: '' })
async function load() { loading.value = true; try { const r = await userApi.page({ pageNum: pageNum.value, pageSize: pageSize.value }); rows.value = r?.list || []; total.value = r?.total || 0 } finally { loading.value = false } }
function openCreate() { Object.assign(form, { id: null, username: '', nickname: '', phone: '', email: '', deptId: '', password: '123456' }); visible.value = true }
function openEdit(row) { Object.assign(form, { ...row, password: '' }); visible.value = true }
async function submit() {
  const payload = { ...form }; delete payload.id
  if (form.id) { delete payload.password; await userApi.update(form.id, payload); ElMessage.success('已更新') } else { await userApi.create(payload); ElMessage.success('已创建') }
  visible.value = false; await load()
}
async function remove(row) { await ElMessageBox.confirm(`确定删除员工“${row.nickname}”吗？`, '删除确认', { type: 'warning' }); await userApi.remove(row.id); ElMessage.success('已删除'); await load() }
onMounted(load)
</script>
<style scoped>.console-page { display: flex; flex-direction: column; gap: 16px; }</style>
