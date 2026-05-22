package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.CharacterData;
import com.wordking.repository.CharacterDataRepository;
import com.wordking.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WritingService {

    private final CharacterDataRepository characterDataRepository;
    private final WordRepository wordRepository;

    public CharacterDetailDto getCharacter(Long wordId) {
        var word = wordRepository.findById(wordId).orElseThrow();
        var charData = characterDataRepository.findByCharacter(word.getChinese().substring(0, 1)).orElse(null);
        return new CharacterDetailDto(wordId, word.getChinese(), word.getPinyin(), word.getEnglish(),
                List.of(), charData != null ? charData.getStrokeCount() : 0,
                charData != null ? charData.getStrokeOrder() : "",
                charData != null ? charData.getRadical() : "",
                word.getExampleCn(), word.getExampleEn());
    }

    @Transactional
    public WritingSessionDto submitPractice(Long userId, WritingSessionRequest req) {
        double accuracy = req.strokesTotal() > 0 ?
                req.strokesCorrect() * 100.0 / req.strokesTotal() : 0;
        return new WritingSessionDto(req.wordId(), req.wordId(), req.mode(),
                accuracy, req.similarityScore() != null ? req.similarityScore() : 0,
                req.timeSpentMs(), java.time.Instant.now());
    }
}
