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

CREATE TABLE IF NOT EXISTS study_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    progress INT DEFAULT 0 COMMENT '学习进度(百分比)',
    last_study_time DATETIME COMMENT '最后学习时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '学习记录表';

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

CREATE TABLE IF NOT EXISTS gov_guide_process_instance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    guide_id BIGINT NOT NULL COMMENT '办事指南ID',
    guide_title VARCHAR(200) COMMENT '办事指南标题(冗余)',
    steps TEXT NOT NULL COMMENT '步骤列表JSON',
    checked_steps VARCHAR(500) DEFAULT '' COMMENT '已勾选步骤索引(逗号分隔)',
    status VARCHAR(20) DEFAULT 'processing' COMMENT '状态: processing/completed/abandoned',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '办事指南办理实例表';
