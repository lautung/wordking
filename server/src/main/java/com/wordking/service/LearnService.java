package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.UserProgress;
import com.wordking.model.Word;
import com.wordking.repository.UserProgressRepository;
import com.wordking.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LearnService {

    private final WordRepository wordRepository;
    private final UserProgressRepository progressRepository;

    public PracticeSessionDto startSession(Long userId, LearnSessionRequest req) {
        List<Word> words = wordRepository.findAll(PageRequest.of(0, req.count())).getContent();
        return new PracticeSessionDto(
                UUID.randomUUID().toString(), "LEARN", "WORD_LEARNING",
                words.size(), Instant.now()
        );
    }

    @Transactional
    public void submitAnswer(Long userId, Long wordId, LearnAnswerRequest req) {
        UserProgress progress = progressRepository.findByUserIdAndWordId(userId, wordId)
                .orElseGet(() -> {
                    Word word = wordRepository.findById(wordId).orElseThrow();
                    return UserProgress.builder()
                            .user(com.wordking.model.User.builder().id(userId).build())
                            .word(word).familiarity(0).memoryScore(0)
                            .reviewCount(0).correctCount(0)
                            .build();
                });
        progress.setReviewCount(progress.getReviewCount() + 1);
        if (req.correct()) {
            progress.setCorrectCount(progress.getCorrectCount() + 1);
            progress.setMemoryScore(Math.min(100, progress.getMemoryScore() + 8));
        } else {
            progress.setMemoryScore(Math.max(0, progress.getMemoryScore() - 15));
        }
        progress.setLastReviewed(Instant.now());
        progress.setNextReview(calculateNextReview(progress.getMemoryScore()));
        progressRepository.save(progress);
    }

    @Transactional
    public void completeSession(Long userId, String sessionId) {
        // Session completion tracking
    }

    private Instant calculateNextReview(int memoryScore) {
        if (memoryScore <= 40) return Instant.now().plus(1, java.time.temporal.ChronoUnit.DAYS);
        if (memoryScore <= 70) return Instant.now().plus(3, java.time.temporal.ChronoUnit.DAYS);
        if (memoryScore <= 90) return Instant.now().plus(7, java.time.temporal.ChronoUnit.DAYS);
        return Instant.now().plus(30, java.time.temporal.ChronoUnit.DAYS);
    }
}
