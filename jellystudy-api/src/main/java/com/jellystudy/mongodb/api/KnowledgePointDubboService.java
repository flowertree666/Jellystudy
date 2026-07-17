package com.jellystudy.mongodb.api;

import com.jellystudy.mongodb.domain.KnowledgePointDocument;
import com.jellystudy.mongodb.dto.CreateKnowledgePointRequest;
import com.jellystudy.mongodb.dto.UpdateKnowledgePointRequest;

import java.util.List;

public interface KnowledgePointDubboService {

    KnowledgePointDocument create(CreateKnowledgePointRequest request);

    List<KnowledgePointDocument> findAll();

    List<KnowledgePointDocument> findByKeyword(String keyword);

    KnowledgePointDocument findById(String id);

    KnowledgePointDocument update(String id, UpdateKnowledgePointRequest request);

    void delete(String id);

    void refreshQuestionCount(List<String> knowledgePointIds);

    List<KnowledgePointDocument> resolveKnowledgePoints(
            List<String> knowledgePointIds,
            List<String> knowledgePointNames,
            boolean required
    );

    List<KnowledgePointDocument> ensureLoadTestKnowledgePoints(int count);

    List<KnowledgePointDocument> findLoadTestKnowledgePoints();
}
