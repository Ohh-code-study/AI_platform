<template>
  <div class="crm-page">
    <el-card shadow="never" class="placeholder-card">
      <div class="placeholder-icon">
        <el-icon :size="30"><component :is="icon" /></el-icon>
      </div>
      <h2>{{ title }}</h2>
      <p>{{ description }}</p>
      <el-tag type="info" effect="plain">CRM 接入已完成 · 业务页面待实现</el-tag>
      <div class="hint">
        当前路由：{{ route.path }}<br />
        权限码：{{ route.meta.perm || '-' }}
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Document } from '@element-plus/icons-vue'

const route = useRoute()
const title = computed(() => route.meta.title || 'CRM 页面')
const description = computed(
  () => route.meta.description || '该菜单已经接入平台权限体系，业务模块会按计划补齐。'
)
const icon = Document
</script>

<style scoped>
.crm-page {
  display: flex;
  justify-content: center;
  padding: 40px 16px;
}

.placeholder-card {
  width: min(680px, 100%);
  border-radius: 18px;
  text-align: center;
}

.placeholder-icon {
  display: grid;
  width: 68px;
  height: 68px;
  margin: 0 auto 18px;
  place-items: center;
  border-radius: 18px;
  background: linear-gradient(135deg, #eff6ff, #e0f2fe);
  color: #2563eb;
}

h2 {
  margin: 0 0 8px;
  color: #0f172a;
  font-size: 22px;
}

p {
  margin: 0 0 18px;
  color: #64748b;
  font-size: 13px;
  line-height: 1.8;
}

.hint {
  margin-top: 20px;
  color: #94a3b8;
  font-size: 12px;
  line-height: 1.9;
}
</style>
