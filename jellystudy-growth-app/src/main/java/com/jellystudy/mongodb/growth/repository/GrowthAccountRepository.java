package com.jellystudy.mongodb.growth.repository;

import com.jellystudy.mongodb.domain.GrowthAccountDocument;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface GrowthAccountRepository extends MongoRepository<GrowthAccountDocument, String> {

    Optional<GrowthAccountDocument> findByUserId(String userId);

    List<GrowthAccountDocument> findByOrderByTotalPointsDescUpdatedAtAsc(Pageable pageable);
}
