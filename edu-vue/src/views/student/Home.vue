<template>
  <div class="student-home">
    <el-card>
      <h3>学生个人信息</h3>
      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="12">
          <div class="info-card">
            <p>姓名: {{ studentInfo.realName }}</p>
            <p>专业: {{ studentInfo.major }}</p>
            <p>班级: {{ studentInfo.className }}</p>
            <p>已选课程数: {{ selectedCourseCount }}</p>
          </div>
        </el-col>
      </el-row>

      <h4 style="margin-top: 20px;">已选课程</h4>
      <el-table :data="selectedCourseList" border stripe style="width: 100%;margin-top: 10px;">
        <el-table-column prop="name" label="课程名称"></el-table-column>
        <el-table-column prop="code" label="课程编号"></el-table-column>
        <el-table-column prop="credit" label="学分" width="80"></el-table-column>
        <el-table-column prop="teacherName" label="授课教师"></el-table-column>
        <el-table-column prop="score" label="成绩" width="80">
          <template #default="scope">
            <span v-if="scope.row.score">{{ scope.row.score }}</span>
            <span v-else style="color: #999;">未录入</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

// 学生信息
const studentInfo = ref({
    realName: '张三',
    major: '计算机科学与技术',
    className: '计科2301'
})

// 已选课程数
const selectedCourseCount = ref(2)

// 已选课程列表
const selectedCourseList = ref([
    { name: 'Java高级程序设计', code: 'CS101', credit: 4, teacherName: '王老师', score: 86.5 },
    { name: '数据结构', code: 'CS102', credit: 4, teacherName: '王老师', score: '' }
])
</script>

<style scoped>
.student-home {
  padding: 10px;
}

.info-card {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  line-height: 2;
}

.info-card p {
  margin: 0;
  font-size: 14px;
  color: #333;
}
</style>