package com.wordking.repository;

import com.wordking.model.ChatSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
    Page<ChatSession> findByUserIdOrderByStartedAtDesc(Long userId, Pageable pageable);
}
