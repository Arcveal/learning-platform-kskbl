package com.learning.controller;

import com.learning.common.PageResult;
import com.learning.common.Result;
import com.learning.entity.Question;
import com.learning.service.QuestionService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 题库管理 Controller
 * 处理题目的增删改查、筛选、分页
 */
@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    /** 新增单道题目 */
    @PostMapping
    public Result<Question> addQuestion(@RequestBody Question question) {
        // 创建者ID从当前登录用户获取，这里允许前端传入或服务端设null（AI生成的）
        return Result.success("添加成功", questionService.addQuestion(question));
    }

    /** 批量新增题目 */
    @PostMapping("/batch")
    public Result<List<Question>> addQuestions(@RequestBody List<Question> questions) {
        return Result.success("批量添加成功", questionService.addQuestions(questions));
    }

    /** 修改题目 */
    @PutMapping("/{id}")
    public Result<Question> updateQuestion(@PathVariable Long id, @RequestBody Question question) {
        return Result.success("修改成功", questionService.updateQuestion(id, question));
    }

    /** 删除题目 */
    @DeleteMapping("/{id}")
    public Result<?> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success("删除成功");
    }

    /** 获取题目详情 */
    @GetMapping("/{id}")
    public Result<Question> getQuestion(@PathVariable Long id) {
        return Result.success(questionService.getQuestionById(id));
    }

    /** 多条件筛选 + 分页查询 */
    @GetMapping
    public Result<PageResult<Question>> queryQuestions(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Question> pageResult = questionService.queryQuestions(
                subject, type, difficulty, keyword, page, size);

        PageResult<Question> result = new PageResult<>(
                pageResult.getContent(),
                pageResult.getTotalElements(),
                pageResult.getNumber(),
                pageResult.getSize()
        );
        return Result.success(result);
    }
}
