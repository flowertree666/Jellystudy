package com.jellystudy.mongodb.topictree.controller;

import com.jellystudy.mongodb.api.TopicTreeDubboService;
import com.jellystudy.mongodb.dto.TopicTreeNodeResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/topic-tree")
public class TopicTreeController {

    private final TopicTreeDubboService topicTreeDubboService;

    public TopicTreeController(TopicTreeDubboService topicTreeDubboService) {
        this.topicTreeDubboService = topicTreeDubboService;
    }

    @GetMapping("/roots")
    public List<TopicTreeNodeResponse> roots() {
        return topicTreeDubboService.listRoots();
    }

    @GetMapping("/{knowledgePointId}/children")
    public List<TopicTreeNodeResponse> children(@PathVariable String knowledgePointId) {
        return topicTreeDubboService.listChildren(knowledgePointId);
    }

    @PostMapping("/{knowledgePointId}/children/generate")
    public List<TopicTreeNodeResponse> generate(@PathVariable String knowledgePointId) {
        return topicTreeDubboService.generateChildren(knowledgePointId);
    }
}
