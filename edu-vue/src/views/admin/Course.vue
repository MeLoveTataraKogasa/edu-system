<template>
  <div class="course-manage">
    <el-card>
      <div class="search-bar">
        <el-input v-model="searchKey" placeholder="搜索课程名称/编号" style="width: 300px;"></el-input>
        <el-button type="primary" @click="searchCourse">搜索</el-button>
        <el-button type="success" @click="openAddDialog">添加课程</el-button>
      </div>

      <el-table :data="courseList" border stripe style="width: 100%;margin-top: 20px;">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="课程名称"></el-table-column>
        <el-table-column prop="code" label="课程编号"></el-table-column>
        <el-table-column prop="credit" label="学分" width="80"></el-table-column>
        <el-table-column prop="teacherName" label="授课教师"></el-table-column>
        <el-table-column prop="maxStudent" label="最大人数" width="100"></el-table-column>
        <el-table-column prop="createTime" label="创建时间"></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="deleteCourse(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pageNum"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          style="margin-top: 20px; text-align: right;"
      >
      </el-pagination>

      <!-- 添加/编辑课程弹窗 -->
      <el-dialog v-model="dialogVisible" title="课程管理" width="500px">
        <el-form :model="form" label-width="80px">
          <el-form-item label="课程名称">
            <el-input v-model="form.name"></el-input>
          </el-form-item>
          <el-form-item label="课程编号">
            <el-input v-model="form.code"></el-input>
          </el-form-item>
          <el-form-item label="学分">
            <el-input-number v-model="form.credit" :min="1" :max="10"></el-input-number>
          </el-form-item>
          <el-form-item label="授课教师">
            <el-input v-model="form.teacherName"></el-input>
          </el-form-item>
          <el-form-item label="最大人数">
            <el-input-number v-model="form.maxStudent" :min="1" :max="200"></el-input-number>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveCourse">保存</el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// 原始课程列表
const originalCourseList = ref([
    { id: 1, name: 'Java高级程序设计', code: 'CS101', credit: 4, teacherName: '王老师', maxStudent: 50, createTime: '2026-01-01' },
    { id: 2, name: '数据结构', code: 'CS102', credit: 4, teacherName: '王老师', maxStudent: 50, createTime: '2026-01-01' },
    { id: 3, name: '软件工程', code: 'SE101', credit: 3, teacherName: '李老师', maxStudent: 45, createTime: '2026-01-01' },
    { id: 4, name: '高等数学', code: 'MA101', credit: 4, teacherName: '张老师', maxStudent: 60, createTime: '2026-01-01' },
    { id: 5, name: '计算机网络', code: 'CS103', credit: 3, teacherName: '赵老师', maxStudent: 45, createTime: '2026-01-02' },
    { id: 6, name: '数据库原理', code: 'CS104', credit: 4, teacherName: '王老师', maxStudent: 50, createTime: '2026-01-03' }
])
const searchKey = ref('')
const pageNum = ref(1)
const pageSize = ref(10)

// 过滤后的课程列表
const courseList = computed(() => {
    if (!searchKey.value) {
        return originalCourseList.value
    }
    const key = searchKey.value.toLowerCase()
    return originalCourseList.value.filter(item => 
        item.name.toLowerCase().includes(key) || 
        item.code.toLowerCase().includes(key)
    )
})

// 总条数（过滤后）
const total = computed(() => courseList.value.length)

// 弹窗状态
const dialogVisible = ref(false)
const form = ref({
    id: '',
    name: '',
    code: '',
    credit: 3,
    teacherName: '',
    maxStudent: 50
})

// 搜索课程
const searchCourse = () => {
    pageNum.value = 1
}

// 分页相关
const handleSizeChange = (val) => {
    pageSize.value = val
}
const handleCurrentChange = (val) => {
    pageNum.value = val
}

// 打开添加弹窗
const openAddDialog = () => {
    dialogVisible.value = true
    form.value = {
        id: '',
        name: '',
        code: '',
        credit: 3,
        teacherName: '',
        maxStudent: 50
    }
}

// 打开编辑弹窗
const openEditDialog = (row) => {
    dialogVisible.value = true
    form.value = { ...row }
}

// 保存课程
const saveCourse = async () => {
    try {
        if (form.value.id) {
            // 编辑操作
            const response = await axios.put(`/api/course/${form.value.id}`, form.value)
            if (response.data.code === 200) {
                const index = originalCourseList.value.findIndex(item => item.id === form.value.id)
                if (index !== -1) {
                    originalCourseList.value[index] = { ...originalCourseList.value[index], ...form.value }
                }
                ElMessage.success('编辑成功')
            } else {
                ElMessage.error(response.data.msg || '编辑失败')
            }
        } else {
            // 添加操作
            const response = await axios.post('/api/course', form.value)
            if (response.data.code === 200) {
                const newCourse = response.data.data
                originalCourseList.value.push(newCourse)
                ElMessage.success('添加成功')
            } else {
                ElMessage.error(response.data.msg || '添加失败')
            }
        }
        dialogVisible.value = false
    } catch (error) {
        ElMessage.error('网络请求失败，请检查后端服务是否启动')
        console.error('保存课程失败', error)
        // 如果后端未启动，执行本地模拟操作
        dialogVisible.value = false
        if (form.value.id) {
            const index = originalCourseList.value.findIndex(item => item.id === form.value.id)
            if (index !== -1) {
                originalCourseList.value[index] = { ...originalCourseList.value[index], ...form.value }
            }
            ElMessage.success('编辑成功（本地模拟）')
        } else {
            const newId = Math.max(...originalCourseList.value.map(item => item.id)) + 1
            form.value.id = newId
            form.value.createTime = new Date().toISOString().split('T')[0]
            originalCourseList.value.push({ ...form.value })
            ElMessage.success('添加成功（本地模拟）')
        }
    }
}

// 删除课程
const deleteCourse = async (id) => {
    ElMessageBox.confirm(
        '此操作将永久删除该课程, 是否继续?',
        '提示',
        {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        }
    ).then(async () => {
        try {
            const response = await axios.delete(`/api/course/${id}`)
            if (response.data.code === 200) {
                originalCourseList.value = originalCourseList.value.filter(item => item.id !== id)
                ElMessage.success('删除成功')
            } else {
                ElMessage.error(response.data.msg || '删除失败')
            }
        } catch (error) {
            ElMessage.error('网络请求失败，请检查后端服务是否启动')
            console.error('删除课程失败', error)
            // 如果后端未启动，执行本地模拟操作
            originalCourseList.value = originalCourseList.value.filter(item => item.id !== id)
            ElMessage.success('删除成功（本地模拟）')
        }
    }).catch(() => {
        ElMessage.info('已取消删除')
    })
}
</script>

<style scoped>
/* 公共样式 */
</style>