package com.jellystudy.mongodb.growth.repository;

import com.jellystudy.mongodb.domain.AiGrowthReportDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface AiGrowthReportRepository extends MongoRepository<AiGrowthReportDocument, String> {

    Optional<AiGrowthReportDocument> findTopByUserIdOrderByCreatedAtDesc(String userId);
}
