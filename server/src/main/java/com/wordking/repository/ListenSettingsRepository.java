package com.wordking.repository;

import com.wordking.model.ListenSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ListenSettingsRepository extends JpaRepository<ListenSettings, Long> {
    Optional<ListenSettings> findByUserId(Long userId);
}
