package com.catcare.controller;

import com.catcare.service.HomeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;

@Controller
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping({"/", "/index"})
    public String index(Model model) {
        model.addAttribute("hotCats", homeService.getHotCats());
        // 首页模板需要 banners、notices，暂无数据时传空列表避免 NPE
        model.addAttribute("banners", Collections.emptyList());
        model.addAttribute("notices", Collections.emptyList());
        return "index";
    }
}
