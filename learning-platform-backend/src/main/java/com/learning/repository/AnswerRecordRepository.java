package com.learning.repository;

import com.learning.entity.AnswerRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRecordRepository extends JpaRepository<AnswerRecord, Long> {

    /** 查询用户对某试卷的所有答题记录 */
    List<AnswerRecord> findByUserIdAndExamPaperId(Long userId, Long examPaperId);

    /** 查询用户的所有答题记录 */
    List<AnswerRecord> findByUserIdOrderByAnsweredAtDesc(Long userId);

    /** 查询用户做错的答题记录 */
    List<AnswerRecord> findByUserIdAndIsCorrectFalse(Long userId);
}
