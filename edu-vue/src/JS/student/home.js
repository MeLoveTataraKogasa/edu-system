// 学生首页逻辑
import { ref } from 'vue'

// 学生信息
export const studentInfo = ref({
    realName: '小明',
    major: '计算机科学与技术',
    className: '计科2301班'
})

// 已选课程数
export const selectedCourseCount = ref(2)

// 已选课程列表
export const selectedCourseList = ref([
    { name: 'Java程序设计', code: 'CS101', credit: 4, teacherName: '张建国', score: 86.5 },
    { name: '数据结构', code: 'CS102', credit: 4, teacherName: '张建国', score: '' }
])