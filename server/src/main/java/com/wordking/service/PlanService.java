package com.wordking.service;

import com.wordking.dto.LearningPlanDto;
import com.wordking.dto.WordDto;
import com.wordking.model.LearningPlan;
import com.wordking.model.Word;
import com.wordking.repository.LearningPlanRepository;
import com.wordking.repository.UserProgressRepository;
import com.wordking.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final LearningPlanRepository planRepository;
    private final WordRepository wordRepository;
    private final UserProgressRepository progressRepository;

    public LearningPlanDto getCurrentPlan(Long userId) {
        LearningPlan plan = planRepository.findByUserIdAndIsActiveTrue(userId).orElseThrow();
        return toDto(plan);
    }

    @Transactional
    public LearningPlanDto createPlan(Long userId, String level, int dailyGoal, Instant targetDate) {
        planRepository.findByUserIdAndIsActiveTrue(userId).ifPresent(p -> {
            p.setIsActive(false);
            planRepository.save(p);
        });
        LearningPlan plan = LearningPlan.builder()
                .userId(userId).planName(level + " Plan").hskLevel(level)
                .totalWords(500).wordsCompleted(0).dailyGoal(dailyGoal)
                .startedAt(Instant.now()).deadline(targetDate).isActive(true)
                .createdAt(Instant.now()).updatedAt(Instant.now())
                .build();
        return toDto(planRepository.save(plan));
    }

    @Transactional
    public LearningPlanDto updatePlan(Long planId, Integer dailyGoal, Instant targetDate) {
        LearningPlan plan = planRepository.findById(planId).orElseThrow();
        if (dailyGoal != null) plan.setDailyGoal(dailyGoal);
        if (targetDate != null) plan.setDeadline(targetDate);
        plan.setUpdatedAt(Instant.now());
        return toDto(planRepository.save(plan));
    }

    @Transactional
    public LearningPlanDto completePlan(Long planId) {
        LearningPlan plan = planRepository.findById(planId).orElseThrow();
        plan.setIsActive(false);
        plan.setUpdatedAt(Instant.now());
        return toDto(planRepository.save(plan));
    }

    public List<WordDto> getNextWords(Long userId, int count) {
        LearningPlan plan = planRepository.findByUserIdAndIsActiveTrue(userId).orElseThrow();
        List<Word> words = wordRepository.findByLevelAndIdNotIn(
                plan.getHskLevel(), List.of(), PageRequest.of(0, count));
        return words.stream().map(w -> new WordDto(w.getId(), w.getChinese(), w.getTraditional(),
                w.getPinyin(), w.getEnglish(), w.getLevel(), w.getCategory(), w.getAudioUrl(),
                w.getExampleCn(), w.getExampleEn(), w.getTags(), w.getCharacters(),
                w.getDifficulty(), w.getCreatedAt())).toList();
    }

    private LearningPlanDto toDto(LearningPlan p) {
        int daysRemaining = p.getDeadline() != null ?
                (int) ChronoUnit.DAYS.between(Instant.now(), p.getDeadline()) : 0;
        double progress = p.getTotalWords() > 0 ?
                (p.getWordsCompleted() * 100.0 / p.getTotalWords()) : 0;
        return new LearningPlanDto(p.getId(), p.getUserId(), p.getHskLevel(),
                p.getTotalWords(), p.getWordsCompleted(), p.getDailyGoal(),
                p.getStartedAt(), p.getDeadline(), daysRemaining,
                p.getIsActive() ? "ACTIVE" : "COMPLETED", progress);
    }
}
