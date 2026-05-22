package com.wordking.repository;

import com.wordking.model.Wordbook;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WordbookRepository extends JpaRepository<Wordbook, Long> {
    List<Wordbook> findByUserId(Long userId);
    List<Wordbook> findByType(String type);
    Optional<Wordbook> findByUserIdAndIsDefaultTrue(Long userId);
}
