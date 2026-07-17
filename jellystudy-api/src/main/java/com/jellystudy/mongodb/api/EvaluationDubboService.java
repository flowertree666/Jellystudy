package com.jellystudy.mongodb.api;

import com.jellystudy.mongodb.domain.EvaluationRecordDocument;
import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.dto.EvaluateAnswerRequest;

import java.util.List;

public interface EvaluationDubboService {

    QuestionDocument evaluateQuestion(String questionId);

    QuestionDocument evaluateAnswer(String questionId, String answerId, EvaluateAnswerRequest request);

    String generateAnswer(String questionId);

    List<EvaluationRecordDocument> listQuestionRecords(String questionId, int limit);

    List<EvaluationRecordDocument> listAnswerRecords(String questionId, String answerId, int limit);
}
