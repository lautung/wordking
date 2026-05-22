package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.UserProgress;
import com.wordking.repository.UserProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PracticeService {

    private final UserProgressRepository progressRepository;

    public PracticeSummaryDto getSummary(Long userId) {
        long mistakes = progressRepository.findMistakes(userId, PageRequest.of(0, 1000)).size();
        long due = progressRepository.countDueForReview(userId, Instant.now());
        return new PracticeSummaryDto(mistakes, 20, due);
    }

    public PracticeSessionDto startSession(Long userId, PracticeSessionRequest req) {
        return new PracticeSessionDto(
                UUID.randomUUID().toString(), req.type(), req.mode(),
                req.count() != null ? req.count() : 20, Instant.now()
        );
    }

    public List<QuestionDto> getQuestions(String sessionId) {
        return List.of(); // Placeholder — requires word pool
    }

    @Transactional
    public AnswerResultDto submitAnswers(Long userId, String sessionId, SubmitAnswersRequest req) {
        int correct = 0;
        List<AnswerResultDto.AnswerDetailDto> details = new ArrayList<>();
        for (SubmitAnswersRequest.AnswerDto a : req.answers()) {
            boolean isCorrect = "a".equals(a.selectedOptionId()); // simplified
            if (isCorrect) correct++;
            details.add(new AnswerResultDto.AnswerDetailDto(a.index(), isCorrect, a.selectedOptionId(), "a", null));
        }
        return new AnswerResultDto(sessionId, req.answers().size(), correct,
                correct * 100.0 / req.answers().size(), 0, details);
    }

    @Transactional
    public void completeSession(String sessionId) {
        // Session completion
    }

    record PracticeSummaryDto(long mistakeCount, long previewCount, long dueCount) {}
}
