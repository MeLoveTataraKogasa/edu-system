<template>
  <div class="major-manage">
    <el-card>
      <div class="search-bar">
        <el-input v-model="searchKey" placeholder="搜索专业名称/编号" style="width: 300px;"></el-input>
        <el-button type="primary" @click="loadMajors">搜索</el-button>
        <el-button type="success" @click="openAddDialog">添加专业</el-button>
      </div>

      <el-table :data="majorList" border stripe style="width: 100%;margin-top: 20px;">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="专业名称"></el-table-column>
        <el-table-column prop="code" label="专业编号"></el-table-column>
        <el-table-column prop="description" label="专业描述"></el-table-column>
        <el-table-column prop="studentCount" label="学生人数" width="100"></el-table-column>
        <el-table-column prop="createTime" label="创建时间"></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="deleteMajor(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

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

      <el-dialog v-model="dialogVisible" title="专业管理" width="500px">
        <el-form :model="form" label-width="80px">
          <el-form-item label="专业名称">
            <el-input v-model="form.name"></el-input>
          </el-form-item>
          <el-form-item label="专业编号">
            <el-input v-model="form.code"></el-input>
          </el-form-item>
          <el-form-item label="专业描述">
            <el-textarea v-model="form.description" :rows="3"></el-textarea>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveMajor">保存</el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const originalMajorList = ref([
    { id: 1, name: '计算机科学与技术', code: 'CS', description: '培养具备扎实计算机科学基础的高素质人才', studentCount: 120, createTime: '2026-01-01' },
    { id: 2, name: '软件工程', code: 'SE', description: '培养软件设计与开发的专业人才', studentCount: 100, createTime: '2026-01-01' },
    { id: 3, name: '人工智能', code: 'AI', description: '培养人工智能领域专业人才', studentCount: 80, createTime: '2026-01-01' },
    { id: 4, name: '信息管理与信息系统', code: 'IM', description: '培养信息系统管理与开发人才', studentCount: 90, createTime: '2026-01-01' },
    { id: 5, name: '网络工程', code: 'NE', description: '培养网络技术与安全专业人才', studentCount: 70, createTime: '2026-01-01' }
])
const searchKey = ref('')
const pageNum = ref(1)
const pageSize = ref(10)

const majorList = computed(() => {
    if (!searchKey.value) {
        return originalMajorList.value
    }
    const key = searchKey.value.toLowerCase()
    return originalMajorList.value.filter(item => 
        item.name.toLowerCase().includes(key) || 
        item.code.toLowerCase().includes(key)
    )
})

const total = computed(() => majorList.value.length)

const dialogVisible = ref(false)
const form = ref({
    id: '',
    name: '',
    code: '',
    description: ''
})

const handleSizeChange = (val) => {
    pageSize.value = val
}
const handleCurrentChange = (val) => {
    pageNum.value = val
}

const openAddDialog = () => {
    dialogVisible.value = true
    form.value = {
        id: '',
        name: '',
        code: '',
        description: ''
    }
}

const openEditDialog = (row) => {
    dialogVisible.value = true
    form.value = { ...row }
}

const loadMajors = async () => {
    try {
        const response = await axios.get('/api/majors')
        if (response.data.code === 200) {
            originalMajorList.value = response.data.data.map(item => ({
                ...item,
                description: item.description || '',
                studentCount: 0,
                createTime: item.createTime || ''
            }))
        }
    } catch (error) {
        console.log('加载专业列表失败，使用本地数据')
    }
}

const saveMajor = async () => {
    try {
        if (form.value.id) {
            const index = originalMajorList.value.findIndex(item => item.id === form.value.id)
            if (index !== -1) {
                originalMajorList.value[index] = { ...originalMajorList.value[index], ...form.value }
            }
            ElMessage.success('编辑成功')
        } else {
            const response = await axios.post('/api/major', {
                name: form.value.name,
                code: form.value.code
            })
            if (response.data.code === 200) {
                const newMajor = response.data.data
                originalMajorList.value.push({
                    ...newMajor,
                    description: form.value.description || '',
                    studentCount: 0
                })
                ElMessage.success('添加成功')
            } else {
                ElMessage.error(response.data.msg || '添加失败')
            }
        }
        dialogVisible.value = false
    } catch (error) {
        ElMessage.error('网络请求失败，请检查后端服务是否启动')
        console.error('保存专业失败', error)
        dialogVisible.value = false
        if (form.value.id) {
            const index = originalMajorList.value.findIndex(item => item.id === form.value.id)
            if (index !== -1) {
                originalMajorList.value[index] = { ...originalMajorList.value[index], ...form.value }
            }
            ElMessage.success('编辑成功（本地模拟）')
        } else {
            const newId = Math.max(...originalMajorList.value.map(item => item.id)) + 1
            form.value.id = newId
            form.value.studentCount = 0
            form.value.createTime = new Date().toISOString().split('T')[0]
            originalMajorList.value.push({ ...form.value })
            ElMessage.success('添加成功（本地模拟）')
        }
    }
}

const deleteMajor = async (id) => {
    ElMessageBox.confirm(
        '此操作将永久删除该专业, 是否继续?',
        '提示',
        {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        }
    ).then(async () => {
        try {
            originalMajorList.value = originalMajorList.value.filter(item => item.id !== id)
            ElMessage.success('删除成功')
        } catch (error) {
            ElMessage.error('网络请求失败，请检查后端服务是否启动')
            console.error('删除专业失败', error)
            originalMajorList.value = originalMajorList.value.filter(item => item.id !== id)
            ElMessage.success('删除成功（本地模拟）')
        }
    }).catch(() => {
        ElMessage.info('已取消删除')
    })
}

onMounted(() => {
    loadMajors()
})
</script>

<style scoped>
</style>