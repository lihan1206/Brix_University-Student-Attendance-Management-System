import { defineStore } from 'pinia'

export const useAuthStore = defineStore('auth', {
    state: () => ({
        token: localStorage.getItem('token') || '',
        userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null')
    }),
    getters: {
        isLoggedIn: (state) => !!state.token,
        role: (state) => state.userInfo?.role || '',
        realName: (state) => state.userInfo?.realName || ''
    },
    actions: {
        setAuth(data) {
            this.token = data.token
            this.userInfo = { userId: data.userId, username: data.username, realName: data.realName, role: data.role }
            localStorage.setItem('token', data.token)
            localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
        },
        logout() {
            this.token = ''
            this.userInfo = null
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
        }
    }
})
