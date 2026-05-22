package com.wordking.repository;

import com.wordking.model.ListenProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ListenProgressRepository extends JpaRepository<ListenProgress, Long> {
    Optional<ListenProgress> findByUserIdAndPlaylistId(Long userId, Long playlistId);
    List<ListenProgress> findByUserId(Long userId);
}
