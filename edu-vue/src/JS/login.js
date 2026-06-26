// 登录核心逻辑
import { useRouter } from 'vue-router'

// 获取当前用户角色
export const getUserRole = () => {
    const userInfo = localStorage.getItem('userInfo')
    return userInfo ? JSON.parse(userInfo).role : ''
}

// 登录请求
export const handleLogin = async (form, proxy) => {
    try {
        const res = await proxy.$axios.post('/api/login', form)
        if (res.data.code === 200) {
            localStorage.setItem('token', res.data.data.token)
            localStorage.setItem('userInfo', JSON.stringify(res.data.data.user))
            const router = useRouter()
            const role = res.data.data.user.role
            if (role === 'ADMIN') router.push('/admin/home')
            else if (role === 'TEACHER') router.push('/teacher/home')
            else router.push('/student/home')
            proxy.$message.success('登录成功！')
        } else {
            proxy.$message.error(res.data.msg || '登录失败')
        }
    } catch (error) {
        proxy.$message.error('网络错误，请检查后端服务！')
        console.error('登录失败：', error)
    }
}

// 退出登录
export const logout = () => {
    const router = useRouter()
    localStorage.clear()
    router.push('/login')
    // 这里需要引入Element Plus的message，实际项目中可全局挂载
    window.$message?.success('退出成功！')
}