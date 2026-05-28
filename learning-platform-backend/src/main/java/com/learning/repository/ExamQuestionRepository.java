package com.learning.repository;

import com.learning.entity.ExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamQuestionRepository extends JpaRepository<ExamQuestion, Long> {

    /** 根据试卷ID查询所有关联的题目-分值信息（按序号排序） */
    List<ExamQuestion> findByExamPaperIdOrderBySortOrderAsc(Long examPaperId);

    /** 根据试卷ID删除所有关联 */
    void deleteByExamPaperId(Long examPaperId);

    /** 统计试卷中的题目数量 */
    long countByExamPaperId(Long examPaperId);
}
