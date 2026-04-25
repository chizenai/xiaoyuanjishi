package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.dto.CreateCommentRequest;
import com.campus.market.entity.Comment;
import com.campus.market.entity.User;
import com.campus.market.service.AuthService;
import com.campus.market.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private AuthService authService;

    @GetMapping("/post/{postId}")
    public ApiResponse<List<Comment>> getCommentsByPostId(@PathVariable Long postId) {
        List<Comment> comments = commentService.getCommentsByPostId(postId);
        comments.forEach(comment -> {
            if (comment.getUser() != null) {
                comment.getUser().setPassword(null);
            }
        });
        return ApiResponse.success(comments);
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<List<Comment>> getCommentsByUserId(@PathVariable Long userId) {
        List<Comment> comments = commentService.getCommentsByUserId(userId);
        comments.forEach(comment -> {
            if (comment.getUser() != null) {
                comment.getUser().setPassword(null);
            }
        });
        return ApiResponse.success(comments);
    }

    @GetMapping("/count/{postId}")
    public ApiResponse<Integer> getCommentCountByPostId(@PathVariable Long postId) {
        int count = commentService.getCommentCountByPostId(postId);
        return ApiResponse.success(count);
    }

    @PostMapping
    public ApiResponse<Comment> createComment(@Valid @RequestBody CreateCommentRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        String username = authentication.getName();
        User user = authService.getByUsername(username);
        
        try {
            Comment comment = commentService.createComment(request, user);
            if (comment.getUser() != null) {
                comment.getUser().setPassword(null);
            }
            return ApiResponse.success("评论成功", comment);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteComment(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        String username = authentication.getName();
        User user = authService.getByUsername(username);
        
        try {
            commentService.deleteComment(id, user);
            return ApiResponse.success("删除成功", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
