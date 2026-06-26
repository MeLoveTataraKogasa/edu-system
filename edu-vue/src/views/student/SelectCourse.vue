<template>
  <div class="select-course">
    <el-card>
      <div class="search-bar">
        <el-input v-model="searchKey" placeholder="搜索课程名称/编号" style="width: 300px;"></el-input>
        <el-button type="primary" @click="loadCourses">刷新课程</el-button>
      </div>

      <el-table :data="courseList" border stripe style="width: 100%;margin-top: 20px;">
        <el-table-column prop="name" label="课程名称"></el-table-column>
        <el-table-column prop="code" label="课程编号"></el-table-column>
        <el-table-column prop="credit" label="学分" width="80"></el-table-column>
        <el-table-column prop="teacherName" label="授课教师"></el-table-column>
        <el-table-column prop="maxStudent" label="最大人数" width="100"></el-table-column>
        <el-table-column prop="currentStudent" label="已选人数" width="100"></el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button
                type="success"
                size="small"
                @click="selectCourse(scope.row.id)"
                :disabled="scope.row.selected || scope.row.currentStudent >= scope.row.maxStudent"
            >
              {{ scope.row.selected ? '已选' : '选课' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const searchKey = ref('')

const originalCourseList = ref([
    { id: 1, name: 'Java高级程序设计', code: 'CS101', credit: 4, teacherName: '王老师', maxStudent: 50, currentStudent: 45, selected: true },
    { id: 2, name: '数据结构', code: 'CS102', credit: 4, teacherName: '王老师', maxStudent: 50, currentStudent: 40, selected: true },
    { id: 3, name: '软件工程', code: 'SE101', credit: 3, teacherName: '李老师', maxStudent: 45, currentStudent: 30, selected: false },
    { id: 4, name: '高等数学', code: 'MA101', credit: 4, teacherName: '张老师', maxStudent: 60, currentStudent: 58, selected: false },
    { id: 5, name: '计算机网络', code: 'CS103', credit: 3, teacherName: '赵老师', maxStudent: 45, currentStudent: 35, selected: false },
    { id: 6, name: '数据库原理', code: 'CS104', credit: 4, teacherName: '王老师', maxStudent: 50, currentStudent: 48, selected: false }
])

const courseList = computed(() => {
    if (!searchKey.value) {
        return originalCourseList.value
    }
    const key = searchKey.value.toLowerCase()
    return originalCourseList.value.filter(item => 
        item.name.toLowerCase().includes(key) || 
        item.code.toLowerCase().includes(key) ||
        item.teacherName.toLowerCase().includes(key)
    )
})

const loadCourses = async () => {
    try {
        const response = await axios.get('/api/courses')
        if (response.data.code === 200) {
            const courses = response.data.data.map(course => ({
                id: course.id,
                name: course.name,
                code: course.code,
                credit: course.credit,
                teacherName: '',
                maxStudent: course.maxStudent || 50,
                currentStudent: 0,
                selected: false
            }))
            originalCourseList.value = courses
        }
    } catch (error) {
        console.log('加载课程列表失败，使用本地数据')
    }
}

const selectCourse = async (courseId) => {
    ElMessageBox.confirm(
        '确定要选择这门课程吗?',
        '选课确认',
        {
            confirmButtonText: '确定',
            cancelButtonText: '取消'
        }
    ).then(async () => {
        try {
            const response = await axios.post('/api/student/course', { courseId })
            if (response.data.code === 200) {
                const course = originalCourseList.value.find(item => item.id === courseId)
                if (course) {
                    course.selected = true
                    course.currentStudent += 1
                }
                ElMessage.success('选课成功')
            } else {
                ElMessage.error(response.data.msg || '选课失败')
            }
        } catch (error) {
            ElMessage.error('网络请求失败，请检查后端服务是否启动')
            console.error('选课失败', error)
            const course = originalCourseList.value.find(item => item.id === courseId)
            if (course) {
                course.selected = true
                course.currentStudent += 1
            }
            ElMessage.success('选课成功（本地模拟）')
        }
    }).catch(() => {
        ElMessage.info('已取消选课')
    })
}

onMounted(() => {
    loadCourses()
})
</script>

<style scoped>
.select-course {
  padding: 10px;
}

.search-bar {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.el-button:disabled {
  background-color: #ccc;
  border-color: #ccc;
}
</style>