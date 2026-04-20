package com.catcare.service;

import com.catcare.dto.PostWithStats;
import com.catcare.entity.Comment;
import com.catcare.entity.Post;
import com.catcare.entity.PostLike;
import com.catcare.entity.User;
import com.catcare.repository.CommentRepository;
import com.catcare.repository.PostLikeRepository;
import com.catcare.repository.PostRepository;
import com.catcare.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;
    private final UserRepository userRepository;

    public PostService(PostRepository postRepository, CommentRepository commentRepository,
                       PostLikeRepository postLikeRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.postLikeRepository = postLikeRepository;
        this.userRepository = userRepository;
    }

    public List<Post> findByUser(User user) {
        if (user == null) return List.of();
        return postRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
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

    /**
     * 首页「热门动态」：按点赞数优先（多在前），点赞相同则按发布时间（新在前）。
     * 注意：不能把 .reversed() 写在整条链最后，否则会连点赞顺序一起反转。
     */
    public List<PostWithStats> findHotPostsForHome(int limit, Long currentUserId) {
        List<PostWithStats> list = new ArrayList<>(findAllForList(currentUserId));
        Comparator<PostWithStats> byCreatedDesc = Comparator.comparing(
                (PostWithStats p) -> p.getPost().getCreatedAt(),
                Comparator.nullsLast(Comparator.naturalOrder())).reversed();
        list.sort(Comparator.comparingLong(PostWithStats::getLikeCount).reversed()
                .thenComparing(byCreatedDesc));
        if (list.size() <= limit) {
            return list;
        }
        return new ArrayList<>(list.subList(0, limit));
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
        User managedUser = userRepository.findById(user.getId()).orElseThrow();
        Post post = new Post();
        post.setUser(managedUser);
        post.setContent(content != null ? content.trim() : "");
        post.setImageUrl(imageUrl);
        post.setCreatedAt(LocalDateTime.now());
        return postRepository.save(post);
    }

    @Transactional
    public Optional<Comment> addComment(Long postId, User user, String content) {
        if (content == null || content.trim().isEmpty()) return Optional.empty();
        User managedUser = userRepository.findById(user.getId()).orElseThrow();
        return postRepository.findById(postId)
                .map(post -> {
                    Comment c = new Comment();
                    c.setPost(post);
                    c.setUser(managedUser);
                    c.setContent(content.trim());
                    c.setCreatedAt(LocalDateTime.now());
                    return commentRepository.save(c);
                });
    }

    @Transactional
    public void deletePostById(Long postId) {
        postLikeRepository.deleteByPostId(postId);
        postRepository.deleteById(postId);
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
            User managedUser = userRepository.findById(user.getId()).orElseThrow();
            PostLike like = new PostLike();
            like.setPost(postOpt.get());
            like.setUser(managedUser);
            like.setCreatedAt(LocalDateTime.now());
            postLikeRepository.save(like);
            return true;
        }
    }
}
