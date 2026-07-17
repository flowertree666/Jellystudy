package com.jellystudy.mongodb.service;

import com.jellystudy.mongodb.domain.KnowledgePointDocument;
import com.jellystudy.mongodb.domain.QuestionStatus;
import com.jellystudy.mongodb.dto.CreateKnowledgePointRequest;
import com.jellystudy.mongodb.dto.UpdateKnowledgePointRequest;
import com.jellystudy.mongodb.repository.KnowledgePointRepository;
import com.jellystudy.mongodb.repository.QuestionRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class KnowledgePointService {

    private final KnowledgePointRepository knowledgePointRepository;
    private final QuestionRepository questionRepository;

    public KnowledgePointService(KnowledgePointRepository knowledgePointRepository, QuestionRepository questionRepository) {
        this.knowledgePointRepository = knowledgePointRepository;
        this.questionRepository = questionRepository;
    }

    public KnowledgePointDocument create(CreateKnowledgePointRequest request) {
        try {
            KnowledgePointDocument knowledgePoint = new KnowledgePointDocument();
            knowledgePoint.setCode(request.code());
            knowledgePoint.setName(request.name());
            knowledgePoint.setCourseId(request.courseId());
            knowledgePoint.setCourseName(request.courseName());
            knowledgePoint.setDescription(request.description());
            knowledgePoint.setDifficulty(request.difficulty());
            knowledgePoint.setPrerequisiteIds(defaultList(request.prerequisiteIds()));
            knowledgePoint.setQuestionCount(0);
            knowledgePoint.setCreatedAt(LocalDateTime.now());
            knowledgePoint.setUpdatedAt(LocalDateTime.now());
            return knowledgePointRepository.save(knowledgePoint);
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "knowledge point code already exists");
        }
    }

    public List<KnowledgePointDocument> findAll() {
        return knowledgePointRepository.findAll().stream()
                .filter(knowledgePoint -> !isLoadTestKnowledgePoint(knowledgePoint))
                .toList();
    }

    public KnowledgePointDocument findById(String id) {
        return knowledgePointRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "knowledge point not found"));
    }

    public List<KnowledgePointDocument> findByKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        String normalizedKeyword = keyword.trim();
        return knowledgePointRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                normalizedKeyword,
                normalizedKeyword
        ).stream()
                .filter(knowledgePoint -> !isLoadTestKnowledgePoint(knowledgePoint))
                .toList();
    }

    public KnowledgePointDocument update(String id, UpdateKnowledgePointRequest request) {
        KnowledgePointDocument knowledgePoint = findById(id);
        knowledgePoint.setName(request.name());
        knowledgePoint.setCourseId(request.courseId());
        knowledgePoint.setCourseName(request.courseName());
        knowledgePoint.setDescription(request.description());
        knowledgePoint.setDifficulty(request.difficulty());
        knowledgePoint.setPrerequisiteIds(defaultList(request.prerequisiteIds()));
        knowledgePoint.setUpdatedAt(LocalDateTime.now());
        knowledgePoint.setQuestionCount((int) questionRepository.countByKnowledgePointIdsContainingAndStatusNot(id, QuestionStatus.DELETED));
        return knowledgePointRepository.save(knowledgePoint);
    }

    public void delete(String id) {
        if (questionRepository.countByKnowledgePointIdsContainingAndStatusNot(id, QuestionStatus.DELETED) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "knowledge point is still referenced by questions");
        }
        if (!knowledgePointRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "knowledge point not found");
        }
        knowledgePointRepository.deleteById(id);
    }

    public void refreshQuestionCount(List<String> knowledgePointIds) {
        if (knowledgePointIds == null) {
            return;
        }
        for (String knowledgePointId : knowledgePointIds) {
            knowledgePointRepository.findById(knowledgePointId).ifPresent(knowledgePoint -> {
                knowledgePoint.setQuestionCount((int) questionRepository.countByKnowledgePointIdsContainingAndStatusNot(knowledgePointId, QuestionStatus.DELETED));
                knowledgePoint.setUpdatedAt(LocalDateTime.now());
                knowledgePointRepository.save(knowledgePoint);
            });
        }
    }

    private List<String> defaultList(List<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private boolean isLoadTestKnowledgePoint(KnowledgePointDocument knowledgePoint) {
        if (knowledgePoint == null) {
            return false;
        }
        String code = knowledgePoint.getCode();
        return code != null && code.startsWith("LOAD-KP-");
    }
}
