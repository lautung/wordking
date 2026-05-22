package com.wordking.controller;

import com.wordking.dto.LearningPlanDto;
import com.wordking.dto.WordDto;
import com.wordking.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    @GetMapping("/current")
    public ResponseEntity<LearningPlanDto> getCurrent(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(planService.getCurrentPlan(userId));
    }

    @PostMapping
    public ResponseEntity<LearningPlanDto> create(@AuthenticationPrincipal Long userId,
                                                  @RequestBody Map<String, Object> req) {
        String level = (String) req.get("level");
        int goal = (int) req.get("dailyWordGoal");
        return ResponseEntity.status(201).body(planService.createPlan(userId, level, goal, Instant.now().plusSeconds(30 * 86400)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LearningPlanDto> update(@PathVariable Long id, @RequestBody Map<String, Object> req) {
        Integer goal = req.containsKey("dailyWordGoal") ? (Integer) req.get("dailyWordGoal") : null;
        return ResponseEntity.ok(planService.updatePlan(id, goal, null));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<LearningPlanDto> complete(@PathVariable Long id) {
        return ResponseEntity.ok(planService.completePlan(id));
    }

    @GetMapping("/words/next")
    public ResponseEntity<List<WordDto>> nextWords(@AuthenticationPrincipal Long userId,
                                                    @RequestParam(defaultValue = "20") int count) {
        return ResponseEntity.ok(planService.getNextWords(userId, count));
    }
}
