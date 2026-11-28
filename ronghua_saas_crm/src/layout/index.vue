<template>
  <el-container class="app-shell">
    <el-aside width="240px" class="app-sidebar">
      <div class="brand-block">
        <div class="brand-mark">CRM</div>
        <div class="brand-copy">
          <div class="brand-title">荣华 CRM</div>
          <div class="brand-subtitle">销售全流程管理</div>
        </div>
      </div>

      <el-menu
        v-if="permissionStore.loaded"
        :default-active="route.path"
        :default-openeds="openedGroups"
        router
        class="side-menu"
        background-color="transparent"
        text-color="#cbd5e1"
        active-text-color="#ffffff"
      >
        <template v-for="group in menuTree" :key="group.id">
          <el-sub-menu v-if="group.menuType === 0" :index="`group-${group.id}`">
            <template #title>
              <el-icon><component :is="resolveIcon(group.icon)" /></el-icon>
              <span>{{ group.menuName }}</span>
            </template>
            <el-menu-item
              v-for="item in pageChildren(group)"
              :key="item.id"
              :index="item.path"
            >
              <el-icon><component :is="resolveIcon(item.icon)" /></el-icon>
              <span>{{ item.menuName }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item
            v-else-if="group.menuType === 1 && group.path"
            :index="group.path"
          >
            <el-icon><component :is="resolveIcon(group.icon)" /></el-icon>
            <span>{{ group.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>
      <div v-else class="menu-caption">菜单加载中…</div>

      <div class="sidebar-footer">
        <div class="footer-line">
          <span class="footer-dot"></span>
          <span>企业内部系统</span>
        </div>
        <small>统一身份与权限中心</small>
      </div>
    </el-aside>

    <el-container class="main-shell">
      <el-header class="app-header">
        <div class="header-main">
          <div class="header-eyebrow">系统管理</div>
          <div class="header-title">{{ route.meta.title || '管理后台' }}</div>
          <div class="header-description">
            {{ route.meta.description || '线索 · 客户 · 商机 · 合同 · 回款' }}
          </div>
        </div>

        <div class="header-actions">
          <div class="environment-pill">
            <span class="environment-dot"></span>
            本地开发环境
          </div>
          <div class="operator">
            <el-avatar :size="38">{{ operatorName.slice(0, 1) }}</el-avatar>
            <div class="operator-info">
              <span>{{ operatorName }}</span>
              <small>{{ operatorRole }}</small>
            </div>
          </div>
          <el-button link type="primary" class="logout-btn" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="app-main">
        <router-view v-if="permissionStore.loaded" />
        <div v-else class="page-loading">权限与菜单加载中…</div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { logout } from '../api/auth'
import { clearPermissions, loadPermissions, permissionStore } from '../store/permission'
import { clearTokens, decodeToken, getAccessToken } from '../utils/auth'
import { buildTree } from '../utils/data'
import { LOGIN_PATH, REALM } from '../config/sso'

const route = useRoute()

const ICON_ALIASES = {
  tree: 'Share',
  peoples: 'UserFilled',
  component: 'Grid',
  form: 'Document',
  log: 'Tickets'
}

function resolveIcon(name) {
  if (!name) return ElementPlusIconsVue.Menu
  const normalized = ICON_ALIASES[String(name).toLowerCase()] || String(name)
  const key = normalized.charAt(0).toUpperCase() + normalized.slice(1)
  return ElementPlusIconsVue[key] || ElementPlusIconsVue.Menu
}

const menuTree = computed(() =>
  buildTree(
    permissionStore.menus.filter(
      (menu) => menu.menuType !== 2 && menu.visible !== 0
    )
  )
)

const openedGroups = computed(() =>
  menuTree.value
    .filter((group) => group.menuType === 0)
    .map((group) => `group-${group.id}`)
)

function pageChildren(group) {
  return (group.children || []).filter(
    (item) => item.menuType === 1 && item.path
  )
}

const operatorName = computed(
  () => decodeToken(getAccessToken())?.username || '平台管理员'
)
const operatorRole = computed(() =>
  REALM === 'PLATFORM' ? '平台运营' : `${REALM} 域`
)

async function handleLogout() {
  try {
    await logout({ realm: REALM })
  } catch {
    // 网关/业务异常时仍清本地登录态
  }
  clearTokens()
  clearPermissions()
  sessionStorage.removeItem('sso_attempted')
  ElMessage.success('已退出登录')
  window.location.href = LOGIN_PATH
}

onMounted(loadPermissions)
</script>
