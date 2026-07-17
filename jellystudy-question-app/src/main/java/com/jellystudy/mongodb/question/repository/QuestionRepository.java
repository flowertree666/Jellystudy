package com.jellystudy.mongodb.question.repository;

import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.domain.QuestionStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends MongoRepository<QuestionDocument, String> {

    List<QuestionDocument> findByStatusNotOrderByUpdatedAtDesc(QuestionStatus status);

    List<QuestionDocument> findByStatusNotOrderByUpdatedAtDesc(QuestionStatus status, Pageable pageable);

    Optional<QuestionDocument> findTopByStatusOrderByStatsHotScoreDescUpdatedAtDesc(QuestionStatus status);

    List<QuestionDocument> findTop10ByStatusOrderByStatsRecommendationScoreDescUpdatedAtDesc(QuestionStatus status);

    List<QuestionDocument> findByKnowledgePointIdsContainingAndStatusOrderByStatsHotScoreDescUpdatedAtDesc(
            String knowledgePointId,
            QuestionStatus status
    );

    List<QuestionDocument> findByKnowledgePointIdsInAndStatusOrderByStatsHotScoreDescUpdatedAtDesc(
            Collection<String> knowledgePointIds,
            QuestionStatus status
    );

    long countByStatusNot(QuestionStatus status);

    long countByKnowledgePointIdsContainingAndStatusNot(String knowledgePointId, QuestionStatus status);
}
