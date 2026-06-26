// 成绩管理逻辑
import { ref, getCurrentInstance } from 'vue'
import { useRoute } from 'vue-router'

const { proxy } = getCurrentInstance()
const route = useRoute()

// 课程名称
export const courseName = ref('Java程序设计')

// 成绩列表
export const scoreList = ref([
    { studentId: 3, studentName: '小明', score: 86.5 },
    { studentId: 4, studentName: '小红', score: '' },
    { studentId: 5, studentName: '小华', score: 92.0 }
])

// 单个成绩更新
export const updateScore = (row) => {
    proxy.$message.info(`更新${row.studentName}成绩为：${row.score}`)
}

// 保存所有成绩
export const saveAllScore = () => {
    proxy.$message.success('所有成绩保存成功！')
    // 实际项目中调用接口保存
}

// 初始化获取课程ID和名称
const init = () => {
    const courseId = route.query.courseId
    if (courseId) {
        // 模拟根据课程ID获取课程名称
        courseName.value = courseId == 1 ? 'Java程序设计' : '数据结构'
    }
}
init()