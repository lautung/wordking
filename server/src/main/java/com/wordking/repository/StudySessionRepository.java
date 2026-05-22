package com.wordking.repository;

import com.wordking.model.StudySession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {
    List<StudySession> findByUserIdOrderByStartedAtDesc(Long userId);
    List<StudySession> findByUserIdAndSessionTypeOrderByStartedAtDesc(Long userId, String sessionType);
}
