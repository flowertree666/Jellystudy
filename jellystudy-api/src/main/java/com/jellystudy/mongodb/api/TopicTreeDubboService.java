package com.jellystudy.mongodb.api;

import com.jellystudy.mongodb.dto.TopicTreeNodeResponse;

import java.util.List;

public interface TopicTreeDubboService {

    List<TopicTreeNodeResponse> listRoots();

    List<TopicTreeNodeResponse> listChildren(String knowledgePointId);

    List<TopicTreeNodeResponse> generateChildren(String knowledgePointId);
}
