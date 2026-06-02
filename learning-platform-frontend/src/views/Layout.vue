<template>
  <div class="app-layout">
    <!-- 顶部毛玻璃导航栏 -->
    <header class="app-header">
      <div class="header-inner">
        <!-- Logo -->
        <router-link to="/home" class="app-logo">
          <div class="logo-icon">学</div>
          <span>学习综合<span class="logo-accent">平台</span></span>
        </router-link>

        <!-- 导航菜单 -->
        <nav class="app-nav">
          <router-link to="/home" :class="{ active: $route.path === '/home' }">学习概览</router-link>
          <router-link to="/questions" :class="{ active: $route.path.startsWith('/questions') }">题库中心</router-link>
          <router-link to="/exam" :class="{ active: $route.path.startsWith('/exam') }">智能组卷</router-link>
          <router-link to="/ai" :class="{ active: $route.path === '/ai' }">AI助手</router-link>
          <router-link to="/trading" :class="{ active: $route.path.startsWith('/trading') }">二手交易</router-link>
          <router-link to="/resources" :class="{ active: $route.path.startsWith('/resources') }">📂 资源中心</router-link>
          <router-link to="/records" :class="{ active: $route.path === '/records' }">学习记录</router-link>
        </nav>

        <!-- 用户区 -->
        <div class="app-user">
          <div class="notif-btn" title="消息通知">
            <el-icon :size="18"><Bell /></el-icon>
            <span class="notif-dot"></span>
          </div>
          <el-dropdown @command="handleUserCommand">
            <span class="user-info">
              <div class="user-avatar">{{ userName.charAt(0) }}</div>
              <span class="username">{{ userName }}</span>
              <el-icon class="arrow-icon"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="settings">系统设置</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <div class="app-body">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, ArrowDown } from '@element-plus/icons-vue'
import { getProfile } from '@/api/auth'

const router = useRouter()
const userName = ref('同学')

onMounted(async () => {
  try {
    const res = await getProfile()
    const user = res.data
    localStorage.setItem('user', JSON.stringify(user))
    userName.value = user.nickname || user.username || '同学'
  } catch {
    const cached = localStorage.getItem('user')
    if (cached) {
      try {
        const user = JSON.parse(cached)
        userName.value = user.nickname || user.username || '同学'
      } catch {}
    }
  }
})

const handleUserCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'settings') {
    router.push('/settings')
  }
}
</script>

<style scoped>
.app-layout {
  min-height: 100vh;
  position: relative;
}

/* ==================== 顶部导航栏 ==================== */
.app-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  padding: 10px 24px;
}

.header-inner {
  max-width: 1240px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 20px;
  background: rgba(255,255,255,.8);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255,255,255,.6);
  border-radius: 16px;
  padding: 10px 20px;
  box-shadow: 0 4px 24px rgba(0,0,0,.06);
}

/* Logo */
.app-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  font-size: 17px;
  font-weight: 700;
  color: var(--t);
  flex-shrink: 0;
}
.app-logo .logo-accent { color: var(--p); }
.logo-icon {
  width: 38px;
  height: 38px;
  background: linear-gradient(135deg, var(--p), var(--ai));
  border-radius: var(--rs);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 17px;
  font-weight: 700;
  box-shadow: 0 4px 12px rgba(79,70,229,.25);
}

/* 导航链接 */
.app-nav {
  display: flex;
  gap: 2px;
  background: rgba(0,0,0,.03);
  border-radius: var(--rs);
  padding: 3px;
  flex: 1;
  justify-content: center;
  overflow-x: auto;
}
.app-nav a {
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--t2);
  text-decoration: none;
  transition: all .2s;
  white-space: nowrap;
}
.app-nav a:hover {
  color: var(--t);
  background: rgba(255,255,255,.6);
}
.app-nav a.active,
.app-nav a.router-link-exact-active {
  color: var(--p);
  font-weight: 600;
  background: #fff;
  box-shadow: var(--sh);
}

/* 用户区 */
.app-user {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}
.notif-btn {
  position: relative;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(0,0,0,.03);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--t2);
  transition: .15s;
}
.notif-btn:hover { background: rgba(0,0,0,.06); color: var(--t); }
.notif-dot {
  position: absolute;
  top: 8px;
  right: 10px;
  width: 7px;
  height: 7px;
  background: var(--r);
  border-radius: 50%;
  border: 2px solid #fff;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 13px;
  color: var(--t2);
}
.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #F97316, #EF4444);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
}
.username { max-width: 80px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.arrow-icon { font-size: 12px; }

/* ==================== 主内容 ==================== */
.app-body {
  padding-top: 80px;
}
</style>
