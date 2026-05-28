package com.learning.repository;

import com.learning.entity.ExamPaper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamPaperRepository extends JpaRepository<ExamPaper, Long> {

    /** 分页查询某用户创建的试卷 */
    Page<ExamPaper> findByCreatorId(Long creatorId, Pageable pageable);

    /** 按科目查询试卷 */
    Page<ExamPaper> findBySubject(String subject, Pageable pageable);
}
