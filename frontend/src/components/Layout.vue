<template>
  <el-container>
    <el-aside width="220px" style="background-color: #304156; min-height: 100vh; position: relative;">
      <div class="logo">
        📚 智能刷题
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/">
          <el-icon><DataBoard /></el-icon>
          <span>学习看板</span>
        </el-menu-item>
        <el-menu-item index="/upload">
          <el-icon><Upload /></el-icon>
          <span>导入资料</span>
        </el-menu-item>
        <el-menu-item index="/practice">
          <el-icon><Edit /></el-icon>
          <span>开始刷题</span>
        </el-menu-item>
        <el-menu-item index="/wrongbook">
          <el-icon><Warning /></el-icon>
          <span>错题本</span>
        </el-menu-item>
      </el-menu>
      <div class="logout-area">
        <el-button type="text" @click="handleLogout" style="color: #bfcbd9;">
          <el-icon><SwitchButton /></el-icon> 退出登录
        </el-button>
        <div class="user-info">{{ store.username }}</div>
      </div>
    </el-aside>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const activeMenu = computed(() => route.path)

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    store.logout()
    ElMessage.success('已退出')
    router.push('/login')
  }).catch(() => {})
}
</script>

<style scoped>
.logo {
  color: #fff;
  padding: 20px 0;
  font-size: 22px;
  font-weight: bold;
  text-align: center;
  border-bottom: 1px solid #1f2d3d;
  margin-bottom: 10px;
}
.logout-area {
  position: absolute;
  bottom: 30px;
  width: 100%;
  text-align: center;
}
.user-info {
  color: #bfcbd9;
  font-size: 12px;
  margin-top: 6px;
}
</style>