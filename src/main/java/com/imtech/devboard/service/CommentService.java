package com.imtech.devboard.service;

import com.imtech.devboard.dto.request.CreateCommentRequest;
import com.imtech.devboard.entity.Comment;
import com.imtech.devboard.entity.Task;
import com.imtech.devboard.entity.User;
import com.imtech.devboard.exception.ResourceNotFoundException;
import com.imtech.devboard.repository.CommentRepository;
import com.imtech.devboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final TaskService taskService;
    private final UserRepository userRepository;

    public List<Comment> getTaskComments(UUID taskId, UUID userId) {
        taskService.getTask(taskId, userId);
        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId);
    }

    @Transactional
    public Comment createComment(UUID taskId, CreateCommentRequest request, UUID userId) {
        Task task = taskService.getTask(taskId, userId);
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User"));
        Comment comment = Comment.builder()
                .task(task)
                .user(user)
                .content(request.content())
                .build();
        return commentRepository.save(comment);
    }

    @Transactional
    public void deleteComment(UUID id, UUID userId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", id.toString()));
        boolean isAuthor = comment.getUser().getId().equals(userId);
        boolean canAccessTask = taskService.getTask(comment.getTask().getId(), userId) != null;
        if (!isAuthor && !canAccessTask) {
            throw new SecurityException("Access denied");
        }
        commentRepository.delete(comment);
    }
}
