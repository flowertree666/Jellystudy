package com.jellystudy.mongodb.question.controller;

import com.jellystudy.mongodb.api.KnowledgePointDubboService;
import com.jellystudy.mongodb.domain.KnowledgePointDocument;
import com.jellystudy.mongodb.dto.CreateKnowledgePointRequest;
import com.jellystudy.mongodb.dto.UpdateKnowledgePointRequest;
import jakarta.validation.Valid;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge-points")
public class KnowledgePointProxyController {

    @DubboReference(check = false, timeout = 15000, retries = 0)
    private KnowledgePointDubboService knowledgePointDubboService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KnowledgePointDocument create(@Valid @RequestBody CreateKnowledgePointRequest request) {
        return knowledgePointDubboService.create(request);
    }

    @GetMapping
    public List<KnowledgePointDocument> findAll() {
        return knowledgePointDubboService.findAll();
    }

    @GetMapping("/search")
    public List<KnowledgePointDocument> search(@RequestParam String keyword) {
        return knowledgePointDubboService.findByKeyword(keyword);
    }

    @GetMapping("/{id}")
    public KnowledgePointDocument findById(@PathVariable String id) {
        return knowledgePointDubboService.findById(id);
    }

    @PutMapping("/{id}")
    public KnowledgePointDocument update(@PathVariable String id, @Valid @RequestBody UpdateKnowledgePointRequest request) {
        return knowledgePointDubboService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        knowledgePointDubboService.delete(id);
    }
}
