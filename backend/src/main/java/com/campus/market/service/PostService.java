package com.campus.market.service;

import com.campus.market.dto.CreatePostRequest;
import com.campus.market.entity.Post;
import com.campus.market.entity.User;
import com.campus.market.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private PointsService pointsService;

    public List<Post> getAllPosts() {
        return postRepository.findAllActiveWithPinned();
    }

    public Page<Post> getAllPosts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return postRepository.findAllActiveWithPinned(pageable);
    }

    public List<Post> getPostsByCategory(String category) {
        return postRepository.findByCategoryActiveWithPinned(category);
    }

    public Page<Post> getPostsByCategory(String category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return postRepository.findByCategoryActiveWithPinned(category, pageable);
    }

    public List<Post> searchPosts(String keyword) {
        return postRepository.searchPosts(keyword, "active");
    }

    public Page<Post> searchPosts(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return postRepository.searchPosts(keyword, "active", pageable);
    }

    public Optional<Post> getPostById(Long id) {
        return postRepository.findById(id);
    }

    public List<Post> getPostsByUserId(Long userId) {
        return postRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Page<Post> getPostsByUserId(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return postRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional
    public Post createPost(CreatePostRequest request, User user) {
        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setCategory(request.getCategory());
        post.setImages(request.getImages());
        post.setPrice(request.getPrice());
        post.setStatus("active");
        post.setUser(user);
        Post savedPost = postRepository.save(post);
        
        pointsService.addPointsForCreatePost(user, savedPost.getId());
        
        return savedPost;
    }

    @Transactional
    public Post updatePost(Long id, CreatePostRequest request, User user) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        if (!post.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权编辑此帖子");
        }

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setCategory(request.getCategory());
        post.setImages(request.getImages());
        post.setPrice(request.getPrice());

        return postRepository.save(post);
    }

    @Transactional
    public void deletePost(Long id, User user) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        if (!post.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权删除此帖子");
        }

        post.setStatus("deleted");
        postRepository.save(post);
    }
}
