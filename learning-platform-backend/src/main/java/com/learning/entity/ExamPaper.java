package com.learning.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 试卷实体
 */
@Entity
@Table(name = "exam_paper")
public class ExamPaper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 试卷标题 */
    @Column(nullable = false, length = 200)
    private String title;

    /** 科目 */
    @Column(nullable = false, length = 50)
    private String subject;

    /** 总分 */
    @Column(name = "total_score", nullable = false)
    private Integer totalScore = 100;

    /** 考试时长（分钟） */
    @Column(nullable = false)
    private Integer duration = 60;

    /** 试卷描述 */
    @Column(length = 500)
    private String description;

    /** 创建者ID */
    @Column(name = "creator_id", nullable = false)
    private Long creatorId;

    /** 创建时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ==================== 关联属性（非持久化时使用） ====================

    /** 试卷包含的题目列表（通过ExamQuestion关联） */
    @Transient
    private List<Question> questions;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }
}
