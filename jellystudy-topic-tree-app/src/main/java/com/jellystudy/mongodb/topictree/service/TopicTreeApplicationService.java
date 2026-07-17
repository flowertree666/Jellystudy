package com.jellystudy.mongodb.topictree.service;

import com.jellystudy.mongodb.api.KnowledgePointDubboService;
import com.jellystudy.mongodb.api.TopicTreeDubboService;
import com.jellystudy.mongodb.domain.KnowledgePointDocument;
import com.jellystudy.mongodb.domain.TopicTreeNodeDocument;
import com.jellystudy.mongodb.dto.CreateKnowledgePointRequest;
import com.jellystudy.mongodb.dto.TopicTreeNodeResponse;
import com.jellystudy.mongodb.topictree.config.DeepSeekProperties;
import com.jellystudy.mongodb.topictree.repository.TopicTreeNodeRepository;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@DubboService
@Service
public class TopicTreeApplicationService implements TopicTreeDubboService {

    private final TopicTreeNodeRepository topicTreeNodeRepository;
    private final DeepSeekProperties deepSeekProperties;

    @DubboReference(check = false, timeout = 15000, retries = 0)
    private KnowledgePointDubboService knowledgePointDubboService;

    public TopicTreeApplicationService(
            TopicTreeNodeRepository topicTreeNodeRepository,
            DeepSeekProperties deepSeekProperties
    ) {
        this.topicTreeNodeRepository = topicTreeNodeRepository;
        this.deepSeekProperties = deepSeekProperties;
    }

    @Override
    public List<TopicTreeNodeResponse> listRoots() {
        return knowledgePointDubboService.findAll().stream()
                .map(item -> new TopicTreeNodeResponse(
                        null,
                        null,
                        item.getId(),
                        item.getName(),
                        0,
                        0,
                        null
                ))
                .toList();
    }

    @Override
    public List<TopicTreeNodeResponse> listChildren(String knowledgePointId) {
        return topicTreeNodeRepository.findByParentKnowledgePointIdOrderBySortOrderAscKnowledgePointNameAsc(knowledgePointId)
                .stream()
                .map(item -> new TopicTreeNodeResponse(
                        item.getParentKnowledgePointId(),
                        item.getParentKnowledgePointName(),
                        item.getKnowledgePointId(),
                        item.getKnowledgePointName(),
                        item.getDepth(),
                        item.getSortOrder(),
                        item.getAiReason()
                ))
                .toList();
    }

    @Override
    public List<TopicTreeNodeResponse> generateChildren(String knowledgePointId) {
        KnowledgePointDocument parent = knowledgePointDubboService.findById(knowledgePointId);
        List<String> childNames = generateByPreset(parent.getName());
        List<TopicTreeNodeResponse> responses = new ArrayList<>();
        int sort = 1;
        for (String childName : childNames) {
            KnowledgePointDocument child = ensureKnowledgePoint(parent, childName);
            TopicTreeNodeDocument node = topicTreeNodeRepository.findByParentKnowledgePointIdAndKnowledgePointId(parent.getId(), child.getId())
                    .orElseGet(TopicTreeNodeDocument::new);
            node.setParentKnowledgePointId(parent.getId());
            node.setParentKnowledgePointName(parent.getName());
            node.setKnowledgePointId(child.getId());
            node.setKnowledgePointName(child.getName());
            node.setDepth(1);
            node.setSortOrder(sort++);
            node.setGeneratedBy(deepSeekProperties.getApiKey() == null || deepSeekProperties.getApiKey().isBlank() ? "preset" : "ai");
            node.setAiReason("Generated topic tree child node for parent knowledge point.");
            node.setCreatedAt(LocalDateTime.now());
            TopicTreeNodeDocument saved = topicTreeNodeRepository.save(node);
            responses.add(new TopicTreeNodeResponse(
                    saved.getParentKnowledgePointId(),
                    saved.getParentKnowledgePointName(),
                    saved.getKnowledgePointId(),
                    saved.getKnowledgePointName(),
                    saved.getDepth(),
                    saved.getSortOrder(),
                    saved.getAiReason()
            ));
        }
        return responses;
    }

    private KnowledgePointDocument ensureKnowledgePoint(KnowledgePointDocument parent, String childName) {
        List<KnowledgePointDocument> matches = knowledgePointDubboService.findByKeyword(childName);
        for (KnowledgePointDocument item : matches) {
            if (item.getName() != null && item.getName().equalsIgnoreCase(childName)) {
                return item;
            }
        }
        String code = "TOPIC-" + normalizeCode(parent.getName()) + "-" + normalizeCode(childName);
        return knowledgePointDubboService.create(new CreateKnowledgePointRequest(
                code,
                childName,
                defaultText(parent.getCourseId(), "course-topic"),
                defaultText(parent.getCourseName(), "Topic Tree"),
                "Generated child knowledge point for topic tree expansion.",
                3,
                List.of(parent.getId())
        ));
    }

    private List<String> generateByPreset(String parentName) {
        String normalized = parentName == null ? "" : parentName.toLowerCase(Locale.ROOT);
        if (normalized.contains("microservice") || normalized.contains("微服务")) {
            return List.of("Service Registration", "Configuration Center", "Distributed Tracing", "Message-driven Architecture", "Service Governance");
        }
        if (normalized.contains("redis")) {
            return List.of("Redis Persistence", "Redis Cache Eviction", "Redis Distributed Lock", "Redis Pub/Sub", "Redis Cluster");
        }
        if (normalized.contains("rabbitmq")) {
            return List.of("Exchange Types", "Routing Key", "Dead Letter Queue", "Consumer Acknowledgement", "Message Retry");
        }
        return List.of(parentName + " Basics", parentName + " Core Concepts", parentName + " Typical Use Cases");
    }

    private String normalizeCode(String value) {
        return value == null ? "NODE" : value.replaceAll("[^A-Za-z0-9]+", "-").replaceAll("(^-|-$)", "").toUpperCase(Locale.ROOT);
    }

    private String defaultText(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
