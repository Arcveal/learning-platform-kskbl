package com.learning.service;

import com.learning.common.BusinessException;
import com.learning.dto.AutoExamRequest;
import com.learning.dto.SubmitAnswerRequest;
import com.learning.entity.*;
import com.learning.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 试卷服务
 * 负责试卷的创建（手动组卷+自动组卷）、在线答题、成绩统计、错题收集
 */
@Service
public class ExamService {

    private final ExamPaperRepository examPaperRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRecordRepository answerRecordRepository;
    private final WrongQuestionRepository wrongQuestionRepository;

    public ExamService(ExamPaperRepository examPaperRepository,
                       ExamQuestionRepository examQuestionRepository,
                       QuestionRepository questionRepository,
                       AnswerRecordRepository answerRecordRepository,
                       WrongQuestionRepository wrongQuestionRepository) {
        this.examPaperRepository = examPaperRepository;
        this.examQuestionRepository = examQuestionRepository;
        this.questionRepository = questionRepository;
        this.answerRecordRepository = answerRecordRepository;
        this.wrongQuestionRepository = wrongQuestionRepository;
    }

    // ==================== 手动组卷 ====================

    /**
     * 手动组卷：从题库中勾选题目创建试卷
     *
     * @param title 试卷标题
     * @param subject 科目
     * @param duration 时长（分钟）
     * @param questionIds 题目ID列表
     * @param scores 每题分值列表（与questionIds一一对应）
     * @param creatorId 创建者ID
     */
    @Transactional
    public ExamPaper createManualExam(String title, String subject, Integer duration,
                                       List<Long> questionIds, List<Integer> scores,
                                       Long creatorId) {
        // 创建试卷
        ExamPaper paper = new ExamPaper();
        paper.setTitle(title);
        paper.setSubject(subject);
        paper.setDuration(duration != null ? duration : 60);

        // 计算总分
        int totalScore = scores.stream().mapToInt(Integer::intValue).sum();
        paper.setTotalScore(totalScore);
        paper.setCreatorId(creatorId);

        paper = examPaperRepository.save(paper);

        // 关联题目
        for (int i = 0; i < questionIds.size(); i++) {
            ExamQuestion eq = new ExamQuestion(paper.getId(), questionIds.get(i), i + 1, scores.get(i));
            examQuestionRepository.save(eq);
        }

        return paper;
    }

    // ==================== 自动组卷 ====================

    /**
     * 自动组卷：根据科目、题型数量、难度分布，随机从题库抽取题目
     */
    @Transactional
    public ExamPaper createAutoExam(AutoExamRequest request, Long creatorId) {
        // 创建试卷
        ExamPaper paper = new ExamPaper();
        paper.setTitle(request.getTitle());
        paper.setSubject(request.getSubject());
        paper.setDuration(request.getDuration());
        paper.setCreatorId(creatorId);
        paper.setDescription(request.getDescription());

        // 计算总分
        int totalScore = request.getSingleCount() * request.getSingleScore()
                + request.getMultiCount() * request.getMultiScore()
                + request.getFillCount() * request.getFillScore()
                + request.getSubjectiveCount() * request.getSubjectiveScore();
        paper.setTotalScore(totalScore);

        paper = examPaperRepository.save(paper);

        // 根据难度比例，为每种题型分配各难度的数量
        int sortOrder = 1;

        // 抽取单选题
        sortOrder = extractQuestionsByType(paper.getId(), request.getSubject(), "SINGLE",
                request.getSingleCount(), request.getSingleScore(),
                request.getEasyRatio(), request.getMediumRatio(), request.getHardRatio(),
                sortOrder);

        // 抽取多选题
        sortOrder = extractQuestionsByType(paper.getId(), request.getSubject(), "MULTI",
                request.getMultiCount(), request.getMultiScore(),
                request.getEasyRatio(), request.getMediumRatio(), request.getHardRatio(),
                sortOrder);

        // 抽取填空题
        sortOrder = extractQuestionsByType(paper.getId(), request.getSubject(), "FILL",
                request.getFillCount(), request.getFillScore(),
                request.getEasyRatio(), request.getMediumRatio(), request.getHardRatio(),
                sortOrder);

        // 抽取主观题
        extractQuestionsByType(paper.getId(), request.getSubject(), "SUBJECTIVE",
                request.getSubjectiveCount(), request.getSubjectiveScore(),
                request.getEasyRatio(), request.getMediumRatio(), request.getHardRatio(),
                sortOrder);

        return paper;
    }

