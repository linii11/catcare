package com.catcare.controller;

import com.catcare.entity.User;
import com.catcare.service.HomeService;
import com.catcare.service.NoticeService;
import com.catcare.service.PostService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Collections;

@Controller
public class HomeController {

    private final HomeService homeService;
    private final NoticeService noticeService;
    private final PostService postService;

    public HomeController(HomeService homeService, NoticeService noticeService, PostService postService) {
        this.homeService = homeService;
        this.noticeService = noticeService;
        this.postService = postService;
    }

    @GetMapping({"/", "/index"})
    public String index(Model model, @ModelAttribute("currentUser") User currentUser) {
        model.addAttribute("hotCats", homeService.getHotCats());
        model.addAttribute("banners", Collections.emptyList());
        model.addAttribute("latestNotices", noticeService.getLatestNotices(5));
        Long userId = currentUser != null ? currentUser.getId() : null;
        model.addAttribute("hotPosts", postService.findHotPostsForHome(5, userId));
        return "index";
    }
}
