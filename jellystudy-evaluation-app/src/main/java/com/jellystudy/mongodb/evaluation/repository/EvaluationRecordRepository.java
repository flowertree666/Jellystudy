package com.jellystudy.mongodb.evaluation.repository;

import com.jellystudy.mongodb.domain.EvaluationRecordDocument;
import com.jellystudy.mongodb.domain.EvaluationTargetType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EvaluationRecordRepository extends MongoRepository<EvaluationRecordDocument, String> {

    List<EvaluationRecordDocument> findByQuestionIdAndTargetTypeOrderByCreatedAtDesc(
            String questionId,
            EvaluationTargetType targetType,
            Pageable pageable
    );

    List<EvaluationRecordDocument> findByQuestionIdAndAnswerIdAndTargetTypeOrderByCreatedAtDesc(
            String questionId,
            String answerId,
            EvaluationTargetType targetType,
            Pageable pageable
    );
}
