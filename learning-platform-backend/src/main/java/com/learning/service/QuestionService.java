package com.learning.service;

import com.learning.common.BusinessException;
import com.learning.entity.Question;
import com.learning.repository.QuestionRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 题库服务
 * 负责题目的增删改查、筛选、分页
 */
@Service
public class QuestionService {

    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    /**
     * 新增题目
     */
    public Question addQuestion(Question question) {
        return questionRepository.save(question);
    }

    /**
     * 批量新增（AI生成用）
     */
    public List<Question> addQuestions(List<Question> questions) {
        return questionRepository.saveAll(questions);
    }

    /**
     * 修改题目
     */
    public Question updateQuestion(Long id, Question question) {
        Question existing = questionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("题目不存在"));

        existing.setSubject(question.getSubject());
        existing.setType(question.getType());
        existing.setTitle(question.getTitle());
        existing.setOptions(question.getOptions());
        existing.setAnswer(question.getAnswer());
        existing.setAnalysis(question.getAnalysis());
        existing.setDifficulty(question.getDifficulty());
        existing.setTags(question.getTags());

        return questionRepository.save(existing);
    }

    /**
     * 删除题目
     */
    public void deleteQuestion(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new BusinessException("题目不存在");
        }
        questionRepository.deleteById(id);
    }

    /**
     * 根据ID获取题目详情
     */
    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("题目不存在"));
    }

    /**
     * 多条件筛选 + 分页查询题目
     *
     * @param subject 科目（可选）
     * @param type 题型（可选）
     * @param difficulty 难度（可选）
     * @param keyword 关键词搜索（题干/标签模糊匹配，可选）
     * @param page 页码（从0开始）
     * @param size 每页数量
     */
    public Page<Question> queryQuestions(String subject, String type, String difficulty,
                                          String keyword, int page, int size) {
        Specification<Question> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (subject != null && !subject.isEmpty()) {
                predicates.add(cb.equal(root.get("subject"), subject));
            }
            if (type != null && !type.isEmpty()) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (difficulty != null && !difficulty.isEmpty()) {
                predicates.add(cb.equal(root.get("difficulty"), difficulty));
            }
            if (keyword != null && !keyword.isEmpty()) {
                // 题干或标签中包含关键词
                Predicate titleLike = cb.like(root.get("title"), "%" + keyword + "%");
                Predicate tagsLike = cb.like(root.get("tags"), "%" + keyword + "%");
                predicates.add(cb.or(titleLike, tagsLike));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return questionRepository.findAll(spec,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    /**
     * 获取某科目下指定题型和难度的随机题目（用于自动组卷）
     */
    public List<Question> getRandomQuestions(String subject, String type, String difficulty, int count) {
        return questionRepository.findRandomBySubjectAndDifficultyAndType(subject, difficulty, type, count);
    }

    /**
     * 统计数量
     */
    public long countBySubjectAndDifficulty(String subject, String difficulty) {
        return questionRepository.countBySubjectAndDifficulty(subject, difficulty);
    }

    /**
     * 批量根据ID查题目
     */
    public List<Question> getQuestionsByIds(List<Long> ids) {
        return questionRepository.findAllById(ids);
    }
}
