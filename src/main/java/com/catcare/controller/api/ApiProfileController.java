package com.catcare.controller.api;

import com.catcare.common.ApiResponse;
import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.Post;
import com.catcare.entity.User;
import com.catcare.repository.UserRepository;
import com.catcare.service.AdoptionService;
import com.catcare.service.AuthService;
import com.catcare.service.PostService;
import com.catcare.utils.FileUploadUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/profile")
public class ApiProfileController {

    private final PostService postService;
    private final AdoptionService adoptionService;
    private final UserRepository userRepository;
    private final FileUploadUtil fileUploadUtil;
    private final AuthService authService;

    public ApiProfileController(PostService postService, AdoptionService adoptionService,
                                UserRepository userRepository, FileUploadUtil fileUploadUtil,
                                AuthService authService) {
        this.postService = postService;
        this.adoptionService = adoptionService;
        this.userRepository = userRepository;
        this.fileUploadUtil = fileUploadUtil;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> overview(@ModelAttribute("currentUser") User currentUser) {
        if (currentUser == null) {
            return ApiResponse.error(4010, "请先登录");
        }
        User fresh = userRepository.findById(currentUser.getId()).orElse(currentUser);
        List<Map<String, Object>> posts = postService.findByUser(fresh).stream()
                .map(this::toPostItem)
                .collect(Collectors.toList());
        List<Map<String, Object>> applications = adoptionService.findMyApplications(fresh).stream()
                .map(this::toApplicationItem)
                .collect(Collectors.toList());
        Map<String, Object> data = new HashMap<>();
        data.put("user", toUserMap(fresh));
        data.put("myPosts", posts);
        data.put("myApplications", applications);
        return ApiResponse.success(data);
    }

    @PutMapping
    public ApiResponse<Map<String, Object>> update(@ModelAttribute("currentUser") User currentUser,
                                                   @RequestBody Map<String, String> body,
                                                   HttpSession session) {
        if (currentUser == null) {
            return ApiResponse.error(4010, "请先登录");
        }
        Optional<String> err = authService.updateProfile(
                currentUser.getId(),
                body != null ? body.get("phone") : null,
                body != null ? body.get("email") : null,
                body != null ? body.get("currentPassword") : null,
                body != null ? body.get("newPassword") : null,
                body != null ? body.get("confirmPassword") : null);
        if (err.isPresent()) {
            return ApiResponse.error(4020, err.get());
        }
        User fresh = userRepository.findById(currentUser.getId()).orElseThrow();
        if (session != null) {
            session.setAttribute("user", fresh);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("message", "资料已保存");
        data.put("user", toUserMap(fresh));
        return ApiResponse.success(data);
    }

    @PostMapping("/avatar")
    public ApiResponse<Map<String, Object>> updateAvatar(@ModelAttribute("currentUser") User currentUser,
                                                         @RequestParam("avatar") MultipartFile avatar,
                                                         HttpSession session) {
        if (currentUser == null) {
            return ApiResponse.error(4010, "请先登录后再修改头像");
        }
        if (avatar == null || avatar.isEmpty()) {
            return ApiResponse.error(4006, "请选择要上传的头像图片");
        }
        String url = fileUploadUtil.saveAvatarImage(avatar);
        if (url == null) {
            return ApiResponse.error(4007, "头像上传失败，请选择 jpg/png/gif/webp 格式图片");
        }
        User managed = userRepository.findById(currentUser.getId()).orElse(null);
        if (managed == null) {
            return ApiResponse.error(4045, "用户不存在");
        }
        managed.setAvatarUrl(url);
        userRepository.save(managed);
        if (session != null) {
            session.setAttribute("user", managed);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("avatarUrl", url);
        return ApiResponse.success(data);
    }

    private Map<String, Object> toUserMap(User u) {
        Map<String, Object> user = new HashMap<>();
        user.put("id", u.getId());
        user.put("username", u.getUsername());
        user.put("role", u.getRole());
        user.put("admin", u.isAdmin());
        user.put("avatarUrl", u.getAvatarUrl());
        user.put("phone", u.getPhone());
        user.put("email", u.getEmail());
        user.put("feedEnabled", u.isFeedEnabled());
        user.put("adoptionEnabled", u.isAdoptionEnabled());
        return user;
    }

    private Map<String, Object> toPostItem(Post p) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", p.getId());
        m.put("content", p.getContent());
        m.put("imageUrl", p.getImageUrl());
        m.put("createdAt", p.getCreatedAt());
        return m;
    }

    private Map<String, Object> toApplicationItem(AdoptionApplication app) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", app.getId());
        m.put("catId", app.getCat() != null ? app.getCat().getId() : null);
        m.put("catName", app.getCat() != null ? app.getCat().getName() : "-");
        m.put("status", app.getStatus());
        m.put("createdAt", app.getCreatedAt());
        return m;
    }
}
