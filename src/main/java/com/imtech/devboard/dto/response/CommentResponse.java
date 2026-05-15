package com.imtech.devboard.dto.response;

import com.imtech.devboard.entity.Comment;

import java.util.UUID;

public record CommentResponse(
        UUID id,
        UUID taskId,
        UUID userId,
        String authorName,
        String content,
        String createdAt,
        String updatedAt) {
    public static CommentResponse from(Comment comment) {
        String authorName = comment.getUser().getFirstName() + " " + comment.getUser().getLastName();
        return new CommentResponse(
                comment.getId(),
                comment.getTask().getId(),
                comment.getUser().getId(),
                authorName,
                comment.getContent(),
                comment.getCreatedAt().toString(),
                comment.getUpdatedAt().toString());
    }
}
