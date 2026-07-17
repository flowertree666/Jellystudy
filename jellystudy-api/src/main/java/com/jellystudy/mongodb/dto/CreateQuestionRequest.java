package com.jellystudy.mongodb.dto;

import jakarta.validation.constraints.NotBlank;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public class CreateQuestionRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "title must not be blank")
    private String title;

    @NotBlank(message = "content must not be blank")
    private String content;

    @NotBlank(message = "authorId must not be blank")
    private String authorId;

    @NotBlank(message = "authorName must not be blank")
    private String authorName;

    private String courseId;
    private String courseName;
    private List<String> knowledgePointIds;
    private List<String> knowledgePointNames;
    private List<String> tags;

    public CreateQuestionRequest() {
    }

    public CreateQuestionRequest(
            String title,
            String content,
            String authorId,
            String authorName,
            String courseId,
            String courseName,
            List<String> knowledgePointIds,
            List<String> knowledgePointNames,
            List<String> tags
    ) {
        this.title = title;
        this.content = content;
        this.authorId = authorId;
        this.authorName = authorName;
        this.courseId = courseId;
        this.courseName = courseName;
        this.knowledgePointIds = knowledgePointIds;
        this.knowledgePointNames = knowledgePointNames;
        this.tags = tags;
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

    public List<String> getKnowledgePointIds() {
        return knowledgePointIds;
    }

    public void setKnowledgePointIds(List<String> knowledgePointIds) {
        this.knowledgePointIds = knowledgePointIds;
    }

    public List<String> getKnowledgePointNames() {
        return knowledgePointNames;
    }

    public void setKnowledgePointNames(List<String> knowledgePointNames) {
        this.knowledgePointNames = knowledgePointNames;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
