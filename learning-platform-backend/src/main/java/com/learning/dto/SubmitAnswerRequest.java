package com.learning.dto;

import java.util.List;

/**
 * 提交答案请求 DTO
 */
public class SubmitAnswerRequest {

    /** 试卷ID */
    private Long examPaperId;

    /** 每道题的答案 */
    private List<AnswerItem> answers;

    public Long getExamPaperId() { return examPaperId; }
    public void setExamPaperId(Long examPaperId) { this.examPaperId = examPaperId; }
    public List<AnswerItem> getAnswers() { return answers; }
    public void setAnswers(List<AnswerItem> answers) { this.answers = answers; }

    /** 单题答案 */
    public static class AnswerItem {
        private Long questionId;
        private String userAnswer;

        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }
        public String getUserAnswer() { return userAnswer; }
        public void setUserAnswer(String userAnswer) { this.userAnswer = userAnswer; }
    }
}
