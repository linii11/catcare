package com.catcare.controller;

import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.Post;
import com.catcare.entity.User;
import com.catcare.repository.UserRepository;
import com.catcare.service.AdoptionService;
import com.catcare.service.PostService;
import com.catcare.utils.FileUploadUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class ProfileController {

    private final AdoptionService adoptionService;
    private final PostService postService;
    private final UserRepository userRepository;
    private final FileUploadUtil fileUploadUtil;

    public ProfileController(AdoptionService adoptionService,
                             PostService postService,
                             UserRepository userRepository,
                             FileUploadUtil fileUploadUtil) {
        this.adoptionService = adoptionService;
        this.postService = postService;
        this.userRepository = userRepository;
        this.fileUploadUtil = fileUploadUtil;
    }

    @GetMapping("/profile")
    public String profile(@ModelAttribute("currentUser") User currentUser, Model model) {
        if (currentUser != null) {
            List<AdoptionApplication> myApplications = adoptionService.findMyApplications(currentUser);
            List<Post> myPosts = postService.findByUser(currentUser);
            model.addAttribute("myApplications", myApplications);
            model.addAttribute("myPosts", myPosts);
        }
        return "profile";
    }

    @PostMapping("/profile/avatar")
    public String updateAvatar(@ModelAttribute("currentUser") User currentUser,
                               @RequestParam("avatar") MultipartFile avatar,
                               HttpSession session,
                               RedirectAttributes ra) {
        if (currentUser == null) {
            ra.addFlashAttribute("error", "请先登录后再修改头像");
            return "redirect:/login?from=/profile";
        }
        if (avatar == null || avatar.isEmpty()) {
            ra.addFlashAttribute("error", "请选择要上传的头像图片");
            return "redirect:/profile";
        }
        String url = fileUploadUtil.saveAvatarImage(avatar);
        if (url == null) {
            ra.addFlashAttribute("error", "头像上传失败，请选择 jpg/png/gif/webp 格式的图片重试");
            return "redirect:/profile";
        }
        Optional<User> opt = userRepository.findById(currentUser.getId());
        if (opt.isEmpty()) {
            ra.addFlashAttribute("error", "用户不存在");
            return "redirect:/profile";
        }
        User managed = opt.get();
        managed.setAvatarUrl(url);
        userRepository.save(managed);
        // 更新 session 中的用户信息，保证顶部头像立即生效
        session.setAttribute("user", managed);
        ra.addFlashAttribute("message", "头像已更新");
        return "redirect:/profile";
    }
}

