package com.wordking.repository;

import com.wordking.model.CharacterData;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CharacterDataRepository extends JpaRepository<CharacterData, Long> {
    Optional<CharacterData> findByCharacter(String character);
    List<CharacterData> findByRadical(String radical);
}
