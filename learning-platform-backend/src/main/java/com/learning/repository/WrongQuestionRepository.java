package com.learning.repository;

import com.learning.entity.WrongQuestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WrongQuestionRepository extends JpaRepository<WrongQuestion, Long> {

    /** 分页查询用户的错题本 */
    Page<WrongQuestion> findByUserIdOrderByLastWrongAtDesc(Long userId, Pageable pageable);

    /** 查找用户对某题的错题记录 */
    Optional<WrongQuestion> findByUserIdAndQuestionId(Long userId, Long questionId);

    /** 统计用户的错题数量 */
    long countByUserId(Long userId);
}
