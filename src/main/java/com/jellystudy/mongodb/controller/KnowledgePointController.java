package com.jellystudy.mongodb.controller;

import com.jellystudy.mongodb.domain.KnowledgePointDocument;
import com.jellystudy.mongodb.dto.CreateKnowledgePointRequest;
import com.jellystudy.mongodb.dto.UpdateKnowledgePointRequest;
import com.jellystudy.mongodb.service.KnowledgePointService;
import jakarta.validation.Valid;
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
public class KnowledgePointController {

    private final KnowledgePointService knowledgePointService;

    public KnowledgePointController(KnowledgePointService knowledgePointService) {
        this.knowledgePointService = knowledgePointService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KnowledgePointDocument create(@Valid @RequestBody CreateKnowledgePointRequest request) {
        return knowledgePointService.create(request);
    }

    @GetMapping
    public List<KnowledgePointDocument> findAll() {
        return knowledgePointService.findAll();
    }

    @GetMapping("/search")
    public List<KnowledgePointDocument> search(@RequestParam String keyword) {
        return knowledgePointService.findByKeyword(keyword);
    }

    @GetMapping("/{id}")
    public KnowledgePointDocument findById(@PathVariable String id) {
        return knowledgePointService.findById(id);
    }

    @PutMapping("/{id}")
    public KnowledgePointDocument update(@PathVariable String id, @Valid @RequestBody UpdateKnowledgePointRequest request) {
        return knowledgePointService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        knowledgePointService.delete(id);
    }
}
