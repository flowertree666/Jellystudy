package com.jellystudy.mongodb.question.controller;

import com.jellystudy.mongodb.dto.TopicTreeNodeResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.List;

@RestController
@RequestMapping("/api/topic-tree")
public class TopicTreeProxyController {

    private final RestClient restClient;

    public TopicTreeProxyController(@Value("${topic-tree.proxy.base-url:http://topic-tree-app:8080}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @GetMapping("/roots")
    public List<TopicTreeNodeResponse> roots() {
        return restClient.get()
                .uri("/api/topic-tree/roots")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    @GetMapping("/{knowledgePointId}/children")
    public List<TopicTreeNodeResponse> children(@PathVariable String knowledgePointId) {
        return restClient.get()
                .uri("/api/topic-tree/{knowledgePointId}/children", knowledgePointId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    @PostMapping("/{knowledgePointId}/children/generate")
    public List<TopicTreeNodeResponse> generate(@PathVariable String knowledgePointId) {
        return restClient.post()
                .uri("/api/topic-tree/{knowledgePointId}/children/generate", knowledgePointId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }
}
