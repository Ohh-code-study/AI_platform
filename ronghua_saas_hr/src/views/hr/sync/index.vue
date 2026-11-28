<template>
  <div class="hr-page">
    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">主数据同步<small>部门/员工变更同步组织中心</small></div>
        <el-button v-perm="'hr:sync:retry'" type="primary" :icon="Refresh" @click="fullSync">立即全量同步</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="syncType" label="类型" width="100" />
        <el-table-column prop="bizType" label="业务" width="100" />
        <el-table-column prop="status" label="状态" width="100"><template #default="{ row }"><el-tag :type="row.status === 'SUCCESS' ? 'success' : 'danger'">{{ row.status }}</el-tag></template></el-table-column>
        <el-table-column prop="message" label="说明" min-width="280" show-overflow-tooltip />
        <el-table-column prop="retryCount" label="重试" width="80" />
        <el-table-column prop="syncTime" label="同步时间" width="170" />
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { syncApi } from '../../../api/hr'

const loading = ref(false)
const rows = ref([])
async function load() {
  loading.value = true
  try { rows.value = (await syncApi.page({ pageNum: 1, pageSize: 100 }))?.list || [] } finally { loading.value = false }
}
async function fullSync() {
  const log = await syncApi.full()
  ElMessage.success(log?.message || '全量同步完成')
  await load()
}
onMounted(load)
</script>

<style scoped>
.hr-page { display: flex; flex-direction: column; gap: 16px; }
</style>
