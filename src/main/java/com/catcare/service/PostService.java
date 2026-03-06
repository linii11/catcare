package com.catcare.service;

import com.catcare.dto.PostWithStats;
import com.catcare.entity.Comment;
import com.catcare.entity.Post;
import com.catcare.entity.PostLike;
import com.catcare.entity.User;
import com.catcare.repository.CommentRepository;
import com.catcare.repository.PostLikeRepository;
import com.catcare.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;

    public PostService(PostRepository postRepository, CommentRepository commentRepository,
                       PostLikeRepository postLikeRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.postLikeRepository = postLikeRepository;
    }

    public List<PostWithStats> findAllForList(Long currentUserId) {
        List<Post> posts = postRepository.findAllWithUserOrderByCreatedAtDesc();
        List<PostWithStats> result = new ArrayList<>();
        for (Post p : posts) {
            long likeCount = postLikeRepository.countByPostId(p.getId());
            long commentCount = commentRepository.findByPostIdOrderByCreatedAtAsc(p.getId()).size();
            boolean liked = currentUserId != null && postLikeRepository.existsByPostIdAndUserId(p.getId(), currentUserId);
            result.add(new PostWithStats(p, likeCount, commentCount, liked));
        }
        return result;
    }

    public Optional<PostWithStats> findByIdForDetail(Long postId, Long currentUserId) {
        return postRepository.findById(postId)
                .map(post -> {
                    long likeCount = postLikeRepository.countByPostId(post.getId());
                    List<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(post.getId());
                    boolean liked = currentUserId != null && postLikeRepository.existsByPostIdAndUserId(post.getId(), currentUserId);
                    return new PostWithStats(post, likeCount, comments.size(), liked);
                });
    }

    public List<Comment> getCommentsByPostId(Long postId) {
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
    }

    @Transactional
    public Post createPost(User user, String content, String imageUrl) {
        Post post = new Post();
        post.setUser(user);
        post.setContent(content != null ? content.trim() : "");
        post.setImageUrl(imageUrl);
        post.setCreatedAt(LocalDateTime.now());
        return postRepository.save(post);
    }

    @Transactional
    public Optional<Comment> addComment(Long postId, User user, String content) {
        if (content == null || content.trim().isEmpty()) return Optional.empty();
        return postRepository.findById(postId)
                .map(post -> {
                    Comment c = new Comment();
                    c.setPost(post);
                    c.setUser(user);
                    c.setContent(content.trim());
                    c.setCreatedAt(LocalDateTime.now());
                    return commentRepository.save(c);
                });
    }

    @Transactional
    public boolean toggleLike(Long postId, User user) {
        Optional<Post> postOpt = postRepository.findById(postId);
        if (postOpt.isEmpty()) return false;
        boolean existed = postLikeRepository.existsByPostIdAndUserId(postId, user.getId());
        if (existed) {
            postLikeRepository.deleteByPostIdAndUserId(postId, user.getId());
            return false;
        } else {
            PostLike like = new PostLike();
            like.setPost(postOpt.get());
            like.setUser(user);
            like.setCreatedAt(LocalDateTime.now());
            postLikeRepository.save(like);
            return true;
        }
    }
}
