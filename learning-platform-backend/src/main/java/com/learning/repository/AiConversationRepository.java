package com.learning.repository;

import com.learning.entity.AiConversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiConversationRepository extends JpaRepository<AiConversation, Long> {

    /** 查询用户的所有对话（按更新时间倒序） */
    List<AiConversation> findByUserIdOrderByUpdatedAtDesc(Long userId);
}
