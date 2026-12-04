CREATE DATABASE IF NOT EXISTS review_db DEFAULT CHARACTER SET utf8mb4;
USE review_db;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    role VARCHAR(20) DEFAULT 'user',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
    );

-- 文档表
CREATE TABLE IF NOT EXISTS documents (
                                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                         title VARCHAR(200),
    file_path VARCHAR(500),
    file_name VARCHAR(200),
    upload_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    question_count INT DEFAULT 0,
    user_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
    );

-- 题目表
CREATE TABLE IF NOT EXISTS questions (
                                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                         doc_id BIGINT,
                                         section VARCHAR(50),
    type VARCHAR(20) DEFAULT 'single_choice',
    content TEXT NOT NULL,
    options JSON,
    answer VARCHAR(50),
    analysis TEXT,
    knowledge_point VARCHAR(100),
    difficulty INT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (doc_id) REFERENCES documents(id) ON DELETE CASCADE
    );

-- 练习会话表
CREATE TABLE IF NOT EXISTS practice_sessions (
                                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                                 user_id BIGINT NOT NULL,
                                                 start_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                                                 end_time DATETIME,
                                                 total_count INT DEFAULT 0,
                                                 correct_count INT DEFAULT 0,
                                                 status VARCHAR(20) DEFAULT 'ongoing',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    );

-- 练习明细表
CREATE TABLE IF NOT EXISTS practice_details (
                                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                                session_id BIGINT NOT NULL,
                                                question_id BIGINT NOT NULL,
                                                user_answer VARCHAR(500),
    is_correct BOOLEAN,
    ai_score DECIMAL(5,2),
    ai_comment TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (session_id) REFERENCES practice_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
    );

-- 插入默认管理员
INSERT INTO users (username, password, email, role)
VALUES ('admin', '$2a$10$SEoQ6Z.xfnzozIoZNdeKA.idOzPbh37XqYQL76mAZoq.HarVT3s7G.', 'admin@review.com', 'admin');
-- 密码: 123456 (BCrypt加密)