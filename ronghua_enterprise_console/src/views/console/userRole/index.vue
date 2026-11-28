<template>
  <div class="console-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">员工授权<small>给员工挂角色，角色权限立即生效</small></div>
        <el-button v-perm="'console:user-role:assign'" type="primary" :icon="Plus" @click="openAssign">授权</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="userId" label="员工ID" width="200" />
        <el-table-column prop="roleId" label="角色ID" width="160" />
        <el-table-column prop="username" label="账号" width="160" />
        <el-table-column prop="roleName" label="角色" min-width="160" />
      </el-table>
      <div class="pagination-wrap"><el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :total="total" layout="total, prev, pager, next" @current-change="load" /></div>
    </section>
  </div>
  <el-dialog v-model="visible" title="员工授权" width="480px">
    <el-form :model="form" label-width="80px">
      <el-form-item label="员工"><el-select v-model="form.userId" filterable style="width: 100%"><el-option v-for="u in users" :key="u.id" :label="`${u.nickname} (${u.username})`" :value="u.id" /></el-select></el-form-item>
      <el-form-item label="角色"><el-select v-model="form.roleId" filterable style="width: 100%"><el-option v-for="r in roles" :key="r.id" :label="`${r.roleName} (${r.roleCode})`" :value="r.id" /></el-select></el-form-item>
    </el-form>
    <template #footer><el-button @click="visible = false">取消</el-button><el-button type="primary" @click="submit">确定</el-button></template>
  </el-dialog>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { roleApi, userApi, userRoleApi } from '../../../api/console'
const loading = ref(false); const rows = ref([]); const visible = ref(false); const pageNum = ref(1); const pageSize = ref(10); const total = ref(0)
const users = ref([]); const roles = ref([])
const form = reactive({ userId: null, roleId: null })
async function load() { loading.value = true; try { const r = await userRoleApi.page({ pageNum: pageNum.value, pageSize: pageSize.value }); rows.value = r?.list || []; total.value = r?.total || 0 } finally { loading.value = false } }
async function openAssign() {
  users.value = (await userApi.page({ pageNum: 1, pageSize: 200 }))?.list || []
  roles.value = (await roleApi.page({ pageNum: 1, pageSize: 200 }))?.list || []
  form.userId = null; form.roleId = null; visible.value = true
}
async function submit() {
  if (!form.userId || !form.roleId) { ElMessage.warning('请选择员工和角色'); return }
  await userRoleApi.create({ userId: form.userId, roleId: form.roleId })
  ElMessage.success('授权成功')
  visible.value = false; await load()
}
onMounted(load)
</script>
<style scoped>.console-page { display: flex; flex-direction: column; gap: 16px; }</style>
