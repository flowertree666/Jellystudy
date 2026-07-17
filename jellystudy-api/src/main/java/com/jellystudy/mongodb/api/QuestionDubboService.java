package com.jellystudy.mongodb.api;

import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.dto.CreateAnswerRequest;
import com.jellystudy.mongodb.dto.CreateCommentRequest;
import com.jellystudy.mongodb.dto.CreateQuestionRequest;
import com.jellystudy.mongodb.dto.HotAnswerResponse;
import com.jellystudy.mongodb.dto.QuestionLeaderboardItem;
import com.jellystudy.mongodb.dto.QuestionCountResponse;
import com.jellystudy.mongodb.dto.QuestionViewHistoryItem;
import com.jellystudy.mongodb.dto.SupportRequest;
import com.jellystudy.mongodb.dto.UpdateAnswerRequest;
import com.jellystudy.mongodb.dto.UpdateCommentRequest;
import com.jellystudy.mongodb.dto.UpdateQuestionRequest;

import java.util.List;

public interface QuestionDubboService {

    QuestionDocument create(CreateQuestionRequest request);

    List<QuestionDocument> findAll(int limit);

    QuestionDocument findById(String id);

    QuestionDocument getDetail(String id, String viewerUserId);

    QuestionDocument update(String id, UpdateQuestionRequest request);

    void delete(String id, String operatorUserId);

    QuestionDocument addAnswer(String questionId, CreateAnswerRequest request);

    QuestionDocument updateAnswer(String questionId, String answerId, UpdateAnswerRequest request);

    void deleteAnswer(String questionId, String answerId, String operatorUserId);

    QuestionDocument addComment(String questionId, CreateCommentRequest request);

    QuestionDocument updateComment(String questionId, String commentId, UpdateCommentRequest request);

    void deleteComment(String questionId, String commentId, String operatorUserId);

    QuestionDocument support(String questionId, SupportRequest request);

    QuestionDocument cancelSupport(String questionId, SupportRequest request);

    QuestionCountResponse countQuestions();

    QuestionDocument findHottestQuestion();

    List<QuestionLeaderboardItem> findPopularQuestions(int limit);

    List<QuestionDocument> findMostViewedQuestions(int limit);

    List<QuestionViewHistoryItem> findRecentViewHistory(String viewerUserId, int limit);

    List<HotAnswerResponse> findHighSupportAnswers(int limit);

    List<QuestionDocument> findRecommendations();

    List<QuestionDocument> findByKnowledgePointKeyword(String keyword);

    List<QuestionDocument> findByKnowledgePoint(String knowledgePointId);

    long countActiveQuestionsByKnowledgePoint(String knowledgePointId);
}
