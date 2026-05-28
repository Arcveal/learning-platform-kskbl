package com.learning.repository;

import com.learning.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long>, JpaSpecificationExecutor<Question> {

    /** 按科目查询 */
    Page<Question> findBySubject(String subject, Pageable pageable);

    /** 按科目和题型查询 */
    Page<Question> findBySubjectAndType(String subject, String type, Pageable pageable);

    /** 按科目、题型、难度查询 */
    Page<Question> findBySubjectAndTypeAndDifficulty(String subject, String type, String difficulty, Pageable pageable);

    /** 随机获取指定科目和难度的N道题（用于自动组卷） */
    @Query(value = "SELECT * FROM question WHERE subject = :subject AND difficulty = :difficulty AND type = :type ORDER BY RAND() LIMIT :limit",
           nativeQuery = true)
    List<Question> findRandomBySubjectAndDifficultyAndType(
            @Param("subject") String subject,
            @Param("difficulty") String difficulty,
            @Param("type") String type,
            @Param("limit") int limit);

    /** 统计某科目某难度的题目数量 */
    long countBySubjectAndDifficulty(String subject, String difficulty);
}
