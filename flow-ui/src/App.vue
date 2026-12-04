<template>
  <div class="app-layout">
    <aside class="sidebar">
      <div class="sidebar-header">Flow Engine</div>
      <el-menu
        :default-active="activeMenu"
        router
        :collapse="false"
        class="sidebar-menu"
      >
        <el-menu-item index="/workflow/center">
          <el-icon><List /></el-icon>
          <span>审批中心</span>
        </el-menu-item>
        <el-menu-item index="/workflow/definition/list">
          <el-icon><Setting /></el-icon>
          <span>工作流定义</span>
        </el-menu-item>
        <el-menu-item index="/event/definition">
          <el-icon><Bell /></el-icon>
          <span>事件定义</span>
        </el-menu-item>
        <el-menu-item index="/workflow/mock-submit">
                  <el-icon><Upload /></el-icon>
                  <span>模拟提交</span>
                </el-menu-item>
      </el-menu>
    </aside>
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style>
html, body, #app {
  margin: 0;
  padding: 0;
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}
</style>

<style scoped>
.app-layout {
  display: flex;
  height: 100vh;
}
.sidebar {
  width: 220px;
  flex-shrink: 0;
  background: #304156;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}
.sidebar-header {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 1px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.sidebar-menu {
  border-right: none;
  background: transparent;
}
.sidebar-menu .el-menu-item {
  color: #bfcbd9;
}
.sidebar-menu .el-menu-item:hover {
  background: #263445;
}
.sidebar-menu .el-menu-item.is-active {
  color: #409eff;
  background: #263445;
}
.main-content {
  flex: 1;
  overflow-y: auto;
  background: #f0f2f5;
}
</style>
