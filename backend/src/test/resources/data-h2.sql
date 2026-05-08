-- 初始化管理员账号 (密码: 123456, MD5+salt加密)
INSERT INTO sys_user (username, password, real_name, department, role, status) VALUES
('admin', 'bf23adcb91fc4d8022fe1c9a6b55f0a2', '管理员', '信息技术部', 'admin', 1);

-- 公告测试数据
INSERT INTO oa_notice (title, content, author, department, is_top, views) VALUES
('关于2026年春节放假安排的通知', '根据国务院办公厅通知精神，现将2026年春节放假安排通知如下...', '行政部', '行政部', 1, 100),
('信息系统安全培训通知', '为提高全员信息安全意识，定于本周五下午举办信息安全培训...', '信息技术部', '信息技术部', 0, 50),
('办公区域消防演练通知', '为增强员工消防安全意识，提高应急处置能力，定于下周一进行消防演练...', '安全部', '安全部', 0, 30);

-- 课程测试数据
INSERT INTO study_course (title, description, duration, category, students) VALUES
('政务服务规范培训', '学习政务服务标准化流程', '4小时', '政务', 256),
('公文写作技巧', '提升公文写作能力', '3小时', '办公', 189),
('信息安全基础', '了解信息安全基本知识', '2小时', '安全', 312),
('办公软件进阶', 'Excel/Word高级技巧', '5小时', '办公', 423);

-- 考试测试数据
INSERT INTO study_exam (name, duration, total_score, pass_score, deadline, status) VALUES
('政务服务规范考试', 60, 100, 60, '2026-02-28 23:59:59', 'available'),
('信息安全知识测试', 45, 100, 60, '2026-02-20 23:59:59', 'available'),
('公文写作能力测评', 90, 100, 60, '2026-03-15 23:59:59', 'upcoming');

-- 日程测试数据
INSERT INTO oa_schedule (user_id, title, description, schedule_date, start_time, end_time, type) VALUES
(1, '部门周会', '讨论本周工作进展', '2026-02-17', '09:00:00', '10:00:00', 'meeting'),
(1, '项目评审', '新系统项目评审会议', '2026-02-18', '14:00:00', '16:00:00', 'review'),
(1, '安全培训', '信息安全意识培训', '2026-02-19', '09:30:00', '11:30:00', 'training');

-- 政策法规测试数据
INSERT INTO gov_policy (title, content, department, doc_number, publish_date, category, views) VALUES
('关于深化政务服务改革的实施意见', '为深入贯彻落实党中央、国务院关于深化放管服改革的决策部署...', '国务院办公厅', '国办发〔2026〕1号', '2026-01-15', '政务服务', 200),
('电子政务建设指导规范', '为规范电子政务建设，提高政务服务效能...', '工信部', '工信部〔2026〕12号', '2026-01-10', '电子政务', 150),
('数据安全管理办法', '为加强数据安全管理，保障数据安全...', '网信办', '网信办〔2026〕5号', '2026-01-08', '数据安全', 180);

-- 办事指南测试数据
INSERT INTO gov_service_guide (title, category, description, process, materials, time_limit, department, contact) VALUES
('身份证办理', '个人事项', '居民身份证首次申领、换领、补领', '1.准备材料 2.现场拍照 3.缴费 4.领取证件', '户口簿、照片回执', '30个工作日', '公安局户政科', '12345'),
('营业执照办理', '企业服务', '企业设立登记、变更登记、注销登记', '1.网上预审 2.提交材料 3.审核 4.领取执照', '申请表、身份证、章程', '3个工作日', '市场监管局', '12315'),
('社保卡办理', '社会保障', '社会保障卡申领、补换、挂失', '1.填写申请 2.提交材料 3.制卡 4.领取', '身份证、照片', '15个工作日', '社保中心', '12333');

-- 在线申报测试数据
INSERT INTO gov_application (user_id, code, type, title, description, status, create_time) VALUES
(1, 'AP202602001', 'leave', '年假申请', '申请2月20日-22日年假3天', 'approved', '2026-02-15 10:00:00'),
(1, 'AP202602002', 'expense', '差旅费报销', '北京出差费用报销，共计2580元', 'pending', '2026-02-14 14:30:00'),
(1, 'AP202602003', 'purchase', '办公用品采购', '采购打印纸、文件夹等办公用品', 'rejected', '2026-02-13 09:00:00');

-- 学习记录测试数据
INSERT INTO study_record (user_id, course_id, progress, last_study_time) VALUES
(1, 1, 75, '2026-02-16 14:30:00'),
(1, 2, 100, '2026-02-15 10:00:00'),
(1, 3, 30, '2026-02-14 16:20:00');

-- 待办事项测试数据
INSERT INTO oa_todo (user_id, title, content, priority, status, deadline) VALUES
(1, '完成季度报告', '整理并提交2026年第一季度工作报告', '高', 'pending', '2026-02-20'),
(1, '参加安全培训', '参加信息安全意识培训课程', '中', 'pending', '2026-02-19'),
(1, '审核采购申请', '审核办公用品采购申请单', '中', 'processing', '2026-02-18'),
(1, '更新系统文档', '更新OA系统操作手册', '低', 'done', '2026-02-15');
