package com.catcare.controller;

import com.catcare.service.HomeService;
import com.catcare.service.NoticeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;

@Controller
public class HomeController {

    private final HomeService homeService;
    private final NoticeService noticeService;

    public HomeController(HomeService homeService, NoticeService noticeService) {
        this.homeService = homeService;
        this.noticeService = noticeService;
    }

    @GetMapping({"/", "/index"})
    public String index(Model model) {
        model.addAttribute("hotCats", homeService.getHotCats());
        model.addAttribute("banners", Collections.emptyList());
        model.addAttribute("latestNotices", noticeService.getLatestNotices(5));
        return "index";
    }
}
