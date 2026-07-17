package com.jellystudy.mongodb.dto;

import jakarta.validation.constraints.NotBlank;

import java.io.Serial;
import java.io.Serializable;

public class CreateAnswerRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "authorId must not be blank")
    private String authorId;

    @NotBlank(message = "authorName must not be blank")
    private String authorName;

    private String parentAnswerId;

    @NotBlank(message = "content must not be blank")
    private String content;

    public CreateAnswerRequest() {
    }

    public CreateAnswerRequest(String authorId, String authorName, String parentAnswerId, String content) {
        this.authorId = authorId;
        this.authorName = authorName;
        this.parentAnswerId = parentAnswerId;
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

    public String getParentAnswerId() {
        return parentAnswerId;
    }

    public void setParentAnswerId(String parentAnswerId) {
        this.parentAnswerId = parentAnswerId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
