// 教师首页逻辑
import { ref } from 'vue'

// 授课课程列表
export const teachCourseList = ref([
    { id: 1, name: 'Java程序设计', code: 'CS101', credit: 4, studentCount: 45 },
    { id: 2, name: '数据结构', code: 'CS102', credit: 4, studentCount: 40 }
])