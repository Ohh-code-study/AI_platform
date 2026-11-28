<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">组织架构<small>部门树维护，有子部门或在职员工不可删</small></div>
        <el-button v-perm="'hr:department:create'" type="primary" :icon="Plus" @click="openCreate()">新增部门</el-button>
      </div>
      <el-table v-loading="loading" :data="tree" row-key="id" border default-expand-all :tree-props="{ children: 'children' }">
        <el-table-column prop="deptName" label="部门名称" min-width="220" />
        <el-table-column prop="deptCode" label="部门编码" width="150" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'hr:department:create'" link type="primary" @click="openCreate(row)">新增下级</el-button>
            <el-button v-perm="'hr:department:update'" link type="warning" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'hr:department:delete'" link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>

  <el-dialog v-model="dialogVisible" :title="form.id ? '编辑部门' : '新增部门'" width="560px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
      <el-form-item label="上级部门">
        <el-tree-select v-model="form.parentId" :data="parentOptions" :props="{ label: 'deptName', children: 'children' }" node-key="id" check-strictly clearable placeholder="不选为根部门" style="width: 100%" />
      </el-form-item>
      <el-form-item label="部门名称" prop="deptName"><el-input v-model="form.deptName" maxlength="64" /></el-form-item>
      <el-form-item label="部门编码"><el-input v-model="form.deptCode" maxlength="64" /></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      <el-form-item label="状态">
        <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { departmentApi } from '../../../api/hr'

const loading = ref(false)
const submitting = ref(false)
const tree = ref([])
const formRef = ref()
const dialogVisible = ref(false)
const form = reactive({ id: null, parentId: 0, deptName: '', deptCode: '', sort: 0, status: 1 })
const rules = { deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }] }

async function load() {
  loading.value = true
  try {
    tree.value = (await departmentApi.tree()) || []
  } finally {
    loading.value = false
  }
}
const parentOptions = ref([])
function resetForm(row) {
  Object.assign(form, { id: null, parentId: row?.id || 0, deptName: '', deptCode: '', sort: 0, status: 1 })
  formRef.value?.clearValidate()
}
async function openCreate(row) {
  resetForm(row)
  parentOptions.value = [{ id: 0, deptName: '（根部门）', children: tree.value }]
  dialogVisible.value = true
}
function openEdit(row) {
  Object.assign(form, { id: row.id, parentId: row.parentId, deptName: row.deptName, deptCode: row.deptCode, sort: row.sort, status: row.status })
  parentOptions.value = [{ id: 0, deptName: '（根部门）', children: tree.value }]
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = { parentId: form.parentId || 0, deptName: form.deptName, deptCode: form.deptCode, sort: form.sort, status: form.status }
    if (form.id) {
      await departmentApi.update(form.id, payload)
      ElMessage.success('部门已更新')
    } else {
      await departmentApi.create(payload)
      ElMessage.success('部门已创建')
    }
    dialogVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除部门“${row.deptName}”吗？`, '删除确认', { type: 'warning' })
  await departmentApi.remove(row.id)
  ElMessage.success('部门已删除')
  await load()
}
onMounted(load)
</script>

<style scoped>
.hr-page { display: flex; flex-direction: column; gap: 16px; }
</style>
