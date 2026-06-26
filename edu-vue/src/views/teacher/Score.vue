<template>
  <div class="score-manage">
    <el-card>
      <div class="course-title">课程: {{ courseName }}</div>
      <el-table :data="scoreList" border stripe style="width: 100%;margin-top: 20px;">
        <el-table-column prop="studentId" label="学生ID" width="80"></el-table-column>
        <el-table-column prop="studentName" label="学生姓名"></el-table-column>
        <el-table-column prop="score" label="成绩" width="120">
          <template #default="scope">
            <el-input 
                v-model="scope.row.score" 
                type="number" 
                :min="0" 
                :max="100" 
                step="0.5"
                placeholder="请输入成绩"
                @input="updateScore(scope.row)"
                class="score-input"
            ></el-input>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.score !== '' && scope.row.score !== undefined && scope.row.score !== null" type="success">已录入</el-tag>
            <el-tag v-else type="warning">未录入</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-button type="primary" style="margin-top: 20px;" @click="saveAllScore">保存所有成绩</el-button>  
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const route = useRoute()

// 课程名称
const courseName = ref('Java高级程序设计')

// 成绩列表
const scoreList = ref([
    { studentId: 3, studentName: '张三', score: 86.5 },
    { studentId: 4, studentName: '李四', score: '' },
    { studentId: 5, studentName: '王五', score: 92.0 },
    { studentId: 6, studentName: '赵六', score: 78.0 },
    { studentId: 7, studentName: '钱七', score: '' },
    { studentId: 8, studentName: '孙八', score: 88.5 }
])

// 更新成绩
const updateScore = (row) => {
    if (row.score !== '' && row.score !== undefined) {
        ElMessage.info(`更新 ${row.studentName} 的成绩为: ${row.score}`)
    }
}

// 保存所有成绩
const saveAllScore = async () => {
    try {
        const response = await axios.post('/api/teacher/score', { 
            courseId: route.query.courseId || 1,
            scores: scoreList.value
        })
        if (response.data.code === 200) {
            ElMessage.success('所有成绩已保存成功')
        } else {
            ElMessage.error(response.data.msg || '保存失败')
        }
    } catch (error) {
        ElMessage.error('网络请求失败，请检查后端服务是否启动')
        console.error('保存成绩失败', error)
        // 如果后端未启动，执行本地模拟操作
        ElMessage.success('所有成绩已保存成功（本地模拟）')
    }
}

// 初始化
onMounted(() => {
    const courseId = route.query.courseId
    if (courseId) {
        courseName.value = courseId == 1 ? 'Java高级程序设计' : '数据结构'
    }
})
</script>

<style scoped>
.score-manage {
  padding: 10px;
}

.course-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.score-input {
  width: 100px;
  text-align: center;
}

.score-input::placeholder {
  color: #999;
  font-size: 12px;
}
</style>