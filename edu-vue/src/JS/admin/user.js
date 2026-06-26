// 用户管理逻辑
import { ref, getCurrentInstance } from 'vue'

const { proxy } = getCurrentInstance()

// 列表数据
export const userList = ref([
    { id: 1, username: 'admin', realName: '系统管理员', role: 'ADMIN', createTime: '2026-01-01' },
    { id: 2, username: 't001', realName: '张建国', role: 'TEACHER', createTime: '2026-01-01' },
    { id: 3, username: 's2023001', realName: '小明', role: 'STUDENT', createTime: '2026-01-01' }
])
export const searchKey = ref('')
export const pageNum = ref(1)
export const pageSize = ref(10)
export const total = ref(3)

// 弹窗相关
export const dialogVisible = ref(false)
export const form = ref({
    id: '',
    username: '',
    password: '',
    realName: '',
    role: 'STUDENT'
})

// 搜索用户
export const searchUser = () => {
    // 模拟搜索逻辑，实际项目中调用接口
    proxy.$message.info(`搜索关键词：${searchKey.value}`)
}

// 分页切换
export const handleSizeChange = (val) => {
    pageSize.value = val
}
export const handleCurrentChange = (val) => {
    pageNum.value = val
}

// 打开新增弹窗
export const openAddDialog = () => {
    dialogVisible.value = true
    // 重置表单
    form.value = {
        id: '',
        username: '',
        password: '',
        realName: '',
        role: 'STUDENT'
    }
}

// 打开编辑弹窗
export const openEditDialog = (row) => {
    dialogVisible.value = true
    form.value = { ...row }
    // 密码置空，避免显示加密后的密码
    form.value.password = ''
}

// 保存用户
export const saveUser = () => {
    dialogVisible.value = false
    proxy.$message.success(form.value.id ? '编辑成功' : '新增成功')
    // 实际项目中调用保存接口
}

// 删除用户
export const deleteUser = (id) => {
    proxy.$confirm('确定要删除该用户吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(() => {
        // 模拟删除逻辑
        userList.value = userList.value.filter(item => item.id !== id)
        total.value = userList.value.length
        proxy.$message.success('删除成功！')
    }).catch(() => {
        proxy.$message.info('已取消删除')
    })
}