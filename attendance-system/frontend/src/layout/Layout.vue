<template>
  <el-container class="layout-container">
    <el-header class="layout-header">
      <div class="header-left">
        <div class="logo">
          <el-icon><Timer /></el-icon>
          <span>考勤管理系统</span>
        </div>
      </div>
      <div class="header-right">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="32" :src="userStore.userInfo?.avatar">
              {{ userStore.userInfo?.name?.charAt(0) || 'U' }}
            </el-avatar>
            <span class="username">{{ userStore.userInfo?.name || '用户' }}</span>
            <el-icon class="arrow-icon"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                <span>个人中心</span>
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <el-icon><SwitchButton /></el-icon>
                <span>退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-container>
      <el-aside width="220px" class="layout-aside">
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          router
          @select="handleMenuSelect"
        >
          <el-menu-item index="/dashboard">
            <el-icon><Odometer /></el-icon>
            <template #title>考勤概览</template>
          </el-menu-item>
          <el-menu-item index="/checkin">
            <el-icon><Clock /></el-icon>
            <template #title>打卡签到</template>
          </el-menu-item>
          <el-menu-item index="/leave">
            <el-icon><Document /></el-icon>
            <template #title>请假申请</template>
          </el-menu-item>
          <el-menu-item index="/exception">
            <el-icon><Warning /></el-icon>
            <template #title>异常处理</template>
          </el-menu-item>
          <el-menu-item index="/history">
            <el-icon><Reading /></el-icon>
            <template #title>历史记录</template>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { authApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => {
  return route.path
})

const handleCommand = async (command: string) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await authApi.logout()
      userStore.logout()
      router.push('/login')
      ElMessage.success('退出登录成功')
    } catch {
      // 用户取消
    }
  }
}

const handleMenuSelect = (index: string) => {
  router.push(index)
}

const loadUserInfo = async () => {
  if (!userStore.userInfo) {
    try {
      const res = await authApi.getUserInfo()
      userStore.setUserInfo(res.data)
    } catch (error) {
      console.error('加载用户信息失败:', error)
    }
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  overflow: hidden;
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: linear-gradient(135deg, #409eff 0%, #36d399 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-left .logo {
  display: flex;
  align-items: center;
  gap: 10px;
  color: white;
  font-size: 20px;
  font-weight: 600;
}

.header-left .logo .el-icon {
  font-size: 28px;
}

.header-right .user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  color: white;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 6px;
  transition: background-color 0.2s;
}

.header-right .user-info:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

.header-right .username {
  font-size: 14px;
}

.header-right .arrow-icon {
  font-size: 12px;
}

.layout-aside {
  background-color: #f5f7fa;
  border-right: 1px solid #e4e7ed;
}

.sidebar-menu {
  height: 100%;
  border-right: none;
}

.sidebar-menu .el-menu-item {
  height: 56px;
  line-height: 56px;
  margin: 4px 8px;
  border-radius: 6px;
}

.sidebar-menu .el-menu-item.is-active {
  background-color: #409eff !important;
  color: white !important;
}

.layout-main {
  padding: 24px;
  background-color: #f5f7fa;
  overflow-y: auto;
}
</style>
