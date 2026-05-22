package com.wordking.repository;

import com.wordking.model.UserNote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserNoteRepository extends JpaRepository<UserNote, Long> {
    Page<UserNote> findByUserId(Long userId, Pageable pageable);
    Page<UserNote> findByNoteableTypeAndNoteableId(String noteableType, Long noteableId, Pageable pageable);
}
