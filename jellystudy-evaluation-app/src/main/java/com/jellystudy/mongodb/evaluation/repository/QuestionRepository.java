package com.jellystudy.mongodb.evaluation.repository;

import com.jellystudy.mongodb.domain.QuestionDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface QuestionRepository extends MongoRepository<QuestionDocument, String> {
}
