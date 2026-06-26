import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import router from './router'
import { createPinia } from 'pinia'
import App from './App.vue'
import axios from 'axios'

const app = createApp(App)
// 全局注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}
// 全局挂载axios
app.config.globalProperties.$axios = axios
// 请求拦截器携带token
axios.interceptors.request.use(config => {
    const token = localStorage.getItem('token')
    if(token) config.headers.Authorization = token
    return config
})

app.use(createPinia())
app.use(router)
app.use(ElementPlus)
app.mount('#app')