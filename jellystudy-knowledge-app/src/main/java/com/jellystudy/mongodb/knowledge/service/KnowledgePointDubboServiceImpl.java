package com.jellystudy.mongodb.knowledge.service;

import com.jellystudy.mongodb.api.KnowledgePointDubboService;
import com.jellystudy.mongodb.api.QuestionDubboService;
import com.jellystudy.mongodb.domain.KnowledgePointDocument;
import com.jellystudy.mongodb.dto.CreateKnowledgePointRequest;
import com.jellystudy.mongodb.dto.UpdateKnowledgePointRequest;
import com.jellystudy.mongodb.exception.JellyStudyException;
import com.jellystudy.mongodb.knowledge.repository.KnowledgePointRepository;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.DubboService;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@DubboService
@Service
public class KnowledgePointDubboServiceImpl implements KnowledgePointDubboService {

    private static final String LOAD_TEST_CODE_PREFIX = "LOAD-KP-";

    private final KnowledgePointRepository knowledgePointRepository;

    @DubboReference(check = false)
    private QuestionDubboService questionDubboService;

    public KnowledgePointDubboServiceImpl(KnowledgePointRepository knowledgePointRepository) {
        this.knowledgePointRepository = knowledgePointRepository;
    }

    @Override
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
            throw new JellyStudyException(HttpStatus.CONFLICT.value(), "knowledge point code already exists");
        }
    }

    @Override
    public List<KnowledgePointDocument> findAll() {
        return knowledgePointRepository.findAll().stream()
                .filter(knowledgePoint -> !isLoadTestKnowledgePoint(knowledgePoint))
                .toList();
    }

    @Override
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

    @Override
    public KnowledgePointDocument findById(String id) {
        return knowledgePointRepository.findById(id)
                .orElseThrow(() -> new JellyStudyException(HttpStatus.NOT_FOUND.value(), "knowledge point not found"));
    }

    @Override
    public KnowledgePointDocument update(String id, UpdateKnowledgePointRequest request) {
        KnowledgePointDocument knowledgePoint = findById(id);
        knowledgePoint.setName(request.name());
        knowledgePoint.setCourseId(request.courseId());
        knowledgePoint.setCourseName(request.courseName());
        knowledgePoint.setDescription(request.description());
        knowledgePoint.setDifficulty(request.difficulty());
        knowledgePoint.setPrerequisiteIds(defaultList(request.prerequisiteIds()));
        knowledgePoint.setQuestionCount(safeInt(questionDubboService.countActiveQuestionsByKnowledgePoint(id)));
        knowledgePoint.setUpdatedAt(LocalDateTime.now());
        return knowledgePointRepository.save(knowledgePoint);
    }

    @Override
    public void delete(String id) {
        long questionCount = questionDubboService.countActiveQuestionsByKnowledgePoint(id);
        if (questionCount > 0) {
            throw new JellyStudyException(HttpStatus.CONFLICT.value(), "knowledge point is still referenced by questions");
        }
        if (!knowledgePointRepository.existsById(id)) {
            throw new JellyStudyException(HttpStatus.NOT_FOUND.value(), "knowledge point not found");
        }
        knowledgePointRepository.deleteById(id);
    }

    @Override
    public void refreshQuestionCount(List<String> knowledgePointIds) {
        if (knowledgePointIds == null) {
            return;
        }
        for (String knowledgePointId : knowledgePointIds) {
            knowledgePointRepository.findById(knowledgePointId).ifPresent(knowledgePoint -> {
                knowledgePoint.setQuestionCount(safeInt(questionDubboService.countActiveQuestionsByKnowledgePoint(knowledgePointId)));
                knowledgePoint.setUpdatedAt(LocalDateTime.now());
                knowledgePointRepository.save(knowledgePoint);
            });
        }
    }

    @Override
    public List<KnowledgePointDocument> resolveKnowledgePoints(
            List<String> knowledgePointIds,
            List<String> knowledgePointNames,
            boolean required
    ) {
        Map<String, KnowledgePointDocument> resolved = new LinkedHashMap<>();

        for (String knowledgePointId : normalizeTokens(knowledgePointIds)) {
            KnowledgePointDocument knowledgePoint = knowledgePointRepository.findById(knowledgePointId)
                    .orElseThrow(() -> new JellyStudyException(
                            HttpStatus.NOT_FOUND.value(),
                            "knowledge point not found: " + knowledgePointId
                    ));
            resolved.putIfAbsent(knowledgePoint.getId(), knowledgePoint);
        }

        for (String knowledgePointName : normalizeTokens(knowledgePointNames)) {
            KnowledgePointDocument knowledgePoint = knowledgePointRepository.findFirstByNameIgnoreCase(knowledgePointName)
                    .orElseGet(() -> createAutoKnowledgePoint(knowledgePointName));
            resolved.putIfAbsent(knowledgePoint.getId(), knowledgePoint);
        }

        if (required && resolved.isEmpty()) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "at least one knowledge point is required");
        }

        return new ArrayList<>(resolved.values());
    }

    @Override
    public List<KnowledgePointDocument> ensureLoadTestKnowledgePoints(int count) {
        List<KnowledgePointDocument> knowledgePoints = new ArrayList<>(count);
        for (int index = 1; index <= count; index++) {
            String code = LOAD_TEST_CODE_PREFIX + String.format("%03d", index);
            KnowledgePointDocument existing = knowledgePointRepository.findByCode(code).orElse(null);
            if (existing != null) {
                knowledgePoints.add(existing);
                continue;
            }

            KnowledgePointDocument created = new KnowledgePointDocument();
            created.setCode(code);
            created.setName("Load Test Knowledge Point " + index);
            created.setCourseId("");
            created.setCourseName("Load Test");
            created.setDescription("Automatically generated for question load testing.");
            created.setDifficulty(1 + index % 5);
            created.setPrerequisiteIds(new ArrayList<>());
            created.setQuestionCount(0);
            created.setCreatedAt(LocalDateTime.now());
            created.setUpdatedAt(LocalDateTime.now());
            knowledgePoints.add(knowledgePointRepository.save(created));
        }
        return knowledgePoints;
    }

    @Override
    public List<KnowledgePointDocument> findLoadTestKnowledgePoints() {
        return knowledgePointRepository.findAll().stream()
                .filter(this::isLoadTestKnowledgePoint)
                .toList();
    }

    private KnowledgePointDocument createAutoKnowledgePoint(String knowledgePointName) {
        KnowledgePointDocument knowledgePoint = new KnowledgePointDocument();
        knowledgePoint.setCode("AUTO-" + new ObjectId().toHexString());
        knowledgePoint.setName(knowledgePointName);
        knowledgePoint.setCourseId("");
        knowledgePoint.setCourseName("Auto Created");
        knowledgePoint.setDescription("Automatically created when a new question references a missing knowledge point.");
        knowledgePoint.setDifficulty(1);
        knowledgePoint.setPrerequisiteIds(new ArrayList<>());
        knowledgePoint.setQuestionCount(0);
        knowledgePoint.setCreatedAt(LocalDateTime.now());
        knowledgePoint.setUpdatedAt(LocalDateTime.now());
        return knowledgePointRepository.save(knowledgePoint);
    }

    private List<String> normalizeTokens(List<String> values) {
        if (values == null || values.isEmpty()) {
            return List.of();
        }

        return values.stream()
                .filter(Objects::nonNull)
                .flatMap(value -> List.of(value.split("[,;\\n\\r]+")).stream())
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .distinct()
                .toList();
    }

    private List<String> defaultList(List<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private int safeInt(long value) {
        return value > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) value;
    }

    private boolean isLoadTestKnowledgePoint(KnowledgePointDocument knowledgePoint) {
        if (knowledgePoint == null) {
            return false;
        }
        String code = knowledgePoint.getCode();
        return code != null && code.startsWith(LOAD_TEST_CODE_PREFIX);
    }
}
