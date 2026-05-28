package com.learning.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 错题本实体
 * 记录用户做错的题目，user_id + question_id 唯一
 */
@Entity
@Table(name = "wrong_question", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "question_id"})
})
public class WrongQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户ID */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** 题目ID */
    @Column(name = "question_id", nullable = false)
    private Long questionId;

    /** 错误答案 */
    @Column(name = "user_answer", columnDefinition = "TEXT")
    private String userAnswer;

    /** 错误次数（再次做错时累加） */
    @Column(name = "wrong_count", nullable = false)
    private Integer wrongCount = 1;

    /** 最近错误时间 */
    @Column(name = "last_wrong_at", nullable = false)
    private LocalDateTime lastWrongAt;

    /** 首次加入时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ==================== 关联属性 ====================

    /** 关联的完整题目信息（非持久化） */
    @Transient
    private Question question;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        lastWrongAt = now;
    }

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public String getUserAnswer() { return userAnswer; }
    public void setUserAnswer(String userAnswer) { this.userAnswer = userAnswer; }
    public Integer getWrongCount() { return wrongCount; }
    public void setWrongCount(Integer wrongCount) { this.wrongCount = wrongCount; }
    public LocalDateTime getLastWrongAt() { return lastWrongAt; }
    public void setLastWrongAt(LocalDateTime lastWrongAt) { this.lastWrongAt = lastWrongAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }
}
