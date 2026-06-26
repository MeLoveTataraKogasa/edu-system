// 管理员首页逻辑
import { ref } from 'vue'

// 获取统计数据（模拟后端返回）
export const getAdminStats = () => {
    const stats = ref({
        userCount: 120,
        majorCount: 5,
        courseCount: 20,
        selectCount: 500
    })

    // 实际项目中替换为真实接口请求
    // const getStats = async () => {
    //   const res = await axios.get('/api/admin/stats')
    //   stats.value = res.data.data
    // }
    // getStats()

    return stats
}