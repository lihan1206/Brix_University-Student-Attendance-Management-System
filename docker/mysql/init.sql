-- 高校学生考勤管理系统 - 数据库初始化脚本
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

USE attendance_db;

-- 用户表
CREATE TABLE IF NOT EXISTS `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `role` ENUM('ADMIN','TEACHER','STUDENT') NOT NULL DEFAULT 'STUDENT' COMMENT '角色',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态（1:启用 0:禁用）',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 学生信息表
CREATE TABLE IF NOT EXISTS `students` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_no` VARCHAR(20) NOT NULL COMMENT '学号',
  `name` VARCHAR(50) NOT NULL COMMENT '姓名',
  `gender` ENUM('男','女') NOT NULL DEFAULT '男' COMMENT '性别',
  `major` VARCHAR(100) NOT NULL COMMENT '专业',
  `class_name` VARCHAR(50) NOT NULL COMMENT '班级',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `enrollment_year` INT DEFAULT NULL COMMENT '入学年份',
  `user_id` BIGINT DEFAULT NULL COMMENT '关联用户ID',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_no` (`student_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';

-- 教师信息表
CREATE TABLE IF NOT EXISTS `teachers` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `teacher_no` VARCHAR(20) NOT NULL COMMENT '工号',
  `name` VARCHAR(50) NOT NULL COMMENT '姓名',
  `gender` ENUM('男','女') NOT NULL DEFAULT '男' COMMENT '性别',
  `department` VARCHAR(100) NOT NULL COMMENT '所属部门',
  `title` VARCHAR(50) DEFAULT NULL COMMENT '职称',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `user_id` BIGINT DEFAULT NULL COMMENT '关联用户ID',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_teacher_no` (`teacher_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师信息表';

-- 课程信息表
CREATE TABLE IF NOT EXISTS `courses` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `course_no` VARCHAR(20) NOT NULL COMMENT '课程编号',
  `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
  `teacher_id` BIGINT NOT NULL COMMENT '授课教师ID',
  `class_time` VARCHAR(100) NOT NULL COMMENT '上课时间',
  `location` VARCHAR(100) NOT NULL COMMENT '上课地点',
  `credits` DECIMAL(3,1) DEFAULT NULL COMMENT '学分',
  `semester` VARCHAR(20) DEFAULT NULL COMMENT '学期',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_no` (`course_no`),
  KEY `fk_course_teacher` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程信息表';

-- 考勤记录表
CREATE TABLE IF NOT EXISTS `attendance_records` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_id` BIGINT NOT NULL COMMENT '学生ID',
  `course_id` BIGINT NOT NULL COMMENT '课程ID',
  `attendance_date` DATE NOT NULL COMMENT '考勤日期',
  `attendance_time` DATETIME NOT NULL COMMENT '考勤时间',
  `status` ENUM('出勤','迟到','早退','缺勤') NOT NULL DEFAULT '出勤' COMMENT '考勤状态',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `import_batch` VARCHAR(50) DEFAULT NULL COMMENT '批量导入批次号',
  `created_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_student_course` (`student_id`, `course_id`),
  KEY `idx_attendance_date` (`attendance_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

