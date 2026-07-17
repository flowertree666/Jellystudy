package com.jellystudy.mongodb.growth.repository;

import com.jellystudy.mongodb.domain.GrowthRecordDocument;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface GrowthRecordRepository extends MongoRepository<GrowthRecordDocument, String> {

    List<GrowthRecordDocument> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);
}
