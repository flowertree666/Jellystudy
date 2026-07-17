package com.jellystudy.mongodb.knowledge.repository;

import com.jellystudy.mongodb.domain.KnowledgePointDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface KnowledgePointRepository extends MongoRepository<KnowledgePointDocument, String> {

    Optional<KnowledgePointDocument> findByCode(String code);

    Optional<KnowledgePointDocument> findFirstByNameIgnoreCase(String name);

    List<KnowledgePointDocument> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String name, String code);
}
