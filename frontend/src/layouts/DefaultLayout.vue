<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { memberLevelText } from '@/utils/member'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

onMounted(() => {
  if (userStore.isLoggedIn) {
    cartStore.refresh()
  }
})

function handleLogout() {
  userStore.logout()
  cartStore.reset()
  router.push('/')
}
</script>

<template>
  <div class="layout">
    <header class="header">
      <div class="container header-inner">
        <router-link to="/" class="logo">
          <span class="logo-icon">🛒</span>
          <span class="logo-text">Mini Mall</span>
        </router-link>

        <nav class="nav">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/cart" class="nav-item">
            <el-badge :value="cartStore.count" :hidden="cartStore.count === 0">购物车</el-badge>
          </router-link>
          <router-link to="/orders" class="nav-item">我的订单</router-link>
          <router-link v-if="userStore.isAdmin" to="/admin" class="nav-item admin-entry">
            管理后台
          </router-link>
        </nav>

        <div class="user-area">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown>
              <span class="user-name">
                {{ userStore.user?.nickname || userStore.user?.username }}
                <el-tag
                  v-if="userStore.user?.memberLevel > 0"
                  size="small"
                  type="danger"
                  effect="plain"
                  class="member-tag"
                >
                  {{ memberLevelText(userStore.user.memberLevel) }}
                </el-tag>
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="router.push('/member')">
                    <el-icon><Medal /></el-icon> 会员中心
                  </el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isAdmin" @click="router.push('/admin')">
                    <el-icon><Setting /></el-icon> 管理后台
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="link-login">登录</router-link>
            <router-link to="/register" class="btn-register">注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">
      <div class="container">Mini Mall © 2026 全栈学习项目 · Vue 3 + Spring Boot</div>
    </footer>
  </div>
</template>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  display: flex;
  align-items: center;
  gap: 40px;
  height: 60px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 22px;
  font-weight: 800;
  color: #ee4d2d;
}

.logo-icon {
  font-size: 26px;
}

.nav {
  display: flex;
  gap: 24px;
  flex: 1;
}

.nav-item {
  color: #555;
  font-size: 15px;
  transition: color 0.2s;
}

.nav-item:hover,
.nav-item.router-link-active {
  color: #ee4d2d;
  font-weight: 600;
}

.admin-entry {
  color: #ee4d2d;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-name {
  cursor: pointer;
  color: #333;
  display: flex;
  align-items: center;
}

.member-tag {
  margin: 0 6px;
}

.link-login {
  color: #555;
}

.btn-register {
  background: #ee4d2d;
  color: #fff;
  padding: 6px 18px;
  border-radius: 18px;
  font-size: 14px;
}

.main {
  flex: 1;
  padding: 20px 0 40px;
}

.footer {
  background: #fff;
  border-top: 1px solid #eee;
  padding: 18px 0;
  text-align: center;
  color: #999;
  font-size: 13px;
}
</style>
