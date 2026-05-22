package com.wordking.repository;

import com.wordking.model.Idiom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface IdiomRepository extends JpaRepository<Idiom, Long> {
    Optional<Idiom> findByIsTodayTrue();
    Page<Idiom> findByDifficulty(String difficulty, Pageable pageable);
    @Query("SELECT DISTINCT i.difficulty FROM Idiom i")
    List<String> findDistinctDifficulties();
}
