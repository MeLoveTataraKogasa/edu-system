<template>
  <div class="layout-container">
    <el-container style="height: 100vh;">
      <el-aside width="200px" class="layout-aside">
        <div class="logo">大学成绩管理系统</div>
        <el-menu
            default-active="1"
            class="layout-menu"
            :router="true"
        >
          <template v-if="userRole === 'ADMIN'">
            <el-sub-menu index="1" label="系统管理">
              <el-menu-item index="/admin/home">首页</el-menu-item>
              <el-menu-item index="/admin/user">用户管理</el-menu-item>
              <el-menu-item index="/admin/major">专业管理</el-menu-item>
              <el-menu-item index="/admin/course">课程管理</el-menu-item>
            </el-sub-menu>
          </template>

          <template v-if="userRole === 'TEACHER'">
            <el-sub-menu index="2" label="教师管理">
              <el-menu-item index="/teacher/home">首页</el-menu-item>
              <el-menu-item index="/teacher/score">成绩管理</el-menu-item>
            </el-sub-menu>
          </template>

          <template v-if="userRole === 'STUDENT'">
            <el-sub-menu index="3" label="学生服务">
              <el-menu-item index="/student/home">首页</el-menu-item>
              <el-menu-item index="/student/select">课程选课</el-menu-item>
            </el-sub-menu>
          </template>
        </el-menu>
      </el-aside>

      <el-container>
        <el-header class="layout-header">
          <el-button type="text" @click="logout">退出登录</el-button>
        </el-header>
        <el-main class="layout-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

const logout = () => {
  localStorage.clear()
  router.push('/login')
  ElMessage.success('退出成功')
}

const getUserRole = () => {
  const userInfo = localStorage.getItem('userInfo')
  return userInfo ? JSON.parse(userInfo).role : ''
}
const userRole = getUserRole()
</script>

<style scoped>
/* 布局通用样式 */
.layout-container {
  width: 100%;
  height: 100vh;
}

.layout-aside {
  color: #333;
  background-color: #2e3b4e;
}

.logo {
  font-size: 18px;
  color: white;
  text-align: center;
  line-height: 60px;
  background-color: #1f2d3d;
}

.layout-menu {
  border-right: none;
  color: white;
}

.layout-header {
  text-align: right;
  font-size: 12px;
  background-color: white;
  border-bottom: 1px solid #e6e6e6;
}

.layout-main {
  background-color: #f5f5f5;
  padding: 20px;
}
</style>