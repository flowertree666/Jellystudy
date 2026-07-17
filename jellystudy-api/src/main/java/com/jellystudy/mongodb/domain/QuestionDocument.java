package com.jellystudy.mongodb.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "questions")
@CompoundIndexes({
        @CompoundIndex(name = "question_hot_idx", def = "{'status': 1, 'stats.hotScore': -1, 'updatedAt': -1}"),
        @CompoundIndex(name = "question_recommend_idx", def = "{'status': 1, 'stats.recommendationScore': -1, 'updatedAt': -1}"),
        @CompoundIndex(name = "question_kp_idx", def = "{'knowledgePointIds': 1, 'status': 1, 'updatedAt': -1}")
})
public class QuestionDocument implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private String id;
    private String title;
    private String content;
    private String authorId;
    private String authorName;
    private String courseId;
    private String courseName;
    private List<String> tags = new ArrayList<>();
    private List<String> knowledgePointIds = new ArrayList<>();
    private List<KnowledgePointRef> knowledgePoints = new ArrayList<>();
    private List<String> likedUserIds = new ArrayList<>();
    private Integer likeCount = 0;
    private QuestionEvaluationResult evaluation;
    private List<AnswerItem> answers = new ArrayList<>();
    private List<CommentItem> comments = new ArrayList<>();
    private QuestionStats stats = new QuestionStats();
    private QuestionStatus status = QuestionStatus.OPEN;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<String> getKnowledgePointIds() {
        return knowledgePointIds;
    }

    public void setKnowledgePointIds(List<String> knowledgePointIds) {
        this.knowledgePointIds = knowledgePointIds;
    }

    public List<KnowledgePointRef> getKnowledgePoints() {
        return knowledgePoints;
    }

    public void setKnowledgePoints(List<KnowledgePointRef> knowledgePoints) {
        this.knowledgePoints = knowledgePoints;
    }

    public List<String> getLikedUserIds() {
        return likedUserIds;
    }

    public void setLikedUserIds(List<String> likedUserIds) {
        this.likedUserIds = likedUserIds;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public QuestionEvaluationResult getEvaluation() {
        return evaluation;
    }

    public void setEvaluation(QuestionEvaluationResult evaluation) {
        this.evaluation = evaluation;
    }

    public List<AnswerItem> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerItem> answers) {
        this.answers = answers;
    }

    public List<CommentItem> getComments() {
        return comments;
    }

    public void setComments(List<CommentItem> comments) {
        this.comments = comments;
    }

    public QuestionStats getStats() {
        return stats;
    }

    public void setStats(QuestionStats stats) {
        this.stats = stats;
    }

    public QuestionStatus getStatus() {
        return status;
    }

    public void setStatus(QuestionStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static class KnowledgePointRef implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;
        private String knowledgePointId;
        private String knowledgePointName;

        public String getKnowledgePointId() {
            return knowledgePointId;
        }

        public void setKnowledgePointId(String knowledgePointId) {
            this.knowledgePointId = knowledgePointId;
        }

        public String getKnowledgePointName() {
            return knowledgePointName;
        }

        public void setKnowledgePointName(String knowledgePointName) {
            this.knowledgePointName = knowledgePointName;
        }
    }

    public static class AnswerItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;
        private String answerId;
        private String parentAnswerId;
        private String rootAnswerId;
        private String path;
        private Integer level;
        private String replyToAnswerId;
        private String replyToAuthorId;
        private String replyToAuthorName;
        private String authorId;
        private String authorName;
        private String content;
        private Boolean deleted = false;
        private List<String> likedUserIds = new ArrayList<>();
        private Integer likeCount = 0;
        private Boolean accepted = false;
        private AnswerEvaluationResult evaluation;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public String getAnswerId() {
            return answerId;
        }

        public void setAnswerId(String answerId) {
            this.answerId = answerId;
        }

        public String getParentAnswerId() {
            return parentAnswerId;
        }

        public void setParentAnswerId(String parentAnswerId) {
            this.parentAnswerId = parentAnswerId;
        }

        public String getRootAnswerId() {
            return rootAnswerId;
        }

        public void setRootAnswerId(String rootAnswerId) {
            this.rootAnswerId = rootAnswerId;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public Integer getLevel() {
            return level;
        }

        public void setLevel(Integer level) {
            this.level = level;
        }

        public String getReplyToAnswerId() {
            return replyToAnswerId;
        }

        public void setReplyToAnswerId(String replyToAnswerId) {
            this.replyToAnswerId = replyToAnswerId;
        }

        public String getReplyToAuthorId() {
            return replyToAuthorId;
        }

        public void setReplyToAuthorId(String replyToAuthorId) {
            this.replyToAuthorId = replyToAuthorId;
        }

        public String getReplyToAuthorName() {
            return replyToAuthorName;
        }

        public void setReplyToAuthorName(String replyToAuthorName) {
            this.replyToAuthorName = replyToAuthorName;
        }

        public String getAuthorId() {
            return authorId;
        }

        public void setAuthorId(String authorId) {
            this.authorId = authorId;
        }

        public String getAuthorName() {
            return authorName;
        }

        public void setAuthorName(String authorName) {
            this.authorName = authorName;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public Boolean getDeleted() {
            return deleted;
        }

        public void setDeleted(Boolean deleted) {
            this.deleted = deleted;
        }

        public List<String> getLikedUserIds() {
            return likedUserIds;
        }

        public void setLikedUserIds(List<String> likedUserIds) {
            this.likedUserIds = likedUserIds;
        }

        public Integer getLikeCount() {
            return likeCount;
        }

        public void setLikeCount(Integer likeCount) {
            this.likeCount = likeCount;
        }

        public Boolean getAccepted() {
            return accepted;
        }

        public void setAccepted(Boolean accepted) {
            this.accepted = accepted;
        }

        public AnswerEvaluationResult getEvaluation() {
            return evaluation;
        }

        public void setEvaluation(AnswerEvaluationResult evaluation) {
            this.evaluation = evaluation;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }
    }

    public static class CommentItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;
        private String commentId;
        private CommentTargetType targetType;
        private String targetId;
        private String parentCommentId;
        private String rootCommentId;
        private String path;
        private Integer level;
        private String authorId;
        private String authorName;
        private String content;
        private Boolean deleted = false;
        private List<String> likedUserIds = new ArrayList<>();
        private Integer likeCount = 0;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public String getCommentId() {
            return commentId;
        }

        public void setCommentId(String commentId) {
            this.commentId = commentId;
        }

        public CommentTargetType getTargetType() {
            return targetType;
        }

        public void setTargetType(CommentTargetType targetType) {
            this.targetType = targetType;
        }

        public String getTargetId() {
            return targetId;
        }

        public void setTargetId(String targetId) {
            this.targetId = targetId;
        }

        public String getParentCommentId() {
            return parentCommentId;
        }

        public void setParentCommentId(String parentCommentId) {
            this.parentCommentId = parentCommentId;
        }

        public String getRootCommentId() {
            return rootCommentId;
        }

        public void setRootCommentId(String rootCommentId) {
            this.rootCommentId = rootCommentId;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public Integer getLevel() {
            return level;
        }

        public void setLevel(Integer level) {
            this.level = level;
        }

        public String getAuthorId() {
            return authorId;
        }

        public void setAuthorId(String authorId) {
            this.authorId = authorId;
        }

        public String getAuthorName() {
            return authorName;
        }

        public void setAuthorName(String authorName) {
            this.authorName = authorName;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public Boolean getDeleted() {
            return deleted;
        }

        public void setDeleted(Boolean deleted) {
            this.deleted = deleted;
        }

        public List<String> getLikedUserIds() {
            return likedUserIds;
        }

        public void setLikedUserIds(List<String> likedUserIds) {
            this.likedUserIds = likedUserIds;
        }

        public Integer getLikeCount() {
            return likeCount;
        }

        public void setLikeCount(Integer likeCount) {
            this.likeCount = likeCount;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }
    }

    public static class QuestionStats implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;
        private Integer rootAnswerCount = 0;
        private Integer answerCount = 0;
        private Integer answerReplyCount = 0;
        private Integer commentCount = 0;
        private Integer totalSupportCount = 0;
        private Integer hotScore = 0;
        private Integer recommendationScore = 0;

        public Integer getRootAnswerCount() {
            return rootAnswerCount;
        }

        public void setRootAnswerCount(Integer rootAnswerCount) {
            this.rootAnswerCount = rootAnswerCount;
        }

        public Integer getAnswerCount() {
            return answerCount;
        }

        public void setAnswerCount(Integer answerCount) {
            this.answerCount = answerCount;
        }

        public Integer getAnswerReplyCount() {
            return answerReplyCount;
        }

        public void setAnswerReplyCount(Integer answerReplyCount) {
            this.answerReplyCount = answerReplyCount;
        }

        public Integer getCommentCount() {
            return commentCount;
        }

        public void setCommentCount(Integer commentCount) {
            this.commentCount = commentCount;
        }

        public Integer getTotalSupportCount() {
            return totalSupportCount;
        }

        public void setTotalSupportCount(Integer totalSupportCount) {
            this.totalSupportCount = totalSupportCount;
        }

        public Integer getHotScore() {
            return hotScore;
        }

        public void setHotScore(Integer hotScore) {
            this.hotScore = hotScore;
        }

        public Integer getRecommendationScore() {
            return recommendationScore;
        }

        public void setRecommendationScore(Integer recommendationScore) {
            this.recommendationScore = recommendationScore;
        }
    }

    public static class QuestionEvaluationResult implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;
        private String recordId;
        private String model;
        private List<String> extractedKnowledgePoints = new ArrayList<>();
        private DifficultyLevel difficultyLevel;
        private String rationale;
        private LocalDateTime evaluatedAt;

        public String getRecordId() {
            return recordId;
        }

        public void setRecordId(String recordId) {
            this.recordId = recordId;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public List<String> getExtractedKnowledgePoints() {
            return extractedKnowledgePoints;
        }

        public void setExtractedKnowledgePoints(List<String> extractedKnowledgePoints) {
            this.extractedKnowledgePoints = extractedKnowledgePoints;
        }

        public DifficultyLevel getDifficultyLevel() {
            return difficultyLevel;
        }

        public void setDifficultyLevel(DifficultyLevel difficultyLevel) {
            this.difficultyLevel = difficultyLevel;
        }

        public String getRationale() {
            return rationale;
        }

        public void setRationale(String rationale) {
            this.rationale = rationale;
        }

        public LocalDateTime getEvaluatedAt() {
            return evaluatedAt;
        }

        public void setEvaluatedAt(LocalDateTime evaluatedAt) {
            this.evaluatedAt = evaluatedAt;
        }
    }

    public static class AnswerEvaluationResult implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;
        private String recordId;
        private String model;
        private AnswerScoreType scoreType;
        private Double score;
        private String rationale;
        private LocalDateTime evaluatedAt;

        public String getRecordId() {
            return recordId;
        }

        public void setRecordId(String recordId) {
            this.recordId = recordId;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public AnswerScoreType getScoreType() {
            return scoreType;
        }

        public void setScoreType(AnswerScoreType scoreType) {
            this.scoreType = scoreType;
        }

        public Double getScore() {
            return score;
        }

        public void setScore(Double score) {
            this.score = score;
        }

        public String getRationale() {
            return rationale;
        }

        public void setRationale(String rationale) {
            this.rationale = rationale;
        }

        public LocalDateTime getEvaluatedAt() {
            return evaluatedAt;
        }

        public void setEvaluatedAt(LocalDateTime evaluatedAt) {
            this.evaluatedAt = evaluatedAt;
        }
    }
}