    /**
     * 按题型和难度比例抽取题目
     */
    private int extractQuestionsByType(Long paperId, String subject, String type,
                                        int totalCount, int score,
                                        int easyRatio, int mediumRatio, int hardRatio,
                                        int sortOrder) {
        if (totalCount <= 0) return sortOrder;

        int easyCount = (int) Math.round(totalCount * easyRatio / 100.0);
        int mediumCount = (int) Math.round(totalCount * mediumRatio / 100.0);
        int hardCount = totalCount - easyCount - mediumCount;

        // 抽取简单题
        sortOrder = extractAndSave(paperId, subject, type, "EASY", easyCount, score, sortOrder);
        // 抽取中等题
        sortOrder = extractAndSave(paperId, subject, type, "MEDIUM", mediumCount, score, sortOrder);
        // 抽取困难题
        sortOrder = extractAndSave(paperId, subject, type, "HARD", hardCount, score, sortOrder);

        return sortOrder;
    }

    private int extractAndSave(Long paperId, String subject, String type,
                                String difficulty, int count, int score, int sortOrder) {
        if (count <= 0) return sortOrder;

        List<Question> questions = questionRepository.findRandomBySubjectAndDifficultyAndType(
                subject, difficulty, type, count);

        for (Question q : questions) {
            ExamQuestion eq = new ExamQuestion(paperId, q.getId(), sortOrder++, score);
            examQuestionRepository.save(eq);
        }
        return sortOrder;
    }

    // ==================== 试卷查询 ====================

    /** 获取试卷详情（含题目列表） */
    public ExamPaper getExamPaperDetail(Long paperId) {
        ExamPaper paper = examPaperRepository.findById(paperId)
                .orElseThrow(() -> new BusinessException("试卷不存在"));

        // 查询关联的题目
        List<ExamQuestion> eqList = examQuestionRepository.findByExamPaperIdOrderBySortOrderAsc(paperId);
        List<Long> questionIds = eqList.stream().map(ExamQuestion::getQuestionId).toList();
        List<Question> questions = questionRepository.findAllById(questionIds);

        // 按sortOrder排序并填入分值
        Map<Long, Integer> scoreMap = new HashMap<>();
        for (ExamQuestion eq : eqList) {
            scoreMap.put(eq.getQuestionId(), eq.getScore());
        }

        List<Question> sortedQuestions = new ArrayList<>();
        for (Long qid : questionIds) {
            Question q = questions.stream().filter(x -> x.getId().equals(qid)).findFirst().orElse(null);
            if (q != null) {
                // 将分值设置到题目对象中（临时字段，用transient的方案）
                sortedQuestions.add(q);
            }
        }

        paper.setQuestions(sortedQuestions);
        return paper;
    }

    /** 查询试卷列表 */
    public Page<ExamPaper> getExamPapers(String subject, int page, int size) {
        if (subject != null && !subject.isEmpty()) {
            return examPaperRepository.findBySubject(subject, PageRequest.of(page, size));
        }
        return examPaperRepository.findAll(PageRequest.of(page, size));
    }

    /** 查询我创建的试卷 */
    public Page<ExamPaper> getMyExams(Long userId, int page, int size) {
        return examPaperRepository.findByCreatorId(userId, PageRequest.of(page, size));
    }

    // ==================== 在线答题与判分 ====================

