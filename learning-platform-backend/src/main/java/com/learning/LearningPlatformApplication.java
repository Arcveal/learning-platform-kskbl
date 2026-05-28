package com.learning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 学习综合平台 - Spring Boot 启动类
 *
 * 功能模块：
 * 1. 用户认证（注册/登录/JWT）
 * 2. 题库管理（增删改查/筛选/分页）
 * 3. 智能组卷（手动组卷/自动组卷/在线答题/错题本）
 * 4. AI学习助手（对话/题目解析/生成题目）
 * 5. 二手交易（商品发布/浏览/下单/模拟交易）
 */
@SpringBootApplication
public class LearningPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(LearningPlatformApplication.class, args);
        System.out.println("========================================");
        System.out.println("  学习综合平台启动成功！");
        System.out.println("  后端地址: http://localhost:8080");
        System.out.println("========================================");
    }
}
