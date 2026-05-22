package com.wordking.repository;

import com.wordking.model.Word;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface WordRepository extends JpaRepository<Word, Long> {
    Page<Word> findByLevel(String level, Pageable pageable);
    Page<Word> findByCategory(String category, Pageable pageable);
    List<Word> findByLevelAndIdNotIn(String level, List<Long> excludeIds, Pageable pageable);
    @Query("SELECT DISTINCT w.category FROM Word w ORDER BY w.category")
    List<String> findDistinctCategories();
    @Query("SELECT w FROM Word w WHERE LOWER(w.chinese) LIKE LOWER(CONCAT('%',:q,'%')) OR LOWER(w.pinyin) LIKE LOWER(CONCAT('%',:q,'%')) OR LOWER(w.english) LIKE LOWER(CONCAT('%',:q,'%'))")
    Page<Word> search(String q, Pageable pageable);
}
