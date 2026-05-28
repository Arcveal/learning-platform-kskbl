package com.learning.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * AI生成题目请求 DTO
 */
public class AiGenerateQuestionRequest {

    /** 科目 */
    @NotBlank(message = "科目不能为空")
    private String subject;

    /** 题型 */
    @NotBlank(message = "题型不能为空")
    private String type;

    /** 生成数量 */
    @NotNull(message = "数量不能为空")
    private Integer count;

    /** 难度 */
    @NotBlank(message = "难度不能为空")
    private String difficulty;

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
}
