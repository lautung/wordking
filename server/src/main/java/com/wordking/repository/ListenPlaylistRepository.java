package com.wordking.repository;

import com.wordking.model.ListenPlaylist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ListenPlaylistRepository extends JpaRepository<ListenPlaylist, Long> {
    List<ListenPlaylist> findByUserId(Long userId);
}
