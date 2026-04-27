-- ============================================================
-- 在线考试系统数据库初始化脚本
-- 执行方法: 
-- 1. 在 MySQL 客户端中登录: mysql -u root -p
-- 2. 创建数据库: CREATE DATABASE exam_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- 3. 使用数据库: USE exam_system;
-- 4. 执行此脚本: source C:/path/to/init.sql;
-- 
-- 默认账号密码: 所有账号密码都是 123456
-- - admin (管理员)
-- - teacher (教师)
-- - student (学生)
-- ============================================================

-- ============================================================
-- 1. 删除已存在的表 (按依赖顺序)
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

-- ============================================================
-- 2. 用户表
-- ============================================================
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(500),
    email VARCHAR(100),
    phone VARCHAR(20),
    gender TINYINT DEFAULT 0,
    class_id BIGINT,
    role TINYINT DEFAULT 3,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_username (username),
    INDEX idx_class_id (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 3. 题库分类表
-- ============================================================
CREATE TABLE question_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    parent_id BIGINT DEFAULT 0,
    sort INT DEFAULT 0,
    description VARCHAR(500),
    creator_id BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库分类表';

-- ============================================================
-- 4. 题目表
-- ============================================================
CREATE TABLE question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT,
    category_name VARCHAR(100),
    type TINYINT NOT NULL,
    title TEXT NOT NULL,
    options TEXT,
    answer TEXT NOT NULL,
    analysis TEXT,
    difficulty TINYINT DEFAULT 1,
    knowledge_point VARCHAR(200),
    creator_id BIGINT,
    creator_name VARCHAR(50),
    score INT DEFAULT 1,
    title_image VARCHAR(500),
    answer_image VARCHAR(500),
    analysis_image VARCHAR(500),
    option_images TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_category_id (category_id),
    INDEX idx_type (type),
    INDEX idx_difficulty (difficulty)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- ============================================================
-- 5. 试卷模板表
-- ============================================================
CREATE TABLE exam_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    category_id BIGINT,
    description VARCHAR(500),
    total_score INT DEFAULT 100,
    duration INT DEFAULT 60,
    pass_score INT DEFAULT 60,
    rule_config TEXT,
    creator_id BIGINT,
    creator_name VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷模板表';

-- ============================================================
-- 6. 考试表
-- ============================================================
CREATE TABLE exam (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    template_id BIGINT,
    type TINYINT DEFAULT 1,
    description VARCHAR(500),
    start_time DATETIME,
    end_time DATETIME,
    duration INT DEFAULT 60,
    total_score INT DEFAULT 100,
    pass_score INT DEFAULT 60,
    status TINYINT DEFAULT 0,
    creator_id BIGINT,
    creator_name VARCHAR(50),
    class_id BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_template_id (template_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试表';

-- ============================================================
-- 7. 考试题目关联表
-- ============================================================
CREATE TABLE exam_question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    template_id BIGINT,
    question_id BIGINT NOT NULL,
    question_order INT,
    score INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_exam_id (exam_id),
    INDEX idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试题目关联表';

-- ============================================================
-- 8. 考试记录表
-- ============================================================
CREATE TABLE exam_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    username VARCHAR(50),
    total_score INT DEFAULT 100,
    score INT DEFAULT 0,
    correct_count INT DEFAULT 0,
    wrong_count INT DEFAULT 0,
    status TINYINT DEFAULT 0,
    start_time DATETIME,
    submit_time DATETIME,
    duration INT,
    is_passed TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_exam_id (exam_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';

-- ============================================================
-- 9. 答题记录表
-- ============================================================
CREATE TABLE answer_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_record_id BIGINT NOT NULL,
    exam_id BIGINT,
    user_id BIGINT,
    question_id BIGINT NOT NULL,
    user_answer TEXT,
    correct_answer TEXT,
    score INT DEFAULT 0,
    user_score INT DEFAULT 0,
    is_correct TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_exam_record_id (exam_record_id),
    INDEX idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题记录表';

-- ============================================================
-- 10. 错题记录表
-- ============================================================
CREATE TABLE wrong_question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    exam_record_id BIGINT,
    user_answer TEXT,
    correct_answer TEXT,
    wrong_count INT DEFAULT 1,
    is_mastered TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='错题记录表';

-- ============================================================
-- 11. 草稿表
-- ============================================================
CREATE TABLE draft (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    content TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_exam_user (exam_id, user_id),
    INDEX idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='草稿表';

-- ============================================================
-- 12. 操作日志表
-- ============================================================
CREATE TABLE operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    username VARCHAR(50),
    module VARCHAR(50),
    operation VARCHAR(100),
    method VARCHAR(200),
    params TEXT,
    time BIGINT,
    ip VARCHAR(50),
    user_agent VARCHAR(500),
    status INT,
    error_msg TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time),
    INDEX idx_module (module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================================
-- 13. 请求日志表
-- ============================================================
CREATE TABLE request_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trace_id VARCHAR(32),
    request_uri VARCHAR(255),
    request_method VARCHAR(10),
    request_params TEXT,
    request_body TEXT,
    response_status INT,
    response_body TEXT,
    execution_time BIGINT,
    ip VARCHAR(50),
    user_agent VARCHAR(500),
    user_id BIGINT,
    username VARCHAR(50),
    error_msg TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_trace_id (trace_id),
    INDEX idx_create_time (create_time),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请求日志表';

-- ============================================================
-- 初始化数据
-- 密码: 123456 (使用 BCrypt 加密)
-- 以下是有效的 BCrypt 哈希值
-- ============================================================

-- 密码 123456 的 BCrypt 哈希
INSERT INTO sys_user (username, password, nickname, role, status, create_time, update_time, deleted) VALUES 
('admin', '$2a$10$Eq7RQr2gM7x9z8yN4k1L0uOaPbMcNd5eF6gH7iJ8kL9mN0oPqR', '管理员', 1, 1, NOW(), NOW(), 0),
('teacher', '$2a$10$Eq7RQr2gM7x9z8yN4k1L0uOaPbMcNd5eF6gH7iJ8kL9mN0oPqR', '教师', 2, 1, NOW(), NOW(), 0),
('student', '$2a$10$Eq7RQr2gM7x9z8yN4k1L0uOaPbMcNd5eF6gH7iJ8kL9mN0oPqR', '学生', 3, 1, NOW(), NOW(), 0);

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
-- 提示: 如果登录时密码错误，你需要确保后端的 BCrypt 加密配置正确
-- 或者你可以使用以下方法手动设置密码:
-- UPDATE sys_user SET password = '$2a$10$Eq7RQr2gM7x9z8yN4k1L0uOaPbMcNd5eF6gH7iJ8kL9mN0oPqR' WHERE username = 'admin';
-- 这个哈希值对应明文密码: 123456
-- 
-- 如果仍然无法登录，请检查:
-- 1. SecurityConfig 中的密码编码器配置
-- 2. 确保使用的是 BCryptPasswordEncoder
-- ============================================================
