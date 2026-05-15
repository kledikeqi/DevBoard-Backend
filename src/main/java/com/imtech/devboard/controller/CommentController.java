package com.imtech.devboard.controller;

import com.imtech.devboard.dto.request.CreateCommentRequest;
import com.imtech.devboard.dto.response.CommentResponse;
import com.imtech.devboard.entity.User;
import com.imtech.devboard.security.annotation.CurrentUser;
import com.imtech.devboard.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Comments", description = "Task comment endpoints")
public class CommentController {
    private final CommentService commentService;

    @GetMapping("/tasks/{taskId}/comments")
    @Operation(summary = "List comments for a task")
    public ResponseEntity<List<CommentResponse>> getTaskComments(
            @PathVariable UUID taskId, @CurrentUser User user) {
        return ResponseEntity.ok(commentService.getTaskComments(taskId, user.getId()).stream()
                .map(CommentResponse::from)
                .toList());
    }

    @PostMapping("/tasks/{taskId}/comments")
    @Operation(summary = "Add comment to a task")
    public ResponseEntity<CommentResponse> create(
            @PathVariable UUID taskId,
            @Valid @RequestBody CreateCommentRequest request,
            @CurrentUser User user) {
        return ResponseEntity.ok(CommentResponse.from(commentService.createComment(taskId, request, user.getId())));
    }

    @DeleteMapping("/comments/{id}")
    @Operation(summary = "Delete a comment")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @CurrentUser User user) {
        commentService.deleteComment(id, user.getId());
        return ResponseEntity.noContent().build();
    }
}
