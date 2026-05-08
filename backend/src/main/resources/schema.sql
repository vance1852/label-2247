-- 创建数据库
CREATE DATABASE IF NOT EXISTS oa_elearning DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE oa_elearning;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    avatar VARCHAR(255) COMMENT '头像',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    department VARCHAR(100) COMMENT '部门',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色: admin/user',
    status TINYINT DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

-- 待办事项表
CREATE TABLE IF NOT EXISTS oa_todo (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    priority VARCHAR(10) DEFAULT '中' COMMENT '优先级: 高/中/低',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending/processing/done',
    deadline DATE COMMENT '截止日期',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '待办事项表';

-- 公告通知表
CREATE TABLE IF NOT EXISTS oa_notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    author VARCHAR(50) COMMENT '发布人',
    department VARCHAR(100) COMMENT '发布部门',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶',
    views INT DEFAULT 0 COMMENT '阅读次数',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '公告通知表';

-- 课程表
CREATE TABLE IF NOT EXISTS study_course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    title VARCHAR(200) NOT NULL COMMENT '课程标题',
    description TEXT COMMENT '课程描述',
    cover VARCHAR(255) COMMENT '封面图',
    duration VARCHAR(50) COMMENT '时长',
    category VARCHAR(50) COMMENT '分类',
    students INT DEFAULT 0 COMMENT '学习人数',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '课程表';

-- 学习记录表
CREATE TABLE IF NOT EXISTS study_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    progress INT DEFAULT 0 COMMENT '学习进度(百分比)',
    last_study_time DATETIME COMMENT '最后学习时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '学习记录表';

-- 考试表
CREATE TABLE IF NOT EXISTS study_exam (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    name VARCHAR(200) NOT NULL COMMENT '考试名称',
    duration INT COMMENT '考试时长(分钟)',
    total_score INT DEFAULT 100 COMMENT '总分',
    pass_score INT DEFAULT 60 COMMENT '及格分',
    deadline DATETIME COMMENT '截止时间',
    status VARCHAR(20) DEFAULT 'upcoming' COMMENT '状态',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '考试表';

-- 日程表
CREATE TABLE IF NOT EXISTS oa_schedule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    description TEXT COMMENT '描述',
    schedule_date DATE NOT NULL COMMENT '日程日期',
    start_time TIME COMMENT '开始时间',
    end_time TIME COMMENT '结束时间',
    type VARCHAR(20) DEFAULT 'other' COMMENT '类型: meeting/review/training/other',
    status TINYINT DEFAULT 0 COMMENT '状态: 0未开始 1进行中 2已完成',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '日程表';

-- 政策法规表
CREATE TABLE IF NOT EXISTS gov_policy (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    title VARCHAR(300) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    department VARCHAR(100) COMMENT '发布部门',
    doc_number VARCHAR(100) COMMENT '文号',
    publish_date DATE COMMENT '发布日期',
    effective_date DATE COMMENT '生效日期',
    category VARCHAR(50) COMMENT '分类',
    attachment_url VARCHAR(500) COMMENT '附件地址',
    views INT DEFAULT 0 COMMENT '阅读次数',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '政策法规表';

-- 办事指南表
CREATE TABLE IF NOT EXISTS gov_service_guide (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    category VARCHAR(50) COMMENT '分类',
    description TEXT COMMENT '描述',
    process TEXT COMMENT '办理流程',
    materials TEXT COMMENT '所需材料',
    time_limit VARCHAR(50) COMMENT '办理时限',
    department VARCHAR(100) COMMENT '办理部门',
    contact VARCHAR(50) COMMENT '联系电话',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '办事指南表';

-- 在线申报表
CREATE TABLE IF NOT EXISTS gov_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    code VARCHAR(50) COMMENT '申报编号',
    type VARCHAR(20) NOT NULL COMMENT '类型: leave/expense/purchase/travel',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    description TEXT COMMENT '说明',
    attachment_url VARCHAR(500) COMMENT '附件地址',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending/approved/rejected',
    reviewer_id BIGINT COMMENT '审批人ID',
    review_time DATETIME COMMENT '审批时间',
    review_comment TEXT COMMENT '审批意见',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '在线申报表';

-- 办理实例表
CREATE TABLE IF NOT EXISTS gov_guide_process (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    guide_id BIGINT NOT NULL COMMENT '指南ID',
    guide_title VARCHAR(200) COMMENT '指南标题',
    status VARCHAR(20) DEFAULT 'processing' COMMENT '状态: processing/completed/abandoned',
    progress INT DEFAULT 0 COMMENT '进度(百分比)',
    total_steps INT DEFAULT 0 COMMENT '总步骤数',
    completed_steps INT DEFAULT 0 COMMENT '已完成步骤数',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '办理实例表';

-- 办理步骤表
CREATE TABLE IF NOT EXISTS gov_guide_process_step (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    process_id BIGINT NOT NULL COMMENT '实例ID',
    step_number INT NOT NULL COMMENT '步骤序号',
    step_content VARCHAR(500) NOT NULL COMMENT '步骤内容',
    is_completed TINYINT DEFAULT 0 COMMENT '是否完成: 0否 1是',
    completed_time DATETIME COMMENT '完成时间',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '办理步骤表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS sys_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    operation VARCHAR(100) COMMENT '操作',
    method VARCHAR(200) COMMENT '方法',
    params TEXT COMMENT '参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    duration BIGINT COMMENT '执行时长(ms)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '操作日志表';

-- 初始化管理员账号 (密码: 123456)
INSERT INTO sys_user (username, password, real_name, department, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '管理员', '信息技术部', 'admin')
ON DUPLICATE KEY UPDATE username=username;

-- 初始化测试数据
INSERT INTO oa_notice (title, content, author, department, is_top) VALUES
('关于2026年春节放假安排的通知', '根据国务院办公厅通知精神，现将2026年春节放假安排通知如下...', '行政部', '行政部', 1),
('信息系统安全培训通知', '为提高全员信息安全意识，定于本周五下午举办信息安全培训...', '信息技术部', '信息技术部', 0),
('办公区域消防演练通知', '为增强员工消防安全意识，提高应急处置能力，定于下周一进行消防演练...', '安全部', '安全部', 0)
ON DUPLICATE KEY UPDATE title=title;

INSERT INTO study_course (title, description, duration, category, students) VALUES
('政务服务规范培训', '学习政务服务标准化流程', '4小时', '政务', 256),
('公文写作技巧', '提升公文写作能力', '3小时', '办公', 189),
('信息安全基础', '了解信息安全基本知识', '2小时', '安全', 312),
('办公软件进阶', 'Excel/Word高级技巧', '5小时', '办公', 423),
('电子政务概论', '电子政务基础知识与实践', '3小时', '政务', 178),
('数据分析入门', '数据分析基础方法与工具', '4小时', '技能', 234),
('项目管理基础', '项目管理核心知识体系', '5小时', '管理', 156),
('沟通技巧培训', '职场沟通与表达技巧', '2小时', '软技能', 289)
ON DUPLICATE KEY UPDATE title=title;

INSERT INTO study_exam (name, duration, total_score, pass_score, deadline, status) VALUES
('政务服务规范考试', 60, 100, 60, '2026-02-28 23:59:59', 'available'),
('信息安全知识测试', 45, 100, 60, '2026-02-20 23:59:59', 'available'),
('公文写作能力测评', 90, 100, 60, '2026-03-15 23:59:59', 'upcoming')
ON DUPLICATE KEY UPDATE name=name;

-- 日程测试数据
INSERT INTO oa_schedule (user_id, title, description, schedule_date, start_time, end_time, type) VALUES
(1, '部门周会', '讨论本周工作进展', '2026-02-17', '09:00:00', '10:00:00', 'meeting'),
(1, '项目评审', '新系统项目评审会议', '2026-02-18', '14:00:00', '16:00:00', 'review'),
(1, '安全培训', '信息安全意识培训', '2026-02-19', '09:30:00', '11:30:00', 'training'),
(1, '客户拜访', '拜访重要客户', '2026-02-20', '10:00:00', '12:00:00', 'other')
ON DUPLICATE KEY UPDATE title=title;

-- 政策法规测试数据
INSERT INTO gov_policy (title, content, department, doc_number, publish_date, category) VALUES
('关于深化政务服务改革的实施意见', '为深入贯彻落实党中央、国务院关于深化"放管服"改革的决策部署...', '国务院办公厅', '国办发〔2026〕1号', '2026-01-15', '政务服务'),
('电子政务建设指导规范', '为规范电子政务建设，提高政务服务效能...', '工信部', '工信部〔2026〕12号', '2026-01-10', '电子政务'),
('数据安全管理办法', '为加强数据安全管理，保障数据安全...', '网信办', '网信办〔2026〕5号', '2026-01-08', '数据安全'),
('政务信息系统整合共享实施方案', '为推进政务信息系统整合共享...', '发改委', '发改高技〔2026〕3号', '2026-01-05', '信息共享')
ON DUPLICATE KEY UPDATE title=title;

-- 办事指南测试数据
INSERT INTO gov_service_guide (title, category, description, process, materials, time_limit, department, contact) VALUES
('身份证办理', '个人事项', '居民身份证首次申领、换领、补领', '1.准备材料 2.现场拍照 3.缴费 4.领取证件', '户口簿、照片回执', '30个工作日', '公安局户政科', '12345'),
('营业执照办理', '企业服务', '企业设立登记、变更登记、注销登记', '1.网上预审 2.提交材料 3.审核 4.领取执照', '申请表、身份证、章程', '3个工作日', '市场监管局', '12315'),
('社保卡办理', '社会保障', '社会保障卡申领、补换、挂失', '1.填写申请 2.提交材料 3.制卡 4.领取', '身份证、照片', '15个工作日', '社保中心', '12333'),
('公积金提取', '住房服务', '住房公积金提取申请', '1.网上申请 2.审核 3.到账', '身份证、购房合同', '5个工作日', '公积金中心', '12329'),
('驾驶证换领', '交通出行', '机动车驾驶证期满换证', '1.体检 2.提交材料 3.审核 4.领证', '身份证、体检表、照片', '1个工作日', '车管所', '122'),
('医保报销', '社会保障', '医疗费用报销申请', '1.准备材料 2.提交申请 3.审核 4.拨付', '身份证、发票、病历', '20个工作日', '医保局', '12393')
ON DUPLICATE KEY UPDATE title=title;

-- 在线申报测试数据
INSERT INTO gov_application (user_id, code, type, title, description, status, create_time) VALUES
(1, 'AP202602001', 'leave', '年假申请', '申请2月20日-22日年假3天', 'approved', '2026-02-15 10:00:00'),
(1, 'AP202602002', 'expense', '差旅费报销', '北京出差费用报销，共计2580元', 'pending', '2026-02-14 14:30:00'),
(1, 'AP202602003', 'purchase', '办公用品采购', '采购打印纸、文件夹等办公用品', 'rejected', '2026-02-13 09:00:00')
ON DUPLICATE KEY UPDATE code=code;

-- 学习记录测试数据
INSERT INTO study_record (user_id, course_id, progress, last_study_time) VALUES
(1, 1, 75, '2026-02-16 14:30:00'),
(1, 2, 100, '2026-02-15 10:00:00'),
(1, 3, 30, '2026-02-14 16:20:00'),
(1, 4, 100, '2026-02-13 11:45:00')
ON DUPLICATE KEY UPDATE progress=progress;

-- 待办事项测试数据
INSERT INTO oa_todo (user_id, title, content, priority, status, deadline) VALUES
(1, '完成季度报告', '整理并提交2026年第一季度工作报告', '高', 'pending', '2026-02-20'),
(1, '参加安全培训', '参加信息安全意识培训课程', '中', 'pending', '2026-02-19'),
(1, '审核采购申请', '审核办公用品采购申请单', '中', 'processing', '2026-02-18'),
(1, '更新系统文档', '更新OA系统操作手册', '低', 'done', '2026-02-15')
ON DUPLICATE KEY UPDATE title=title;
