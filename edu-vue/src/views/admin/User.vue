<template>
  <div class="user-manage">
    <el-card>
      <div class="search-bar">
        <el-input v-model="searchKey" placeholder="搜索用户名/真实姓名" style="width: 300px;"></el-input>
        <el-button type="primary" @click="searchUser">搜索</el-button>
        <el-button type="success" @click="openAddDialog">添加用户</el-button>
      </div>

      <el-table :data="userList" border stripe style="width: 100%;margin-top: 20px;">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="username" label="用户名"></el-table-column>
        <el-table-column prop="realName" label="真实姓名"></el-table-column>
        <el-table-column prop="role" label="角色">
          <template #default="scope">
            <el-tag v-if="scope.row.role === 'ADMIN'">管理员</el-tag>
            <el-tag v-else-if="scope.row.role === 'TEACHER'" type="primary">教师</el-tag>
            <el-tag v-else type="success">学生</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间"></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="openEditDialog(scope.row)">编辑</el-button>       
            <el-button type="danger" size="small" @click="deleteUser(scope.row.id)">删除</el-button>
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

      <!-- 添加/编辑用户弹窗 -->
      <el-dialog v-model="dialogVisible" title="用户管理" width="500px">
        <el-form :model="form" label-width="80px">
          <el-form-item label="用户名">
            <el-input v-model="form.username"></el-input>
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" type="password"></el-input>
          </el-form-item>
          <el-form-item label="真实姓名">
            <el-input v-model="form.realName"></el-input>
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="form.role">
              <el-option label="管理员" value="ADMIN"></el-option>
              <el-option label="教师" value="TEACHER"></el-option>
              <el-option label="学生" value="STUDENT"></el-option>
            </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveUser">保存</el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// 原始用户列表
const originalUserList = ref([
    { id: 1, username: 'admin', realName: '系统管理员', role: 'ADMIN', createTime: '2026-01-01' },
    { id: 2, username: 't001', realName: '王老师', role: 'TEACHER', createTime: '2026-01-01' },
    { id: 3, username: 's2023001', realName: '张三', role: 'STUDENT', createTime: '2026-01-01' },
    { id: 4, username: 't002', realName: '李老师', role: 'TEACHER', createTime: '2026-01-02' },
    { id: 5, username: 's2023002', realName: '李四', role: 'STUDENT', createTime: '2026-01-02' },
    { id: 6, username: 's2023003', realName: '王五', role: 'STUDENT', createTime: '2026-01-03' }
])
const searchKey = ref('')
const pageNum = ref(1)
const pageSize = ref(10)

// 过滤后的用户列表
const userList = computed(() => {
    if (!searchKey.value) {
        return originalUserList.value
    }
    const key = searchKey.value.toLowerCase()
    return originalUserList.value.filter(item => 
        item.username.toLowerCase().includes(key) || 
        item.realName.toLowerCase().includes(key)
    )
})

// 总条数（过滤后）
const total = computed(() => userList.value.length)

// 弹窗状态
const dialogVisible = ref(false)
const form = ref({
    id: '',
    username: '',
    password: '',
    realName: '',
    role: 'STUDENT'
})

// 搜索用户
const searchUser = () => {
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
        username: '',
        password: '',
        realName: '',
        role: 'STUDENT'
    }
}

// 打开编辑弹窗
const openEditDialog = (row) => {
    dialogVisible.value = true
    form.value = { ...row }
    form.value.password = ''
}

// 保存用户
const saveUser = async () => {
    try {
        if (form.value.id) {
            // 编辑操作
            const response = await axios.put(`/api/user/${form.value.id}`, form.value)
            if (response.data.code === 200) {
                const index = originalUserList.value.findIndex(item => item.id === form.value.id)
                if (index !== -1) {
                    originalUserList.value[index] = { ...originalUserList.value[index], ...form.value }
                }
                ElMessage.success('编辑成功')
            } else {
                ElMessage.error(response.data.msg || '编辑失败')
            }
        } else {
            // 添加操作
            const response = await axios.post('/api/user', form.value)
            if (response.data.code === 200) {
                const newUser = response.data.data
                originalUserList.value.push(newUser)
                ElMessage.success('添加成功')
            } else {
                ElMessage.error(response.data.msg || '添加失败')
            }
        }
        dialogVisible.value = false
    } catch (error) {
        ElMessage.error('网络请求失败，请检查后端服务是否启动')
        console.error('保存用户失败', error)
        // 如果后端未启动，执行本地模拟操作
        dialogVisible.value = false
        if (form.value.id) {
            const index = originalUserList.value.findIndex(item => item.id === form.value.id)
            if (index !== -1) {
                originalUserList.value[index] = { ...originalUserList.value[index], ...form.value }
            }
            ElMessage.success('编辑成功（本地模拟）')
        } else {
            const newId = Math.max(...originalUserList.value.map(item => item.id)) + 1
            form.value.id = newId
            form.value.createTime = new Date().toISOString().split('T')[0]
            originalUserList.value.push({ ...form.value })
            ElMessage.success('添加成功（本地模拟）')
        }
    }
}

// 删除用户
const deleteUser = async (id) => {
    ElMessageBox.confirm(
        '此操作将永久删除该用户, 是否继续?',
        '提示',
        {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        }
    ).then(async () => {
        try {
            const response = await axios.delete(`/api/user/${id}`)
            if (response.data.code === 200) {
                originalUserList.value = originalUserList.value.filter(item => item.id !== id)
                ElMessage.success('删除成功')
            } else {
                ElMessage.error(response.data.msg || '删除失败')
            }
        } catch (error) {
            ElMessage.error('网络请求失败，请检查后端服务是否启动')
            console.error('删除用户失败', error)
            // 如果后端未启动，执行本地模拟操作
            originalUserList.value = originalUserList.value.filter(item => item.id !== id)
            ElMessage.success('删除成功（本地模拟）')
        }
    }).catch(() => {
        ElMessage.info('已取消删除')
    })
}
</script>

<style scoped>
/* 用户管理样式 */
.user-manage {
  padding: 10px;
}

.search-bar {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.el-table {
  --el-table-header-text-color: #333;
  --el-table-row-hover-bg-color: #f5f7fa;
}
</style>