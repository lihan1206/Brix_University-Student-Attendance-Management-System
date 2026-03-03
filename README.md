# 高校学生考勤管理系统

> 基于 Vue 3 + Spring Boot 3 + MySQL 8 的全栈考勤管理平台，100% 容器化交付。

## 🛠 技术栈

| 层次 | 技术 |
|------|------|
| Frontend | Vue 3 + Vite + Element Plus + ECharts + Pinia |
| Backend | Spring Boot 3 + MyBatis-Plus + Spring Security + JWT |
| Database | MySQL 8.0 |
| 容器 | Docker + Docker Compose + Nginx |

## 🚀 启动指南 (How to Run)

1. 确保 **Docker Desktop** 已启动
2. 克隆项目到本地
3. 在**根目录**执行：

```bash
docker compose up --build
```

4. 等待所有容器启动完成（2~5 分钟，首次构建需下载镜像和依赖）
5. 打开浏览器访问 → **http://localhost:3538**

## 🔗 服务地址 (Services)

| 服务 | 地址 |
|------|------|
| 📱 前端界面 | http://localhost:3538 |
| 🔧 后端 API | http://localhost:8538 |
| 🗄️ MySQL 数据库 | localhost:3388 (user: attendance / pass: attendance123) |

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 系统管理员 | `admin` | `123456` |
| 教师 | `teacher01` | `123456` |
| 学生 | `student01` | `123456` |

## ✅ 验证核心功能 (Verification)

1. **登录** → 访问 http://localhost:3538，使用 admin/123456 登录
2. **基础管理** → 依次点击「学生管理」「教师管理」「课程管理」，可见预设数据，支持增删改查
3. **考勤记录** → 点击「考勤记录」，查看多条件筛选（学生、课程、状态、日期区间）；点击删除，验证 UI 弹窗确认
4. **批量导入** → 点击「批量导入」，下载 Excel 模板，填写数据后上传，查看导入结果（成功/失败数量及原因）
5. **统计分析** → 点击「统计分析」，查看考勤状态饼图和缺勤排名柱状图
6. **异常预警** → 点击「异常预警」，设置阈值后点击「立即检测」，查看预警列表，添加辅导员约谈记录

## 📁 项目结构

```
label-3538/
├── frontend/            # Vue 3 前端（Vite + Element Plus）
│   ├── src/
│   │   ├── api/         # Axios 接口封装
│   │   ├── components/  # Layout 布局组件
│   │   ├── pages/       # 各功能页面
│   │   ├── router/      # 路由（含 Auth Guard）
│   │   ├── store/       # Pinia 状态管理
│   │   └── styles/      # 全局 CSS
│   ├── Dockerfile
│   └── nginx.conf
├── backend/             # Spring Boot 3 后端
│   ├── src/main/java/com/attendance/
│   │   ├── controller/  # REST 控制器
│   │   ├── service/     # 业务逻辑
│   │   ├── mapper/      # MyBatis-Plus Mapper
│   │   ├── entity/      # 实体类
│   │   ├── config/      # 安全/MyBatis 配置
│   │   ├── filter/      # JWT 过滤器
│   │   ├── exception/   # 全局异常处理
│   │   └── util/        # JWT 工具类
│   ├── Dockerfile
│   └── settings.xml     # Maven 阿里云镜像
├── docker/
│   └── mysql/init.sql   # 数据库初始化 + 种子数据
├── docker-compose.yml
├── .env.example
└── README.md
```
