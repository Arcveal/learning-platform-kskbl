package com.learning.repository;

import com.learning.entity.AiMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiMessageRepository extends JpaRepository<AiMessage, Long> {

    /** 查询某个对话的所有消息（按时间正序） */
    List<AiMessage> findByConversationIdOrderByCreatedAtAsc(Long conversationId);
}
