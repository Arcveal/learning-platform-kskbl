package com.learning.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.common.BusinessException;
import com.learning.dto.AiChatRequest;
import com.learning.dto.AiGenerateQuestionRequest;
import com.learning.entity.AiConversation;
import com.learning.entity.AiMessage;
import com.learning.entity.Question;
import com.learning.repository.AiConversationRepository;
import com.learning.repository.AiMessageRepository;
import com.learning.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * AI学习助手服务
 *
 * 功能：
 * 1. 学习问答（上下文对话）
 * 2. 题目解析（输入题目，AI生成详细解析）
 * 3. 生成题目（AI生成题目并自动入库）
 *
 * 对接方式：通过 HTTP 调用大模型 API（Ollama / OpenAI兼容接口）
 * 在 application.yml 中配置 ai.api.* 参数即可
 */
@Service
public class AiService {

    private final AiConversationRepository conversationRepository;
    private final AiMessageRepository messageRepository;
    private final QuestionRepository questionRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${ai.api.url:http://localhost:11434/api/chat}")
    private String apiUrl;

    @Value("${ai.api.key:}")
    private String apiKey;

    @Value("${ai.api.model:qwen2.5:7b}")
    private String model;

    @Value("${ai.api.enabled:false}")
    private boolean aiEnabled;

    public AiService(AiConversationRepository conversationRepository,
                     AiMessageRepository messageRepository,
                     QuestionRepository questionRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.questionRepository = questionRepository;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    // ==================== 对话管理 ====================

    /** 获取用户的所有对话列表 */
    public List<AiConversation> getConversations(Long userId) {
        return conversationRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    /** 获取某个对话的所有消息 */
    public List<AiMessage> getMessages(Long conversationId) {
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
    }

    /** 创建新对话 */
    public AiConversation createConversation(Long userId, String title) {
        AiConversation conv = new AiConversation();
        conv.setUserId(userId);
        conv.setTitle(title != null ? title : "新对话");
        return conversationRepository.save(conv);
    }

    /** 删除对话 */
    @Transactional
    public void deleteConversation(Long conversationId) {
        conversationRepository.deleteById(conversationId);
    }

    // ==================== AI 对话 ====================

    /**
     * 发送消息给AI并获取回复
     * 如果未传 conversationId 则自动创建新对话
     */
    @Transactional
    public Map<String, Object> chat(Long userId, AiChatRequest request) {
        // 获取或创建对话
        AiConversation conversation;
        if (request.getConversationId() != null) {
            conversation = conversationRepository.findById(request.getConversationId())
                    .orElseThrow(() -> new BusinessException("对话不存在"));
        } else {
            // 自动创建新对话，用消息前20字作为标题
            String title = request.getMessage().length() > 20
                    ? request.getMessage().substring(0, 20) + "..." : request.getMessage();
            conversation = createConversation(userId, title);
        }

        // 保存用户消息
        AiMessage userMessage = new AiMessage();
        userMessage.setConversationId(conversation.getId());
        userMessage.setRole("USER");
        userMessage.setContent(request.getMessage());
        messageRepository.save(userMessage);

        // 调用AI获取回复
        String aiReply;
        if (aiEnabled) {
            aiReply = callAiApi(conversation.getId());
        } else {
            // AI未启用时，返回模拟回复
            aiReply = generateMockReply(request.getMessage());
        }

        // 保存AI回复
        AiMessage aiMessage = new AiMessage();
        aiMessage.setConversationId(conversation.getId());
        aiMessage.setRole("AI");
        aiMessage.setContent(aiReply);
        messageRepository.save(aiMessage);

        // 更新对话时间
        conversation.setUpdatedAt(java.time.LocalDateTime.now());
        conversationRepository.save(conversation);

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("conversationId", conversation.getId());
        result.put("userMessage", userMessage);
        result.put("aiMessage", aiMessage);
        return result;
    }

    /**
     * 调用大模型API
     * 使用 Ollama 的 /api/chat 格式（兼容 OpenAI 格式的也可以调整）
     */
    private String callAiApi(Long conversationId) {
        try {
            // 获取历史消息（用于上下文）
            List<AiMessage> history = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);

            // 构建消息列表
            List<Map<String, String>> messages = new ArrayList<>();
            // 系统提示
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一个学习助手，请用中文回答学生的学习问题。回答要详细、有条理，"
                    + "包含知识点讲解和解题步骤。如果是数学题，请展示推导过程。");
            messages.add(systemMsg);

            for (AiMessage msg : history) {
                Map<String, String> m = new HashMap<>();
                m.put("role", msg.getRole().equalsIgnoreCase("USER") ? "user" : "assistant");
                m.put("content", msg.getContent());
                messages.add(m);
            }

            // 构建请求体（Ollama格式）
            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("stream", false);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (apiKey != null && !apiKey.isEmpty() && !"your-api-key-here".equals(apiKey)) {
                headers.set("Authorization", "Bearer " + apiKey);
            }

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            // 发送请求
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);

            // 解析响应
            JsonNode root = objectMapper.readTree(response.getBody());
            // Ollama格式: {"message": {"content": "..."}}
            return root.path("message").path("content").asText("AI暂时无法回复，请稍后再试。");

        } catch (Exception e) {
            return "【AI服务异常】" + e.getMessage() + "\n\n请检查AI服务是否已启动，或在配置中关闭AI功能。";
        }
    }

