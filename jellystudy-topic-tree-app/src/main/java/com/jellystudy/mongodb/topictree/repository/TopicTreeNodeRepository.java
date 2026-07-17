package com.jellystudy.mongodb.topictree.repository;

import com.jellystudy.mongodb.domain.TopicTreeNodeDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TopicTreeNodeRepository extends MongoRepository<TopicTreeNodeDocument, String> {

    List<TopicTreeNodeDocument> findByParentKnowledgePointIdOrderBySortOrderAscKnowledgePointNameAsc(String parentKnowledgePointId);

    Optional<TopicTreeNodeDocument> findByParentKnowledgePointIdAndKnowledgePointId(String parentKnowledgePointId, String knowledgePointId);
}
