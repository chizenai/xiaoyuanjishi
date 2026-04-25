package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.dto.CreatePostRequest;
import com.campus.market.dto.PageResponse;
import com.campus.market.entity.Post;
import com.campus.market.entity.User;
import com.campus.market.service.AuthService;
import com.campus.market.service.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ApiResponse<PageResponse<Post>> getAllPosts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Post> postsPage;
        if (keyword != null && !keyword.isEmpty()) {
            postsPage = postService.searchPosts(keyword, page, size);
        } else if (category != null && !category.isEmpty()) {
            postsPage = postService.getPostsByCategory(category, page, size);
        } else {
            postsPage = postService.getAllPosts(page, size);
        }
        
        postsPage.getContent().forEach(post -> {
            if (post.getUser() != null) {
                post.getUser().setPassword(null);
            }
            if (post.getComments() != null) {
                post.getComments().forEach(comment -> {
                    if (comment.getUser() != null) {
                        comment.getUser().setPassword(null);
                    }
                });
            }
        });
        
        return ApiResponse.success(PageResponse.fromPage(postsPage));
    }

    @GetMapping("/{id}")
    public ApiResponse<Post> getPostById(@PathVariable Long id) {
        Optional<Post> postOpt = postService.getPostById(id);
        if (postOpt.isEmpty()) {
            return ApiResponse.error("帖子不存在");
        }
        
        Post post = postOpt.get();
        if (post.getUser() != null) {
            post.getUser().setPassword(null);
        }
        if (post.getComments() != null) {
            post.getComments().forEach(comment -> {
                if (comment.getUser() != null) {
                    comment.getUser().setPassword(null);
                }
            });
        }
        
        return ApiResponse.success(post);
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<PageResponse<Post>> getPostsByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Post> postsPage = postService.getPostsByUserId(userId, page, size);
        postsPage.getContent().forEach(post -> {
            if (post.getUser() != null) {
                post.getUser().setPassword(null);
            }
        });
        return ApiResponse.success(PageResponse.fromPage(postsPage));
    }

    @PostMapping
    public ApiResponse<Post> createPost(@Valid @RequestBody CreatePostRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        String username = authentication.getName();
        User user = authService.getByUsername(username);
        
        try {
            Post post = postService.createPost(request, user);
            if (post.getUser() != null) {
                post.getUser().setPassword(null);
            }
            return ApiResponse.success("发布成功", post);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<Post> updatePost(@PathVariable Long id, @Valid @RequestBody CreatePostRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        String username = authentication.getName();
        User user = authService.getByUsername(username);
        
        try {
            Post post = postService.updatePost(id, request, user);
            if (post.getUser() != null) {
                post.getUser().setPassword(null);
            }
            return ApiResponse.success("更新成功", post);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deletePost(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        String username = authentication.getName();
        User user = authService.getByUsername(username);
        
        try {
            postService.deletePost(id, user);
            return ApiResponse.success("删除成功", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
