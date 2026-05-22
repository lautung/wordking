package com.wordking.repository;

import com.wordking.model.StudySettings;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StudySettingsRepository extends JpaRepository<StudySettings, Long> {
    Optional<StudySettings> findByUserId(Long userId);
}
