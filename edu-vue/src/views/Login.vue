<template>
  <div class="login-container">
    <div class="login-card">
      <h2>大学成绩管理系统</h2>
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-radio-group v-model="form.role">
            <el-radio label="ADMIN">管理员</el-radio>
            <el-radio label="TEACHER">教师</el-radio>
            <el-radio label="STUDENT">学生</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="login" style="width:100%">登录</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const router = useRouter()

const formRef = ref(null)
const form = ref({
  username: 'admin',
  password: 'admin123',
  role: 'ADMIN'
})

const login = async () => {
  try {
    const res = await axios.post('/api/login', form.value)
    if (res.data.code === 200) {
      localStorage.setItem('token', res.data.data.token)
      localStorage.setItem('userInfo', JSON.stringify(res.data.data.user))
      
      const role = res.data.data.user.role
      if (role === 'ADMIN') {
        router.push('/admin/home')
      } else if (role === 'TEACHER') {
        router.push('/teacher/home')
      } else {
        router.push('/student/home')
      }
      ElMessage.success('登录成功')
    } else {
      ElMessage.error(res.data.msg || '登录失败')
    }
  } catch (err) {
    ElMessage.error('后端服务未启动或接口错误')
    console.error('登录请求失败', err)
  }
}
</script>

<style scoped>
/* 登录页样式 */
.login-container {
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, #409eff, #67c23a);
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-card {
  width: 420px;
  padding: 40px 30px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.1);
}

.login-card h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #303133;
}

.el-form-item {
  margin-bottom: 20px;
}
</style>