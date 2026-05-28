-- ============================================
-- 学习综合平台 - 数据库初始化脚本
-- MySQL 8.0.45
-- ============================================

-- 创建数据库（如不存在）
CREATE DATABASE IF NOT EXISTS learning_platform
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE learning_platform;

-- ============================================
-- 1. 用户表
-- ============================================
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名（学号）',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `role` VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT '角色：STUDENT',
    `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- 2. 题目表
-- ============================================
CREATE TABLE IF NOT EXISTS `question` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '题目ID',
    `subject` VARCHAR(50) NOT NULL COMMENT '科目：数学/语文/英语/计算机等',
    `type` VARCHAR(20) NOT NULL COMMENT '题型：SINGLE单选/MULTI多选/FILL填空/SUBJECTIVE主观题',
    `title` TEXT NOT NULL COMMENT '题干',
    `options` TEXT DEFAULT NULL COMMENT '选项（JSON数组，单选多选用）',
    `answer` TEXT NOT NULL COMMENT '答案',
    `analysis` TEXT DEFAULT NULL COMMENT '解析',
    `difficulty` VARCHAR(10) NOT NULL DEFAULT 'MEDIUM' COMMENT '难度：EASY简单/MEDIUM中等/HARD困难',
    `tags` VARCHAR(255) DEFAULT NULL COMMENT '标签，逗号分隔',
    `creator_id` BIGINT DEFAULT NULL COMMENT '创建者ID（AI生成时为NULL）',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_subject` (`subject`),
    INDEX `idx_type` (`type`),
    INDEX `idx_difficulty` (`difficulty`),
    INDEX `idx_subject_type_diff` (`subject`, `type`, `difficulty`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='题目表';

-- ============================================
-- 3. 试卷表
-- ============================================
CREATE TABLE IF NOT EXISTS `exam_paper` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '试卷ID',
    `title` VARCHAR(200) NOT NULL COMMENT '试卷标题',
    `subject` VARCHAR(50) NOT NULL COMMENT '科目',
    `total_score` INT NOT NULL DEFAULT 100 COMMENT '总分',
    `duration` INT NOT NULL DEFAULT 60 COMMENT '考试时长（分钟）',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '试卷描述',
    `creator_id` BIGINT NOT NULL COMMENT '创建者ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_creator` (`creator_id`),
    INDEX `idx_subject` (`subject`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='试卷表';

-- ============================================
-- 4. 试卷-题目关联表
-- ============================================
CREATE TABLE IF NOT EXISTS `exam_question` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
    `exam_paper_id` BIGINT NOT NULL COMMENT '试卷ID',
    `question_id` BIGINT NOT NULL COMMENT '题目ID',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
    `score` INT NOT NULL DEFAULT 5 COMMENT '该题分值',
    INDEX `idx_exam_paper` (`exam_paper_id`),
    INDEX `idx_question` (`question_id`),
    CONSTRAINT `fk_exam_question_paper` FOREIGN KEY (`exam_paper_id`) REFERENCES `exam_paper`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_exam_question_question` FOREIGN KEY (`question_id`) REFERENCES `question`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='试卷题目关联表';

-- ============================================
-- 5. 答题记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `answer_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `exam_paper_id` BIGINT NOT NULL COMMENT '试卷ID',
    `question_id` BIGINT NOT NULL COMMENT '题目ID',
    `user_answer` TEXT DEFAULT NULL COMMENT '用户答案',
    `is_correct` TINYINT(1) DEFAULT NULL COMMENT '是否正确（客观题自动判分，主观题为NULL）',
    `score_obtained` INT DEFAULT 0 COMMENT '得分',
    `answered_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '答题时间',
    INDEX `idx_user_exam` (`user_id`, `exam_paper_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='答题记录表';

-- ============================================
-- 6. 错题本
-- ============================================
CREATE TABLE IF NOT EXISTS `wrong_question` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '错题ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `question_id` BIGINT NOT NULL COMMENT '题目ID',
    `user_answer` TEXT DEFAULT NULL COMMENT '用户错误答案',
    `wrong_count` INT NOT NULL DEFAULT 1 COMMENT '错误次数',
    `last_wrong_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最近错误时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '首次加入时间',
    INDEX `idx_user` (`user_id`),
    UNIQUE KEY `uk_user_question` (`user_id`, `question_id`),
    CONSTRAINT `fk_wrong_question_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_wrong_question_question` FOREIGN KEY (`question_id`) REFERENCES `question`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='错题本';

-- ============================================
-- 7. AI对话会话表
-- ============================================
CREATE TABLE IF NOT EXISTS `ai_conversation` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会话ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(200) NOT NULL DEFAULT '新对话' COMMENT '对话标题',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user` (`user_id`),
    CONSTRAINT `fk_conversation_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI对话会话表';

-- ============================================
-- 8. AI消息表
-- ============================================
CREATE TABLE IF NOT EXISTS `ai_message` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '消息ID',
    `conversation_id` BIGINT NOT NULL COMMENT '会话ID',
    `role` VARCHAR(20) NOT NULL COMMENT '角色：USER用户/AI助手',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    INDEX `idx_conversation` (`conversation_id`),
    CONSTRAINT `fk_message_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `ai_conversation`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI消息表';

-- ============================================
-- 9. 商品表（二手交易）
-- ============================================
CREATE TABLE IF NOT EXISTS `product` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '商品ID',
    `title` VARCHAR(200) NOT NULL COMMENT '商品标题',
    `description` TEXT DEFAULT NULL COMMENT '商品描述',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
    `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    `category` VARCHAR(50) NOT NULL COMMENT '分类：TEXTBOOK教材/NOTES笔记/EXERCISE习题/OTHER其他',
    `images` TEXT DEFAULT NULL COMMENT '图片URL列表（JSON数组，1~3张）',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ON_SALE' COMMENT '状态：ON_SALE在售/OFF_SHELF下架/SOLD已售',
    `contact` VARCHAR(100) DEFAULT NULL COMMENT '联系方式（QQ/微信/手机）',
    `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_category` (`category`),
    INDEX `idx_seller` (`seller_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_price` (`price`),
    CONSTRAINT `fk_product_seller` FOREIGN KEY (`seller_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- ============================================
-- 10. 订单表
-- ============================================
CREATE TABLE IF NOT EXISTS `order_info` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL UNIQUE COMMENT '订单编号',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
    `product_title` VARCHAR(200) NOT NULL COMMENT '商品标题（冗余，防止商品被删）',
    `product_image` VARCHAR(500) DEFAULT NULL COMMENT '商品主图（冗余）',
    `price` DECIMAL(10,2) NOT NULL COMMENT '成交价格',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待付款/PAID已付款/SHIPPED待收货/COMPLETED已完成/CANCELLED已取消',
    `contact` VARCHAR(100) DEFAULT NULL COMMENT '卖家联系方式',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '买家备注',
    `paid_at` DATETIME DEFAULT NULL COMMENT '付款时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_buyer` (`buyer_id`),
    INDEX `idx_seller` (`seller_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_order_no` (`order_no`),
    CONSTRAINT `fk_order_buyer` FOREIGN KEY (`buyer_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_order_seller` FOREIGN KEY (`seller_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- ============================================
-- 初始数据由 Spring Boot DataInitializer 自动创建
-- 启动应用后会自动初始化测试账号(admin/zhangsan，密码123456)和10道示例题目
-- ============================================