    /** AI未启用时的模拟回复 */
    private String generateMockReply(String userMessage) {
        if (userMessage.contains("题目") || userMessage.contains("解析")) {
            return "【模拟AI回复·题目解析模式】\n\n"
                    + "收到你的题目解析请求。当AI功能启用后，我将为你：\n"
                    + "1. 详细解析题干要点\n"
                    + "2. 逐步推导解题过程\n"
                    + "3. 总结涉及的知识点\n"
                    + "4. 拓展相关题型\n\n"
                    + "请在 application.yml 中配置 ai.api.url 和 ai.api.key，"
                    + "并将 ai.api.enabled 设为 true 来启用AI功能。";
        }
        return "【模拟AI回复·学习问答模式】\n\n"
                + "你好！我是学习助手。当前AI功能尚未启用，这是一条模拟回复。\n\n"
                + "要启用真实AI对话，请：\n"
                + "1. 确保大模型API服务已启动（如Ollama）\n"
                + "2. 在 application.yml 中配置正确的 api.url 和 api.key\n"
                + "3. 将 ai.api.enabled 设为 true\n\n"
                + "支持的功能：学习问答 | 题目解析 | 生成题目 | 知识点讲解";
    }

    // ==================== 题目解析 ====================

    /**
     * 对指定题目生成AI解析
     * @param questionId 题库中的题目ID
     */
    @Transactional
    public Map<String, Object> analyzeQuestion(Long userId, Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new BusinessException("题目不存在"));

        // 构建提示词
        StringBuilder prompt = new StringBuilder();
        prompt.append("请对以下题目进行详细解析，包括：\n");
        prompt.append("1. 考点分析\n2. 解题步骤\n3. 详细推导\n4. 知识点拓展\n\n");
        prompt.append("科目：").append(question.getSubject()).append("\n");
        prompt.append("题型：").append(getTypeName(question.getType())).append("\n");
        prompt.append("题干：").append(question.getTitle()).append("\n");
        if (question.getOptions() != null) {
            prompt.append("选项：").append(question.getOptions()).append("\n");
        }
        prompt.append("答案：").append(question.getAnswer()).append("\n");

        // 创建新对话
        AiConversation conv = createConversation(userId, "题目解析: " + question.getTitle().substring(0, Math.min(20, question.getTitle().length())));

        // 保存用户消息
        AiMessage userMsg = new AiMessage();
        userMsg.setConversationId(conv.getId());
        userMsg.setRole("USER");
        userMsg.setContent(prompt.toString());
        messageRepository.save(userMsg);

