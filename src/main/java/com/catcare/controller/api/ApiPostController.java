package com.catcare.controller.api;

import com.catcare.common.ApiResponse;
import com.catcare.dto.PostWithStats;
import com.catcare.common.UserPermissionChecks;
import com.catcare.entity.Comment;
import com.catcare.entity.User;
import com.catcare.repository.UserRepository;
import com.catcare.service.PostService;
import com.catcare.utils.FileUploadUtil;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/posts")
public class ApiPostController {

    private final PostService postService;
    private final FileUploadUtil fileUploadUtil;
    private final UserRepository userRepository;

    public ApiPostController(PostService postService, FileUploadUtil fileUploadUtil, UserRepository userRepository) {
        this.postService = postService;
        this.fileUploadUtil = fileUploadUtil;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(@ModelAttribute("currentUser") User currentUser) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        List<Map<String, Object>> posts = postService.findAllForList(userId).stream()
                .map(this::toPostItem)
                .collect(Collectors.toList());

        Map<String, Object> data = new HashMap<>();
        data.put("loggedIn", currentUser != null);
        data.put("currentUsername", currentUser != null ? currentUser.getUsername() : null);
        data.put("posts", posts);
        return ApiResponse.success(data);
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id,
                                                   @ModelAttribute("currentUser") User currentUser) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return postService.findByIdForDetail(id, userId)
                .map(item -> {
                    Map<String, Object> data = toPostItem(item);
                    List<Map<String, Object>> comments = postService.getCommentsByPostId(id).stream()
                            .map(this::toCommentItem)
                            .collect(Collectors.toList());
                    data.put("comments", comments);
                    return ApiResponse.success(data);
                })
                .orElseGet(() -> ApiResponse.error(4043, "动态不存在"));
    }

    @PostMapping(consumes = {"multipart/form-data"})
    public ApiResponse<Map<String, Object>> create(@ModelAttribute("currentUser") User currentUser,
                                                   @RequestParam String content,
                                                   @RequestParam(required = false) MultipartFile image) {
        if (currentUser == null) {
            return ApiResponse.error(4010, "请先登录后再发帖");
        }
        Optional<String> deny = UserPermissionChecks.ensureFeedInteraction(userRepository, currentUser);
        if (deny.isPresent()) {
            return ApiResponse.error(4031, deny.get());
        }
        String text = content != null ? content.trim() : "";
        if (text.isEmpty()) {
            return ApiResponse.error(4001, "内容不能为空");
        }
        String imageUrl = fileUploadUtil.savePostImage(image);
        postService.createPost(currentUser, text, imageUrl);
        Map<String, Object> data = new HashMap<>();
        data.put("message", "发布成功");
        return ApiResponse.success(data);
    }

    @PostMapping("/{id}/like")
    public ApiResponse<Map<String, Object>> toggleLike(@PathVariable Long id,
                                                       @ModelAttribute("currentUser") User currentUser) {
        if (currentUser == null) {
            return ApiResponse.error(4010, "请先登录后再点赞");
        }
        Optional<String> deny = UserPermissionChecks.ensureFeedInteraction(userRepository, currentUser);
        if (deny.isPresent()) {
            return ApiResponse.error(4031, deny.get());
        }
        boolean liked = postService.toggleLike(id, currentUser);
        return postService.findByIdForDetail(id, currentUser.getId())
                .map(stat -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("liked", liked);
                    data.put("likeCount", stat.getLikeCount());
                    return ApiResponse.success(data);
                })
                .orElseGet(() -> ApiResponse.error(4041, "动态不存在"));
    }

    @GetMapping("/{id}/comments")
    public ApiResponse<List<Map<String, Object>>> comments(@PathVariable Long id) {
        List<Map<String, Object>> list = postService.getCommentsByPostId(id).stream()
                .map(this::toCommentItem)
                .collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @PostMapping("/{id}/comments")
    public ApiResponse<Map<String, Object>> addComment(@PathVariable Long id,
                                                       @ModelAttribute("currentUser") User currentUser,
                                                       @RequestParam String content) {
        if (currentUser == null) {
            return ApiResponse.error(4010, "请先登录后再评论");
        }
        Optional<String> deny = UserPermissionChecks.ensureFeedInteraction(userRepository, currentUser);
        if (deny.isPresent()) {
            return ApiResponse.error(4031, deny.get());
        }
        String text = content != null ? content.trim() : "";
        if (text.isEmpty()) {
            return ApiResponse.error(4002, "评论内容不能为空");
        }
        Optional<Comment> opt = postService.addComment(id, currentUser, text);
        if (opt.isEmpty()) {
            return ApiResponse.error(4042, "动态不存在或评论失败");
        }
        return ApiResponse.success(toCommentItem(opt.get()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> delete(@PathVariable Long id,
                                                   @ModelAttribute("currentUser") User currentUser) {
        if (currentUser == null || !currentUser.isAdmin()) {
            return ApiResponse.error(4030, "仅管理员可删除动态");
        }
        return postService.findByIdForDetail(id, currentUser.getId())
                .map(x -> {
                    postService.deletePostById(id);
                    Map<String, Object> data = new HashMap<>();
                    data.put("message", "已删除该动态及评论、点赞");
                    return ApiResponse.success(data);
                })
                .orElseGet(() -> ApiResponse.error(4044, "动态不存在"));
    }

    private Map<String, Object> toPostItem(PostWithStats item) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", item.getPost().getId());
        data.put("content", item.getPost().getContent());
        data.put("imageUrl", item.getPost().getImageUrl());
        data.put("createdAt", item.getPost().getCreatedAt());
        data.put("username", item.getPost().getUser() != null ? item.getPost().getUser().getUsername() : "-");
        data.put("avatarUrl", item.getPost().getUser() != null ? item.getPost().getUser().getAvatarUrl() : null);
        data.put("likeCount", item.getLikeCount());
        data.put("commentCount", item.getCommentCount());
        data.put("likedByCurrentUser", item.isLikedByCurrentUser());
        return data;
    }

    private Map<String, Object> toCommentItem(Comment c) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", c.getId());
        data.put("content", c.getContent());
        data.put("createdAt", c.getCreatedAt());
        data.put("username", c.getUser() != null ? c.getUser().getUsername() : "-");
        data.put("avatarUrl", c.getUser() != null ? c.getUser().getAvatarUrl() : null);
        return data;
    }
}
