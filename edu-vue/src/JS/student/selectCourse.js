// 选课逻辑
import { ref, getCurrentInstance } from 'vue'

const { proxy } = getCurrentInstance()

// 搜索关键词
export const searchKey = ref('')

// 课程列表
export const courseList = ref([
    { id: 1, name: 'Java程序设计', code: 'CS101', credit: 4, teacherName: '张建国', maxStudent: 50, currentStudent: 45, selected: true },
    { id: 2, name: '数据结构', code: 'CS102', credit: 4, teacherName: '张建国', maxStudent: 50, currentStudent: 40, selected: true },
    { id: 3, name: '软件工程导论', code: 'SE101', credit: 3, teacherName: '李丽', maxStudent: 45, currentStudent: 30, selected: false },
    { id: 4, name: '基础会计', code: 'AC101', credit: 3, teacherName: '王海涛', maxStudent: 60, currentStudent: 58, selected: false }
])

// 搜索课程
export const searchCourse = () => {
    proxy.$message.info(`搜索课程：${searchKey.value}`)
    // 模拟搜索逻辑
}

// 选课操作
export const selectCourse = (courseId) => {
    proxy.$confirm('确定要选该课程吗？', '选课确认', {
        confirmButtonText: '确定',
        cancelButtonText: '取消'
    }).then(() => {
        const course = courseList.value.find(item => item.id === courseId)
        if (course) {
            course.selected = true
            course.currentStudent += 1
        }
        proxy.$message.success('选课成功！')
    }).catch(() => {
        proxy.$message.info('已取消选课')
    })
}