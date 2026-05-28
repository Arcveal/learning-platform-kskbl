package com.learning.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 自动组卷请求 DTO
 */
public class AutoExamRequest {

    @NotBlank(message = "科目不能为空")
    private String subject;

    @NotBlank(message = "试卷标题不能为空")
    private String title;

    /** 考试时长（分钟） */
    @NotNull(message = "时长不能为空")
    private Integer duration;

    /** 试卷描述（可选） */
    private String description;

    /** 单选题数量 */
    private Integer singleCount = 0;

    /** 单选题每题分值 */
    private Integer singleScore = 5;

    /** 多选题数量 */
    private Integer multiCount = 0;

    /** 多选题每题分值 */
    private Integer multiScore = 5;

    /** 填空题数量 */
    private Integer fillCount = 0;

    /** 填空题每题分值 */
    private Integer fillScore = 5;

    /** 主观题数量 */
    private Integer subjectiveCount = 0;

    /** 主观题每题分值 */
    private Integer subjectiveScore = 10;

    /** 难度分布比例：简单% */
    private Integer easyRatio = 30;

    /** 难度分布比例：中等% */
    private Integer mediumRatio = 50;

    /** 难度分布比例：困难% */
    private Integer hardRatio = 20;

    // ==================== Getter/Setter ====================

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getSingleCount() { return singleCount; }
    public void setSingleCount(Integer singleCount) { this.singleCount = singleCount; }
    public Integer getSingleScore() { return singleScore; }
    public void setSingleScore(Integer singleScore) { this.singleScore = singleScore; }
    public Integer getMultiCount() { return multiCount; }
    public void setMultiCount(Integer multiCount) { this.multiCount = multiCount; }
    public Integer getMultiScore() { return multiScore; }
    public void setMultiScore(Integer multiScore) { this.multiScore = multiScore; }
    public Integer getFillCount() { return fillCount; }
    public void setFillCount(Integer fillCount) { this.fillCount = fillCount; }
    public Integer getFillScore() { return fillScore; }
    public void setFillScore(Integer fillScore) { this.fillScore = fillScore; }
    public Integer getSubjectiveCount() { return subjectiveCount; }
    public void setSubjectiveCount(Integer subjectiveCount) { this.subjectiveCount = subjectiveCount; }
    public Integer getSubjectiveScore() { return subjectiveScore; }
    public void setSubjectiveScore(Integer subjectiveScore) { this.subjectiveScore = subjectiveScore; }
    public Integer getEasyRatio() { return easyRatio; }
    public void setEasyRatio(Integer easyRatio) { this.easyRatio = easyRatio; }
    public Integer getMediumRatio() { return mediumRatio; }
    public void setMediumRatio(Integer mediumRatio) { this.mediumRatio = mediumRatio; }
    public Integer getHardRatio() { return hardRatio; }
    public void setHardRatio(Integer hardRatio) { this.hardRatio = hardRatio; }
}
