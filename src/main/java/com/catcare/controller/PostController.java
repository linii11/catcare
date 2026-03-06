package com.catcare.controller;

import com.catcare.dto.PostWithStats;
import com.catcare.entity.Comment;
import com.catcare.entity.User;
import com.catcare.service.PostService;
import com.catcare.utils.FileUploadUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;
    private final FileUploadUtil fileUploadUtil;

    public PostController(PostService postService, FileUploadUtil fileUploadUtil) {
        this.postService = postService;
        this.fileUploadUtil = fileUploadUtil;
    }

    @GetMapping
    public String list(@ModelAttribute("currentUser") User currentUser, Model model) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        List<PostWithStats> list = postService.findAllForList(userId);
        model.addAttribute("posts", list);
        return "posts";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, @ModelAttribute("currentUser") User currentUser, Model model) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return postService.findByIdForDetail(id, userId)
                .map(stat -> {
                    model.addAttribute("postWithStats", stat);
                    List<Comment> comments = postService.getCommentsByPostId(id);
                    model.addAttribute("comments", comments);
                    return "post-detail";
                })
                .orElse("redirect:/posts");
    }

    @PostMapping("/add")
    public String addPost(@ModelAttribute("currentUser") User currentUser,
                          @RequestParam String content,
                          @RequestParam(required = false) MultipartFile image,
                          RedirectAttributes ra) {
        if (currentUser == null) {
            ra.addFlashAttribute("message", "请先登录后再发帖");
            return "redirect:/login?from=/posts";
        }
        content = content != null ? content.trim() : "";
        if (content.isEmpty()) {
            ra.addFlashAttribute("error", "内容不能为空");
            return "redirect:/posts";
        }
        String imageUrl = fileUploadUtil.savePostImage(image);
        postService.createPost(currentUser, content, imageUrl);
        ra.addFlashAttribute("message", "发布成功");
        return "redirect:/posts";
    }

    @PostMapping("/{id}/comment")
    public String addComment(@PathVariable Long id,
                             @ModelAttribute("currentUser") User currentUser,
                             @RequestParam String content,
                             RedirectAttributes ra) {
        if (currentUser == null) {
            ra.addFlashAttribute("message", "请先登录后再评论");
            return "redirect:/login?from=/posts/" + id;
        }
        if (content == null || content.trim().isEmpty()) {
            ra.addFlashAttribute("error", "评论内容不能为空");
            return "redirect:/posts/" + id;
        }
        postService.addComment(id, currentUser, content);
        ra.addFlashAttribute("message", "评论成功");
        return "redirect:/posts/" + id;
    }

    @PostMapping("/{id}/like")
    public String toggleLike(@PathVariable Long id,
                             @ModelAttribute("currentUser") User currentUser,
                             @RequestParam(required = false, defaultValue = "/posts") String redirectTo,
                             RedirectAttributes ra) {
        if (currentUser == null) {
            ra.addFlashAttribute("message", "请先登录后再点赞");
            return "redirect:/login?from=" + redirectTo;
        }
        postService.toggleLike(id, currentUser);
        if (redirectTo != null && redirectTo.contains("/posts/") && redirectTo.matches(".*/posts/\\d+")) {
            return "redirect:" + redirectTo;
        }
        return "redirect:/posts";
    }
}