-- 异常预警配置表
CREATE TABLE IF NOT EXISTS `warning_configs` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `course_id` BIGINT DEFAULT NULL COMMENT '课程ID（NULL表示全局）',
  `absence_threshold` INT NOT NULL DEFAULT 3 COMMENT '缺勤次数阈值',
  `late_threshold` INT NOT NULL DEFAULT 5 COMMENT '迟到次数阈值',
  `enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常预警配置';

-- 预警记录表
CREATE TABLE IF NOT EXISTS `absence_warnings` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_id` BIGINT NOT NULL COMMENT '学生ID',
  `course_id` BIGINT DEFAULT NULL COMMENT '课程ID',
  `warning_type` ENUM('缺勤预警','迟到预警') NOT NULL COMMENT '预警类型',
  `count` INT NOT NULL COMMENT '违规次数',
  `threshold` INT NOT NULL COMMENT '阈值',
  `status` ENUM('待处理','已处理','已忽略') NOT NULL DEFAULT '待处理' COMMENT '处理状态',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_student_warning` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预警记录表';

-- 辅导员约谈记录表
CREATE TABLE IF NOT EXISTS `counselor_notes` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `warning_id` BIGINT NOT NULL COMMENT '预警记录ID',
  `student_id` BIGINT NOT NULL COMMENT '学生ID',
  `counselor_name` VARCHAR(50) NOT NULL COMMENT '辅导员姓名',
  `interview_date` DATE NOT NULL COMMENT '约谈日期',
  `content` TEXT NOT NULL COMMENT '约谈内容',
  `result` VARCHAR(255) DEFAULT NULL COMMENT '处理结果',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='辅导员约谈记录';

-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_logs` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `username` VARCHAR(50) DEFAULT NULL COMMENT '操作人用户名',
  `module` VARCHAR(50) DEFAULT NULL COMMENT '模块',
  `operation` VARCHAR(100) DEFAULT NULL COMMENT '操作描述',
  `method` VARCHAR(10) DEFAULT NULL COMMENT 'HTTP方法',
  `request_url` VARCHAR(255) DEFAULT NULL COMMENT '请求URL',
  `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
  `response_code` INT DEFAULT NULL COMMENT '响应码',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

-- ========================================
-- 种子数据 (Seed Data)
-- ========================================

-- 用户数据（密码均为 123456 的 BCrypt 加密）
INSERT INTO `users` (`username`, `password`, `real_name`, `role`, `email`, `phone`, `status`) VALUES
('admin',    '$2a$10$5M69oy7v5JeI.4wWV/0OF.9N0bUD.nW6/27HR0e0h64qOiu1g0zYK', '系统管理员', 'ADMIN',   'admin@school.edu.cn',    '13800000001', 1),
('teacher01','$2a$10$5M69oy7v5JeI.4wWV/0OF.9N0bUD.nW6/27HR0e0h64qOiu1g0zYK', '张伟',     'TEACHER', 'zhangwei@school.edu.cn', '13800000002', 1),
('teacher02','$2a$10$5M69oy7v5JeI.4wWV/0OF.9N0bUD.nW6/27HR0e0h64qOiu1g0zYK', '李芳',     'TEACHER', 'lifang@school.edu.cn',   '13800000003', 1),
('teacher03','$2a$10$5M69oy7v5JeI.4wWV/0OF.9N0bUD.nW6/27HR0e0h64qOiu1g0zYK', '王建国',   'TEACHER', 'wangjg@school.edu.cn',   '13800000004', 1),
('student01','$2a$10$5M69oy7v5JeI.4wWV/0OF.9N0bUD.nW6/27HR0e0h64qOiu1g0zYK', '刘晓明',   'STUDENT', 'liu@school.edu.cn',      '13800000005', 1),
('student02','$2a$10$5M69oy7v5JeI.4wWV/0OF.9N0bUD.nW6/27HR0e0h64qOiu1g0zYK', '陈静',     'STUDENT', 'chen@school.edu.cn',     '13800000006', 1),
('student03','$2a$10$5M69oy7v5JeI.4wWV/0OF.9N0bUD.nW6/27HR0e0h64qOiu1g0zYK', '赵磊',     'STUDENT', 'zhao@school.edu.cn',     '13800000007', 1),
('student04','$2a$10$5M69oy7v5JeI.4wWV/0OF.9N0bUD.nW6/27HR0e0h64qOiu1g0zYK', '孙丽',     'STUDENT', 'sun@school.edu.cn',      '13800000008', 1),
('student05','$2a$10$5M69oy7v5JeI.4wWV/0OF.9N0bUD.nW6/27HR0e0h64qOiu1g0zYK', '周鑫',     'STUDENT', 'zhou@school.edu.cn',     '13800000009', 1);

-- 教师数据
INSERT INTO `teachers` (`teacher_no`, `name`, `gender`, `department`, `title`, `phone`, `email`, `user_id`) VALUES
('T001', '张伟',  '男', '计算机科学与技术学院', '副教授', '13800000002', 'zhangwei@school.edu.cn', 2),
('T002', '李芳',  '女', '数学与统计学院',       '讲师',   '13800000003', 'lifang@school.edu.cn',   3),
('T003', '王建国','男', '外国语学院',           '教授',   '13800000004', 'wangjg@school.edu.cn',   4);

-- 学生数据
INSERT INTO `students` (`student_no`, `name`, `gender`, `major`, `class_name`, `phone`, `email`, `enrollment_year`, `user_id`) VALUES
('2021001', '刘晓明', '男', '计算机科学与技术', '计算机2101', '13800000005', 'liu@school.edu.cn',  2021, 5),
('2021002', '陈静',   '女', '计算机科学与技术', '计算机2101', '13800000006', 'chen@school.edu.cn', 2021, 6),
('2021003', '赵磊',   '男', '软件工程',         '软件2102',   '13800000007', 'zhao@school.edu.cn', 2021, 7),
('2021004', '孙丽',   '女', '软件工程',         '软件2102',   '13800000008', 'sun@school.edu.cn',  2021, 8),
('2021005', '周鑫',   '男', '信息安全',         '信安2103',   '13800000009', 'zhou@school.edu.cn', 2021, 9),
('2021006', '吴婷',   '女', '计算机科学与技术', '计算机2101', '13810000001', 'wu@school.edu.cn',   2021, NULL),
('2021007', '郑浩',   '男', '软件工程',         '软件2102',   '13810000002', 'zheng@school.edu.cn',2021, NULL),
('2021008', '冯雪',   '女', '信息安全',         '信安2103',   '13810000003', 'feng@school.edu.cn', 2021, NULL),
('2021009', '徐强',   '男', '计算机科学与技术', '计算机2101', '13810000004', 'xu@school.edu.cn',   2021, NULL),
('2021010', '高悦',   '女', '软件工程',         '软件2102',   '13810000005', 'gao@school.edu.cn',  2021, NULL);

-- 课程数据
INSERT INTO `courses` (`course_no`, `course_name`, `teacher_id`, `class_time`, `location`, `credits`, `semester`, `status`) VALUES
('CS101', '数据结构与算法', 1, '周一、周三 08:00-09:40', 'A101教室', 3.0, '2024春季', 1),
('CS102', '操作系统原理',   1, '周二、周四 10:00-11:40', 'B203教室', 3.0, '2024春季', 1),
('MA101', '高等数学',       2, '周一、周五 14:00-15:40', 'C305教室', 4.0, '2024春季', 1),
('EN101', '大学英语',       3, '周三、周五 08:00-09:40', 'D102教室', 2.0, '2024春季', 1),
('CS201', '数据库原理',     1, '周二 08:00-09:40',       'A201教室', 2.0, '2024春季', 1);

-- 考勤记录数据（2024年各月份数据）
INSERT INTO `attendance_records` (`student_id`, `course_id`, `attendance_date`, `attendance_time`, `status`, `remark`, `created_by`) VALUES
(1, 1, '2024-03-04', '2024-03-04 08:05:00', '出勤', NULL, 2),
(2, 1, '2024-03-04', '2024-03-04 08:10:00', '出勤', NULL, 2),
(3, 1, '2024-03-04', '2024-03-04 08:25:00', '迟到', '堵车', 2),
(4, 1, '2024-03-04', '2024-03-04 08:00:00', '出勤', NULL, 2),
(5, 1, '2024-03-04', '2024-03-04 08:00:00', '缺勤', '未请假', 2),
(1, 1, '2024-03-06', '2024-03-06 08:05:00', '出勤', NULL, 2),
(2, 1, '2024-03-06', '2024-03-06 08:00:00', '出勤', NULL, 2),
(3, 1, '2024-03-06', '2024-03-06 08:00:00', '出勤', NULL, 2),
(4, 1, '2024-03-06', '2024-03-06 08:20:00', '迟到', NULL, 2),
(5, 1, '2024-03-06', '2024-03-06 08:00:00', '缺勤', NULL, 2),
(1, 2, '2024-03-05', '2024-03-05 10:05:00', '出勤', NULL, 2),
(2, 2, '2024-03-05', '2024-03-05 10:00:00', '出勤', NULL, 2),
(3, 2, '2024-03-05', '2024-03-05 10:00:00', '出勤', NULL, 2),
(4, 2, '2024-03-05', '2024-03-05 10:30:00', '迟到', '睡过', 2),
(5, 2, '2024-03-05', '2024-03-05 10:00:00', '出勤', NULL, 2),
(1, 3, '2024-03-04', '2024-03-04 14:00:00', '出勤', NULL, 2),
(2, 3, '2024-03-04', '2024-03-04 14:10:00', '迟到', NULL, 2),
(3, 3, '2024-03-04', '2024-03-04 14:00:00', '出勤', NULL, 2),
(4, 3, '2024-03-04', '2024-03-04 14:00:00', '出勤', NULL, 2),
(5, 3, '2024-03-04', '2024-03-04 14:00:00', '缺勤', '请假', 2),
(1, 1, '2024-03-11', '2024-03-11 08:00:00', '出勤', NULL, 2),
(2, 1, '2024-03-11', '2024-03-11 08:05:00', '出勤', NULL, 2),
(3, 1, '2024-03-11', '2024-03-11 08:00:00', '缺勤', NULL, 2),
(4, 1, '2024-03-11', '2024-03-11 08:00:00', '出勤', NULL, 2),
(5, 1, '2024-03-11', '2024-03-11 08:30:00', '迟到', NULL, 2),
(6, 1, '2024-03-04', '2024-03-04 08:00:00', '出勤', NULL, 2),
(7, 1, '2024-03-04', '2024-03-04 08:20:00', '迟到', NULL, 2),
(8, 1, '2024-03-04', '2024-03-04 08:00:00', '出勤', NULL, 2),
(9, 1, '2024-03-04', '2024-03-04 08:00:00', '缺勤', NULL, 2),
(10,1, '2024-03-04', '2024-03-04 08:00:00', '出勤', NULL, 2),
(5, 1, '2024-03-13', '2024-03-13 08:00:00', '缺勤', NULL, 2),
(5, 1, '2024-03-18', '2024-03-18 08:00:00', '缺勤', NULL, 2),
(5, 2, '2024-03-07', '2024-03-07 10:00:00', '缺勤', NULL, 2),
(5, 3, '2024-03-08', '2024-03-08 14:00:00', '缺勤', NULL, 2);

-- 预警配置
INSERT INTO `warning_configs` (`course_id`, `absence_threshold`, `late_threshold`, `enabled`) VALUES
(NULL, 3, 5, 1);

-- 预警数据
INSERT INTO `absence_warnings` (`student_id`, `course_id`, `warning_type`, `count`, `threshold`, `status`) VALUES
(5, 1, '缺勤预警', 4, 3, '待处理');

SET FOREIGN_KEY_CHECKS = 1;
