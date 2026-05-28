package com.learning.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 答题记录实体
 * 记录用户每次答题的结果（客观题自动判分，主观题为NULL需人工）
 */
@Entity
@Table(name = "answer_record")
public class AnswerRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户ID */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** 试卷ID */
    @Column(name = "exam_paper_id", nullable = false)
    private Long examPaperId;

    /** 题目ID */
    @Column(name = "question_id", nullable = false)
    private Long questionId;

    /** 用户提交的答案 */
    @Column(name = "user_answer", columnDefinition = "TEXT")
    private String userAnswer;

    /** 是否正确（客观题自动判断，主观题为NULL） */
    @Column(name = "is_correct")
    private Boolean isCorrect;

    /** 该题得分 */
    @Column(name = "score_obtained")
    private Integer scoreObtained = 0;

    /** 答题时间 */
    @Column(name = "answered_at", nullable = false)
    private LocalDateTime answeredAt;

    @PrePersist
    protected void onCreate() {
        answeredAt = LocalDateTime.now();
    }

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getExamPaperId() { return examPaperId; }
    public void setExamPaperId(Long examPaperId) { this.examPaperId = examPaperId; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public String getUserAnswer() { return userAnswer; }
    public void setUserAnswer(String userAnswer) { this.userAnswer = userAnswer; }
    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }
    public Integer getScoreObtained() { return scoreObtained; }
    public void setScoreObtained(Integer scoreObtained) { this.scoreObtained = scoreObtained; }
    public LocalDateTime getAnsweredAt() { return answeredAt; }
    public void setAnsweredAt(LocalDateTime answeredAt) { this.answeredAt = answeredAt; }
}
