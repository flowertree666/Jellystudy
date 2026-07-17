package com.jellystudy.mongodb.opposition.repository;

import com.jellystudy.mongodb.domain.OppositionQuestionDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OppositionQuestionRepository extends MongoRepository<OppositionQuestionDocument, String> {

    Optional<OppositionQuestionDocument> findByQuestionId(String questionId);
}
