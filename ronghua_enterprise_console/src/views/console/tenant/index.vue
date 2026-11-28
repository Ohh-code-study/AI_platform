<template>
  <div class="console-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">企业信息<small>仅可维护本租户资料</small></div>
        <el-button v-perm="'console:tenant:update'" type="primary" :loading="submitting" @click="save">保存</el-button>
      </div>
      <el-form :model="form" label-width="110px" style="max-width: 720px; margin-top: 12px">
        <el-form-item label="租户编码"><el-input v-model="form.tenantCode" disabled /></el-form-item>
        <el-form-item label="企业名称"><el-input v-model="form.tenantName" /></el-form-item>
        <el-form-item label="联系人"><el-input v-model="form.contactName" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.contactPhone" /></el-form-item>
        <el-form-item label="套餐"><el-input v-model="form.packageCode" disabled /></el-form-item>
        <el-form-item label="账号上限"><el-input v-model="form.userLimit" disabled /></el-form-item>
        <el-form-item label="状态">
          <el-tag :type="form.status === 1 ? 'success' : 'info'">{{ form.status === 1 ? '正常' : '冻结' }}</el-tag>
        </el-form-item>
      </el-form>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getCurrentTenant, updateCurrentTenant } from '../../../api/console'

const submitting = ref(false)
const form = reactive({ tenantCode: '', tenantName: '', contactName: '', contactPhone: '', packageCode: '', userLimit: null, status: 1 })
async function load() {
  const data = await getCurrentTenant()
  if (data) Object.assign(form, data)
}
async function save() {
  submitting.value = true
  try {
    await updateCurrentTenant({ tenantName: form.tenantName, contactName: form.contactName, contactPhone: form.contactPhone })
    ElMessage.success('企业信息已保存')
    await load()
  } finally { submitting.value = false }
}
onMounted(load)
</script>

<style scoped>.console-page { display: flex; flex-direction: column; gap: 16px; }</style>