    /**
     * 提交答案并自动判分
     * 客观题（单选/多选/填空）：自动比对答案
     * 主观题：记录答案，不自动判分
     * 错题自动加入错题本
     */
    @Transactional
    public Map<String, Object> submitAnswers(Long userId, SubmitAnswerRequest request) {
        // 获取试卷信息
        ExamPaper paper = examPaperRepository.findById(request.getExamPaperId())
                .orElseThrow(() -> new BusinessException("试卷不存在"));

        // 获取试卷中所有题目的分值映射
        List<ExamQuestion> eqList = examQuestionRepository.findByExamPaperIdOrderBySortOrderAsc(request.getExamPaperId());
        Map<Long, Integer> scoreMap = new HashMap<>();
        for (ExamQuestion eq : eqList) {
            scoreMap.put(eq.getQuestionId(), eq.getScore());
        }

        int totalScore = 0;        // 总分
        int correctCount = 0;       // 正确数
        int objectiveCount = 0;     // 客观题总数（用于统计）

        // 遍历每道题的答案
        for (SubmitAnswerRequest.AnswerItem item : request.getAnswers()) {
            Question question = questionRepository.findById(item.getQuestionId())
                    .orElse(null);
            if (question == null) continue;

            AnswerRecord record = new AnswerRecord();
            record.setUserId(userId);
            record.setExamPaperId(request.getExamPaperId());
            record.setQuestionId(item.getQuestionId());
            record.setUserAnswer(item.getUserAnswer());

            int questionScore = scoreMap.getOrDefault(item.getQuestionId(), 5);

            // 客观题自动判分
            if (isObjectiveType(question.getType())) {
                objectiveCount++;
                boolean correct = checkAnswer(question.getType(), question.getAnswer(), item.getUserAnswer());

                record.setIsCorrect(correct);
                if (correct) {
                    record.setScoreObtained(questionScore);
                    totalScore += questionScore;
                    correctCount++;
                } else {
                    record.setScoreObtained(0);
                    // 加入错题本
                    addToWrongBook(userId, question, item.getUserAnswer());
                }
            } else {
                // 主观题：不自动判分，默认得分NULL
                record.setIsCorrect(null);
                record.setScoreObtained(0);
            }

            answerRecordRepository.save(record);
        }

        // 返回成绩统计
        Map<String, Object> result = new HashMap<>();
        result.put("totalScore", totalScore);
        result.put("correctCount", correctCount);
        result.put("totalQuestions", request.getAnswers().size());
        result.put("objectiveCount", objectiveCount);
        result.put("examPaper", paper);
        return result;
    }

    /** 判断是否为客观题 */
    private boolean isObjectiveType(String type) {
        return "SINGLE".equals(type) || "MULTI".equals(type) || "FILL".equals(type);
    }

    /** 比对答案 */
    private boolean checkAnswer(String type, String correctAnswer, String userAnswer) {
        if (userAnswer == null) return false;
        // 忽略大小写和首尾空格
        String ca = correctAnswer.trim().toUpperCase();
        String ua = userAnswer.trim().toUpperCase();
        return ca.equals(ua);
    }

    /** 加入错题本 */
    private void addToWrongBook(Long userId, Question question, String userAnswer) {
        Optional<WrongQuestion> existing = wrongQuestionRepository.findByUserIdAndQuestionId(userId, question.getId());

        if (existing.isPresent()) {
            // 已存在，累加错误次数
            WrongQuestion wq = existing.get();
            wq.setWrongCount(wq.getWrongCount() + 1);
            wq.setUserAnswer(userAnswer);
            wq.setLastWrongAt(java.time.LocalDateTime.now());
            wrongQuestionRepository.save(wq);
        } else {
            // 首次错误，新建错题记录
            WrongQuestion wq = new WrongQuestion();
            wq.setUserId(userId);
            wq.setQuestionId(question.getId());
            wq.setUserAnswer(userAnswer);
            wq.setWrongCount(1);
            wrongQuestionRepository.save(wq);
        }
    }

    // ==================== 错题本 ====================

    /** 获取用户的错题本 */
    public Page<WrongQuestion> getWrongQuestions(Long userId, int page, int size) {
        Page<WrongQuestion> pageResult = wrongQuestionRepository.findByUserIdOrderByLastWrongAtDesc(
                userId, PageRequest.of(page, size));

        // 填充题目详情
        List<Long> questionIds = pageResult.getContent().stream()
                .map(WrongQuestion::getQuestionId).toList();
        if (!questionIds.isEmpty()) {
            List<Question> questions = questionRepository.findAllById(questionIds);
            Map<Long, Question> questionMap = new HashMap<>();
            for (Question q : questions) {
                questionMap.put(q.getId(), q);
            }
            for (WrongQuestion wq : pageResult.getContent()) {
                wq.setQuestion(questionMap.get(wq.getQuestionId()));
            }
        }

        return pageResult;
    }

    /** 移除错题（做对后从错题本移除） */
    public void removeWrongQuestion(Long userId, Long questionId) {
        wrongQuestionRepository.findByUserIdAndQuestionId(userId, questionId)
                .ifPresent(wrongQuestionRepository::delete);
    }

    /** 获取用户的答题记录 */
    public List<AnswerRecord> getAnswerRecords(Long userId) {
        return answerRecordRepository.findByUserIdOrderByAnsweredAtDesc(userId);
    }
}
