package com.learning.controller;

import com.learning.common.PageResult;
import com.learning.common.Result;
import com.learning.dto.AutoExamRequest;
import com.learning.dto.SubmitAnswerRequest;
import com.learning.entity.*;
import com.learning.service.ExamService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 试卷与答题 Controller
 * 处理组卷、答题、错题本
 */
@RestController
@RequestMapping("/api/exam")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    /** 手动组卷（从题库勾选题目） */
    @PostMapping("/manual")
    public Result<ExamPaper> createManualExam(
            @RequestParam String title,
            @RequestParam String subject,
            @RequestParam(required = false, defaultValue = "60") Integer duration,
            @RequestParam List<Long> questionIds,
            @RequestParam List<Integer> scores) {
        Long userId = getCurrentUserId();

        if (questionIds.size() != scores.size()) {
            return Result.error("题目数量和分值数量不匹配");
        }

        ExamPaper paper = examService.createManualExam(title, subject, duration, questionIds, scores, userId);
        return Result.success("试卷创建成功", paper);
    }

    /** 自动组卷 */
    @PostMapping("/auto")
    public Result<ExamPaper> createAutoExam(@Valid @RequestBody AutoExamRequest request) {
        Long userId = getCurrentUserId();
        ExamPaper paper = examService.createAutoExam(request, userId);
        return Result.success("自动组卷成功", paper);
    }

    /** 获取试卷详情（含题目列表） */
    @GetMapping("/paper/{id}")
    public Result<ExamPaper> getExamPaper(@PathVariable Long id) {
        return Result.success(examService.getExamPaperDetail(id));
    }

    /** 分页查询试卷列表 */
    @GetMapping("/papers")
    public Result<PageResult<ExamPaper>> getExamPapers(
            @RequestParam(required = false) String subject,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<ExamPaper> pageResult = examService.getExamPapers(subject, page, size);
        PageResult<ExamPaper> result = new PageResult<>(
                pageResult.getContent(), pageResult.getTotalElements(),
                pageResult.getNumber(), pageResult.getSize());
        return Result.success(result);
    }

    /** 提交答案 */
    @PostMapping("/submit")
    public Result<Map<String, Object>> submitAnswers(@RequestBody SubmitAnswerRequest request) {
        Long userId = getCurrentUserId();
        Map<String, Object> result = examService.submitAnswers(userId, request);
        return Result.success("提交成功", result);
    }

    /** 获取错题本 */
    @GetMapping("/wrong-questions")
    public Result<PageResult<WrongQuestion>> getWrongQuestions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = getCurrentUserId();
        Page<WrongQuestion> pageResult = examService.getWrongQuestions(userId, page, size);
        PageResult<WrongQuestion> result = new PageResult<>(
                pageResult.getContent(), pageResult.getTotalElements(),
                pageResult.getNumber(), pageResult.getSize());
        return Result.success(result);
    }

    /** 从错题本中移除（做对了） */
    @DeleteMapping("/wrong-questions/{questionId}")
    public Result<?> removeWrongQuestion(@PathVariable Long questionId) {
        Long userId = getCurrentUserId();
        examService.removeWrongQuestion(userId, questionId);
        return Result.success("已从错题本移除");
    }

    /** 获取答题记录 */
    @GetMapping("/records")
    public Result<List<AnswerRecord>> getAnswerRecords() {
        Long userId = getCurrentUserId();
        return Result.success(examService.getAnswerRecords(userId));
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getPrincipal();
    }
}
