package com.learning.entity;

import jakarta.persistence.*;

/**
 * 试卷与题目关联实体（多对多中间表）
 */
@Entity
@Table(name = "exam_question")
public class ExamQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 试卷ID */
    @Column(name = "exam_paper_id", nullable = false)
    private Long examPaperId;

    /** 题目ID */
    @Column(name = "question_id", nullable = false)
    private Long questionId;

    /** 排序序号 */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    /** 该题分值 */
    @Column(nullable = false)
    private Integer score = 5;

    public ExamQuestion() {}

    public ExamQuestion(Long examPaperId, Long questionId, Integer sortOrder, Integer score) {
        this.examPaperId = examPaperId;
        this.questionId = questionId;
        this.sortOrder = sortOrder;
        this.score = score;
    }

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getExamPaperId() { return examPaperId; }
    public void setExamPaperId(Long examPaperId) { this.examPaperId = examPaperId; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
}
