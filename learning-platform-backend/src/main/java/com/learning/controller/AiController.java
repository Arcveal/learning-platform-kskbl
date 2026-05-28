package com.learning.controller;

import com.learning.common.Result;
import com.learning.dto.AiChatRequest;
import com.learning.dto.AiGenerateQuestionRequest;
import com.learning.entity.AiConversation;
import com.learning.entity.AiMessage;
import com.learning.entity.Question;
import com.learning.service.AiService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI学习助手 Controller
 * 处理对话、题目解析、生成题目的请求
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    /** 获取用户的所有对话列表 */
    @GetMapping("/conversations")
    public Result<List<AiConversation>> getConversations() {
        Long userId = getCurrentUserId();
        return Result.success(aiService.getConversations(userId));
    }

    /** 获取某个对话的消息列表 */
    @GetMapping("/conversations/{id}/messages")
    public Result<List<AiMessage>> getMessages(@PathVariable Long id) {
        return Result.success(aiService.getMessages(id));
    }

    /** 创建新对话 */
    @PostMapping("/conversations")
    public Result<AiConversation> createConversation(@RequestParam(required = false, defaultValue = "新对话") String title) {
        Long userId = getCurrentUserId();
        return Result.success(aiService.createConversation(userId, title));
    }

    /** 删除对话 */
    @DeleteMapping("/conversations/{id}")
    public Result<?> deleteConversation(@PathVariable Long id) {
        aiService.deleteConversation(id);
        return Result.success("删除成功");
    }

    /** 发送消息并获取AI回复（核心对话接口） */
    @PostMapping("/chat")
    public Result<Map<String, Object>> chat(@Valid @RequestBody AiChatRequest request) {
        Long userId = getCurrentUserId();
        Map<String, Object> result = aiService.chat(userId, request);
        return Result.success(result);
    }

    /** AI题目解析（传入题库中的题目ID） */
    @PostMapping("/analyze/{questionId}")
    public Result<Map<String, Object>> analyzeQuestion(@PathVariable Long questionId) {
        Long userId = getCurrentUserId();
        Map<String, Object> result = aiService.analyzeQuestion(userId, questionId);
        return Result.success(result);
    }

    /** AI生成题目（自动入库） */
    @PostMapping("/generate-questions")
    public Result<List<Question>> generateQuestions(@Valid @RequestBody AiGenerateQuestionRequest request) {
        List<Question> questions = aiService.generateQuestions(request);
        return Result.success("AI已生成" + questions.size() + "道题目并入库", questions);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getPrincipal();
    }
}
