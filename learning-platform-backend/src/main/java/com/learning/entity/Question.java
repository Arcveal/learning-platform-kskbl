package com.learning.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 题目实体
 * 支持4种题型：单选（SINGLE）、多选（MULTI）、填空（FILL）、主观题（SUBJECTIVE）
 */
@Entity
@Table(name = "question")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 所属科目：数学/语文/英语/计算机等 */
    @Column(nullable = false, length = 50)
    private String subject;

    /**
     * 题型：
     * SINGLE - 单选 | MULTI - 多选 | FILL - 填空 | SUBJECTIVE - 主观题
     */
    @Column(nullable = false, length = 20)
    private String type;

    /** 题干 */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String title;

    /** 选项（JSON数组格式，仅单选/多选题使用，填空题和主观题为NULL） */
    @Column(columnDefinition = "TEXT")
    private String options;

    /** 答案 */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;

    /** 解析 */
    @Column(columnDefinition = "TEXT")
    private String analysis;

    /** 难度：EASY-简单 / MEDIUM-中等 / HARD-困难 */
    @Column(nullable = false, length = 10)
    private String difficulty = "MEDIUM";

    /** 标签，逗号分隔（如：函数,基础） */
    @Column(length = 255)
    private String tags;

    /** 创建者ID（AI生成的题目此字段为NULL） */
    @Column(name = "creator_id")
    private Long creatorId;

    /** 创建时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public String getAnalysis() { return analysis; }
    public void setAnalysis(String analysis) { this.analysis = analysis; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
