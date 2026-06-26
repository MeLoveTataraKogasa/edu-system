<template>
  <div class="admin-home">
    <el-card>
      <h3>管理员首页</h3>
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card">
            <p>用户总数</p>
            <h4>{{ stats.userCount }}</h4>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <p>专业数量</p>
            <h4>{{ stats.majorCount }}</h4>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <p>课程数量</p>
            <h4>{{ stats.courseCount }}</h4>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <p>选课总数</p>
            <h4>{{ stats.selectCount }}</h4>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const stats = ref({
  userCount: 120,
  majorCount: 5,
  courseCount: 20,
  selectCount: 500
})
</script>

<style scoped>
/* 管理员首页样式 */
.admin-home {
  padding: 10px;
}

.stat-card {
  background: honeydew;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.stat-card p {
  color: #666;
  font-size: 14px;
  margin-bottom: 10px;
}

.stat-card h4 {
  color: #409eff;
  font-size: 24px;
  font-weight: bold;
  margin: 0;
}
</style>