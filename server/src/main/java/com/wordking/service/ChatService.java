package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.ChatMessage;
import com.wordking.model.ChatSession;
import com.wordking.model.Scenario;
import com.wordking.repository.ChatMessageRepository;
import com.wordking.repository.ChatSessionRepository;
import com.wordking.repository.ScenarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final ScenarioRepository scenarioRepository;

    public List<CoachDto> getCoaches() {
        return List.of(
                new CoachDto("speaking-coach", "Speaking Coach", "Practice spoken Chinese", "/icons/speaking.png", "FREE", null),
                new CoachDto("listening-lab", "Listening Lab", "Improve listening skills", "/icons/listening.png", "FREE", null),
                new CoachDto("reading-helper", "Reading Helper", "Simplify Chinese texts", "/icons/reading.png", "FREE", null),
                new CoachDto("sentence-builder", "Sentence Builder", "Build sentences with learned words", "/icons/sentence.png", "FREE", null),
                new CoachDto("writing-tutor", "Writing Tutor", "Correct Chinese sentences", "/icons/writing.png", "FREE", null),
                new CoachDto("grammar-guide", "Grammar Guide", "Learn Chinese grammar", "/icons/grammar.png", "FREE", null),
                new CoachDto("character-coach", "Character Coach", "Understand Chinese characters", "/icons/character.png", "FREE", null),
                new CoachDto("idiom-explainer", "Idiom Explainer", "Learn about Chinese idioms", "/icons/idiom.png", "FREE", null),
                new CoachDto("travel-dialogue", "Travel Dialogue", "Practice travel scenarios", "/icons/travel.png", "SCENARIO", 1L)
        );
    }

    @Transactional
    public ChatSessionDto createSession(Long userId, ChatSessionRequest req) {
        ChatSession session = ChatSession.builder()
                .userId(userId).mode(req.mode())
                .scenarioId(req.scenarioId()).startedAt(Instant.now()).build();
        session = sessionRepository.save(session);
        ChatMessage welcome = ChatMessage.builder()
                .sessionId(session.getId()).role("ASSISTANT")
                .content("Welcome! Let's start practicing Chinese.")
                .createdAt(Instant.now()).build();
        messageRepository.save(welcome);
        return toSessionDto(session, List.of(welcome));
    }

    public PageResponse<ChatSessionDto> listSessions(Long userId, String mode, int page, int size) {
        var result = sessionRepository.findByUserIdOrderByStartedAtDesc(userId, PageRequest.of(page, size));
        return new PageResponse<>(List.of(), page, size, result.getTotalElements(), result.getTotalPages());
    }

    public ChatSessionDto getSession(Long sessionId) {
        ChatSession session = sessionRepository.findById(sessionId).orElseThrow();
        List<ChatMessage> messages = messageRepository.findBySessionIdOrderByCreatedAt(sessionId);
        return toSessionDto(session, messages);
    }

    @Transactional
    public ChatResponseDto sendMessage(Long userId, Long sessionId, ChatMessageRequest req) {
        ChatMessage userMsg = ChatMessage.builder().sessionId(sessionId).role("USER")
                .content(req.content()).createdAt(Instant.now()).build();
        userMsg = messageRepository.save(userMsg);
        ChatMessage aiMsg = ChatMessage.builder().sessionId(sessionId).role("ASSISTANT")
                .content("I understand you said: " + req.content() + ". Let me help you practice!")
                .createdAt(Instant.now()).build();
        aiMsg = messageRepository.save(aiMsg);
        return new ChatResponseDto(
                new ChatResponseDto.MessageDto(userMsg.getId(), "USER", userMsg.getContent(), userMsg.getCreatedAt()),
                new ChatResponseDto.AssistantMessageDto(aiMsg.getId(), "ASSISTANT", aiMsg.getContent(), List.of(), aiMsg.getCreatedAt())
        );
    }

    @Transactional
    public void endSession(Long sessionId) {
        ChatSession session = sessionRepository.findById(sessionId).orElseThrow();
        session.setEndedAt(Instant.now());
        sessionRepository.save(session);
    }

    public PageResponse<ScenarioDto> getScenarios(String difficulty, int page, int size) {
        var result = scenarioRepository.findAll(PageRequest.of(page, size));
        return new PageResponse<>(
                result.getContent().stream().map(s -> new ScenarioDto(s.getId(), s.getTitle(),
                        s.getDescription(), s.getDifficulty(), s.getIconUrl())).toList(),
                page, size, result.getTotalElements(), result.getTotalPages()
        );
    }

    private ChatSessionDto toSessionDto(ChatSession s, List<ChatMessage> messages) {
        return new ChatSessionDto(s.getId(), s.getUserId(), s.getMode(), s.getScenarioId(),
                null, s.getStartedAt(), s.getEndedAt(),
                messages.stream().map(m -> new ChatSessionDto.ChatMessageDto(
                        m.getId(), m.getRole(), m.getContent(), m.getCreatedAt())).toList());
    }
}