        // 获取AI回复
        String reply = aiEnabled ? callAiApi(conv.getId()) : generateMockReply("题目解析");

        AiMessage aiMsg = new AiMessage();
        aiMsg.setConversationId(conv.getId());
        aiMsg.setRole("AI");
        aiMsg.setContent(reply);
        messageRepository.save(aiMsg);

        Map<String, Object> result = new HashMap<>();
        result.put("conversationId", conv.getId());
        result.put("aiMessage", aiMsg);
        return result;
    }

    // ==================== AI生成题目 ====================

    /**
     * AI根据科目、题型、数量、难度生成题目并自动入库
     */
    @Transactional
    public List<Question> generateQuestions(AiGenerateQuestionRequest request) {
        if (!aiEnabled) {
            throw new BusinessException("AI功能未启用，请先配置AI接口");
        }

        // 构建提示词
        StringBuilder prompt = new StringBuilder();
        prompt.append("请生成").append(request.getCount()).append("道")
                .append(getTypeName(request.getType())).append("题，")
                .append("科目：").append(request.getSubject()).append("，")
                .append("难度：").append(getDifficultyName(request.getDifficulty())).append("。\n\n");
        prompt.append("请严格按以下JSON格式返回（只返回JSON数组，不要其他文字）：\n");
        prompt.append("[\n  {\n");
        prompt.append("    \"title\": \"题干\",\n");
        prompt.append("    \"options\": [\"A选项\",\"B选项\",\"C选项\",\"D选项\"],\n");
        prompt.append("    \"answer\": \"正确答案\",\n");
        prompt.append("    \"analysis\": \"详细解析\"\n");
        prompt.append("  }\n]");

        try {
            // 创建临时对话并调用AI
            AiConversation conv = new AiConversation();
            conv.setUserId(1L); // 系统用户
            conv.setTitle("生成题目 - " + request.getSubject());
            conv = conversationRepository.save(conv);

            AiMessage userMsg = new AiMessage();
            userMsg.setConversationId(conv.getId());
            userMsg.setRole("USER");
            userMsg.setContent(prompt.toString());
            messageRepository.save(userMsg);

            String aiResponse = callAiApi(conv.getId());

            // 解析AI返回的JSON
            String json = extractJson(aiResponse);
            JsonNode questionsNode = objectMapper.readTree(json);

            List<Question> generatedQuestions = new ArrayList<>();
            for (JsonNode node : questionsNode) {
                Question q = new Question();
                q.setSubject(request.getSubject());
                q.setType(request.getType());
                q.setDifficulty(request.getDifficulty());
                q.setTitle(node.path("title").asText());
                if (node.has("options") && !node.path("options").isNull()) {
                    q.setOptions(node.path("options").toString());
                }
                q.setAnswer(node.path("answer").asText());
                q.setAnalysis(node.path("analysis").asText(""));
                q.setCreatorId(null); // AI生成的题目
                generatedQuestions.add(q);
            }

            // 批量保存
            return questionRepository.saveAll(generatedQuestions);

        } catch (Exception e) {
            throw new BusinessException("AI生成题目失败: " + e.getMessage());
        }
    }

    /** 从AI回复中提取JSON部分 */
    private String extractJson(String text) {
        int start = text.indexOf('[');
        int end = text.lastIndexOf(']');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }

    // ==================== 工具方法 ====================

    private String getTypeName(String type) {
        return switch (type) {
            case "SINGLE" -> "单选题";
            case "MULTI" -> "多选题";
            case "FILL" -> "填空题";
            case "SUBJECTIVE" -> "主观题";
            default -> type;
        };
    }

    private String getDifficultyName(String difficulty) {
        return switch (difficulty) {
            case "EASY" -> "简单";
            case "MEDIUM" -> "中等";
            case "HARD" -> "困难";
            default -> difficulty;
        };
    }
}
