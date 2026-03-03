import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/store/auth'
import router from '@/router'

const request = axios.create({
    baseURL: '/api',
    timeout: 15000
})

request.interceptors.request.use(config => {
    const authStore = useAuthStore()
    if (authStore.token) {
        config.headers.Authorization = `Bearer ${authStore.token}`
    }
    return config
})

request.interceptors.response.use(
    response => {
        const data = response.data
        if (data.code !== 200) {
            ElMessage.error(data.message || '操作失败')
            return Promise.reject(new Error(data.message))
        }
        return data
    },
    error => {
        if (error.response?.status === 401 || error.response?.status === 403) {
            ElMessage.error('登录已过期，请重新登录')
            const authStore = useAuthStore()
            authStore.logout()
            router.push('/login')
        } else {
            ElMessage.error(error.response?.data?.message || '网络请求失败，请检查连接')
        }
        return Promise.reject(error)
    }
)

export default request
