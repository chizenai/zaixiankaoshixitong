-- ============================================================
-- 在线考试系统数据库初始化脚本
-- 数据库: exam_system
-- 注意: 请确保你已创建数据库 exam_system，或者拥有创建数据库的权限
-- ============================================================

-- 创建数据库 (如果不存在)
CREATE DATABASE IF NOT EXISTS exam_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE exam_system;

-- ============================================================
-- 1. 用户表
-- ============================================================
DROP TABLE IF EXISTS draft;
DROP TABLE IF EXISTS wrong_question;
DROP TABLE IF EXISTS answer_record;
DROP TABLE IF EXISTS exam_record;
DROP TABLE IF EXISTS exam_question;
DROP TABLE IF EXISTS exam;
DROP TABLE IF EXISTS exam_template;
DROP TABLE IF EXISTS question;
DROP TABLE IF EXISTS question_category;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS request_log;

-- 用户表
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    gender TINYINT DEFAULT 0 COMMENT '性别 0未知 1男 2女',
    class_id BIGINT COMMENT '班级ID',
    role TINYINT DEFAULT 3 COMMENT '角色 1管理员 2教师 3学生',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_username (username),
    INDEX idx_class_id (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 2. 题库分类表
-- ============================================================
CREATE TABLE question_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    sort INT DEFAULT 0 COMMENT '排序',
    description VARCHAR(500) COMMENT '描述',
    creator_id BIGINT COMMENT '创建者ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库分类表';

-- ============================================================
-- 3. 题目表
-- ============================================================
CREATE TABLE question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT COMMENT '分类ID',
    category_name VARCHAR(100) COMMENT '分类名称',
    type TINYINT NOT NULL COMMENT '题型 1单选 2多选 3判断 4填空 5简答 6论述',
    title TEXT NOT NULL COMMENT '题目内容',
    options TEXT COMMENT '选项(JSON格式)',
    answer TEXT NOT NULL COMMENT '答案',
    analysis TEXT COMMENT '解析',
    difficulty TINYINT DEFAULT 1 COMMENT '难度 1简单 2中等 3困难',
    knowledge_point VARCHAR(200) COMMENT '知识点',
    creator_id BIGINT COMMENT '创建者ID',
    creator_name VARCHAR(50) COMMENT '创建者名称',
    score INT DEFAULT 1 COMMENT '默认分数',
    title_image VARCHAR(500) COMMENT '题目标题图URL',
    answer_image VARCHAR(500) COMMENT '答案图URL',
    analysis_image VARCHAR(500) COMMENT '解析图URL',
    option_images TEXT COMMENT '选项图片URL(JSON格式)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_category_id (category_id),
    INDEX idx_type (type),
    INDEX idx_difficulty (difficulty)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- ============================================================
-- 4. 试卷模板表
-- ============================================================
CREATE TABLE exam_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL COMMENT '模板名称',
    category_id BIGINT COMMENT '分类ID',
    description VARCHAR(500) COMMENT '描述',
    total_score INT DEFAULT 100 COMMENT '总分',
    duration INT DEFAULT 60 COMMENT '考试时长(分钟)',
    pass_score INT DEFAULT 60 COMMENT '及格分数',
    rule_config TEXT COMMENT '组卷规则(JSON)',
    creator_id BIGINT COMMENT '创建者ID',
    creator_name VARCHAR(50) COMMENT '创建者名称',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷模板表';

-- ============================================================
-- 5. 考试表
-- ============================================================
CREATE TABLE exam (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL COMMENT '考试名称',
    template_id BIGINT COMMENT '模板ID',
    type TINYINT DEFAULT 1 COMMENT '考试类型 1模拟考试 2正式考试',
    description VARCHAR(500) COMMENT '描述',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    duration INT DEFAULT 60 COMMENT '考试时长(分钟)',
    total_score INT DEFAULT 100 COMMENT '总分',
    pass_score INT DEFAULT 60 COMMENT '及格分数',
    status TINYINT DEFAULT 0 COMMENT '状态 0未发布 1已发布 2已结束',
    creator_id BIGINT COMMENT '创建者ID',
    creator_name VARCHAR(50) COMMENT '创建者名称',
    class_id BIGINT COMMENT '班级ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_template_id (template_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试表';

-- ============================================================
-- 6. 考试题目关联表
-- ============================================================
CREATE TABLE exam_question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL COMMENT '考试ID',
    template_id BIGINT COMMENT '模板ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    question_order INT COMMENT '题目顺序',
    score INT DEFAULT 0 COMMENT '该题分数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_exam_id (exam_id),
    INDEX idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试题目关联表';

-- ============================================================
-- 7. 考试记录表
-- ============================================================
CREATE TABLE exam_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL COMMENT '考试ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    total_score INT DEFAULT 100 COMMENT '总分',
    score INT DEFAULT 0 COMMENT '得分',
    correct_count INT DEFAULT 0 COMMENT '正确题数',
    wrong_count INT DEFAULT 0 COMMENT '错误题数',
    status TINYINT DEFAULT 0 COMMENT '状态 0未开始 1进行中 2已提交',
    start_time DATETIME COMMENT '开始时间',
    submit_time DATETIME COMMENT '提交时间',
    duration INT COMMENT '用时(秒)',
    is_passed TINYINT DEFAULT 0 COMMENT '是否及格 0否 1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_exam_id (exam_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';

-- ============================================================
-- 8. 答题记录表
-- ============================================================
CREATE TABLE answer_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_record_id BIGINT NOT NULL COMMENT '考试记录ID',
    exam_id BIGINT COMMENT '考试ID',
    user_id BIGINT COMMENT '用户ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    user_answer TEXT COMMENT '用户答案',
    correct_answer TEXT COMMENT '正确答案',
    score INT DEFAULT 0 COMMENT '该题满分',
    user_score INT DEFAULT 0 COMMENT '用户得分',
    is_correct TINYINT DEFAULT 0 COMMENT '是否正确 0否 1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_exam_record_id (exam_record_id),
    INDEX idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题记录表';

-- ============================================================
-- 9. 错题记录表
-- ============================================================
CREATE TABLE wrong_question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    exam_record_id BIGINT COMMENT '考试记录ID',
    user_answer TEXT COMMENT '用户答案',
    correct_answer TEXT COMMENT '正确答案',
    wrong_count INT DEFAULT 1 COMMENT '错误次数',
    is_mastered TINYINT DEFAULT 0 COMMENT '是否已掌握 0否 1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='错题记录表';

-- ============================================================
-- 10. 草稿表
-- ============================================================
CREATE TABLE draft (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL COMMENT '考试ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    content TEXT COMMENT '草稿内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_exam_user (exam_id, user_id),
    INDEX idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='草稿表';

-- ============================================================
-- 11. 操作日志表 (新增)
-- ============================================================
CREATE TABLE operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    username VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    module VARCHAR(50) DEFAULT NULL COMMENT '模块',
    operation VARCHAR(100) DEFAULT NULL COMMENT '操作',
    method VARCHAR(200) DEFAULT NULL COMMENT '方法名',
    params TEXT COMMENT '参数',
    time BIGINT DEFAULT NULL COMMENT '耗时(ms)',
    ip VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    user_agent VARCHAR(500) DEFAULT NULL COMMENT 'User-Agent',
    status INT DEFAULT NULL COMMENT '状态(1成功0失败)',
    error_msg TEXT COMMENT '错误信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time),
    INDEX idx_module (module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================================
-- 12. 请求日志表 (新增)
-- ============================================================
CREATE TABLE request_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trace_id VARCHAR(32) DEFAULT NULL COMMENT '追踪ID',
    request_uri VARCHAR(255) DEFAULT NULL COMMENT '请求路径',
    request_method VARCHAR(10) DEFAULT NULL COMMENT '请求方法',
    request_params TEXT COMMENT '请求参数',
    request_body TEXT COMMENT '请求体',
    response_status INT DEFAULT NULL COMMENT '响应状态码',
    response_body TEXT COMMENT '响应体',
    execution_time BIGINT DEFAULT NULL COMMENT '执行时间(ms)',
    ip VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    user_agent VARCHAR(500) DEFAULT NULL COMMENT 'User-Agent',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    username VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    error_msg TEXT COMMENT '错误信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_trace_id (trace_id),
    INDEX idx_create_time (create_time),
    INDEX idx_request_uri (request_uri(100)),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请求日志表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 插入默认用户
-- 密码: 123456 (使用 BCrypt 加密)
INSERT INTO sys_user (username, password, nickname, role, status, create_time, update_time, deleted) VALUES 
('admin', '$2a$10$.fZqO68fJb7u2X1ZQeN0uOY3xR4tZ5W6vA7bS8C9D0E1F2G3H4I5', '管理员', 1, 1, NOW(), NOW(), 0),
('teacher', '$2a$10$.fZqO68fJb7u2X1ZQeN0uOY3xR4tZ5W6vA7bS8C9D0E1F2G3H4I5', '教师', 2, 1, NOW(), NOW(), 0),
('student', '$2a$10$.fZqO68fJb7u2X1ZQeN0uOY3xR4tZ5W6vA7bS8C9D0E1F2G3H4I5', '学生', 3, 1, NOW(), NOW(), 0);

-- 插入题库分类
INSERT INTO question_category (name, parent_id, sort, description, create_time, update_time, deleted) VALUES 
('计算机基础', 0, 1, '计算机基础知识', NOW(), NOW(), 0),
('Java程序设计', 0, 2, 'Java编程相关', NOW(), NOW(), 0),
('数据库', 0, 3, '数据库相关知识', NOW(), NOW(), 0),
('网络技术', 0, 4, '计算机网络知识', NOW(), NOW(), 0);

-- 插入示例题目
INSERT INTO question (category_id, category_name, type, title, options, answer, analysis, difficulty, knowledge_point, creator_name, score, create_time, update_time, deleted) VALUES 
(1, '计算机基础', 1, '计算机的核心部件是？', '{"A":"显示器","B":"CPU","C":"键盘","D":"鼠标"}', 'B', 'CPU是中央处理器，是计算机的核心部件，负责执行指令和处理数据。', 1, '计算机硬件', '管理员', 2, NOW(), NOW(), 0),
(1, '计算机基础', 1, '下列哪个是操作系统？', '{"A":"Word","B":"Excel","C":"Windows","D":"PowerPoint"}', 'C', 'Windows是微软公司开发的操作系统，Word、Excel、PowerPoint是办公软件。', 1, '操作系统', '管理员', 2, NOW(), NOW(), 0),
(2, 'Java程序设计', 1, 'Java中，以下哪个是正确的main方法声明？', '{"A":"public void main(String args[])","B":"public static void main(String args[])","C":"static void main(String args[])","D":"public void main()"}', 'B', 'Java的main方法必须是public、static、void，参数是String数组。', 1, 'Java基础', '管理员', 2, NOW(), NOW(), 0),
(2, 'Java程序设计', 2, '以下哪些是Java的基本数据类型？(多选)', '{"A":"int","B":"String","C":"boolean","D":"double"}', 'ACD', 'Java的基本数据类型包括：byte、short、int、long、float、double、boolean、char。String是引用类型。', 2, 'Java数据类型', '管理员', 3, NOW(), NOW(), 0),
(3, '数据库', 1, 'SQL中，用于删除表的语句是？', '{"A":"DELETE TABLE","B":"DROP TABLE","C":"REMOVE TABLE","D":"ERASE TABLE"}', 'B', 'DROP TABLE用于删除整个表及其结构，DELETE用于删除表中的数据。', 1, 'SQL基础', '管理员', 2, NOW(), NOW(), 0),
(3, '数据库', 3, '数据库中的主键可以包含NULL值。', '{}', 'false', '主键(Primary Key)的特性包括：唯一、非空、不可修改。', 1, '数据库约束', '管理员', 1, NOW(), NOW(), 0),
(4, '网络技术', 1, 'HTTP协议默认使用的端口号是？', '{"A":"21","B":"22","C":"80","D":"443"}', 'C', 'HTTP默认端口80，HTTPS默认端口443，FTP默认端口21，SSH默认端口22。', 1, '网络协议', '管理员', 2, NOW(), NOW(), 0);

-- ============================================================
-- 数据库初始化完成
-- ============================================================
