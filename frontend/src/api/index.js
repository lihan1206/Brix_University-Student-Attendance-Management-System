import request from './request'

// 认证
export const authApi = {
    login: (data) => request.post('/auth/login', data)
}

// 学生管理
export const studentApi = {
    list: (params) => request.get('/students', { params }),
    getById: (id) => request.get(`/students/${id}`),
    getMe: () => request.get('/students/me'),
    create: (data) => request.post('/students', data),
    update: (id, data) => request.put(`/students/${id}`, data),
    delete: (id) => request.delete(`/students/${id}`)
}

// 教师管理
export const teacherApi = {
    list: (params) => request.get('/teachers', { params }),
    listAll: () => request.get('/teachers/all'),
    getById: (id) => request.get(`/teachers/${id}`),
    create: (data) => request.post('/teachers', data),
    update: (id, data) => request.put(`/teachers/${id}`, data),
    delete: (id) => request.delete(`/teachers/${id}`)
}

// 课程管理
export const courseApi = {
    list: (params) => request.get('/courses', { params }),
    listAll: () => request.get('/courses/all'),
    getById: (id) => request.get(`/courses/${id}`),
    create: (data) => request.post('/courses', data),
    update: (id, data) => request.put(`/courses/${id}`, data),
    delete: (id) => request.delete(`/courses/${id}`)
}

// 考勤记录
export const attendanceApi = {
    list: (params) => request.get('/attendance', { params }),
    getById: (id) => request.get(`/attendance/${id}`),
    create: (data) => request.post('/attendance', data),
    update: (id, data) => request.put(`/attendance/${id}`, data),
    delete: (id) => request.delete(`/attendance/${id}`),
    importExcel: (formData) => request.post('/attendance/import', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
    }),
    statsByCourse: (params) => request.get('/attendance/statistics/course', { params }),
    statsByStudent: (params) => request.get('/attendance/statistics/student', { params })
}

// 预警管理
export const warningApi = {
    list: (params) => request.get('/warnings', { params }),
    updateStatus: (id, status) => request.put(`/warnings/${id}/status`, { status }),
    check: () => request.get('/warnings/check'),
    getConfig: () => request.get('/warnings/config'),
    saveConfig: (data) => request.post('/warnings/config', data),
    addNote: (data) => request.post('/warnings/notes', data),
    getNotesByStudent: (studentId) => request.get(`/warnings/notes/${studentId}`)
}

// 操作日志
export const logApi = {
    list: (params) => request.get('/logs', { params })
}
