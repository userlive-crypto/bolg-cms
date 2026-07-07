<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const user = useUserStore()

const allMenus = [
  { path: '/dashboard', title: '仪表盘', icon: 'Monitor' },
  { path: '/articles', title: '文章管理', icon: 'Document' },
  { path: '/categories', title: '分类管理', icon: 'Folder' },
  { path: '/tags', title: '标签管理', icon: 'CollectionTag' },
  { path: '/comments', title: '评论管理', icon: 'ChatLineSquare' },
  { path: '/users', title: '用户管理', icon: 'User', admin: true }
]

const currentRole = computed(() =>
  String(user.userInfo?.role || '').toUpperCase()
)

const menuItems = computed(() =>
  allMenus.filter(m => !m.admin || currentRole.value === 'ADMIN')
)

const activeMenu = computed(() => '/' + route.path.split('/')[1])

function handleLogout() {
  ElMessageBox.confirm('确定退出登录？', '提示', { type: 'warning' })
    .then(() => user.logout())
    .catch(() => {})
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="236px" class="aside">
      <div class="brand-block">
        <div class="brand-mark">BC</div>
        <div>
          <div class="logo">Blog CMS</div>
          <div class="sub-logo">Editorial Desk</div>
        </div>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="menu"
        background-color="transparent"
        text-color="#aeb7c7"
        active-text-color="#ffffff"
      >
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div>
          <div class="eyebrow">内容管理中心</div>
          <div class="title">{{ route.meta.title || '' }}</div>
        </div>
        <div class="right">
          <router-link to="/home" class="front-link">
            <el-icon><House /></el-icon>
            前台首页
          </router-link>
          <div class="user-pill">
            <el-icon><UserFilled /></el-icon>
            <span>{{ user.userInfo?.nickname || user.userInfo?.username }}</span>
          </div>
          <el-button text type="primary" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  height: 100vh;
  background: var(--cms-soft);
}

.aside {
  background:
    linear-gradient(180deg, #17202f 0%, #111827 100%),
    repeating-linear-gradient(135deg, rgba(255, 255, 255, 0.05) 0 1px, transparent 1px 14px);
  border-right: 1px solid rgba(255, 255, 255, 0.08);
  color: #fff;
}

.brand-block {
  height: 86px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.brand-mark {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  background: #f7c948;
  color: #17202f;
  font-weight: 900;
  letter-spacing: 0;
}

.logo {
  font-size: 19px;
  font-weight: 800;
}

.sub-logo {
  margin-top: 3px;
  color: #8f9aae;
  font-size: 12px;
}

.menu {
  border-right: none;
  padding: 14px 12px;
}

.menu :deep(.el-menu-item) {
  height: 44px;
  margin: 4px 0;
  border-radius: 6px;
}

.menu :deep(.el-menu-item.is-active) {
  background: rgba(39, 110, 241, 0.22);
  box-shadow: inset 3px 0 0 #f7c948;
}

.header {
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(255, 255, 255, 0.88);
  border-bottom: 1px solid var(--cms-line);
  backdrop-filter: blur(10px);
}

.eyebrow {
  color: var(--cms-muted);
  font-size: 12px;
  font-weight: 700;
}

.title {
  margin-top: 4px;
  font-size: 20px;
  font-weight: 800;
}

.right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.front-link,
.user-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 34px;
  padding: 0 12px;
  border: 1px solid var(--cms-line);
  border-radius: 999px;
  color: var(--cms-muted);
  background: #fff;
  font-size: 13px;
}

.front-link {
  color: var(--cms-blue);
}

.main {
  min-width: 0;
  padding: 24px;
  overflow: auto;
}
</style>
