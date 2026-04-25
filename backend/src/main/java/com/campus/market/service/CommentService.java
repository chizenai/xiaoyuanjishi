package com.campus.market.service;

import com.campus.market.dto.CreateCommentRequest;
import com.campus.market.entity.Comment;
import com.campus.market.entity.Post;
import com.campus.market.entity.User;
import com.campus.market.repository.CommentRepository;
import com.campus.market.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private PointsService pointsService;

    public List<Comment> getCommentsByPostId(Long postId) {
        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId);
    }

    public List<Comment> getCommentsByUserId(Long userId) {
        return commentRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Comment createComment(CreateCommentRequest request, User user) {
        Post post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setUser(user);
        comment.setPost(post);

        Comment savedComment = commentRepository.save(comment);
        
        pointsService.addPointsForCreateComment(user, savedComment.getId());
        
        return savedComment;
    }

    @Transactional
    public void deleteComment(Long id, User user) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        if (!comment.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权删除此评论");
        }

        commentRepository.delete(comment);
    }

    public int getCommentCountByPostId(Long postId) {
        return commentRepository.countByPostId(postId);
    }
}
