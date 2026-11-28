<template>
  <div class="console-page">
    <section class="page-card">
      <div class="table-toolbar"><div class="table-title">已开通应用<small>本企业可使用的子系统</small></div></div>
      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="appName" label="应用名称" min-width="200" />
        <el-table-column prop="appKey" label="应用标识" width="220" />
        <el-table-column prop="status" label="状态" width="100"><template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已开通' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column label="入口" width="200">
          <template #default="{ row }">
            <el-link v-if="row.appKey === 'ronghua-crm'" href="http://localhost:5176/crm/login" target="_blank" type="primary">进入 CRM</el-link>
            <el-link v-else-if="row.appKey === 'ronghua-hr'" href="http://localhost:5177/hr/login" target="_blank" type="primary">进入 HR</el-link>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { getTenantApps } from '../../../api/console'
const loading = ref(false); const rows = ref([])
async function load() { loading.value = true; try { rows.value = (await getTenantApps())?.list || [] } finally { loading.value = false } }
onMounted(load)
</script>
<style scoped>.console-page { display: flex; flex-direction: column; gap: 16px; }</style>
