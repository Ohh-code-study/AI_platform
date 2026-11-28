<template>
  <div class="crm-page">
    <section class="page-card">
      <el-form inline class="query-form" @submit.prevent>
        <el-form-item label="对象类型">
          <el-select v-model="objectType" style="width: 150px">
            <el-option label="线索" value="LEAD" />
            <el-option label="客户" value="CUSTOMER" />
            <el-option label="商机" value="OPPORTUNITY" />
            <el-option label="合同" value="CONTRACT" />
          </el-select>
        </el-form-item>
        <el-form-item label="对象 ID">
          <el-input v-model="objectId" placeholder="业务对象 ID" style="width: 240px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">跟进记录<small>线索 / 客户 / 商机 / 合同的沟通轨迹</small></div>
        <el-button v-perm="'crm:follow-up:create'" type="primary" :icon="Plus" @click="openCreate">新增跟进</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="followType" label="方式" width="100" />
        <el-table-column prop="content" label="跟进内容" min-width="260" show-overflow-tooltip />
        <el-table-column prop="nextTime" label="下次跟进" width="170" />
        <el-table-column prop="createByName" label="创建人" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
      </el-table>
    </section>
  </div>

  <el-dialog v-model="dialogVisible" title="新增跟进记录" width="520px">
    <el-form :model="form" label-width="92px">
      <el-form-item label="跟进方式">
        <el-select v-model="form.followType" style="width: 100%">
          <el-option label="电话" value="PHONE" />
          <el-option label="微信" value="WECHAT" />
          <el-option label="拜访" value="VISIT" />
          <el-option label="邮件" value="EMAIL" />
          <el-option label="其他" value="OTHER" />
        </el-select>
      </el-form-item>
      <el-form-item label="跟进内容">
        <el-input v-model="form.content" type="textarea" :rows="4" maxlength="1000" />
      </el-form-item>
      <el-form-item label="下次跟进">
        <el-date-picker v-model="form.nextTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { createFollowUp, getFollowUps } from '../../../api/followup'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const objectType = ref('OPPORTUNITY')
const objectId = ref('')
const dialogVisible = ref(false)
const form = reactive({ followType: 'PHONE', content: '', nextTime: '' })

async function loadData() {
  if (!objectId.value) {
    ElMessage.warning('请输入对象 ID')
    return
  }
  loading.value = true
  try {
    rows.value = (await getFollowUps({ objectType: objectType.value, objectId: objectId.value })) || []
  } finally { loading.value = false }
}
function openCreate() {
  if (!objectId.value) {
    ElMessage.warning('请先输入对象 ID')
    return
  }
  form.followType = 'PHONE'
  form.content = ''
  form.nextTime = ''
  dialogVisible.value = true
}
async function handleSubmit() {
  if (!form.content.trim()) {
    ElMessage.warning('请输入跟进内容')
    return
  }
  submitting.value = true
  try {
    await createFollowUp({ objectType: objectType.value, objectId: objectId.value, ...form, nextTime: form.nextTime || null })
    ElMessage.success('跟进记录已保存')
    dialogVisible.value = false
    await loadData()
  } finally { submitting.value = false }
}
onMounted(() => {})
</script>

<style scoped>
.crm-page { display: flex; flex-direction: column; gap: 16px; }
</style>
