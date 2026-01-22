<template>
  <div class="sidebar">
    <div class="logo">
      <h2 v-if="!appStore.sidebarCollapsed">和谐宿舍</h2>
      <h2 v-else>和谐</h2>
    </div>
    <el-menu
      :default-active="activeMenu"
      :collapse="appStore.sidebarCollapsed"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409EFF"
      router
    >
      <el-menu-item
        v-for="item in menuItems"
        :key="item.path"
        :index="item.path"
      >
        <el-icon><component :is="item.icon" /></el-icon>
        <template #title>{{ item.title }}</template>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import {
  Odometer,
  User,
  House,
  Document,
  Edit,
  DataAnalysis
} from '@element-plus/icons-vue'

const route = useRoute()
const appStore = useAppStore()

const activeMenu = computed(() => route.path)

const menuItems = [
  { path: '/dashboard', title: '仪表盘', icon: Odometer },
  { path: '/students', title: '学生管理', icon: User },
  { path: '/dormitories', title: '宿舍管理', icon: House },
  { path: '/rules', title: '扣分规则', icon: Document },
  { path: '/records', title: '扣分录入', icon: Edit },
  { path: '/statistics', title: '统计分析', icon: DataAnalysis }
]
</script>

<style scoped>
.sidebar {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  border-bottom: 1px solid #1f2d3d;
}

.logo h2 {
  margin: 0;
  font-size: 18px;
}

.el-menu {
  border-right: none;
  flex: 1;
}
</style>
