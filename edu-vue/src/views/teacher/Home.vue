<template>
  <div class="teacher-home">
    <el-card>
      <h3>教师授课管理</h3>
      <el-table :data="teachCourseList" border style="width: 100%;margin-top: 20px;">
        <el-table-column prop="id" label="课程ID" width="80"></el-table-column>
        <el-table-column prop="name" label="课程名称"></el-table-column>
        <el-table-column prop="code" label="课程编号"></el-table-column>
        <el-table-column prop="credit" label="学分" width="80"></el-table-column>
        <el-table-column prop="studentCount" label="选课人数" width="100"></el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="primary" size="small" @click="goToScore(scope.row.id)">录入成绩</el-button>   
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// 授课课程列表
const teachCourseList = ref([
    { id: 1, name: 'Java高级程序设计', code: 'CS101', credit: 4, studentCount: 45 },
    { id: 2, name: '数据结构', code: 'CS102', credit: 4, studentCount: 40 }
])

// 跳转到成绩录入页面
const goToScore = (courseId) => {
  router.push(`/teacher/score?courseId=${courseId}`)
}
</script>

<style scoped>
.teacher-home {
  padding: 10px;
}

.el-card {
  --el-card-border-color: #e6e6e6;
  --el-card-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}
</style>